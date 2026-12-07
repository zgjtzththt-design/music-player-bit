package com.example.data.repository

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import org.schabi.newpipe.extractor.MediaFormat
import org.schabi.newpipe.extractor.NewPipe
import org.schabi.newpipe.extractor.ServiceList
import org.schabi.newpipe.extractor.downloader.Downloader
import org.schabi.newpipe.extractor.downloader.Response
import org.schabi.newpipe.extractor.stream.StreamInfoItem
import java.io.IOException
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

data class YouTubeSong(
    val title: String,
    val uploader: String,
    val thumbnailUrl: String,
    val url: String,
    val duration: Long = 0L
)

object YouTubeStreamConfig {
    const val STREAM_HTTP_USER_AGENT =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"

    private val streamUserAgents = ConcurrentHashMap<String, String>()

    fun registerStreamUserAgent(url: String, userAgent: String) {
        if (url.isBlank() || userAgent.isBlank()) return
        if (streamUserAgents.size > 128) {
            streamUserAgents.clear()
        }
        streamUserAgents[url] = userAgent
    }

    fun userAgentForUrl(url: String): String? {
        return streamUserAgents[url]
    }

    val sharedOkHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }
}

class OkHttpNewPipeDownloader(private val client: OkHttpClient) : Downloader() {
    @Throws(IOException::class)
    override fun execute(request: org.schabi.newpipe.extractor.downloader.Request): Response {
        val httpMethod = request.httpMethod()
        val url = request.url()
        val headers = request.headers()
        val dataToSend = request.dataToSend()

        val okRequestBuilder = Request.Builder().url(url)
        var hasAcceptLanguage = false
        for ((key, valueList) in headers) {
            if (key.equals("Accept-Language", ignoreCase = true)) {
                hasAcceptLanguage = true
            }
            for (value in valueList) {
                okRequestBuilder.addHeader(key, value)
            }
        }
        if (!hasAcceptLanguage) {
            okRequestBuilder.header("Accept-Language", "en-US,en;q=0.9")
        }

        val requestBody = when (httpMethod) {
            "POST" -> dataToSend?.let { it.toRequestBody(null, 0, it.size) }
                ?: byteArrayOf().toRequestBody(null, 0, 0)
            else -> null
        }
        okRequestBuilder.method(httpMethod, requestBody)

        client.newCall(okRequestBuilder.build()).execute().use { okResponse ->
            val body = okResponse.body?.string() ?: ""
            val responseHeaders = okResponse.headers.toMultimap()
            val responseUrl = okResponse.request.url.toString()
            val responseCode = okResponse.code

            return Response(responseCode, okResponse.message, responseHeaders, body, responseUrl)
        }
    }
}

class YouTubeMusicRepository {
    private val okHttpClient: OkHttpClient
        get() = YouTubeStreamConfig.sharedOkHttpClient

    private val probeClient: OkHttpClient by lazy {
        okHttpClient.newBuilder()
            .connectTimeout(6, TimeUnit.SECONDS)
            .readTimeout(8, TimeUnit.SECONDS)
            .build()
    }

    @Volatile
    private var cachedVisitorData: String? = null
    @Volatile
    private var visitorDataFetchedAt: Long = 0L

    @Volatile
    private var cachedPipedInstances: List<String> = emptyList()
    @Volatile
    private var pipedFetchedAt: Long = 0L

    @Volatile
    private var cachedInvidiousInstances: List<String> = emptyList()
    @Volatile
    private var invidiousFetchedAt: Long = 0L

    init {
        ensureNewPipeInitialized()
    }

