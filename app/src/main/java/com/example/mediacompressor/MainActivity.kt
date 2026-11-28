package com.example.mediacompressor

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.view.WindowCompat
import androidx.lifecycle.lifecycleScope
import com.example.mediacompressor.data.MediaItem
import com.example.mediacompressor.ui.screens.MainScreen
import com.example.mediacompressor.ui.theme.MediaCompressorTheme
import com.example.mediacompressor.util.CompressionHelper
import com.example.mediacompressor.util.FileUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {

    private val selectedItems = mutableStateListOf<MediaItem>()
    private val compressedHistory = mutableStateListOf<MediaItem>()

    private var preset by mutableStateOf(CompressionHelper.QualityPreset.WHATSAPP_STANDARD)
    private var customPercent by mutableIntStateOf(75)
    private var isCompressing by mutableStateOf(false)
    private var compressProgress by mutableIntStateOf(0)
    private var compressProgressMax by mutableIntStateOf(0)
    private var hasStoragePermission by mutableStateOf(false)

    // Media picker launcher
    private val pickMultipleMedia = registerForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(50)
    ) { uris ->
        if (uris.isNotEmpty()) addMediaItems(uris)
    }

    // Permission launcher for storage read/write
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms.values.all { it }
        hasStoragePermission = granted
        if (granted) {
            launchPicker()
        } else {
            Toast.makeText(this, "Storage access needed to pick and compress media", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)

        hasStoragePermission = FileUtils.hasStoragePermissions(this)

        setContent {
            MediaCompressorTheme {
                MainScreen(
                    items = selectedItems.toList(),
                    compressedItemsCount = compressedHistory.size,
                    preset = preset,
                    customPercent = customPercent,
                    isCompressing = isCompressing,
                    progress = compressProgress,
                    progressMax = compressProgressMax,
                    hasStoragePermission = hasStoragePermission,
                    onRequestPermission = { checkAndRequestPermissions() },
                    onSelectMedia = { checkPermissionAndPick() },
                    onRemoveItem = { item -> selectedItems.removeAll { it.uri == item.uri } },
                    onClear = { selectedItems.clear() },
                    onPresetChange = { preset = it },
                    onCustomPercentChange = { customPercent = it },
                    onCompress = { startBatchCompression() },
                    onOpenGallery = { openGalleryScreen() },
                    onOpenCompare = { openCompareScreen() }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        hasStoragePermission = FileUtils.hasStoragePermissions(this)
    }

    private fun checkAndRequestPermissions() {
        val missing = FileUtils.getRequiredStoragePermissions().filter {
            androidx.core.content.ContextCompat.checkSelfPermission(this, it) !=
                    android.content.pm.PackageManager.PERMISSION_GRANTED
        }
        if (missing.isEmpty()) {
            hasStoragePermission = true
        } else {
            requestPermissionLauncher.launch(missing.toTypedArray())
        }
    }

    private fun checkPermissionAndPick() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            hasStoragePermission = true
            launchPicker()
            return
        }
        val missing = FileUtils.getRequiredStoragePermissions().filter {
            androidx.core.content.ContextCompat.checkSelfPermission(this, it) !=
                    android.content.pm.PackageManager.PERMISSION_GRANTED
        }
        if (missing.isEmpty()) {
            hasStoragePermission = true
            launchPicker()
        } else {
            requestPermissionLauncher.launch(missing.toTypedArray())
        }
    }

    private fun launchPicker() {
        pickMultipleMedia.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
        )
    }

    private fun addMediaItems(uris: List<Uri>) {
        lifecycleScope.launch {
            val newItems = withContext(Dispatchers.IO) {
                uris.mapNotNull { uri ->
                    if (selectedItems.any { it.uri == uri }) return@mapNotNull null
                    val mime = FileUtils.getMimeType(this@MainActivity, uri)
                    val isVideo = mime.startsWith("video/")
                    val dims = FileUtils.getDimensions(this@MainActivity, uri, isVideo)
                    MediaItem(
                        uri = uri,
                        name = FileUtils.getFileName(this@MainActivity, uri),
                        mimeType = mime,
                        originalSizeBytes = FileUtils.getFileSize(this@MainActivity, uri),
                        width = dims.first,
                        height = dims.second
                    )
                }
            }
            selectedItems.addAll(newItems)
        }
    }

    private fun startBatchCompression() {
        if (selectedItems.isEmpty() || isCompressing) return
        isCompressing = true
        compressProgress = 0
        compressProgressMax = selectedItems.size

        val imageSettings = CompressionHelper.resolveImageSettings(preset, customPercent)
        val videoSettings = CompressionHelper.resolveVideoSettings(preset, customPercent)

        lifecycleScope.launch {
            var totalOriginal = 0L
            var totalCompressed = 0L
            var success = 0

            selectedItems.forEachIndexed { index, item ->
                compressProgress = index + 1
                try {
                    val resultFile = if (item.isImage) {
                        CompressionHelper.compressImage(this@MainActivity, item.uri, imageSettings)
                    } else {
                        CompressionHelper.compressVideo(
                            this@MainActivity, item.uri, videoSettings, item.name
                        )
                    }

                    val compDims = FileUtils.getFileDimensions(resultFile, item.isVideo)
                    item.compressedWidth = compDims.first
                    item.compressedHeight = compDims.second

                    // Store in internal app storage for on-demand preview.
                    // DO NOT automatically save to public MediaStore! (Requirement 1)
                    val internalFile = withContext(Dispatchers.IO) {
                        FileUtils.saveToInternalAppStorage(this@MainActivity, resultFile, resultFile.name)
                    }

                    item.localCompressedPath = internalFile.absolutePath
                    item.compressedUri = Uri.fromFile(internalFile)
                    item.compressedSizeBytes = internalFile.length()
                    item.isCompressed = true
                    item.isSavedToGallery = false
                    item.errorMessage = null
                    totalOriginal += item.originalSizeBytes
                    totalCompressed += item.compressedSizeBytes
                    success++

                    // Clean cache temporary file
                    if (resultFile.exists() && resultFile.absolutePath.contains(cacheDir.absolutePath)) {
                        resultFile.delete()
                    }

                    if (!compressedHistory.any { it.uri == item.uri }) {
                        compressedHistory.add(item)
                    }
                } catch (e: Exception) {
                    item.errorMessage = e.message
                    item.isCompressed = false
                }
            }

            isCompressing = false

            if (success > 0) {
                // Open the results gallery screen where user can review, compare, and save on-demand
                openGalleryScreen(
                    items = ArrayList(selectedItems.toList()),
                    original = totalOriginal,
                    compressed = totalCompressed
                )
            } else {
                Toast.makeText(this@MainActivity, "Compression failed for selected media", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun openGalleryScreen(
        items: ArrayList<MediaItem> = ArrayList(compressedHistory.ifEmpty { selectedItems.toList() }),
        original: Long = items.sumOf { it.originalSizeBytes },
        compressed: Long = items.sumOf { it.compressedSizeBytes }
    ) {
        val intent = Intent(this, ResultsActivity::class.java).apply {
            putParcelableArrayListExtra(ResultsActivity.EXTRA_ITEMS, items)
            putExtra(ResultsActivity.EXTRA_ORIGINAL, original)
            putExtra(ResultsActivity.EXTRA_COMPRESSED, compressed)
        }
        startActivity(intent)
    }

    private fun openCompareScreen() {
        val compressed = compressedHistory.filter { it.isCompressed && it.compressedUri != null }
            .ifEmpty { selectedItems.filter { it.isCompressed && it.compressedUri != null } }
        if (compressed.isEmpty()) {
            Toast.makeText(this, "No compressed media to compare yet", Toast.LENGTH_SHORT).show()
            return
        }
        val intent = Intent(this, CompareActivity::class.java).apply {
            putParcelableArrayListExtra(CompareActivity.EXTRA_ITEMS, ArrayList(compressed))
            putExtra(CompareActivity.EXTRA_INDEX, 0)
        }
        startActivity(intent)
    }
}
