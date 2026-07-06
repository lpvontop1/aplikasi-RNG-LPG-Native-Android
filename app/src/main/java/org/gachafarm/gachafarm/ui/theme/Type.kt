package org.gachafarm.gachafarm.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Typography untuk Jetpack Compose.
 *
 * IDENTIK dengan main.py: gunakan font monospace (DroidSansMono / Roboto Mono).
 * Di Android, FontFamily.Monospace sudah memetakan ke DroidSansMono secara default.
 */
val MonoFontFamily = FontFamily.Monospace

val AppTypography = Typography(
    // Display - tidak dipakai, default
    displayLarge = TextStyle(fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 32.sp),
    displayMedium = TextStyle(fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 28.sp),
    displaySmall = TextStyle(fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 24.sp),

    // Headline - untuk title card
    headlineLarge = TextStyle(fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = TextColor),
    headlineMedium = TextStyle(fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextColor),
    headlineSmall = TextStyle(fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextColor),

    // Title - untuk section headers
    titleLarge = TextStyle(fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextColor),
    titleMedium = TextStyle(fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextColor),
    titleSmall = TextStyle(fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = LabelColor),

    // Body - untuk text umum
    bodyLarge = TextStyle(fontFamily = MonoFontFamily, fontWeight = FontWeight.Normal, fontSize = 14.sp, color = TextColor),
    bodyMedium = TextStyle(fontFamily = MonoFontFamily, fontWeight = FontWeight.Normal, fontSize = 12.sp, color = TextColor),
    bodySmall = TextStyle(fontFamily = MonoFontFamily, fontWeight = FontWeight.Normal, fontSize = 10.sp, color = MutedColor),

    // Label - untuk caption, hint
    labelLarge = TextStyle(fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = LabelColor),
    labelMedium = TextStyle(fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 10.sp, color = LabelColor),
    labelSmall = TextStyle(fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 9.sp, color = MutedColor),
)
