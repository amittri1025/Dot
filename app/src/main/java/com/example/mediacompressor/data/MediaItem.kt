package com.example.mediacompressor.data

import android.net.Uri
import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * Represents a single media item (photo or video) selected by the user.
 */
@Parcelize
data class MediaItem(
    val uri: Uri,
    val name: String,
    val mimeType: String,
    val originalSizeBytes: Long,
    var compressedUri: Uri? = null,
    var localCompressedPath: String? = null,
    var compressedSizeBytes: Long = 0L,
    var isCompressed: Boolean = false,
    var isSavedToGallery: Boolean = false,
    var errorMessage: String? = null,
    var originalDeleted: Boolean = false,
    var compressedDeleted: Boolean = false,
    var width: Int = 0,
    var height: Int = 0,
    var compressedWidth: Int = 0,
    var compressedHeight: Int = 0
) : Parcelable {
    val isVideo: Boolean
        get() = mimeType.startsWith("video/")

    val isImage: Boolean
        get() = mimeType.startsWith("image/")

    val reductionPercent: Int
        get() {
            if (originalSizeBytes <= 0L || compressedSizeBytes <= 0L) return 0
            if (compressedSizeBytes >= originalSizeBytes) return 0
            return (((originalSizeBytes - compressedSizeBytes) * 100) / originalSizeBytes).toInt()
        }

    val savedBytes: Long
        get() = (originalSizeBytes - compressedSizeBytes).coerceAtLeast(0L)
}
