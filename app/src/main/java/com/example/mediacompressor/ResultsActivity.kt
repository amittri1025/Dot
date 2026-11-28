package com.example.mediacompressor

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.view.WindowCompat
import com.example.mediacompressor.data.MediaItem
import com.example.mediacompressor.ui.screens.ResultsScreen
import com.example.mediacompressor.ui.theme.MediaCompressorTheme
import com.example.mediacompressor.util.FileUtils

class ResultsActivity : ComponentActivity() {

    companion object {
        const val EXTRA_ITEMS = "items"
        const val EXTRA_ORIGINAL = "original"
        const val EXTRA_COMPRESSED = "compressed"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)

        @Suppress("DEPRECATION")
        val initialItems = intent.getParcelableArrayListExtra<MediaItem>(EXTRA_ITEMS) ?: arrayListOf()
        val totalOriginal = intent.getLongExtra(EXTRA_ORIGINAL, 0L)
        val totalCompressed = intent.getLongExtra(EXTRA_COMPRESSED, 0L)

        setContent {
            var itemsList by remember { mutableStateOf(initialItems.toList()) }

            MediaCompressorTheme {
                ResultsScreen(
                    items = itemsList,
                    totalOriginal = totalOriginal,
                    totalCompressed = totalCompressed,
                    onBack = { finish() },
                    onOpenCompare = { compressedIndex ->
                        val compressedOnly = itemsList.filter {
                            it.isCompressed && it.compressedUri != null && !it.compressedDeleted
                        }
                        val target = compressedOnly.getOrNull(compressedIndex) ?: return@ResultsScreen
                        val fullIndex = itemsList.indexOfFirst { it.uri == target.uri }.coerceAtLeast(0)
                        startActivity(
                            Intent(this, CompareActivity::class.java).apply {
                                putParcelableArrayListExtra(CompareActivity.EXTRA_ITEMS, ArrayList(itemsList))
                                putExtra(CompareActivity.EXTRA_INDEX, fullIndex)
                            }
                        )
                    },
                    onSaveItemToGallery = { item ->
                        val savedUri = FileUtils.saveCompressedItemToGallery(this, item)
                        if (savedUri != null) {
                            itemsList = itemsList.map {
                                if (it.uri == item.uri) it.copy(isSavedToGallery = true, compressedUri = savedUri) else it
                            }
                            Toast.makeText(this, "Saved '${item.name}' to Gallery", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(this, "Could not save to Gallery", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onSaveAllToGallery = {
                        var savedCount = 0
                        itemsList = itemsList.map { item ->
                            if (item.isCompressed && !item.isSavedToGallery) {
                                val savedUri = FileUtils.saveCompressedItemToGallery(this, item)
                                if (savedUri != null) {
                                    savedCount++
                                    item.copy(isSavedToGallery = true, compressedUri = savedUri)
                                } else item
                            } else item
                        }
                        Toast.makeText(this, "Saved $savedCount items to Gallery", Toast.LENGTH_SHORT).show()
                    },
                    onShareAll = {
                        val uris = itemsList
                            .filter { it.isCompressed && it.compressedUri != null && !it.compressedDeleted }
                            .map { it.compressedUri!! }
                        if (uris.isEmpty()) return@ResultsScreen
                        startActivity(
                            Intent.createChooser(
                                Intent(Intent.ACTION_SEND_MULTIPLE).apply {
                                    type = "*/*"
                                    putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(uris))
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                },
                                "Share Compressed Media"
                            )
                        )
                    },
                    onShareItem = { item ->
                        val uri = item.compressedUri ?: return@ResultsScreen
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
