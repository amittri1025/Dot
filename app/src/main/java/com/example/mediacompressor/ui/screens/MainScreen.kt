package com.example.mediacompressor.ui.screens

import android.content.res.Resources
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import com.composables.icons.lucide.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.mediacompressor.data.MediaItem
import com.example.mediacompressor.ui.theme.Bg
import com.example.mediacompressor.ui.theme.Card
import com.example.mediacompressor.ui.theme.CardBorder
import com.example.mediacompressor.ui.theme.CardBorderWine
import com.example.mediacompressor.ui.theme.CardElevated
import com.example.mediacompressor.ui.theme.GradientWine
import com.example.mediacompressor.ui.theme.ImageAccent
import com.example.mediacompressor.ui.theme.VideoAccent
import com.example.mediacompressor.ui.theme.Primary
import com.example.mediacompressor.ui.theme.PrimaryContainer
import com.example.mediacompressor.ui.theme.PrimaryLight
import com.example.mediacompressor.ui.theme.PrimaryLighter
import com.example.mediacompressor.ui.theme.PrimarySoft
import com.example.mediacompressor.ui.theme.Surface
import com.example.mediacompressor.ui.theme.TextMuted
import com.example.mediacompressor.ui.theme.TextPrimary
import com.example.mediacompressor.ui.theme.TextSecondary
import com.example.mediacompressor.util.CompressionHelper
import com.example.mediacompressor.util.FileUtils

enum class MainTab {
    COMPRESS,
    ABOUT
}

@Composable
fun MainScreen(
    items: List<MediaItem>,
    compressedItemsCount: Int,
    preset: CompressionHelper.QualityPreset,
    customPercent: Int,
    isCompressing: Boolean,
    progress: Int,
    progressMax: Int,
    hasStoragePermission: Boolean,
    onRequestPermission: () -> Unit,
    onSelectMedia: () -> Unit,
    onRemoveItem: (MediaItem) -> Unit,
    onClear: () -> Unit,
    onPresetChange: (CompressionHelper.QualityPreset) -> Unit,
    onCustomPercentChange: (Int) -> Unit,
    onCompress: () -> Unit,
    onOpenGallery: () -> Unit,
    onOpenCompare: () -> Unit
) {
    var activeTab by remember { mutableStateOf(MainTab.COMPRESS) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Bg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Tab Content
        Box(modifier = Modifier.weight(1f)) {
            if (activeTab == MainTab.ABOUT) {
                AboutScreen()
            } else {
                CompressDashboard(
                    items = items,
                    compressedItemsCount = compressedItemsCount,
                    preset = preset,
                    customPercent = customPercent,
                    isCompressing = isCompressing,
                    progress = progress,
                    progressMax = progressMax,
                    hasStoragePermission = hasStoragePermission,
                    onRequestPermission = onRequestPermission,
                    onSelectMedia = onSelectMedia,
                    onRemoveItem = onRemoveItem,
                    onClear = onClear,
                    onPresetChange = onPresetChange,
                    onCustomPercentChange = onCustomPercentChange,
                    onCompress = onCompress
                )
            }
        }

        // Clean, Compact Bottom Navigation Bar (4 tabs: Compress, Gallery, Compare, About)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Surface)
                .border(1.dp, CardBorder, RoundedCornerShape(24.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Tab 1: Compress (Home)
                NavIconItem(
                    icon = Lucide.House,
                    label = "Compress",
                    isSelected = activeTab == MainTab.COMPRESS,
                    onClick = { activeTab = MainTab.COMPRESS }
                )

                // Tab 2: Gallery
                NavIconItem(
                    icon = Lucide.Folders,
                    label = "Gallery",
                    isSelected = false,
                    badgeCount = if (compressedItemsCount > 0) compressedItemsCount else null,
                    onClick = onOpenGallery
                )

                // Tab 3: Compare
                NavIconItem(
                    icon = Lucide.ArrowLeftRight,
                    label = "Compare",
                    isSelected = false,
                    onClick = onOpenCompare
                )

                // Tab 4: About
                NavIconItem(
                    icon = Lucide.Info,
                    label = "About",
                    isSelected = activeTab == MainTab.ABOUT,
                    onClick = { activeTab = MainTab.ABOUT }
                )
            }
        }
    }
}

/**
 * Clean, compact, space-efficient dashboard with consistent fonts, icons, and box sizes.
 */
