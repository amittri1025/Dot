package com.example.mediacompressor.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.ArrowLeft
import com.composables.icons.lucide.Check
import com.composables.icons.lucide.ChevronLeft
import com.composables.icons.lucide.ChevronRight
import com.composables.icons.lucide.Download
import com.composables.icons.lucide.Ellipsis
import com.composables.icons.lucide.Eye
import com.composables.icons.lucide.RotateCcw
import com.composables.icons.lucide.Share2
import com.example.mediacompressor.data.MediaItem
import com.example.mediacompressor.ui.theme.Bg
import com.example.mediacompressor.ui.theme.Card
import com.example.mediacompressor.ui.theme.CardBorder
import com.example.mediacompressor.ui.theme.CardElevated
import com.example.mediacompressor.ui.theme.Error
import com.example.mediacompressor.ui.theme.GradientWine
import com.example.mediacompressor.ui.theme.Primary
import com.example.mediacompressor.ui.theme.PrimaryLight
import com.example.mediacompressor.ui.theme.PrimaryLighter
import com.example.mediacompressor.ui.theme.PrimarySoft
import com.example.mediacompressor.ui.theme.Success
import com.example.mediacompressor.ui.theme.TextMuted
import com.example.mediacompressor.ui.theme.TextPrimary
import com.example.mediacompressor.ui.theme.TextSecondary
import com.example.mediacompressor.util.FileUtils
import kotlin.math.roundToInt

// ─────────────────────────────────────────────────────────────
// Main Screen
// ─────────────────────────────────────────────────────────────

