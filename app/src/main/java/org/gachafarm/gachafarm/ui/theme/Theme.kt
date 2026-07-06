package org.gachafarm.gachafarm.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

/**
 * Theme untuk aplikasi — selalu dark (identik dengan Kivy).
 *
 * Tidak mengikuti system theme karena design asli Kivy adalah dark-only.
 */
private val GachaFarmColorScheme = darkColorScheme(
    primary = GreenColor,
    onPrimary = BgColor,
    primaryContainer = GreenDimColor,
    onPrimaryContainer = TextColor,
    secondary = LabelColor,
    onSecondary = BgColor,
    secondaryContainer = BorderLitColor,
    onSecondaryContainer = TextColor,
    tertiary = AmberColor,
    onTertiary = BgColor,
    background = BgColor,
    onBackground = TextColor,
    surface = BgMidColor,
    onSurface = TextColor,
    surfaceVariant = CardColor,
    onSurfaceVariant = TextColor,
    surfaceTint = GreenColor,
    error = RedColor,
    onError = BgColor,
    errorContainer = RedColor,
    onErrorContainer = TextColor,
    outline = BorderLitColor,
    outlineVariant = BorderColor,
    scrim = BgColor,
)

@Composable
fun GachaFarmTheme(
    content: @Composable () -> Unit,
) {
    // Selalu dark theme — tidak mengikuti system (identik dengan Kivy)
    MaterialTheme(
        colorScheme = GachaFarmColorScheme,
        typography = AppTypography,
        content = content,
    )
}
