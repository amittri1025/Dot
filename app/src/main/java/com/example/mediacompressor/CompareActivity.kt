package com.example.mediacompressor

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.view.WindowCompat
import com.example.mediacompressor.data.MediaItem
import com.example.mediacompressor.ui.screens.CompareScreen
import com.example.mediacompressor.ui.theme.MediaCompressorTheme
import com.example.mediacompressor.util.FileUtils

class CompareActivity : ComponentActivity() {

    companion object {
        const val EXTRA_ITEMS = "extra_items"
        const val EXTRA_INDEX = "extra_index"
    }

    private var pendingDeleteCallback: (() -> Unit)? = null

    // System consent launcher for deleting original media (Android 11+ / API 30+)
    private val deleteIntentSenderLauncher = registerForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            pendingDeleteCallback?.invoke()
            pendingDeleteCallback = null
            Toast.makeText(this, "Original file deleted", Toast.LENGTH_SHORT).show()
        } else {
            pendingDeleteCallback = null
            Toast.makeText(this, "Original file kept", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)

        @Suppress("DEPRECATION")
        val initialItems = intent.getParcelableArrayListExtra<MediaItem>(EXTRA_ITEMS) ?: arrayListOf()
        val initialIndex = intent.getIntExtra(EXTRA_INDEX, 0)

        setContent {
            var itemsList by remember { mutableStateOf(initialItems.toList()) }

            MediaCompressorTheme {
                CompareScreen(
                    items = itemsList,
                    initialIndex = initialIndex,
                    onBack = { finish() },
                    onSaveToGallery = { item ->
                        val savedUri = FileUtils.saveCompressedItemToGallery(this, item)
                        if (savedUri != null) {
                            itemsList = itemsList.map {
                                if (it.uri == item.uri) it.copy(isSavedToGallery = true, compressedUri = savedUri) else it
                            }
                            Toast.makeText(this, "Saved to Gallery", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(this, "Could not save to Gallery", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onDeleteOriginal = { item ->
                        val result = FileUtils.prepareDeleteUris(this, listOf(item.uri))
                        when (result) {
                            is FileUtils.DeleteRequestResult.Success -> {
                                itemsList = itemsList.map {
                                    if (it.uri == item.uri) it.copy(originalDeleted = true) else it
                                }
                                Toast.makeText(this, "Original file deleted", Toast.LENGTH_SHORT).show()
                            }
                            is FileUtils.DeleteRequestResult.NeedsConsent -> {
                                pendingDeleteCallback = {
                                    itemsList = itemsList.map {
                                        if (it.uri == item.uri) it.copy(originalDeleted = true) else it
                                    }
                                }
                                try {
                                    deleteIntentSenderLauncher.launch(
                                        IntentSenderRequest.Builder(result.intentSender).build()
                                    )
                                } catch (e: Exception) {
                                    Toast.makeText(this, "Could not open system delete prompt", Toast.LENGTH_SHORT).show()
                                }
                            }
                            is FileUtils.DeleteRequestResult.Error -> {
                                Toast.makeText(this, "Could not delete original: ${result.message}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    onDeleteCompressed = { item ->
                        val ok = FileUtils.deleteMediaDirect(this, item.compressedUri)
                        if (ok) {
                            itemsList = itemsList.map {
                                if (it.uri == item.uri) it.copy(
                                    compressedDeleted = true,
                                    compressedUri = null
                                ) else it
                            }
                            Toast.makeText(this, "Compressed file removed", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(this, "Could not delete compressed copy", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onShare = { item ->
                        val uri = item.compressedUri ?: item.uri
                        startActivity(
                            Intent.createChooser(
                                Intent(Intent.ACTION_SEND).apply {
                                    type = item.mimeType
                                    putExtra(Intent.EXTRA_STREAM, uri)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                },
                                "Share ${item.name}"
                            )
                        )
                    }
                )
            }
        }
    }
}