    private fun ensureNewPipeInitialized() {
        synchronized(Companion) {
            try {
                if (NewPipe.getDownloader() == null) {
                    NewPipe.init(OkHttpNewPipeDownloader(okHttpClient))
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to init NewPipe", e)
            }
        }
    }

    suspend fun searchSongs(query: String): List<YouTubeSong> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return@withContext emptyList()

        ensureNewPipeInitialized()
        val youtubeService = ServiceList.YouTube

        // 1. Primary: YouTube Music Songs filter via NewPipeExtractor
        val musicSongResults = runCatching {
            val extractor = youtubeService.getSearchExtractor(trimmed, listOf("music_songs"), "")
            extractor.fetchPage()
            extractAndFilterStreams(extractor.initialPage.items)
        }.getOrNull()

        if (!musicSongResults.isNullOrEmpty()) {
            return@withContext musicSongResults
        }

        // 2. Fallback: Append "song audio" and filter duration & Shorts
        val fallbackResults = runCatching {
            val fallbackQuery =
                if (!trimmed.contains("song", ignoreCase = true) && !trimmed.contains("audio", ignoreCase = true)) {
                    "$trimmed song audio"
                } else {
                    trimmed
                }
            val fallbackExtractor = youtubeService.getSearchExtractor(fallbackQuery)
            fallbackExtractor.fetchPage()
            extractAndFilterStreams(fallbackExtractor.initialPage.items)
        }.onFailure { e ->
            Log.e(TAG, "NewPipe search error for query: $query", e)
        }.getOrNull()

        if (!fallbackResults.isNullOrEmpty()) {
            return@withContext fallbackResults
        }

        // 3. Fallback via Piped search API (for cloud/datacenter IP blocks)
        searchViaPiped(trimmed)
    }

    private fun extractAndFilterStreams(items: List<Any>): List<YouTubeSong> {
        return items.mapNotNull { item ->
            try {
                if (item !is StreamInfoItem) return@mapNotNull null
                if (item.isShortFormContent) return@mapNotNull null

                val durationSec = item.duration
                if (durationSec in 1 until 60 || durationSec > 600) {
                    return@mapNotNull null
                }

                val rawUrl = item.url ?: return@mapNotNull null
                val videoId = extractVideoId(rawUrl)
                val normalizedUrl = if (videoId != null) {
                    "https://www.youtube.com/watch?v=$videoId"
                } else {
                    rawUrl
                }
                val thumb = item.thumbnails.firstOrNull()?.url ?: ""
                YouTubeSong(
                    title = item.name ?: "Unknown Title",
                    uploader = item.uploaderName ?: "Unknown Artist",
                    thumbnailUrl = thumb,
                    url = normalizedUrl,
                    duration = durationSec
                )
            } catch (e: Exception) {
                null
            }
        }
    }

