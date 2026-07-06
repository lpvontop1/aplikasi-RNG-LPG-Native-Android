package org.gachafarm.gachafarm.data.constants

import androidx.compose.ui.graphics.Color

/**
 * Game Constants — IDENTIK dengan versi Kivy (main.py).
 *
 * Sumber: main.py baris 199-285.
 * Jangan ubah nilai apapun di sini — itu akan mengubah logika simulasi.
 */
object GameConstants {

    // ═══════════════════════════════════════════════════════════════
    //  DESIGN TOKENS — Warna & Font (identik dengan versi Kivy/Tkinter)
    // ═══════════════════════════════════════════════════════════════
    // Sumber: main.py baris 203-229

    // Hex string (untuk kompatibilitas dengan kode lama yang butuh string)
    const val BG_HEX         = "#07090b"
    const val BG_MID_HEX     = "#0c1014"
    const val CARD_HEX       = "#101518"
    const val CARD2_HEX      = "#141b20"
    const val BORDER_HEX     = "#1e2a33"
    const val BORDER_LIT_HEX = "#2d4052"
    const val GREEN_HEX      = "#22c55e"
    const val GREEN_DIM_HEX  = "#16a34a"
    const val AMBER_HEX      = "#f59e0b"
    const val RED_HEX        = "#ef4444"
    const val TEXT_HEX       = "#dde4ec"
    const val MUTED_HEX      = "#546979"
    const val LABEL_CLR_HEX  = "#7fa3bd"

    // Color (untuk Jetpack Compose)
    val BG         = Color(parseHex(BG_HEX))
    val BG_MID     = Color(parseHex(BG_MID_HEX))
    val CARD       = Color(parseHex(CARD_HEX))
    val CARD2      = Color(parseHex(CARD2_HEX))
    val BORDER     = Color(parseHex(BORDER_HEX))
    val BORDER_LIT = Color(parseHex(BORDER_LIT_HEX))
    val GREEN      = Color(parseHex(GREEN_HEX))
    val GREEN_DIM  = Color(parseHex(GREEN_DIM_HEX))
    val AMBER      = Color(parseHex(AMBER_HEX))
    val RED        = Color(parseHex(RED_HEX))
    val TEXT       = Color(parseHex(TEXT_HEX))
    val MUTED      = Color(parseHex(MUTED_HEX))
    val LABEL_CLR  = Color(parseHex(LABEL_CLR_HEX))

    // ═══════════════════════════════════════════════════════════════
    //  KONSTANTA MUTASI — Identik dengan versi Tkinter / logic.js
    //  Default dipakai saat pertama kali aplikasi dijalankan dan saat
    //  user menekan tombol "Kembalikan ke Default".
    // ═══════════════════════════════════════════════════════════════
    // Sumber: main.py baris 237-265

    /**
     * Default chance untuk setiap mutasi.
     * IDENTIK dengan main.py DEFAULT_MUTASI.
     */
    val DEFAULT_MUTASI: Map<String, Double> = linkedMapOf(
        "Shiny"      to 0.025,
        "Golden"     to 0.018,
        "Frost"      to 0.012,
        "Electrized" to 0.008,
        "Inferno"    to 0.006,
        "Zombified"  to 0.0045,
        "Rainbow"    to 0.0025,
        "Invisible"  to 0.0015,
        "Abyssal"    to 0.0008,
        "Celestial"  to 0.0003,
        "Demonic"    to 0.00015,
        "Angelic"    to 0.00005,
    )

    /**
     * Default multiplier untuk setiap mutasi.
     * IDENTIK dengan main.py DEFAULT_MULTIPLIER.
     */
    val DEFAULT_MULTIPLIER: Map<String, Double> = linkedMapOf(
        "Shiny"      to 1.5,
        "Golden"     to 2.0,
        "Frost"      to 2.5,
        "Electrized" to 3.0,
        "Inferno"    to 3.5,
        "Zombified"  to 4.0,
        "Rainbow"    to 5.0,
        "Invisible"  to 6.0,
        "Abyssal"    to 8.0,
        "Celestial"  to 12.0,
        "Demonic"    to 18.0,
        "Angelic"    to 30.0,
    )

    /**
     * Warna untuk setiap mutasi (rarity color).
     * IDENTIK dengan main.py RARITY_COLORS.
     */
    val RARITY_COLORS_HEX: Map<String, String> = mapOf(
        "Shiny"      to "#facc15",
        "Golden"     to "#fb923c",
        "Frost"      to "#67e8f9",
        "Electrized" to "#a78bfa",
        "Inferno"    to "#f87171",
        "Zombified"  to "#4ade80",
        "Rainbow"    to "#f472b6",
        "Invisible"  to "#e2e8f0",
        "Abyssal"    to "#818cf8",
        "Celestial"  to "#fde68a",
        "Demonic"    to "#ff6b6b",
        "Angelic"    to "#bfdbfe",
    )

    /**
     * Warna untuk setiap tier tanaman.
     * IDENTIK dengan main.py TIER_COLORS.
     */
    val TIER_COLORS_HEX: Map<String, String> = mapOf(
        "E" to "#94a3b8",
        "D" to "#22c55e",
        "C" to "#60a5fa",
        "B" to "#fbbf24",
        "A" to "#f87171",
    )

    /** Helper: dapatkan Color Compose untuk tier, fallback ke TEXT. */
    fun tierColor(tier: String): Color =
        Color(parseHex(TIER_COLORS_HEX[tier] ?: TEXT_HEX))

    /** Helper: dapatkan Color Compose untuk mutasi, fallback ke TEXT. */
    fun rarityColor(mutasi: String): Color =
        Color(parseHex(RARITY_COLORS_HEX[mutasi] ?: TEXT_HEX))

    /** Helper: dapatkan hex untuk tier, fallback ke TEXT_HEX. */
    fun tierColorHex(tier: String): String =
        TIER_COLORS_HEX[tier] ?: TEXT_HEX

    /** Helper: dapatkan hex untuk mutasi, fallback ke TEXT_HEX. */
    fun rarityColorHex(mutasi: String): String =
        RARITY_COLORS_HEX[mutasi] ?: TEXT_HEX

    /** Parse "#RRGGBB" → 0xAARRGGBB (alpha = FF). */
    private fun parseHex(hex: String): Long {
        val s = hex.removePrefix("#")
        return ("FF$s").toLong(16)
    }
}