@Composable
fun CompareScreen(
    items: List<MediaItem>,
    initialIndex: Int,
    onBack: () -> Unit,
    onSaveToGallery: (MediaItem) -> Unit,
    onDeleteOriginal: (MediaItem) -> Unit,
    onDeleteCompressed: (MediaItem) -> Unit,
    onShare: ((MediaItem) -> Unit)? = null
) {
    if (items.isEmpty()) {
        EmptyCompareState()
        return
    }

    var currentIndex by remember {
        mutableStateOf(initialIndex.coerceIn(0, items.lastIndex))
    }
    val currentItem = items.getOrNull(currentIndex) ?: return

    var viewMode by remember { mutableStateOf(CompareMode.SPLIT_SLIDER) }
    var sliderRatio by remember { mutableFloatStateOf(0.5f) }

    // Shared zoom & pan
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    // Hold-to-peek original
    val holdInteractionSource = remember { MutableInteractionSource() }
    val isHoldingOriginal by holdInteractionSource.collectIsPressedAsState()

    // Dialogs & menu
    var showMenu by remember { mutableStateOf(false) }
    var showDeleteOriginalDialog by remember { mutableStateOf(false) }
    var showDeleteCompressedDialog by remember { mutableStateOf(false) }
    var showPostDownloadDeletePrompt by remember { mutableStateOf(false) }

    fun resetTransform() {
        scale = 1f
        offset = Offset.Zero
    }

    fun goToPrevious() {
        if (currentIndex > 0) {
            currentIndex--
            sliderRatio = 0.5f
            resetTransform()
        }
    }

    fun goToNext() {
        if (currentIndex < items.lastIndex) {
            currentIndex++
            sliderRatio = 0.5f
            resetTransform()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Bg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // ── Top Bar ──────────────────────────────────────────
        CompareTopBar(
            item = currentItem,
            currentIndex = currentIndex,
            totalCount = items.size,
            onBack = onBack,
            onPrevious = ::goToPrevious,
            onNext = ::goToNext,
            showMenu = showMenu,
            onMenuToggle = { showMenu = it },
            onShare = onShare?.let { callback -> { callback(currentItem) } },
            onDeleteOriginal = {
                showMenu = false
                showDeleteOriginalDialog = true
            },
            onDeleteCompressed = {
                showMenu = false
                showDeleteCompressedDialog = true
            }
        )

        // ── Mode Switch + Hold-to-Peek ───────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ModeSelector(
                selected = viewMode,
                onSelected = { viewMode = it }
            )

            HoldToPeekButton(
                isHolding = isHoldingOriginal,
                interactionSource = holdInteractionSource
            )
        }

        // ── Comparison Viewport ──────────────────────────────
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 4.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Bg)
                .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
        ) {
            when (viewMode) {
                CompareMode.SIDE_BY_SIDE -> {
                    SideBySideView(
                        item = currentItem,
                        scale = scale,
                        offset = offset,
                        onTransform = { pan, zoom ->
                            scale = (scale * zoom).coerceIn(1f, 5f)
                            offset = if (scale > 1f) offset + pan else Offset.Zero
                        },
                        onDoubleTap = {
                            if (scale > 1f) resetTransform() else scale = 2.5f
                        }
                    )
                }

                CompareMode.SPLIT_SLIDER -> {
                    SplitSliderView(
                        item = currentItem,
                        sliderRatio = if (isHoldingOriginal) 1f else sliderRatio,
                        scale = scale,
                        offset = offset,
                        onSliderChange = { sliderRatio = it },
                        onTransform = { pan, zoom ->
                            scale = (scale * zoom).coerceIn(1f, 5f)
                            offset = if (scale > 1f) offset + pan else Offset.Zero
                        },
                        onDoubleTap = {
                            if (scale > 1f) resetTransform() else scale = 2.5f
                        }
                    )
                }
            }

            // Floating zoom reset
            if (scale > 1.05f) {
                ZoomResetChip(
                    scale = scale,
                    onReset = ::resetTransform,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                )
            }
        }

        // ── Precision Slider (Split mode only) ───────────────
        if (viewMode == CompareMode.SPLIT_SLIDER) {
            PrecisionSlider(
                value = sliderRatio,
                onValueChange = { sliderRatio = it }
            )
        }

        // ── Bottom Action Bar ────────────────────────────────
        BottomActionBar(
            item = currentItem,
            onSaveToGallery = {
                onSaveToGallery(currentItem)
                showPostDownloadDeletePrompt = true
            },
            onShare = onShare?.let { callback -> { callback(currentItem) } }
        )
    }

    // ── Dialogs ──────────────────────────────────────────────
    if (showPostDownloadDeletePrompt && !currentItem.originalDeleted) {
        PostSaveDeleteDialog(
            item = currentItem,
            onConfirm = {
                showPostDownloadDeletePrompt = false
                onDeleteOriginal(currentItem)
            },
            onDismiss = { showPostDownloadDeletePrompt = false }
        )
    }

    if (showDeleteOriginalDialog) {
        DeleteOriginalDialog(
            item = currentItem,
            onConfirm = {
                showDeleteOriginalDialog = false
                onDeleteOriginal(currentItem)
            },
            onDismiss = { showDeleteOriginalDialog = false }
        )
    }

    if (showDeleteCompressedDialog) {
        DeleteCompressedDialog(
            onConfirm = {
                showDeleteCompressedDialog = false
                onDeleteCompressed(currentItem)
            },
            onDismiss = { showDeleteCompressedDialog = false }
        )
    }
}

// ─────────────────────────────────────────────────────────────
// Top Bar
// ─────────────────────────────────────────────────────────────