@Composable
private fun CompressDashboard(
    items: List<MediaItem>,
    compressedItemsCount: Int,
    preset: CompressionHelper.QualityPreset,
    customPercent: Int,
    isCompressing: Boolean,
    progress: Int,
    progressMax: Int,
    hasStoragePermission: Boolean,
    onRequestPermission: () -> Unit,
    onSelectMedia: () -> Unit,
    onRemoveItem: (MediaItem) -> Unit,
    onClear: () -> Unit,
    onPresetChange: (CompressionHelper.QualityPreset) -> Unit,
    onCustomPercentChange: (Int) -> Unit,
    onCompress: () -> Unit
) {
    val photoCount = items.count { it.isImage }
    val videoCount = items.count { it.isVideo }
    val totalOriginalBytes = items.sumOf { it.originalSizeBytes }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
    ) {
        Spacer(Modifier.height(10.dp))

        // Compact Top Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Dot",
                    style = MaterialTheme.typography.headlineLarge

                )
                Text(
                    text = "An advanced media compression utility",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        // Select Media Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(CardElevated)
                .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
                .clickable(enabled = !isCompressing, onClick = onSelectMedia)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(PrimaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Lucide.ImagePlus,
                            contentDescription = null,
                            tint = PrimaryLighter,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (items.isEmpty()) "Select photos or videos" else "${items.size} files chosen",
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "JPG, PNG, WEBP, MP4",
                            style = MaterialTheme.typography.bodyMedium,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }


            }
        }

        // Storage Permission notice
        if (!hasStoragePermission) {
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(PrimaryContainer)
                    .border(0.5.dp, Primary.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Lucide.ShieldCheck, null, tint = PrimaryLighter, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Storage access needed to pick and compress media",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Primary)
                            .clickable(onClick = onRequestPermission)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("Grant", color = Color.White, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Equal-width media summary cards
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(88.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MediaTypeCard(
                modifier = Modifier.weight(1f),
                icon = Lucide.Image,
                accent = ImageAccent,
                title = "Images",
                count = photoCount,
                size = if (items.isEmpty()) "No files" else FileUtils.formatFileSize(items.filter { it.isImage }.sumOf { it.originalSizeBytes })
            )
            MediaTypeCard(
                modifier = Modifier.weight(1f),
                icon = Lucide.Video,
                accent = VideoAccent,
                title = "Videos",
                count = videoCount,
                size = if (items.isEmpty()) "No files" else FileUtils.formatFileSize(items.filter { it.isVideo }.sumOf { it.originalSizeBytes })
            )
        }

        Spacer(Modifier.height(14.dp))

        // Quality Preset Section (Fixed 2x2 grid layout - NO text wrapping!)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Quality Preset",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "Target size & clarity",
                style = MaterialTheme.typography.bodyMedium,
                fontSize = 11.sp
            )
        }

        Spacer(Modifier.height(8.dp))

        // 2x2 Grid of Presets (Row 1: WhatsApp & High, Row 2: Medium & Low)
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PresetCard(
                    title = "WhatsApp",
                    badge = "70%",
                    subtitle = "~1600px · Best balance",
                    selected = preset == CompressionHelper.QualityPreset.WHATSAPP_STANDARD,
                    modifier = Modifier.weight(1f),
                    onClick = { onPresetChange(CompressionHelper.QualityPreset.WHATSAPP_STANDARD) }
                )
                PresetCard(
                    title = "High Quality",
                    badge = "85%",
                    subtitle = "~2048px · Maximum detail",
                    selected = preset == CompressionHelper.QualityPreset.HIGH,
                    modifier = Modifier.weight(1f),
                    onClick = { onPresetChange(CompressionHelper.QualityPreset.HIGH) }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PresetCard(
                    title = "Balanced",
                    badge = "70%",
                    subtitle = "~1600px · Standard save",
                    selected = preset == CompressionHelper.QualityPreset.MEDIUM,
                    modifier = Modifier.weight(1f),
                    onClick = { onPresetChange(CompressionHelper.QualityPreset.MEDIUM) }
                )
                PresetCard(
                    title = "Max Savings",
                    badge = "50%",
                    subtitle = "~1280px · Smallest size",
                    selected = preset == CompressionHelper.QualityPreset.LOW,
                    modifier = Modifier.weight(1f),
                    onClick = { onPresetChange(CompressionHelper.QualityPreset.LOW) }
                )
            }

            // Custom Slider Card
            CustomQualityCard(
                customPercent = customPercent,
                selected = preset == CompressionHelper.QualityPreset.CUSTOM,
                onSelect = { onPresetChange(CompressionHelper.QualityPreset.CUSTOM) },
                onPercentChange = onCustomPercentChange
            )
        }

        // Selected Media Horizontal Carousel
        if (items.isNotEmpty()) {
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${items.size} Selected (${FileUtils.formatFileSize(totalOriginalBytes)})",
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = 13.sp
                )
                Text(
                    text = "Clear All",
                    color = PrimaryLighter,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable(enabled = !isCompressing, onClick = onClear)
                )
            }

            Spacer(Modifier.height(6.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                itemsIndexed(items, key = { _, it -> it.uri.toString() }) { _, item ->
                    CompactThumbItem(item = item, enabled = !isCompressing) {
                        onRemoveItem(item)
                    }
                }
            }
        }

        // Progress bar during active compression
        if (isCompressing) {
            Spacer(Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Card)
                    .border(1.dp, Primary.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                    .padding(12.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = PrimaryLighter,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Compressing $progress of $progressMax items...",
                            style = MaterialTheme.typography.titleMedium,
                            fontSize = 13.sp
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { if (progressMax == 0) 0f else progress.toFloat() / progressMax },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = Primary,
                        trackColor = CardElevated
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Main Compress Action Button
        val canCompress = items.isNotEmpty() && !isCompressing
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .clip(RoundedCornerShape(16.dp))
                .then(
                    if (canCompress) Modifier.background(GradientWine)
                    else Modifier.background(CardElevated)
                )
                .border(1.dp, if (canCompress) CardBorderWine else CardBorder, RoundedCornerShape(16.dp))
                .clickable(
                    enabled = !isCompressing,
                    onClick = {
                        if (items.isEmpty()) onSelectMedia() else onCompress()
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    Lucide.Minimize2,
                    contentDescription = null,
                    tint = if (canCompress) Color.White else TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = when {
                        isCompressing -> "Compressing ($progress/$progressMax)..."
                        items.isNotEmpty() -> "Compress ${items.size} Media Files"
                        else -> "Select Media to Compress"
                    },
                    color = if (canCompress) Color.White else TextSecondary,
                    style = MaterialTheme.typography.labelLarge,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(Modifier.height(14.dp))
    }
}

@Composable
private fun MediaTypeCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    accent: Color,
    title: String,
    count: Int,
    size: String
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(20.dp))
            .background(Card)
            .border(1.dp, CardBorder, RoundedCornerShape(20.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            }
            Text(
                text = count.toString(),
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(title, color = TextPrimary, style = MaterialTheme.typography.labelLarge)
            Text(size, color = TextSecondary, style = MaterialTheme.typography.bodyMedium, fontSize = 11.sp)
        }
    }
}

@Composable
private fun CleanStat(icon: ImageVector, value: String, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(PrimaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = PrimaryLighter,
                modifier = Modifier.size(15.dp)
            )
        }
        Spacer(Modifier.width(8.dp))
        Column {
            Text(
                text = value,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                letterSpacing = (-0.2).sp
            )
            Text(
                text = label,
                color = TextSecondary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

/**
 * 2x2 Preset Card with clean title, badge, and subtitle.
 * Solves the text-wrapping bug cleanly and permanently.
 */
@Composable
private fun PresetCard(
    title: String,
    badge: String,
    subtitle: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) PrimaryContainer else Card)
            .border(
                1.dp,
                if (selected) Primary.copy(alpha = 0.8f) else CardBorder,
                RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    color = if (selected) Color.White else TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    text = badge,
                    color = if (selected) PrimaryLighter else TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(1.dp))
            Text(
                text = subtitle,
                color = if (selected) PrimarySoft else TextMuted,
                fontSize = 10.sp,
                maxLines = 1
            )
        }
    }
}

