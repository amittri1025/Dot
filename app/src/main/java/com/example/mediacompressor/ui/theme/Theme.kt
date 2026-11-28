package com.example.mediacompressor.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.mediacompressor.R

// Modern Electric Cyan & Sky Accents (clean, high-tech utility aesthetic)
val Primary = Color(0xFF38BDF8)           // Electric Sky Cyan (Sky-400)
val PrimaryLight = Color(0xFF7DD3FC)      // Soft Ice Cyan highlight (Sky-300)
val PrimarySoft = Color(0xFF0EA5E9)       // Rich Azure Cyan for active states (Sky-500)
val PrimaryLighter = Color(0xFFBAE6FD)    // Pale Cyan tint for badges/icons (Sky-200)
val PrimaryContainer = Color(0x2938BDF8)  // 16% translucent cyan container
val PrimaryGlow = Color(0x1F38BDF8)       // Subtle ambient cyan glow

// Deep Slate-Obsidian Surfaces (stepped tonal elevation, zero harsh #000000 halation)
val Bg = Color(0xFF0B0E14)                // Deep midnight obsidian canvas
val Surface = Color(0xFF111620)           // Base surface layer
val Card = Color(0xFF171D29)              // Standard card surface
val CardElevated = Color(0xFF1F2736)      // Elevated modals, sheets, active cards
val CardBorder = Color(0xFF283244)        // Crisp cool-slate hairline border
val CardBorderWine = Color(0x5238BDF8)    // Highlighted cyan-tinted border for active cards

// Typography Colors
val TextPrimary = Color(0xFFF1F5F9)       // Clean cool off-white (Slate-100)
val TextSecondary = Color(0xFF94A3B8)     // Balanced slate secondary text (Slate-400)
val TextMuted = Color(0xFF64748B)         // Subtle slate hints/placeholders (Slate-500)

// Distinct Media Type Accents (harmonized for dark mode readability)
val ImageAccent = Color(0xFF38BDF8)       // Sky Cyan (Photos)
val VideoAccent = Color(0xFF2DD4BF)       // Electric Teal (Videos)
val AudioAccent = Color(0xFFFBBF24)       // Warm Amber (Audio)
val PdfAccent = Color(0xFFFB7185)         // Soft Coral (Documents/PDF)
val OtherAccent = Color(0xFF60A5FA)       // Cobalt Blue (Other files)

// Status Accents
val Success = Color(0xFF34D399)           // Mint Emerald
val SuccessContainer = Color(0x2434D399)
val Error = Color(0xFFF87171)             // Soft Coral Red
val ErrorContainer = Color(0x24F87171)

// Cohesive Gradients
val GradientWine = Brush.horizontalGradient(
    listOf(PrimarySoft, PrimaryLight)
)
val GradientWineCard = Brush.verticalGradient(
    listOf(CardElevated, Card)
)
val GradientHeroCard = Brush.linearGradient(
    listOf(Color(0xFF1D283A), Card)
)

val MontserratFontFamily = FontFamily(
    Font(R.font.montserrat_regular, FontWeight.Normal),
    Font(R.font.montserrat_medium, FontWeight.Medium),
    Font(R.font.montserrat_semibold, FontWeight.SemiBold),
    Font(R.font.montserrat_bold, FontWeight.Bold)
)

val AppTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = MontserratFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 40.sp,
        lineHeight = 44.sp,
        letterSpacing = (-0.4).sp,
        color = TextPrimary
    ),
    headlineMedium = TextStyle(
        fontFamily = MontserratFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.3).sp,
        color = TextPrimary
    ),
    titleLarge = TextStyle(
        fontFamily = MontserratFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 19.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.2).sp,
        color = TextPrimary
    ),
    titleMedium = TextStyle(
        fontFamily = MontserratFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = (-0.1).sp,
        color = TextPrimary
    ),
    bodyLarge = TextStyle(
        fontFamily = MontserratFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp,
        color = TextPrimary
    ),
    bodyMedium = TextStyle(
        fontFamily = MontserratFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.1.sp,
        color = TextSecondary
    ),
    labelLarge = TextStyle(
        fontFamily = MontserratFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.1.sp,
        color = TextPrimary
    ),
    labelMedium = TextStyle(
        fontFamily = MontserratFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.2.sp,
        color = TextSecondary
    ),
    labelSmall = TextStyle(
        fontFamily = MontserratFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 10.sp,
        lineHeight = 12.sp,
        letterSpacing = 0.3.sp,
        color = TextSecondary
    )
)

private val DarkColors = darkColorScheme(
    primary = Primary,
    onPrimary = Color(0xFF062032),
    primaryContainer = PrimaryContainer,
    onPrimaryContainer = PrimaryLighter,
    secondary = VideoAccent,
    onSecondary = Color(0xFF042622),
    secondaryContainer = Color(0x262DD4BF),
    onSecondaryContainer = Color(0xFF99F6E4),
    background = Bg,
    onBackground = TextPrimary,
    surface = Surface,
    onSurface = TextPrimary,
    surfaceVariant = Card,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = Bg,
    surfaceContainerLow = Surface,
    surfaceContainer = Card,
    surfaceContainerHigh = CardElevated,
    surfaceContainerHighest = Color(0xFF283244),
    outline = CardBorder,
    outlineVariant = Color(0xFF1E2634),
    error = Error,
    onError = Color(0xFF2D0A0A),
    errorContainer = ErrorContainer,
    onErrorContainer = Color(0xFFFECACA)
)

@Composable
fun MediaCompressorTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        typography = AppTypography,
        content = content
    )
}