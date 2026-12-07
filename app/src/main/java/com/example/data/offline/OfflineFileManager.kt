package com.example.data.offline

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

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

    suspend fun scanDeviceMediaStoreAudio(): List<DeviceAudioItem> = withContext(Dispatchers.IO) {
        val results = mutableListOf<DeviceAudioItem>()
        val collection = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            android.provider.MediaStore.Audio.Media.getContentUri(android.provider.MediaStore.VOLUME_EXTERNAL)
        } else {
            android.provider.MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        }

        val projection = arrayOf(
            android.provider.MediaStore.Audio.Media._ID,
            android.provider.MediaStore.Audio.Media.TITLE,
            android.provider.MediaStore.Audio.Media.ARTIST,
            android.provider.MediaStore.Audio.Media.ALBUM,
            android.provider.MediaStore.Audio.Media.DURATION,
            android.provider.MediaStore.Audio.Media.SIZE,
            android.provider.MediaStore.Audio.Media.ALBUM_ID
        )
        val selection = "${android.provider.MediaStore.Audio.Media.IS_MUSIC} != 0 OR ${android.provider.MediaStore.Audio.Media.DURATION} >= 5000"
        val sortOrder = "${android.provider.MediaStore.Audio.Media.DATE_ADDED} DESC"

        runCatching {
            context.contentResolver.query(collection, projection, selection, null, sortOrder)?.use { cursor ->
                val idIdx = cursor.getColumnIndexOrThrow(android.provider.MediaStore.Audio.Media._ID)
                val titleIdx = cursor.getColumnIndexOrThrow(android.provider.MediaStore.Audio.Media.TITLE)
                val artistIdx = cursor.getColumnIndexOrThrow(android.provider.MediaStore.Audio.Media.ARTIST)
                val albumIdx = cursor.getColumnIndexOrThrow(android.provider.MediaStore.Audio.Media.ALBUM)
                val durationIdx = cursor.getColumnIndexOrThrow(android.provider.MediaStore.Audio.Media.DURATION)
                val sizeIdx = cursor.getColumnIndexOrThrow(android.provider.MediaStore.Audio.Media.SIZE)
                val albumIdIdx = cursor.getColumnIndex(android.provider.MediaStore.Audio.Media.ALBUM_ID)

                while (cursor.moveToNext()) {
                    val mediaId = cursor.getLong(idIdx)
                    val duration = cursor.getLong(durationIdx).coerceAtLeast(0L)
                    if (duration in 1L..999L) continue
                    val contentUri = android.content.ContentUris.withAppendedId(
                        android.provider.MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                        mediaId
                    )
                    val title = cursor.getString(titleIdx)?.takeIf { it.isNotBlank() } ?: "Audio Track"
                    val rawArtist = cursor.getString(artistIdx)
                    val artist = if (rawArtist.isNullOrBlank() || rawArtist == "<unknown>") {
                        "Local Artist"
                    } else {
                        rawArtist
                    }
                    val rawAlbum = cursor.getString(albumIdx)
                    val album = if (rawAlbum.isNullOrBlank() || rawAlbum == "<unknown>") {
                        "Device Library"
                    } else {
                        rawAlbum
                    }
                    val size = cursor.getLong(sizeIdx).coerceAtLeast(0L)
                    val albumId = if (albumIdIdx >= 0 && !cursor.isNull(albumIdIdx)) cursor.getLong(albumIdIdx) else -1L

                    results.add(
                        DeviceAudioItem(
                            uri = contentUri,
                            title = title,
                            artist = artist,
                            album = album,
                            durationMs = duration,
                            fileSizeBytes = size,
                            albumId = albumId
                        )
                    )
                }
            }
        }
        results
    }

    suspend fun extractCoverArtForMediaStoreItem(
        uri: Uri,
        albumId: Long,
        trackId: String
    ): String? = withContext(Dispatchers.IO) {
        val artFile = File(artDir, "$trackId.jpg")
        // 1) Try MediaMetadataRetriever embedded picture
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, uri)
            val embedded = retriever.embeddedPicture
            if (embedded != null && embedded.isNotEmpty()) {
                FileOutputStream(artFile).use { it.write(embedded) }
                return@withContext artFile.absolutePath
            }
        } catch (_: Exception) {
        } finally {
            runCatching { retriever.release() }
        }

        // 2) Try ContentResolver loadThumbnail on Android 10+
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            val thumbSuccess = runCatching {
                val bmp = context.contentResolver.loadThumbnail(uri, android.util.Size(512, 512), null)
                FileOutputStream(artFile).use { out ->
                    bmp.compress(android.graphics.Bitmap.CompressFormat.JPEG, 88, out)
                }
                bmp.recycle()
                artFile.exists() && artFile.length() > 0L
            }.getOrDefault(false)
            if (thumbSuccess) return@withContext artFile.absolutePath
        }

        // 3) Try legacy album art content URI
        if (albumId > 0L) {
            val albumArtUri = android.content.ContentUris.withAppendedId(
                Uri.parse("content://media/external/audio/albumart"),
                albumId
            )
            val copied = runCatching {
                context.contentResolver.openInputStream(albumArtUri)?.use { input ->
                    FileOutputStream(artFile).use { output -> input.copyTo(output) }
                    true
                } ?: false
            }.getOrDefault(false)
            if (copied && artFile.exists() && artFile.length() > 0L) {
                return@withContext artFile.absolutePath
            }
        }
        null
    }
}

data class DeviceAudioItem(
    val uri: Uri,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val fileSizeBytes: Long,
    val albumId: Long
)