    private fun searchViaPiped(query: String): List<YouTubeSong> {
        val encoded = URLEncoder.encode(query, "UTF-8")
        for (instance in getPipedInstanceList()) {
            try {
                val req = Request.Builder()
                    .url("$instance/search?q=$encoded&filter=music_songs")
                    .header("User-Agent", YouTubeStreamConfig.STREAM_HTTP_USER_AGENT)
                    .get()
                    .build()
                probeClient.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@use
                    val body = resp.body?.string() ?: return@use
                    val json = JSONObject(body)
                    val items = json.optJSONArray("items") ?: return@use
                    val list = mutableListOf<YouTubeSong>()
                    for (i in 0 until items.length()) {
                        val obj = items.optJSONObject(i) ?: continue
                        val type = obj.optString("type")
                        if (type.isNotEmpty() && type != "stream") continue
                        if (obj.optBoolean("isShort", false)) continue
                        val duration = obj.optLong("duration", 0L)
                        if (duration in 1 until 60 || duration > 600) continue
                        val rawUrl = obj.optString("url")
                        val videoId = extractVideoId(rawUrl) ?: continue
                        list.add(
                            YouTubeSong(
                                title = obj.optString("title", "Unknown Title"),
                                uploader = obj.optString("uploaderName", "Unknown Artist"),
                                thumbnailUrl = obj.optString("thumbnail", ""),
                                url = "https://www.youtube.com/watch?v=$videoId",
                                duration = duration
                            )
                        )
                    }
                    if (list.isNotEmpty()) return list
                }
            } catch (e: Exception) {
                Log.w(TAG, "Piped search failed on $instance: ${e.message}")
            }
        }
        return emptyList()
    }

    suspend fun getAudioStreamUrl(videoUrl: String): String? = withContext(Dispatchers.IO) {
        ensureNewPipeInitialized()
        val videoId = extractVideoId(videoUrl)
        val canonicalUrl = if (videoId != null) {
            "https://www.youtube.com/watch?v=$videoId"
        } else {
            videoUrl
        }

        // Tier 1: NewPipeExtractor (canonical www.youtube.com URL)
        val newPipeCandidates = extractWithNewPipe(canonicalUrl)
        for (candidate in newPipeCandidates) {
            val matchedUa = findReachableUserAgent(
                candidate,
                listOf(
                    YouTubeStreamConfig.STREAM_HTTP_USER_AGENT,
                    ANDROID_VR_UA,
                    IOS_UA
                )
            )
            if (matchedUa != null) {
                YouTubeStreamConfig.registerStreamUserAgent(candidate, matchedUa)
                return@withContext candidate
            }
        }

        if (videoId == null) {
            return@withContext null
        }

        // Tier 2: Direct YouTube InnerTube multi-client extraction in parallel
        val innerTubeUrl = extractWithInnerTubeClients(videoId)
        if (innerTubeUrl != null) {
            return@withContext innerTubeUrl
        }

        // Tier 3: Piped API fallback (bypasses datacenter/bot-flagged IPs, parallelized)
        val pipedUrl = extractWithPiped(videoId)
        if (pipedUrl != null) {
            return@withContext pipedUrl
        }

        // Tier 4: Invidious API fallback (local proxy priority, parallelized)
        val invidiousUrl = extractWithInvidious(videoId)
        if (invidiousUrl != null) {
            return@withContext invidiousUrl
        }

        Log.e(TAG, "All extraction strategies failed for video: $videoUrl (id=$videoId)")
        null
    }

    private fun extractWithNewPipe(videoUrl: String): List<String> {
        return try {
            val youtubeService = ServiceList.YouTube
            val streamExtractor = youtubeService.getStreamExtractor(videoUrl)
            streamExtractor.fetchPage()

            val candidates = mutableListOf<String>()
            val audioStreams = streamExtractor.audioStreams.orEmpty()
                .filter { !it.content.isNullOrBlank() || !it.url.isNullOrBlank() }
                .sortedWith(
                    compareByDescending<org.schabi.newpipe.extractor.stream.AudioStream> {
                        it.format == MediaFormat.M4A || it.format == MediaFormat.MP3
                    }.thenByDescending { it.averageBitrate }
                )

            audioStreams.forEach { stream ->
                val url = stream.content?.takeIf { it.startsWith("http") }
                    ?: stream.url?.takeIf { it.startsWith("http") }
                if (url != null) candidates.add(url)
            }

            if (candidates.isEmpty()) {
                streamExtractor.videoStreams.orEmpty()
                    .filter { !it.isVideoOnly }
                    .forEach { stream ->
                        val url = stream.content?.takeIf { it.startsWith("http") }
                            ?: stream.url?.takeIf { it.startsWith("http") }
                        if (url != null) candidates.add(url)
                    }
            }
            candidates.take(6)
        } catch (e: Exception) {
            Log.w(TAG, "NewPipe extraction failed for $videoUrl: ${e.message}")
            emptyList()
        }
    }

    private fun getOrFetchVisitorData(): String? {
        val now = System.currentTimeMillis()
        val cached = cachedVisitorData
        if (!cached.isNullOrBlank() && (now - visitorDataFetchedAt) < INSTANCE_CACHE_TTL_MS) {
            return cached
        }
        return try {
            val req = Request.Builder()
                .url("https://www.youtube.com/sw.js_data")
                .header("User-Agent", YouTubeStreamConfig.STREAM_HTTP_USER_AGENT)
                .get()
                .build()
            probeClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val body = resp.body?.string() ?: return null
                val match = VISITOR_DATA_REGEX.find(body)?.groupValues?.getOrNull(1)
                if (!match.isNullOrBlank()) {
                    cachedVisitorData = match
                    visitorDataFetchedAt = now
                    match
                } else {
                    null
                }
            }
        } catch (_: Exception) {
            null
        }
    }

    private data class InnerTubeClientProfile(
        val clientName: String,
        val clientIdHeader: String,
        val clientVersion: String,
        val userAgent: String,
        val androidSdkVersion: Int? = null,
        val deviceMake: String? = null,
        val deviceModel: String? = null,
        val osName: String? = null,
        val osVersion: String? = null,
        val thirdPartyEmbedUrl: String? = null,
        val sendOriginHeader: Boolean = false
    )

    private suspend fun extractWithInnerTubeClients(videoId: String): String? = coroutineScope {
        val visitorData = getOrFetchVisitorData()
        val clients = listOf(
            InnerTubeClientProfile(
                clientName = "ANDROID_VR",
                clientIdHeader = "28",
                clientVersion = "1.65.10",
                userAgent = ANDROID_VR_UA,
                androidSdkVersion = 32,
                deviceMake = "Oculus",
                deviceModel = "Quest 3",
                osName = "Android",
                osVersion = "12"
            ),
            InnerTubeClientProfile(
                clientName = "IOS",
                clientIdHeader = "5",
                clientVersion = "20.11.6",
                userAgent = IOS_UA,
                deviceMake = "Apple",
                deviceModel = "iPhone16,2",
                osName = "iPhone",
                osVersion = "18.3.2.22D82"
            ),
            InnerTubeClientProfile(
                clientName = "TVHTML5_SIMPLY_EMBEDDED_PLAYER",
                clientIdHeader = "85",
                clientVersion = "2.0",
                userAgent = YouTubeStreamConfig.STREAM_HTTP_USER_AGENT,
                thirdPartyEmbedUrl = "https://www.youtube.com/",
                sendOriginHeader = true
            ),
            InnerTubeClientProfile(
                clientName = "ANDROID_MUSIC",
                clientIdHeader = "21",
                clientVersion = "7.29.52",
                userAgent = ANDROID_MUSIC_UA,
                androidSdkVersion = 34,
                deviceMake = "Google",
                deviceModel = "Pixel 8",
                osName = "Android",
                osVersion = "14"
            )
        )

        val deferredResults = clients.map { profile ->
            async(Dispatchers.IO) {
                tryInnerTubeClient(videoId, profile, visitorData)
            }
        }

        for (deferred in deferredResults) {
            val result = runCatching { deferred.await() }.getOrNull()
            if (result != null) {
                return@coroutineScope result
            }
        }
        null
    }

    private fun tryInnerTubeClient(
        videoId: String,
        profile: InnerTubeClientProfile,
        visitorData: String?
    ): String? {
        val jsonMediaType = "application/json; charset=utf-8".toMediaType()
        return try {
            val clientObj = JSONObject().apply {
                put("clientName", profile.clientName)
                put("clientVersion", profile.clientVersion)
                put("hl", "en")
                put("gl", "US")
                visitorData?.let { put("visitorData", it) }
                profile.androidSdkVersion?.let { put("androidSdkVersion", it) }
                profile.deviceMake?.let { put("deviceMake", it) }
                profile.deviceModel?.let { put("deviceModel", it) }
                profile.osName?.let { put("osName", it) }
                profile.osVersion?.let { put("osVersion", it) }
            }
            val contextObj = JSONObject().apply {
                put("client", clientObj)
                profile.thirdPartyEmbedUrl?.let { embed ->
                    put("thirdParty", JSONObject().put("embedUrl", embed))
                }
            }
            val payload = JSONObject().apply {
                put("videoId", videoId)
                put("contentCheckOk", true)
                put("racyCheckOk", true)
                put("context", contextObj)
                put(
                    "playbackContext",
                    JSONObject().put(
                        "contentPlaybackContext",
                        JSONObject().put("signatureTimestamp", 20073)
                    )
                )
            }

            val reqBuilder = Request.Builder()
                .url("https://www.youtube.com/youtubei/v1/player?prettyPrint=false")
                .header("User-Agent", profile.userAgent)
                .header("X-YouTube-Client-Name", profile.clientIdHeader)
                .header("X-YouTube-Client-Version", profile.clientVersion)
            if (!visitorData.isNullOrBlank()) {
                reqBuilder.header("X-Goog-Visitor-Id", visitorData)
            }
            if (profile.sendOriginHeader) {
                reqBuilder.header("Origin", "https://www.youtube.com")
                reqBuilder.header("Referer", "https://www.youtube.com/")
            }
            reqBuilder.post(payload.toString().toRequestBody(jsonMediaType))

            probeClient.newCall(reqBuilder.build()).execute().use { response ->
                if (!response.isSuccessful) return@use null
                val body = response.body?.string() ?: return@use null
                val root = JSONObject(body)
                val playability = root.optJSONObject("playabilityStatus")
                val status = playability?.optString("status")
                if (status != "OK") {
                    Log.w(
                        TAG,
                        "InnerTube ${profile.clientName} status=$status reason=${playability?.optString("reason")}"
                    )
                    return@use null
                }

                val streamingData = root.optJSONObject("streamingData") ?: return@use null
                val candidates = collectAudioUrlsFromStreamingData(streamingData)
                for (candidate in candidates.take(4)) {
                    if (verifyStreamReachable(candidate, profile.userAgent)) {
                        YouTubeStreamConfig.registerStreamUserAgent(candidate, profile.userAgent)
                        return@use candidate
                    }
                }
                null
            }
        } catch (e: Exception) {
            Log.w(TAG, "InnerTube ${profile.clientName} failed: ${e.message}")
            null
        }
    }

    private fun collectAudioUrlsFromStreamingData(streamingData: JSONObject): List<String> {
        data class Candidate(val url: String, val isMp4: Boolean, val bitrate: Int)

        val candidates = mutableListOf<Candidate>()
        fun readArray(arr: JSONArray?) {
            if (arr == null) return
            for (i in 0 until arr.length()) {
                val fmt = arr.optJSONObject(i) ?: continue
                val url = fmt.optString("url")
                if (!url.startsWith("http")) continue
                val mime = fmt.optString("mimeType").lowercase()
                if (mime.startsWith("audio/")) {
                    candidates.add(
                        Candidate(
                            url = url,
                            isMp4 = mime.contains("mp4") || mime.contains("mp4a"),
                            bitrate = fmt.optInt("bitrate", 0)
                        )
                    )
                }
            }
        }

        readArray(streamingData.optJSONArray("adaptiveFormats"))
        if (candidates.isEmpty()) {
            val formats = streamingData.optJSONArray("formats")
            if (formats != null) {
                for (i in 0 until formats.length()) {
                    val fmt = formats.optJSONObject(i) ?: continue
                    val url = fmt.optString("url")
                    if (url.startsWith("http")) {
                        candidates.add(Candidate(url, isMp4 = true, bitrate = fmt.optInt("bitrate", 0)))
                    }
                }
            }
        }

        return candidates
            .sortedWith(compareByDescending<Candidate> { it.isMp4 }.thenByDescending { it.bitrate })
            .map { it.url }
    }

    private fun getPipedInstanceList(): List<String> {
        val now = System.currentTimeMillis()
        if (cachedPipedInstances.isNotEmpty() && (now - pipedFetchedAt) < INSTANCE_CACHE_TTL_MS) {
            return cachedPipedInstances
        }
        val discovered = runCatching {
            val req = Request.Builder()
                .url("https://piped-instances.kavin.rocks/")
                .header("User-Agent", YouTubeStreamConfig.STREAM_HTTP_USER_AGENT)
                .get()
                .build()
            probeClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use emptyList<String>()
                val body = resp.body?.string() ?: return@use emptyList<String>()
                val arr = JSONArray(body)
                val list = mutableListOf<String>()
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val apiUrl = obj.optString("api_url").trimEnd('/')
                    if (apiUrl.startsWith("https://")) {
                        list.add(apiUrl)
                    }
                }
                list
            }
        }.getOrDefault(emptyList())

        val combined = (discovered + FALLBACK_PIPED_INSTANCES).distinct()
        cachedPipedInstances = combined
        pipedFetchedAt = now
        return combined
    }

    private fun getInvidiousInstanceList(): List<String> {
        val now = System.currentTimeMillis()
        if (cachedInvidiousInstances.isNotEmpty() && (now - invidiousFetchedAt) < INSTANCE_CACHE_TTL_MS) {
            return cachedInvidiousInstances
        }
        val discovered = runCatching {
            val req = Request.Builder()
                .url("https://api.invidious.io/instances.json?sort_by=health")
                .header("User-Agent", YouTubeStreamConfig.STREAM_HTTP_USER_AGENT)
                .get()
                .build()
            probeClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use emptyList<String>()
                val body = resp.body?.string() ?: return@use emptyList<String>()
                val arr = JSONArray(body)
                val list = mutableListOf<String>()
                for (i in 0 until arr.length()) {
                    val pair = arr.optJSONArray(i) ?: continue
                    val meta = pair.optJSONObject(1) ?: continue
                    if (meta.optString("type") == "https" && meta.optBoolean("api", false)) {
                        val uri = meta.optString("uri").trimEnd('/')
                        if (uri.startsWith("https://")) {
                            list.add(uri)
                        }
                    }
                }
                list
            }
        }.getOrDefault(emptyList())

        val combined = (discovered + FALLBACK_INVIDIOUS_INSTANCES).distinct()
        cachedInvidiousInstances = combined
        invidiousFetchedAt = now
        return combined
    }

    private suspend fun extractWithPiped(videoId: String): String? = coroutineScope {
        val instances = getPipedInstanceList()
        for (chunk in instances.chunked(4)) {
            val results = chunk.map { instance ->
                async(Dispatchers.IO) {
                    tryPipedInstance(instance, videoId)
                }
            }.awaitAll()
            val winner = results.firstOrNull { !it.isNullOrBlank() }
            if (winner != null) {
                YouTubeStreamConfig.registerStreamUserAgent(winner, YouTubeStreamConfig.STREAM_HTTP_USER_AGENT)
                return@coroutineScope winner
            }
        }
        null
    }

    private fun tryPipedInstance(instance: String, videoId: String): String? {
        data class PipedCandidate(val url: String, val isProxy: Boolean, val isMp4: Boolean, val bitrate: Int)
        return try {
            val request = Request.Builder()
                .url("$instance/streams/$videoId")
                .header("User-Agent", YouTubeStreamConfig.STREAM_HTTP_USER_AGENT)
                .get()
                .build()

            probeClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@use null
                val body = response.body?.string() ?: return@use null
                val json = JSONObject(body)
                if (json.has("error") && !json.isNull("error")) {
                    Log.w(TAG, "Piped $instance error: ${json.optString("error")}")
                    return@use null
                }

                val audioArray = json.optJSONArray("audioStreams") ?: return@use null
                val candidates = mutableListOf<PipedCandidate>()
                for (i in 0 until audioArray.length()) {
                    val item = audioArray.optJSONObject(i) ?: continue
                    val url = item.optString("url")
                    if (!url.startsWith("http")) continue
                    val mime = item.optString("mimeType").lowercase()
                    val format = item.optString("format").lowercase()
                    candidates.add(
                        PipedCandidate(
                            url = url,
                            isProxy = !url.contains("googlevideo.com"),
                            isMp4 = mime.contains("mp4") || format == "m4a",
                            bitrate = item.optInt("bitrate", 0)
                        )
                    )
                }

                val sorted = candidates.sortedWith(
                    compareByDescending<PipedCandidate> { it.isProxy }
                        .thenByDescending { it.isMp4 }
                        .thenByDescending { it.bitrate }
                )
                for (candidate in sorted.take(3)) {
                    if (verifyStreamReachable(candidate.url, YouTubeStreamConfig.STREAM_HTTP_USER_AGENT)) {
                        return@use candidate.url
                    }
                }
                null
            }
        } catch (e: Exception) {
            Log.w(TAG, "Piped $instance failed: ${e.message}")
            null
        }
    }

    private suspend fun extractWithInvidious(videoId: String): String? = coroutineScope {
        val instances = getInvidiousInstanceList()
        for (chunk in instances.chunked(4)) {
            val results = chunk.map { instance ->
                async(Dispatchers.IO) {
                    tryInvidiousInstance(instance, videoId)
                }
            }.awaitAll()
            val winner = results.firstOrNull { !it.isNullOrBlank() }
            if (winner != null) {
                YouTubeStreamConfig.registerStreamUserAgent(winner, YouTubeStreamConfig.STREAM_HTTP_USER_AGENT)
                return@coroutineScope winner
            }
        }
        null
    }

    private fun tryInvidiousInstance(instance: String, videoId: String): String? {
        data class InvCandidate(val url: String, val itag: String, val isMp4: Boolean, val bitrate: Int)
        return try {
            val request = Request.Builder()
                .url("$instance/api/v1/videos/$videoId")
                .header("User-Agent", YouTubeStreamConfig.STREAM_HTTP_USER_AGENT)
                .get()
                .build()

            probeClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@use null
                val body = response.body?.string() ?: return@use null
                val json = JSONObject(body)
                val adaptive = json.optJSONArray("adaptiveFormats") ?: return@use null

                val candidates = mutableListOf<InvCandidate>()
                for (i in 0 until adaptive.length()) {
                    val item = adaptive.optJSONObject(i) ?: continue
                    val type = item.optString("type").lowercase()
                    if (!type.startsWith("audio/")) continue
                    val url = item.optString("url")
                    val itag = item.optString("itag")
                    if (!url.startsWith("http") && itag.isBlank()) continue
                    candidates.add(
                        InvCandidate(
                            url = url,
                            itag = itag,
                            isMp4 = type.contains("mp4") || type.contains("mp4a"),
                            bitrate = item.optString("bitrate").toIntOrNull() ?: 0
                        )
                    )
                }

                val sorted = candidates.sortedWith(
                    compareByDescending<InvCandidate> { it.isMp4 }
                        .thenByDescending { it.bitrate }
                )

                for (candidate in sorted.take(3)) {
                    // Try local Invidious proxy first (avoids Google IP-lock on datacenter/emulator IPs)
                    if (candidate.itag.isNotBlank()) {
                        val localProxyUrl = "$instance/latest_version?id=$videoId&itag=${candidate.itag}&local=true"
                        if (verifyStreamReachable(localProxyUrl, YouTubeStreamConfig.STREAM_HTTP_USER_AGENT)) {
                            return@use localProxyUrl
                        }
                    }
                    if (candidate.url.startsWith("http") &&
                        verifyStreamReachable(candidate.url, YouTubeStreamConfig.STREAM_HTTP_USER_AGENT)
                    ) {
                        return@use candidate.url
                    }
                }
                null
            }
        } catch (e: Exception) {
            Log.w(TAG, "Invidious $instance failed: ${e.message}")
            null
        }
    }

    private fun findReachableUserAgent(url: String, userAgents: List<String>): String? {
        for (ua in userAgents) {
            if (verifyStreamReachable(url, ua)) {
                return ua
            }
        }
        return null
    }

    private fun verifyStreamReachable(url: String, userAgent: String): Boolean {
        if (!url.startsWith("http")) return false
        return try {
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", userAgent)
                .header("Range", "bytes=0-4095")
                .get()
                .build()
            probeClient.newCall(req).execute().use { resp ->
                if (resp.code in 200..299) {
                    return isValidAudioContentType(resp.header("Content-Type"))
                }
                if (resp.code == 416 || resp.code == 405) {
                    // Retry once without Range header for proxies that reject Range probes
                    val plainReq = Request.Builder()
                        .url(url)
                        .header("User-Agent", userAgent)
                        .get()
                        .build()
                    return probeClient.newCall(plainReq).execute().use { plainResp ->
                        plainResp.code in 200..299 &&
                            isValidAudioContentType(plainResp.header("Content-Type"))
                    }
                }
                false
            }
        } catch (e: Exception) {
            false
        }
    }

    private fun isValidAudioContentType(rawContentType: String?): Boolean {
        val contentType = rawContentType.orEmpty().lowercase()
        return !contentType.contains("text/html") &&
            !contentType.contains("text/plain") &&
            !contentType.contains("application/json") &&
            !contentType.contains("mpegurl")
    }

    companion object {
        private const val TAG = "YouTubeMusicRepository"
        private const val INSTANCE_CACHE_TTL_MS = 15 * 60 * 1000L

        private const val ANDROID_VR_UA =
            "com.google.android.apps.youtube.vr.oculus/1.65.10 (Linux; U; Android 12L; eureka-user Build/SQ3A.220605.009.A1) gzip"
        private const val IOS_UA =
            "com.google.ios.youtube/20.11.6 (iPhone16,2; U; CPU iOS 18_3_2 like Mac OS X; en_US)"
        private const val ANDROID_MUSIC_UA =
            "com.google.android.apps.youtube.music/7.29.52 (Linux; U; Android 14; en_US) gzip"

        private val VISITOR_DATA_REGEX = Regex("\"(E[A-Za-z0-9_%-]{10,})\"")

        private val VIDEO_ID_REGEX = Regex(
            "(?:v=|youtu\\.be/|shorts/|embed/|live/)([A-Za-z0-9_-]{11})"
        )
        private val RAW_ID_REGEX = Regex("^[A-Za-z0-9_-]{11}$")

        private val FALLBACK_PIPED_INSTANCES = listOf(
            "https://pipedapi.kavin.rocks",
            "https://api.piped.yt",
            "https://api.piped.private.coffee",
            "https://pipedapi.adminforge.de",
            "https://pipedapi.leptons.xyz",
            "https://pipedapi.in.projectsegfau.lt"
        )

        private val FALLBACK_INVIDIOUS_INSTANCES = listOf(
            "https://yewtu.be",
            "https://inv.nadeko.net",
            "https://invidious.nerdvpn.de",
            "https://invidious.privacydev.net",
            "https://inv.perditum.com"
        )

        fun extractVideoId(url: String): String? {
            val trimmed = url.trim()
            if (RAW_ID_REGEX.matches(trimmed)) return trimmed
            return VIDEO_ID_REGEX.find(trimmed)?.groupValues?.getOrNull(1)
        }
    }
}
