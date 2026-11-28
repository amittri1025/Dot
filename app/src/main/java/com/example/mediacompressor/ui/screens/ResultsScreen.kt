package com.example.mediacompressor.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import com.composables.icons.lucide.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.mediacompressor.data.MediaItem
import com.example.mediacompressor.ui.theme.Bg
import com.example.mediacompressor.ui.theme.Card
import com.example.mediacompressor.ui.theme.CardBorder
import com.example.mediacompressor.ui.theme.CardElevated
import com.example.mediacompressor.ui.theme.GradientHeroCard
import com.example.mediacompressor.ui.theme.GradientWine
import com.example.mediacompressor.ui.theme.Primary
import com.example.mediacompressor.ui.theme.PrimaryContainer
import com.example.mediacompressor.ui.theme.PrimaryLighter
import com.example.mediacompressor.ui.theme.PrimarySoft
import com.example.mediacompressor.ui.theme.Success
import com.example.mediacompressor.ui.theme.TextMuted
import com.example.mediacompressor.ui.theme.TextPrimary
import com.example.mediacompressor.ui.theme.TextSecondary
import com.example.mediacompressor.util.FileUtils

@Composable
fun ResultsScreen(
    items: List<MediaItem>,
    totalOriginal: Long,
    totalCompressed: Long,
    onBack: () -> Unit,
    onOpenCompare: (Int) -> Unit,
    onSaveItemToGallery: (MediaItem) -> Unit,
    onSaveAllToGallery: () -> Unit,
    onShareAll: () -> Unit,
    onShareItem: (MediaItem) -> Unit
) {
    val compressedItems = items.filter { it.isCompressed && it.compressedUri != null && !it.compressedDeleted }
    val savedBytes = (totalOriginal - totalCompressed).coerceAtLeast(0L)
    val totalPct = if (totalOriginal > 0) ((savedBytes * 100) / totalOriginal).toInt() else 0
    val unsavedCount = compressedItems.count { !it.isSavedToGallery }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Bg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Compact Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(CardElevated)
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Lucide.ArrowLeft,
                    contentDescription = "Back",
                    tint = TextPrimary,
                    modifier = Modifier.size(19.dp)
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Compressed Gallery",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "${compressedItems.size} items · saved ${FileUtils.formatFileSize(savedBytes)} ($totalPct%)",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            // Save All button (if any unsaved)
            if (unsavedCount > 0) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(GradientWine)
                        .clickable(onClick = onSaveAllToGallery)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Lucide.Download,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            "Save All",
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
            }

            // Share All button
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(CardElevated)
                    .clickable(onClick = onShareAll),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Lucide.Share2,
                    contentDescription = "Share All",
                    tint = TextPrimary,
                    modifier = Modifier.size(17.dp)
                )
            }
        }

        // Space-Efficient Summary Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(GradientHeroCard)
                .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Original", style = MaterialTheme.typography.bodyMedium)
                    Text(FileUtils.formatFileSize(totalOriginal), style = MaterialTheme.typography.titleMedium)
                }

                Box(
                    modifier = Modifier
                        .height(28.dp)
                        .width(1.dp)
                        .background(CardBorder)
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Compressed", style = MaterialTheme.typography.bodyMedium)
                    Text(FileUtils.formatFileSize(totalCompressed), color = PrimaryLighter, style = MaterialTheme.typography.titleMedium)
                }

                Box(
                    modifier = Modifier
                        .height(28.dp)
                        .width(1.dp)
                        .background(CardBorder)
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Saved", style = MaterialTheme.typography.bodyMedium)
                    Text("−$totalPct%", color = Success, style = MaterialTheme.typography.titleMedium)
                }
            }
        }

        // Section label
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Compressed Files",
                style = MaterialTheme.typography.titleMedium,
                fontSize = 13.sp
            )
            Text(
                "Tap card to compare side-by-side",
                style = MaterialTheme.typography.bodyMedium,
                fontSize = 11.sp
            )
        }

        // 2-Column Grid
        if (compressedItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Lucide.FolderOpen,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text("No compressed items yet", style = MaterialTheme.typography.bodyMedium)
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                itemsIndexed(compressedItems, key = { _, it -> it.uri.toString() }) { index, item ->
                    CompressedGridCard(
                        item = item,
                        onClick = { onOpenCompare(index) },
                        onSaveToGallery = { onSaveItemToGallery(item) },
                        onShare = { onShareItem(item) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CompressedGridCard(
    item: MediaItem,
    onClick: () -> Unit,
    onSaveToGallery: () -> Unit,
    onShare: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Card)
            .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        // Thumbnail Box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.15f)
                .background(Bg)
        ) {
            AsyncImage(
                model = item.compressedUri ?: item.uri,
                contentDescription = item.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Reduction Badge
            if (item.reductionPercent > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Success)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        "−${item.reductionPercent}%",
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            // Compare badge top right
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.Black.copy(alpha = 0.65f))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Lucide.ArrowLeftRight,
                        contentDescription = null,
                        tint = PrimaryLighter,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(Modifier.width(2.dp))
                    Text("Compare", color = Color.White, style = MaterialTheme.typography.labelSmall)
                }
            }

            // Video icon
            if (item.isVideo) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.6f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Lucide.CirclePlay,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Details BELOW thumbnail
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            Text(
                text = item.name,
                color = TextPrimary,
                style = MaterialTheme.typography.titleMedium,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(4.dp))

            // Old Size
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Old:", style = MaterialTheme.typography.bodyMedium, fontSize = 10.sp)
                Text(
                    FileUtils.formatFileSize(item.originalSizeBytes),
                    color = TextSecondary,
                    fontSize = 10.sp,
                    textDecoration = TextDecoration.LineThrough
                )
            }

            // New Size
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("New:", color = PrimaryLighter, style = MaterialTheme.typography.labelMedium, fontSize = 11.sp)
                Text(
                    FileUtils.formatFileSize(item.compressedSizeBytes),
                    color = TextPrimary,
                    style = MaterialTheme.typography.labelLarge,
                    fontSize = 11.sp
                )
            }

            Spacer(Modifier.height(8.dp))

            // Action row: Save / Download button & Share
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Save to Gallery button
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (item.isSavedToGallery) CardElevated else PrimaryContainer)
                        .border(0.5.dp, if (item.isSavedToGallery) Success.copy(alpha = 0.5f) else Primary.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                        .clickable(onClick = onSaveToGallery)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (item.isSavedToGallery) Lucide.Check else Lucide.Download,
                            contentDescription = null,
                            tint = if (item.isSavedToGallery) Success else PrimaryLighter,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = if (item.isSavedToGallery) "Saved" else "Save",
                            color = if (item.isSavedToGallery) Success else Color.White,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }

                // Share icon
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(CardElevated)
                        .clickable(onClick = onShare),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Lucide.Share2,
                        contentDescription = "Share",
                        tint = TextSecondary,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }
    }
}
