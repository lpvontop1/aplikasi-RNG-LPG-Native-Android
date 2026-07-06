package org.gachafarm.gachafarm.data.model

/**
 * Wrapper untuk data shop.json (2 list tanaman).
 *
 * IDENTIK dengan struktur JSON shop.json:
 * {
 *   "tanaman_sekali_tanam_panen_berkali_kali": [...],
 *   "tanaman_sekali_tanam_sekali_panen": [...]
 * }
 *
 * Tiap item di list adalah Map<String, Any> (raw JSON object) agar
 * bisa menyimpan field mentah untuk editor katalog (sama seperti
 * pendekatan `_raw` di main.py build_plant_info()).
 */
data class ShopData(
    /** List item raw untuk tanaman berkali. */
    val berkali: List<Map<String, Any>>,
    /** List item raw untuk tanaman sekali. */
    val sekali: List<Map<String, Any>>,
) {
    companion object {
        val EMPTY = ShopData(emptyList(), emptyList())
    }
}
