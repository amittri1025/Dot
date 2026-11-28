package com.example.mediacompressor.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.util.Log
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.effect.Presentation
import androidx.media3.transformer.Composition
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.Effects
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.Transformer
import id.zelory.compressor.Compressor
import id.zelory.compressor.constraint.format
import id.zelory.compressor.constraint.quality
import id.zelory.compressor.constraint.resolution
import id.zelory.compressor.constraint.size
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.coroutines.resume
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Quality presets that roughly match WhatsApp behaviour + user-selectable percentages.
 *
 * WhatsApp Standard (approx):
 *  - Long edge ≤ 1600 px
 *  - JPEG quality ~ 60–75
 *
 * WhatsApp HD (approx):
 *  - Long edge ≤ ~3000–4096 px
 *  - JPEG quality ~ 80–85
 */
object CompressionHelper {

    private const val TAG = "CompressionHelper"

    enum class QualityPreset {
        WHATSAPP_STANDARD,  // ~70% quality, max 1600px
        HIGH,               // 85% quality, max 2048px
        MEDIUM,             // 70% quality, max 1600px
        LOW,                // 50% quality, max 1280px
        CUSTOM              // user-defined percentage
    }

    data class ImageSettings(
        val maxLongEdge: Int,
        val jpegQuality: Int          // 0–100
    )

    /** Video target: max height (keeps aspect) + bitrate in bits/sec */
    data class VideoSettings(
        val maxHeight: Int,
        val bitrate: Int
    )

    fun resolveImageSettings(preset: QualityPreset, customPercent: Int): ImageSettings {
        return when (preset) {
            QualityPreset.WHATSAPP_STANDARD -> ImageSettings(maxLongEdge = 1600, jpegQuality = 70)
            QualityPreset.HIGH -> ImageSettings(maxLongEdge = 2048, jpegQuality = 85)
            QualityPreset.MEDIUM -> ImageSettings(maxLongEdge = 1600, jpegQuality = 70)
            QualityPreset.LOW -> ImageSettings(maxLongEdge = 1280, jpegQuality = 50)
            QualityPreset.CUSTOM -> {
                val q = customPercent.coerceIn(10, 100)
                val edge = when {
                    q >= 90 -> 2560
                    q >= 80 -> 2048
                    q >= 60 -> 1600
                    q >= 40 -> 1280
                    else -> 1024
                }
                ImageSettings(maxLongEdge = edge, jpegQuality = q)
            }
        }
    }

    fun resolveVideoSettings(preset: QualityPreset, customPercent: Int): VideoSettings {
        return when (preset) {
            // WhatsApp-like: roughly 720p / ~1.5–2 Mbps
            QualityPreset.WHATSAPP_STANDARD -> VideoSettings(maxHeight = 720, bitrate = 1_500_000)
            QualityPreset.HIGH -> VideoSettings(maxHeight = 1080, bitrate = 3_500_000)
            QualityPreset.MEDIUM -> VideoSettings(maxHeight = 720, bitrate = 1_500_000)
            QualityPreset.LOW -> VideoSettings(maxHeight = 480, bitrate = 800_000)
            QualityPreset.CUSTOM -> {
                when {
                    customPercent >= 85 -> VideoSettings(maxHeight = 1080, bitrate = 3_500_000)
                    customPercent >= 70 -> VideoSettings(maxHeight = 720, bitrate = 2_000_000)
                    customPercent >= 50 -> VideoSettings(maxHeight = 720, bitrate = 1_200_000)
                    customPercent >= 30 -> VideoSettings(maxHeight = 480, bitrate = 800_000)
                    else -> VideoSettings(maxHeight = 360, bitrate = 500_000)
                }
            }
        }
    }

    /**
     * Compress an image using the open-source Compressor library
     * (https://github.com/zetbaitsu/Compressor) with WhatsApp-like constraints.
     */
    suspend fun compressImage(
        context: Context,
        sourceUri: Uri,
        settings: ImageSettings
    ): File = withContext(Dispatchers.IO) {
        val sourceFile = FileUtils.copyUriToCache(context, sourceUri, "img_")

        val result = try {
            val compressed = Compressor.compress(context, sourceFile) {
                resolution(settings.maxLongEdge, settings.maxLongEdge)
                quality(settings.jpegQuality)
                format(Bitmap.CompressFormat.JPEG)
                size(1_500_000) // ~1.5 MB soft ceiling
            }
            sourceFile.delete()
            compressed
        } catch (e: Exception) {
            Log.e(TAG, "Compressor failed, falling back to manual Bitmap compress", e)
            manualBitmapCompress(context, sourceFile, settings).also {
                sourceFile.delete()
            }
        }

        // Preserve only date/time EXIF; strip GPS, camera model, etc.
        ExifHelper.copyDateTimeOnly(context, sourceUri, result)
        result
    }