@Composable
private fun CompareTopBar(
    item: MediaItem,
    currentIndex: Int,
    totalCount: Int,
    onBack: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    showMenu: Boolean,
    onMenuToggle: (Boolean) -> Unit,
    onShare: (() -> Unit)?,
    onDeleteOriginal: () -> Unit,
    onDeleteCompressed: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Back
        CircularIconButton(
            icon = Lucide.ArrowLeft,
            contentDescription = "Back",
            size = 36.dp,
            enabled = true,
            onClick = onBack
        )

        Spacer(Modifier.width(10.dp))

        // Title + size info
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1
            )
            Text(
                text = "${currentIndex + 1} of $totalCount · " +
                        "Old: ${FileUtils.formatFileSize(item.originalSizeBytes)} → " +
                        "New: ${FileUtils.formatFileSize(item.compressedSizeBytes)}",
                style = MaterialTheme.typography.bodyMedium,
                fontSize = 11.sp
            )
        }

        // Previous / Next
        CircularIconButton(
            icon = Lucide.ChevronLeft,
            contentDescription = "Previous",
            size = 32.dp,
            enabled = currentIndex > 0,
            onClick = onPrevious
        )

        Spacer(Modifier.width(6.dp))

        CircularIconButton(
            icon = Lucide.ChevronRight,
            contentDescription = "Next",
            size = 32.dp,
            enabled = currentIndex < totalCount - 1,
            onClick = onNext
        )

        Spacer(Modifier.width(6.dp))

        // Overflow menu
        Box {
            CircularIconButton(
                icon = Lucide.Ellipsis,
                contentDescription = "Options",
                size = 32.dp,
                enabled = true,
                onClick = { onMenuToggle(true) }
            )

            DropdownMenu(
                expanded = showMenu,
                onDismissRequest = { onMenuToggle(false) },
                modifier = Modifier.background(CardElevated)
            ) {
                if (onShare != null) {
                    DropdownMenuItem(
                        text = { Text("Share", style = MaterialTheme.typography.bodyLarge) },
                        onClick = {
                            onMenuToggle(false)
                            onShare()
                        }
                    )
                }

                DropdownMenuItem(
                    text = {
                        Text(
                            text = if (item.originalDeleted) "Original Already Deleted"
                            else "Delete Original Source File...",
                            color = if (item.originalDeleted) TextMuted else Error,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    },
                    enabled = !item.originalDeleted,
                    onClick = onDeleteOriginal
                )

                DropdownMenuItem(
                    text = {
                        Text(
                            "Delete Compressed Copy",
                            color = TextSecondary,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    },
                    enabled = !item.compressedDeleted,
                    onClick = onDeleteCompressed
                )
            }
        }
    }
}

@Composable
private fun CircularIconButton(
    icon: ImageVector,
    contentDescription: String,
    size: androidx.compose.ui.unit.Dp,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(if (enabled) CardElevated else Card)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (enabled) TextPrimary else TextMuted,
            modifier = Modifier.size(18.dp)
        )
    }
}

// ─────────────────────────────────────────────────────────────
// Mode Selector & Hold-to-Peek
// ─────────────────────────────────────────────────────────────

@Composable
private fun ModeSelector(
    selected: CompareMode,
    onSelected: (CompareMode) -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(CardElevated)
            .padding(2.dp)
    ) {
        ModeTogglePill(
            text = "Split Slider",
            selected = selected == CompareMode.SPLIT_SLIDER,
            onClick = { onSelected(CompareMode.SPLIT_SLIDER) }
        )
        ModeTogglePill(
            text = "Side by Side",
            selected = selected == CompareMode.SIDE_BY_SIDE,
            onClick = { onSelected(CompareMode.SIDE_BY_SIDE) }
        )
    }
}

@Composable
private fun ModeTogglePill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) Primary else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (selected) Color.White else TextSecondary,
            style = MaterialTheme.typography.labelSmall
        )
    }
}

