package org.gachafarm.gachafarm.ui.theme

import androidx.compose.ui.graphics.Color
import org.gachafarm.gachafarm.data.constants.GameConstants

/**
 * Color palette untuk Jetpack Compose.
 *
 * IDENTIK dengan design tokens di main.py baris 203-229.
 * Di-derive dari GameConstants agar single source of truth.
 */
// Dark theme colors (dari GameConstants)
val BgColor        = GameConstants.BG
val BgMidColor     = GameConstants.BG_MID
val CardColor      = GameConstants.CARD
val Card2Color     = GameConstants.CARD2
val BorderColor    = GameConstants.BORDER
val BorderLitColor = GameConstants.BORDER_LIT
val GreenColor     = GameConstants.GREEN
val GreenDimColor  = GameConstants.GREEN_DIM
val AmberColor     = GameConstants.AMBER
val RedColor       = GameConstants.RED
val TextColor      = GameConstants.TEXT
val MutedColor     = GameConstants.MUTED
val LabelColor     = GameConstants.LABEL_CLR

// Cell background colors (identik dengan rgba di main.py KV & _make_cell_bg)
// 0.027, 0.035, 0.043, 1 → #07090B
val CellDarkColor = Color(0xFF07090B)
// 0.047, 0.063, 0.078, 1 → #0C1014
val CellLightColor = Color(0xFF0C1014)
// 0.078, 0.106, 0.125, 1 → #141B20 (header row)
val HeaderRowColor = Color(0xFF141B20)
// 0.063, 0.082, 0.094, 1 → #101518 (card bg)
val CardBgColor = Color(0xFF101518)
// 0.086, 0.639, 0.369, 1 → #16A34A (accent green untuk _build_card)
val AccentGreenColor = Color(0xFF16A34A)

/** Helper: dapatkan Color untuk tier. */
fun tierColor(tier: String): Color = GameConstants.tierColor(tier)

/** Helper: dapatkan Color untuk mutasi. */
fun rarityColor(mutasi: String): Color = GameConstants.rarityColor(mutasi)