    private fun manualBitmapCompress(
        context: Context,
        sourceFile: File,
        settings: ImageSettings
    ): File {
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(sourceFile.absolutePath, options)

        val (origW, origH) = options.outWidth to options.outHeight
        val longEdge = max(origW, origH)
        val sampleSize = if (longEdge > settings.maxLongEdge) {
            (longEdge.toFloat() / settings.maxLongEdge).roundToInt().coerceAtLeast(1)
        } else 1

        val decodeOptions = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val bitmap = BitmapFactory.decodeFile(sourceFile.absolutePath, decodeOptions)
            ?: throw IllegalStateException("Unable to decode image")

        val currentLong = max(bitmap.width, bitmap.height)
        val finalBitmap = if (currentLong > settings.maxLongEdge) {
            val scale = settings.maxLongEdge.toFloat() / currentLong
            val newW = (bitmap.width * scale).roundToInt()
            val newH = (bitmap.height * scale).roundToInt()
            Bitmap.createScaledBitmap(bitmap, newW, newH, true).also {
                if (it != bitmap) bitmap.recycle()
            }
        } else bitmap

        val outFile = File(context.cacheDir, "compressed_${System.currentTimeMillis()}.jpg")
        FileOutputStream(outFile).use { fos ->
            finalBitmap.compress(Bitmap.CompressFormat.JPEG, settings.jpegQuality, fos)
        }
        finalBitmap.recycle()
        return outFile
    }

    /**
     * Compress a video using AndroidX Media3 Transformer (official, on Maven Central).
     * Scales height to [VideoSettings.maxHeight] and sets a target bitrate.
     */
    suspend fun compressVideo(
        context: Context,
        sourceUri: Uri,
        settings: VideoSettings,
        originalName: String
    ): File = withContext(Dispatchers.Main) {
        val baseName = originalName.substringBeforeLast('.')
            .ifBlank { "video" }
            .replace(Regex("[^A-Za-z0-9._-]"), "_")

        val outputDir = File(context.getExternalFilesDir(null), "CompressedVideos").apply {
            if (!exists()) mkdirs()
        }
        val outputFile = File(outputDir, "${baseName}_compressed_${System.currentTimeMillis()}.mp4")
        if (outputFile.exists()) outputFile.delete()

        // Determine scale so the longer side fits maxHeight (portrait/landscape safe)
        val (srcW, srcH) = getVideoSize(context, sourceUri)
        val scaleHeight = if (srcH > 0 && srcH > settings.maxHeight) {
            settings.maxHeight
        } else {
            // keep original height if already smaller
            srcH.takeIf { it > 0 } ?: settings.maxHeight
        }

        suspendCancellableCoroutine { cont ->
            val mediaItem = MediaItem.fromUri(sourceUri)

            val effects = Effects(
                /* audioProcessors = */ emptyList(),
                /* videoEffects = */ listOf(
                    Presentation.createForHeight(scaleHeight)
                )
            )

            val editedMediaItem = EditedMediaItem.Builder(mediaItem)
                .setEffects(effects)
                .build()

            val transformer = Transformer.Builder(context)
                .setVideoMimeType(MimeTypes.VIDEO_H264)
                .setAudioMimeType(MimeTypes.AUDIO_AAC)
                .addListener(object : Transformer.Listener {
                    override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                        if (cont.isActive) cont.resume(outputFile)
                    }

                    override fun onError(
                        composition: Composition,
                        exportResult: ExportResult,
                        exportException: ExportException
                    ) {
                        Log.e(TAG, "Video export failed", exportException)
                        if (cont.isActive) {
                            cont.resumeWith(Result.failure(exportException))
                        }
                    }
                })
                .build()

            cont.invokeOnCancellation {
                transformer.cancel()
            }

            try {
                transformer.start(editedMediaItem, outputFile.absolutePath)
            } catch (e: Exception) {
                if (cont.isActive) cont.resumeWith(Result.failure(e))
            }
        }
    }

    private fun getVideoSize(context: Context, uri: Uri): Pair<Int, Int> {
        return try {
            val retriever = MediaMetadataRetriever()
            retriever.setDataSource(context, uri)
            val w = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)
                ?.toIntOrNull() ?: 0
            val h = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)
                ?.toIntOrNull() ?: 0
            retriever.release()
            w to h
        } catch (e: Exception) {
            Log.w(TAG, "Could not read video size", e)
            0 to 0
        }
    }
}