@Composable
private fun HoldToPeekButton(
    isHolding: Boolean,
    interactionSource: MutableInteractionSource
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (isHolding) Primary else CardElevated)
            .border(
                width = 1.dp,
                color = if (isHolding) PrimaryLight else CardBorder,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {}
            )
            .padding(horizontal = 10.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Lucide.Eye,
                contentDescription = null,
                tint = if (isHolding) Color.White else TextSecondary,
                modifier = Modifier.size(13.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = if (isHolding) "Showing Original" else "Hold for Original",
                color = if (isHolding) Color.White else TextSecondary,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Zoom Reset Chip
// ─────────────────────────────────────────────────────────────

@Composable
private fun ZoomResetChip(
    scale: Float,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color.Black.copy(alpha = 0.75f))
            .border(1.dp, Primary.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
            .clickable(onClick = onReset)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Lucide.RotateCcw,
                contentDescription = null,
                tint = PrimarySoft,
                modifier = Modifier.size(13.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = "${(scale * 100).roundToInt()}% Reset",
                color = Color.White,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Precision Slider
// ─────────────────────────────────────────────────────────────

@Composable
private fun PrecisionSlider(
    value: Float,
    onValueChange: (Float) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Original", style = MaterialTheme.typography.labelSmall)

        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = 0.01f..0.99f,
            colors = SliderDefaults.colors(
                thumbColor = PrimaryLight,
                activeTrackColor = Primary,
                inactiveTrackColor = CardElevated
            ),
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp)
        )

        Text(
            text = "Compressed",
            color = PrimaryLighter,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold
        )
    }
}

// ─────────────────────────────────────────────────────────────
// Bottom Action Bar
// ─────────────────────────────────────────────────────────────

@Composable
private fun BottomActionBar(
    item: MediaItem,
    onSaveToGallery: () -> Unit,
    onShare: (() -> Unit)?
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Save to Gallery
        Box(
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .then(
                    if (item.isSavedToGallery) Modifier.background(CardElevated)
                    else Modifier.background(GradientWine)
                )
                .border(
                    width = 1.dp,
                    color = if (item.isSavedToGallery) Success.copy(alpha = 0.5f) else CardBorder,
                    shape = RoundedCornerShape(14.dp)
                )
                .clickable(onClick = onSaveToGallery),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (item.isSavedToGallery) Lucide.Check else Lucide.Download,
                    contentDescription = null,
                    tint = if (item.isSavedToGallery) Success else Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (item.isSavedToGallery) "Saved to Gallery" else "Save to Gallery",
                    color = Color.White,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        // Share
        if (onShare != null) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(CardElevated)
                    .border(1.dp, CardBorder, RoundedCornerShape(14.dp))
                    .clickable(onClick = onShare),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Lucide.Share2,
                    contentDescription = "Share",
                    tint = TextPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Split Slider View
// ─────────────────────────────────────────────────────────────

@Composable
private fun SplitSliderView(
    item: MediaItem,
    sliderRatio: Float,
    scale: Float,
    offset: Offset,
    onSliderChange: (Float) -> Unit,
    onTransform: (pan: Offset, zoom: Float) -> Unit,
    onDoubleTap: () -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .clipToBounds()
            .pointerInput(Unit) {
                detectTapGestures(onDoubleTap = { onDoubleTap() })
            }
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    onTransform(pan, zoom)
                }
            }
    ) {
        val totalWidth = maxWidth
        val totalHeight = maxHeight
        val density = LocalDensity.current
        val widthPx = with(density) { totalWidth.toPx() }

        // Transformed images layer
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(
                    scaleX = scale,
                    scaleY = scale,
                    translationX = offset.x,
                    translationY = offset.y
                )
        ) {
            // Compressed (background)
            AsyncImage(
                model = item.compressedUri ?: item.uri,
                contentDescription = "Compressed",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )

            // Original (clipped to left side of slider)
            val clipShape = remember(sliderRatio) {
                GenericShape { size, _ ->
                    addRect(Rect(0f, 0f, size.width * sliderRatio, size.height))
                }
            }

            AsyncImage(
                model = item.uri,
                contentDescription = "Original",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(clipShape)
            )
        }

        // Labels
        ImageLabel(
            text = "ORIGINAL",
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp),
            background = Color.Black.copy(alpha = 0.7f)
        )

        ImageLabel(
            text = "COMPRESSED",
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp),
            background = Primary.copy(alpha = 0.85f)
        )

        // Divider + handle
        val handleX = totalWidth * sliderRatio

        // Vertical line
        Box(
            modifier = Modifier
                .offset(x = handleX - 1.5.dp)
                .width(3.dp)
                .fillMaxHeight()
                .background(Color.White)
                .shadow(4.dp)
        )


    }
}