/**
 * Custom Quality Card with integrated slider
 */
@Composable
private fun CustomQualityCard(
    customPercent: Int,
    selected: Boolean,
    onSelect: () -> Unit,
    onPercentChange: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) PrimaryContainer else Card)
            .border(
                1.dp,
                if (selected) Primary.copy(alpha = 0.8f) else CardBorder,
                RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onSelect)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Lucide.SlidersHorizontal,
                    contentDescription = null,
                    tint = if (selected) PrimaryLighter else TextSecondary,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Custom Quality Target",
                    color = if (selected) Color.White else TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (selected) Primary else CardElevated)
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "$customPercent%",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        AnimatedVisibility(visible = selected) {
            Column(modifier = Modifier.padding(top = 4.dp)) {
                Slider(
                    value = customPercent.toFloat(),
                    onValueChange = { onPercentChange(it.toInt()) },
                    valueRange = 10f..100f,
                    steps = 17,
                    colors = SliderDefaults.colors(
                        thumbColor = PrimaryLight,
                        activeTrackColor = Primary,
                        inactiveTrackColor = CardElevated
                    ),
                    modifier = Modifier.height(28.dp)
                )
            }
        }
    }
}

@Composable
private fun CompactThumbItem(
    item: MediaItem,
    enabled: Boolean,
    onRemove: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(56.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Card)
            .border(1.dp, CardBorder, RoundedCornerShape(12.dp))
    ) {
        AsyncImage(
            model = item.uri,
            contentDescription = item.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(3.dp)
                .size(16.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.7f))
                .clickable(enabled = enabled, onClick = onRemove),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Lucide.X,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(10.dp)
            )
        }

        if (item.isVideo) {
            Icon(
                Lucide.CirclePlay,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(3.dp)
                    .size(12.dp)
            )
        }
    }
}

@Composable
private fun NavIconItem(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    badgeCount: Int? = null,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .width(48.dp)
                    .height(30.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(if (isSelected) Primary else Color.Transparent),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = label,
                    tint = if (isSelected) Color.White else TextSecondary,
                    modifier = Modifier.size(19.dp)
                )
            }

            // Clean badge positioning that does not overlap the icon glyph
            if (badgeCount != null && badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(PrimaryLighter),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        badgeCount.toString(),
                        color = Color.White,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(Modifier.height(2.dp))

        Text(
            text = label,
            color = if (isSelected) Color.White else TextSecondary,
            fontSize = 10.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
        )
    }
}
