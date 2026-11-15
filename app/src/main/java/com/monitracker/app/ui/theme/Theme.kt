package com.monitracker.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val CreditGreen = Color(0xFF4CAF50)
val DebitRed = Color(0xFFF44336)

/** Aurora Green #6ADC99 - the app's accent color. */
val AuroraGreen = Color(0xFF6ADC99)

/** Darker aurora green for primary actions in light mode. */
val PrimaryAurora = Color(0xFF149E63)

private val LightColors = lightColorScheme(
    primary = PrimaryAurora,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFB9EFD4),
    onPrimaryContainer = Color(0xFF0B2E1F),
    secondary = Color(0xFF3F6254),
    tertiary = Color(0xFF456273),
    error = DebitRed
)

private val DarkColors = darkColorScheme(
    primary = AuroraGreen,
    onPrimary = Color(0xFF0B2E1F),
    primaryContainer = Color(0xFF1E5240),
    onPrimaryContainer = Color(0xFFA9F0CE),
    secondary = Color(0xFFB2CCC5),
    tertiary = Color(0xFFAECCE1),
    error = Color(0xFFEF9A9A)
)

@Composable
fun MoniTrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