// ─────────────────────────────────────────────────────────────
// Side-by-Side View
// ─────────────────────────────────────────────────────────────

@Composable
private fun SideBySideView(
    item: MediaItem,
    scale: Float,
    offset: Offset,
    onTransform: (pan: Offset, zoom: Float) -> Unit,
    onDoubleTap: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(onDoubleTap = { onDoubleTap() })
            }
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    onTransform(pan, zoom)
                }
            }
    ) {
        // Original
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .border(0.5.dp, CardBorder)
                .clipToBounds()
        ) {
            AsyncImage(
                model = item.uri,
                contentDescription = "Original",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(
                        scaleX = scale,
                        scaleY = scale,
                        translationX = offset.x,
                        translationY = offset.y
                    )
            )

            ImageLabel(
                text = "Original (${FileUtils.formatFileSize(item.originalSizeBytes)})",
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(6.dp),
                background = Color.Black.copy(alpha = 0.75f)
            )
        }

        // Compressed
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .border(0.5.dp, CardBorder)
                .clipToBounds()
        ) {
            AsyncImage(
                model = item.compressedUri ?: item.uri,
                contentDescription = "Compressed",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(
                        scaleX = scale,
                        scaleY = scale,
                        translationX = offset.x,
                        translationY = offset.y
                    )
            )

            ImageLabel(
                text = "Compressed (${FileUtils.formatFileSize(item.compressedSizeBytes)})",
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp),
                background = Primary.copy(alpha = 0.9f)
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Shared small components
// ─────────────────────────────────────────────────────────────

@Composable
private fun ImageLabel(
    text: String,
    modifier: Modifier = Modifier,
    background: Color
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(background)
            .padding(horizontal = 6.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            color = Color.White,
            style = MaterialTheme.typography.labelSmall
        )
    }
}

@Composable
private fun EmptyCompareState() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Bg),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "No compressed items to compare",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

// ─────────────────────────────────────────────────────────────
// Dialogs
// ─────────────────────────────────────────────────────────────

@Composable
private fun PostSaveDeleteDialog(
    item: MediaItem,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Saved! Free up Storage?",
                style = MaterialTheme.typography.headlineMedium
            )
        },
        text = {
            Text(
                "Your compressed file is safely saved in your Gallery. " +
                        "Would you like to delete the original source file " +
                        "(${FileUtils.formatFileSize(item.originalSizeBytes)}) to free up space?",
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    "Delete Original",
                    color = Error,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Keep Original", style = MaterialTheme.typography.labelLarge)
            }
        },
        containerColor = CardElevated,
        tonalElevation = 6.dp
    )
}

@Composable
private fun DeleteOriginalDialog(
    item: MediaItem,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Delete Sensitive Original File?",
                style = MaterialTheme.typography.headlineMedium
            )
        },
        text = {
            Text(
                "Warning: The original file '${item.name}' " +
                        "(${FileUtils.formatFileSize(item.originalSizeBytes)}) is sensitive. " +
                        "Deleting will permanently remove it from your device storage.\n\n" +
                        "Make sure you have saved or backed up your media before proceeding.",
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    "Delete Original",
                    color = Error,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", style = MaterialTheme.typography.labelLarge)
            }
        },
        containerColor = CardElevated,
        tonalElevation = 6.dp
    )
}

@Composable
private fun DeleteCompressedDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Delete Compressed Copy?",
                style = MaterialTheme.typography.headlineMedium
            )
        },
        text = {
            Text(
                "Delete this compressed copy from storage?",
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    "Delete",
                    color = Error,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", style = MaterialTheme.typography.labelLarge)
            }
        },
        containerColor = CardElevated
    )
}

// ─────────────────────────────────────────────────────────────
// Enum
// ─────────────────────────────────────────────────────────────

private enum class CompareMode {
    SPLIT_SLIDER,
    SIDE_BY_SIDE
}
