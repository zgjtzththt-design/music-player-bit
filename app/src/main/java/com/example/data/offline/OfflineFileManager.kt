package com.example.data.offline

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import com.example.data.repository.YouTubeStreamConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

data class ExtractedAudioMetadata(
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val fileSizeBytes: Long,
    val coverArtPath: String?
)

class OfflineFileManager(private val context: Context) {

    private val offlineDir: File
        get() = File(context.filesDir, "offline_tracks").apply { mkdirs() }

    private val artDir: File
        get() = File(context.filesDir, "cover_art").apply { mkdirs() }

    suspend fun extractMetadata(uri: Uri, trackId: String): ExtractedAudioMetadata =
        withContext(Dispatchers.IO) {
            var displayName: String? = null
            var fileSize = 0L

            runCatching {
                context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                        if (nameIdx >= 0) displayName = cursor.getString(nameIdx)
                        if (sizeIdx >= 0) fileSize = cursor.getLong(sizeIdx)
                    }
                }
            }

            var title: String? = null
            var artist: String? = null
            var album: String? = null
            var durationMs = 0L
            var coverPath: String? = null

            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(context, uri)
                title = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
                artist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
                    ?: retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUMARTIST)
                album = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)
                durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                    ?.toLongOrNull() ?: 0L

                val embedded = retriever.embeddedPicture
                if (embedded != null && embedded.isNotEmpty()) {
                    val artFile = File(artDir, "$trackId.jpg")
                    FileOutputStream(artFile).use { it.write(embedded) }
                    coverPath = artFile.absolutePath
                }
            } catch (_: Exception) {
                // Fallback to filename metadata when MediaMetadataRetriever fails on partial formats
            } finally {
                runCatching { retriever.release() }
            }

            val fallbackTitle = displayName
                ?.substringBeforeLast('.')
                ?.replace('_', ' ')
                ?.takeIf { it.isNotBlank() }
                ?: "Audio Track"

            ExtractedAudioMetadata(
                title = title?.takeIf { it.isNotBlank() } ?: fallbackTitle,
                artist = artist?.takeIf { it.isNotBlank() } ?: "Local Artist",
                album = album?.takeIf { it.isNotBlank() } ?: "Device Library",
                durationMs = durationMs.coerceAtLeast(0L),
                fileSizeBytes = fileSize,
                coverArtPath = coverPath
            )
        }

    suspend fun cacheUriToOfflineFile(uri: Uri, trackId: String): Pair<String, Long>? =
        withContext(Dispatchers.IO) {
            runCatching {
                val mime = context.contentResolver.getType(uri).orEmpty()
                val ext = when {
                    mime.contains("mpeg") || mime.contains("mp3") -> "mp3"
                    mime.contains("wav") -> "wav"
                    mime.contains("ogg") -> "ogg"
                    mime.contains("flac") -> "flac"
                    mime.contains("mp4") || mime.contains("m4a") || mime.contains("aac") -> "m4a"
                    else -> "audio"
                }
                val targetFile = File(offlineDir, "$trackId.$ext")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(targetFile).use { output ->
                        input.copyTo(output, bufferSize = 16 * 1024)
                    }
                } ?: return@runCatching null

                if (targetFile.exists() && targetFile.length() > 0L) {
                    targetFile.absolutePath to targetFile.length()
                } else {
                    targetFile.delete()
                    null
                }
            }.getOrNull()
        }

    suspend fun downloadUrlToOfflineFile(streamUrl: String, trackId: String): Pair<String, Long>? =
        withContext(Dispatchers.IO) {
            runCatching {
                val client = YouTubeStreamConfig.sharedOkHttpClient.newBuilder()
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(120, TimeUnit.SECONDS)
                    .build()
                val requestUa = YouTubeStreamConfig.userAgentForUrl(streamUrl)
                    ?: YouTubeStreamConfig.STREAM_HTTP_USER_AGENT
                val request = Request.Builder()
                    .url(streamUrl)
                    .header("User-Agent", requestUa)
                    .build()
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) return@runCatching null
                    val contentType = response.header("Content-Type").orEmpty().lowercase()
                    if (contentType.contains("text/html") ||
                        contentType.contains("text/plain") ||
                        contentType.contains("application/json") ||
                        contentType.contains("mpegurl")
                    ) {
                        return@runCatching null
                    }
                    val ext = when {
                        contentType.contains("webm") -> "webm"
                        contentType.contains("ogg") || contentType.contains("opus") -> "ogg"
                        contentType.contains("mpeg") || contentType.contains("mp3") -> "mp3"
                        else -> "m4a"
                    }
                    val tempFile = File(offlineDir, "$trackId.$ext.tmp")
                    val targetFile = File(offlineDir, "$trackId.$ext")
                    response.body?.byteStream()?.use { input ->
                        FileOutputStream(tempFile).use { output ->
                            input.copyTo(output, bufferSize = 32 * 1024)
                        }
                    } ?: return@runCatching null

                    if (tempFile.exists() && tempFile.length() > 0L) {
                        if (targetFile.exists()) targetFile.delete()
                        if (tempFile.renameTo(targetFile) && targetFile.exists()) {
                            targetFile.absolutePath to targetFile.length()
                        } else {
                            tempFile.delete()
                            null
                        }
                    } else {
                        tempFile.delete()
                        null
                    }
                }
            }.getOrNull()
        }

    suspend fun downloadCoverArtFromUrl(imageUrl: String, trackId: String): String? =
        withContext(Dispatchers.IO) {
            if (imageUrl.isBlank()) return@withContext null
            runCatching {
                val client = YouTubeStreamConfig.sharedOkHttpClient
                val request = Request.Builder()
                    .url(imageUrl)
                    .header("User-Agent", YouTubeStreamConfig.STREAM_HTTP_USER_AGENT)
                    .build()
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) return@runCatching null

                    val artFile = File(artDir, "$trackId.jpg")
                    response.body?.byteStream()?.use { input ->
                        FileOutputStream(artFile).use { output ->
                            input.copyTo(output)
                        }
                    } ?: return@runCatching null

                    if (artFile.exists() && artFile.length() > 0L) {
                        artFile.absolutePath
                    } else {
                        artFile.delete()
                        null
                    }
                }
            }.getOrNull()
        }

    suspend fun deleteOfflineFile(path: String?) = withContext(Dispatchers.IO) {
        if (!path.isNullOrBlank()) {
            runCatching { File(path).delete() }
        }
    }

    suspend fun deleteCoverArt(path: String?) = withContext(Dispatchers.IO) {
        if (!path.isNullOrBlank()) {
            runCatching { File(path).delete() }
        }
    }

    suspend fun clearAllOfflineTracks() = withContext(Dispatchers.IO) {
        offlineDir.listFiles()?.forEach { file ->
            runCatching { file.delete() }
        }
    }

    fun calculateTotalOfflineBytes(): Long {
        return offlineDir.listFiles()?.sumOf { it.length() } ?: 0L
    }

    suspend fun resolveTreeDisplayName(treeUri: Uri): String = withContext(Dispatchers.IO) {
        val docId = runCatching {
            android.provider.DocumentsContract.getTreeDocumentId(treeUri)
        }.getOrNull()

        if (docId != null) {
            val docUri = android.provider.DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
            val queriedName = runCatching {
                context.contentResolver.query(
                    docUri,
                    arrayOf(android.provider.DocumentsContract.Document.COLUMN_DISPLAY_NAME),
                    null,
                    null,
                    null
                )?.use { cursor ->
                    if (cursor.moveToFirst()) cursor.getString(0) else null
                }
            }.getOrNull()
            if (!queriedName.isNullOrBlank()) return@withContext queriedName

            val cleanSegment = docId.substringAfterLast(':').substringAfterLast('/')
            if (cleanSegment.isNotBlank()) return@withContext cleanSegment
        }
        treeUri.lastPathSegment?.substringAfterLast(':')?.takeIf { it.isNotBlank() } ?: "Music"
    }

    suspend fun scanAudioUrisFromTree(treeUri: Uri, maxDepth: Int = 5): List<Uri> =
        withContext(Dispatchers.IO) {
            val discovered = mutableListOf<Uri>()
            val audioExtensions = setOf("mp3", "wav", "m4a", "aac", "ogg", "flac", "opus", "wma")
            val rootDocId = runCatching {
                android.provider.DocumentsContract.getTreeDocumentId(treeUri)
            }.getOrNull() ?: return@withContext emptyList()

            val queue = ArrayDeque<Pair<String, Int>>()
            val visited = HashSet<String>()
            queue.add(rootDocId to 0)

            val projection = arrayOf(
                android.provider.DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                android.provider.DocumentsContract.Document.COLUMN_MIME_TYPE,
                android.provider.DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                android.provider.DocumentsContract.Document.COLUMN_SIZE
            )

            while (queue.isNotEmpty()) {
                val (docId, depth) = queue.removeFirst()
                if (!visited.add(docId)) continue

                val childrenUri = android.provider.DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, docId)
                runCatching {
                    context.contentResolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
                        val idIdx = cursor.getColumnIndex(android.provider.DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                        val mimeIdx = cursor.getColumnIndex(android.provider.DocumentsContract.Document.COLUMN_MIME_TYPE)
                        val nameIdx = cursor.getColumnIndex(android.provider.DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                        val sizeIdx = cursor.getColumnIndex(android.provider.DocumentsContract.Document.COLUMN_SIZE)

                        while (cursor.moveToNext()) {
                            val childId = if (idIdx >= 0) cursor.getString(idIdx) else continue
                            val mime = if (mimeIdx >= 0) cursor.getString(mimeIdx).orEmpty() else ""
                            val name = if (nameIdx >= 0) cursor.getString(nameIdx).orEmpty() else ""
                            val size = if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) cursor.getLong(sizeIdx) else -1L

                            if (mime == android.provider.DocumentsContract.Document.MIME_TYPE_DIR) {
                                if (depth < maxDepth && !name.startsWith(".")) {
                                    queue.add(childId to (depth + 1))
                                }
                            } else {
                                val ext = name.substringAfterLast('.', "").lowercase()
                                val isAudio = mime.startsWith("audio/") || ext in audioExtensions
                                if (isAudio && size != 0L) {
                                    discovered.add(
                                        android.provider.DocumentsContract.buildDocumentUriUsingTree(treeUri, childId)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            discovered
        }
}
