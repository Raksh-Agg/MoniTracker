package com.monitracker.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// ---------------------------------------------------------------------------
// Obsidian & Champagne — centralized palette
// ---------------------------------------------------------------------------

/** Main app background. */
val Obsidian = Color(0xFF141414)

/** Primary card / bottom-navigation surface. */
val Charcoal = Color(0xFF222222)

/** Elevated surfaces: cards, menus, dialogs, input containers. */
val WarmGraphite = Color(0xFF35332E)

/** Primary UI accent. Never used for credit/debit meaning. */
val Champagne = Color(0xFFC6A96C)

/** Secondary accent: selected labels, quiet highlights. */
val PaleChampagne = Color(0xFFE6D5AB)

/** Primary text. */
val WarmIvory = Color(0xFFF0EEE9)

/** Secondary text, timestamps, hints, inactive labels. */
val MutedStone = Color(0xFFA9A49A)

/** Outlines and dividers. */
val BronzeOutline = Color(0xFF48443B)

/** Disabled controls and labels. */
val DimGrey = Color(0xFF66645F)

// Supporting tones derived from the core palette, kept here so every screen
// shares the same depth hierarchy instead of inventing local greys.
val ObsidianDeep = Color(0xFF0F0F0E)
val GraphiteLow = Color(0xFF1B1B1A)
val GraphiteHigh = Color(0xFF2D2B27)

/** Dark text/icons drawn on champagne buttons. */
val OnChampagne = Color(0xFF191713)

/** Gradient stops for glossy champagne buttons. */
val ChampagneGlow = Color(0xFFE7D3A3)
val ChampagneDeep = Color(0xFFA98A4E)

/** Warm charcoal with a faint champagne cast — dashboard summary card. */
val ChampagneSurface = Color(0xFF2B2721)

/** Tinted container behind selected gold navigation / filters. */
val ChampagneTint = Color(0xFF3A3223)

/** Soft amber used by the "reviewed" highlight feature (UI accent only). */
val HighlightAmber = Color(0xFFD6A85C)

// Reserved financial signal colors — intentionally unchanged.
val CreditGreen = Color(0xFF4CAF50)
val DebitRed = Color(0xFFF44336)

private val DarkColors = darkColorScheme(
    primary = Champagne,
    onPrimary = OnChampagne,
    primaryContainer = ChampagneTint,
    onPrimaryContainer = PaleChampagne,
    inversePrimary = ChampagneDeep,
    secondary = PaleChampagne,
    onSecondary = OnChampagne,
    secondaryContainer = ChampagneTint,
    onSecondaryContainer = PaleChampagne,
    tertiary = Color(0xFFA9C0B4),
    onTertiary = Obsidian,
    tertiaryContainer = Color(0xFF2A332E),
    onTertiaryContainer = Color(0xFFC9D8D1),
    background = Obsidian,
    onBackground = WarmIvory,
    surface = Charcoal,
    onSurface = WarmIvory,
    surfaceVariant = WarmGraphite,
    onSurfaceVariant = MutedStone,
    surfaceTint = Champagne,
    inverseSurface = WarmIvory,
    inverseOnSurface = Obsidian,
    error = DebitRed,
    onError = Color.White,
    errorContainer = Color(0xFF4A1F1F),
    onErrorContainer = Color(0xFFFFDAD6),
    outline = BronzeOutline,
    outlineVariant = Color(0xFF35322C),
    scrim = Color.Black,
    surfaceBright = Color(0xFF3A3731),
    surfaceDim = ObsidianDeep,
    surfaceContainerLowest = ObsidianDeep,
    surfaceContainerLow = GraphiteLow,
    surfaceContainer = Charcoal,
    surfaceContainerHigh = GraphiteHigh,
    surfaceContainerHighest = WarmGraphite
)

// The app ships dark-first, but a warm champagne daylight scheme is defined so
// the theme stays coherent if light mode is ever surfaced.
private val LightColors = lightColorScheme(
    primary = Color(0xFF7A5F2B),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF2E4C6),
    onPrimaryContainer = Color(0xFF2A2214),
    inversePrimary = Champagne,
    secondary = Color(0xFF6B5C3E),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEFE2C8),
    onSecondaryContainer = Color(0xFF2A2214),
    tertiary = Color(0xFF4E6258),
    onTertiary = Color.White,
    background = Color(0xFFF7F2E9),
    onBackground = Color(0xFF1D1A15),
    surface = Color(0xFFFCF8F0),
    onSurface = Color(0xFF1D1A15),
    surfaceVariant = Color(0xFFE9E1D2),
    onSurfaceVariant = Color(0xFF5C564B),
    surfaceTint = Color(0xFF7A5F2B),
    inverseSurface = Color(0xFF1D1A15),
    inverseOnSurface = Color(0xFFF7F2E9),
    error = DebitRed,
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    outline = Color(0xFF8A806F),
    outlineVariant = Color(0xFFD6CDBD),
    scrim = Color.Black,
    surfaceBright = Color(0xFFFCF8F0),
    surfaceDim = Color(0xFFE8E0D2),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFBF6EC),
    surfaceContainer = Color(0xFFF4EEE3),
    surfaceContainerHigh = Color(0xFFEEE7DA),
    surfaceContainerHighest = Color(0xFFE8E0D2)
)

private val MoniShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MoniTrackerTheme(
    // Obsidian & Champagne is the product's identity, so the app is dark-first
    // rather than following the system's light mode.
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        shapes = MoniShapes,
        content = content
    )
}
