package com.example.mediacompressor.util

import android.content.Context
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import java.io.File
import java.io.InputStream

/**
 * Copies only date/time related EXIF tags from the original image to the compressed file.
 * All other metadata (GPS, camera model, etc.) is discarded.
 */
object ExifHelper {

    private val DATE_TAGS = listOf(
        ExifInterface.TAG_DATETIME,
        ExifInterface.TAG_DATETIME_ORIGINAL,
        ExifInterface.TAG_DATETIME_DIGITIZED,
        ExifInterface.TAG_OFFSET_TIME,
        ExifInterface.TAG_OFFSET_TIME_ORIGINAL,
        ExifInterface.TAG_OFFSET_TIME_DIGITIZED,
        ExifInterface.TAG_SUBSEC_TIME,
        ExifInterface.TAG_SUBSEC_TIME_ORIGINAL,
        ExifInterface.TAG_SUBSEC_TIME_DIGITIZED
    )

    /**
     * Read date/time tags from [sourceUri] and write them onto [destFile].
     * Safe to call for any format; fails silently if EXIF is unavailable.
     */
    fun copyDateTimeOnly(context: Context, sourceUri: Uri, destFile: File) {
        try {
            val values = mutableMapOf<String, String>()
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                val srcExif = ExifInterface(input)
                for (tag in DATE_TAGS) {
                    srcExif.getAttribute(tag)?.let { values[tag] = it }
                }
            }
            if (values.isEmpty()) return

            val destExif = ExifInterface(destFile.absolutePath)
            for ((tag, value) in values) {
                destExif.setAttribute(tag, value)
            }
            destExif.saveAttributes()
        } catch (_: Exception) {
            // Non-fatal: compressed image is still usable without EXIF
        }
    }

    fun readDateTime(context: Context, uri: Uri): String? {
        return try {
            context.contentResolver.openInputStream(uri)?.use { input: InputStream ->
                val exif = ExifInterface(input)
                exif.getAttribute(ExifInterface.TAG_DATETIME_ORIGINAL)
                    ?: exif.getAttribute(ExifInterface.TAG_DATETIME)
            }
        } catch (_: Exception) {
            null
        }
    }
}
