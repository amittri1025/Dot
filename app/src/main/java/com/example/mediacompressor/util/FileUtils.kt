package com.example.mediacompressor.util

import android.Manifest
import android.app.RecoverableSecurityException
import android.content.ContentValues
import android.content.Context
import android.content.IntentSender
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.util.Log
import android.webkit.MimeTypeMap
import androidx.core.content.ContextCompat
import com.example.mediacompressor.data.MediaItem
import java.io.File
import java.io.FileOutputStream
import java.text.DecimalFormat
import kotlin.math.log10
import kotlin.math.pow

object FileUtils {

    private const val TAG = "FileUtils"

    sealed class DeleteRequestResult {
        object Success : DeleteRequestResult()
        data class NeedsConsent(val intentSender: IntentSender) : DeleteRequestResult()
        data class Error(val message: String) : DeleteRequestResult()
    }

    fun getRequiredStoragePermissions(): Array<String> {
        return when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> arrayOf(
                Manifest.permission.READ_MEDIA_IMAGES,
                Manifest.permission.READ_MEDIA_VIDEO
            )
            Build.VERSION.SDK_INT <= Build.VERSION_CODES.P -> arrayOf(
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            )
            else -> arrayOf(
                Manifest.permission.READ_EXTERNAL_STORAGE
            )
        }
    }

    fun hasStoragePermissions(context: Context): Boolean {
        val perms = getRequiredStoragePermissions()
        return perms.all {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }
    }

    fun formatFileSize(sizeBytes: Long): String {
        if (sizeBytes <= 0) return "0 B"
        val units = arrayOf("B", "KB", "MB", "GB", "TB")
        val digitGroups = (log10(sizeBytes.toDouble()) / log10(1024.0)).toInt().coerceIn(0, units.lastIndex)
        val df = DecimalFormat("#,##0.#")
        return df.format(sizeBytes / 1024.0.pow(digitGroups.toDouble())) + " " + units[digitGroups]
    }

    fun getFileName(context: Context, uri: Uri): String {
        var name = "unknown"
        if (uri.scheme == "content") {
            try {
                context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (index != -1) {
                            name = cursor.getString(index) ?: name
                        }
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Error getting filename from content uri", e)
            }
        } else if (uri.scheme == "file") {
            name = File(uri.path ?: "").name
        }
        return name
    }

    fun getFileSize(context: Context, uri: Uri): Long {
        var size = 0L
        if (uri.scheme == "content") {
            try {
                context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val index = cursor.getColumnIndex(OpenableColumns.SIZE)
                        if (index != -1) {
                            size = cursor.getLong(index)
                        }
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Error getting file size from cursor", e)
            }
        } else if (uri.scheme == "file") {
            size = File(uri.path ?: "").length()
        }
        if (size <= 0) {
            try {
                context.contentResolver.openInputStream(uri)?.use { input ->
                    size = input.available().toLong()
                }
            } catch (_: Exception) {
            }
        }
        return size
    }

    fun getDimensions(context: Context, uri: Uri, isVideo: Boolean): Pair<Int, Int> {
        return try {
            if (isVideo) {
                val retriever = MediaMetadataRetriever()
                retriever.setDataSource(context, uri)
                val w = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull() ?: 0
                val h = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull() ?: 0
                retriever.release()
                w to h
            } else {
                val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, options)
                }
                options.outWidth to options.outHeight
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed to get dimensions for $uri", e)
            0 to 0
        }
    }

    fun getFileDimensions(file: File, isVideo: Boolean): Pair<Int, Int> {
        return try {
            if (isVideo) {
                val retriever = MediaMetadataRetriever()
                retriever.setDataSource(file.absolutePath)
                val w = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull() ?: 0
                val h = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull() ?: 0
                retriever.release()
                w to h
            } else {
                val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(file.absolutePath, options)
                options.outWidth to options.outHeight
            }
        } catch (e: Exception) {
            0 to 0
        }
    }

    fun getMimeType(context: Context, uri: Uri): String {
        val type = context.contentResolver.getType(uri)
        if (!type.isNullOrBlank()) return type

        val extension = MimeTypeMap.getFileExtensionFromUrl(uri.toString())
        return MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension?.lowercase())
            ?: "application/octet-stream"
    }

    fun copyUriToCache(context: Context, uri: Uri, prefix: String = "media_"): File {
        val name = getFileName(context, uri)
        val dest = File(context.cacheDir, "${prefix}${System.currentTimeMillis()}_$name")
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(dest).use { output ->
                input.copyTo(output)
            }
        }
        return dest
    }

    /**
     * Move or copy compressed result file into internal app storage for safe preview
     * WITHOUT automatically saving it to the user's public gallery.
     */
    fun saveToInternalAppStorage(context: Context, sourceFile: File, displayName: String): File {
        val dir = File(context.filesDir, "compressed_media").apply {
            if (!exists()) mkdirs()
        }
        val safeName = displayName.replace(Regex("[^A-Za-z0-9._-]"), "_")
        val destFile = File(dir, "cmp_${System.currentTimeMillis()}_$safeName")
        sourceFile.copyTo(destFile, overwrite = true)
        return destFile
    }

    /**
     * Saves a compressed file to the user's public device gallery on demand.
     */
    fun saveCompressedItemToGallery(context: Context, item: MediaItem): Uri? {
        val file = item.localCompressedPath?.let { File(it) }
        if (file == null || !file.exists()) {
            return null
        }
        val savedUri = saveToMediaStore(context, file, item.isVideo, file.name)
        if (savedUri != null) {
            item.isSavedToGallery = true
            item.compressedUri = savedUri
        }
        return savedUri
    }

    fun saveToMediaStore(
        context: Context,
        sourceFile: File,
        isVideo: Boolean,
        displayName: String
    ): Uri? {
        val collection = if (isVideo) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
            } else {
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI
            }
        } else {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
            } else {
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI
            }
        }

        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, displayName)
            put(
                MediaStore.MediaColumns.MIME_TYPE,
                if (isVideo) "video/mp4" else "image/jpeg"
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(
                    MediaStore.MediaColumns.RELATIVE_PATH,
                    if (isVideo) Environment.DIRECTORY_MOVIES + "/MediaCompressor"
                    else Environment.DIRECTORY_PICTURES + "/MediaCompressor"
                )
                put(MediaStore.MediaColumns.IS_PENDING, 1)
            }
        }

        val resolver = context.contentResolver
        val uri = resolver.insert(collection, values) ?: return null

        try {
            resolver.openOutputStream(uri)?.use { output ->
                sourceFile.inputStream().use { input ->
                    input.copyTo(output)
                }
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear()
                values.put(MediaStore.MediaColumns.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
            }
            return uri
        } catch (e: Exception) {
            resolver.delete(uri, null, null)
            return null
        }
    }

    /**
     * Delete media request preparation.
     */
    fun prepareDeleteUris(context: Context, uris: List<Uri>): DeleteRequestResult {
        val validUris = uris.filter { it != Uri.EMPTY }
        if (validUris.isEmpty()) return DeleteRequestResult.Success

        // Android 11+ (API 30+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val contentUris = validUris.filter { it.scheme == "content" }
            val fileUris = validUris.filter { it.scheme == "file" }

            fileUris.forEach { uri ->
                try {
                    File(uri.path ?: "").delete()
                } catch (_: Exception) {}
            }

            if (contentUris.isNotEmpty()) {
                try {
                    val pendingIntent = MediaStore.createDeleteRequest(context.contentResolver, contentUris)
                    return DeleteRequestResult.NeedsConsent(pendingIntent.intentSender)
                } catch (e: Exception) {
                    Log.e(TAG, "Error creating MediaStore delete request", e)
                }
            } else {
                return DeleteRequestResult.Success
            }
        }

        // Direct delete fallback for earlier Android
        var allDeleted = true
        for (uri in validUris) {
            try {
                if (uri.scheme == "file") {
                    val f = File(uri.path ?: "")
                    if (f.exists() && !f.delete()) allDeleted = false
                } else if (uri.scheme == "content") {
                    try {
                        val rows = context.contentResolver.delete(uri, null, null)
                        if (rows <= 0) allDeleted = false
                    } catch (e: Exception) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && e is RecoverableSecurityException) {
                            return DeleteRequestResult.NeedsConsent(e.userAction.actionIntent.intentSender)
                        } else {
                            allDeleted = false
                        }
                    }
                }
            } catch (e: Exception) {
                allDeleted = false
            }
        }

        return if (allDeleted) DeleteRequestResult.Success else DeleteRequestResult.Error("Could not delete file")
    }

    fun deleteMediaDirect(context: Context, uri: Uri?): Boolean {
        if (uri == null) return false
        return try {
            when (uri.scheme) {
                "content" -> {
                    val rows = context.contentResolver.delete(uri, null, null)
                    rows > 0
                }
                "file" -> {
                    val path = uri.path ?: return false
                    val f = File(path)
                    if (f.exists()) f.delete() else true
                }
                else -> false
            }
        } catch (_: Exception) {
            false
        }
    }
}
