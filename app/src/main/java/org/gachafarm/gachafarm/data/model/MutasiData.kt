package org.gachafarm.gachafarm.data.model

/**
 * Data mutasi yang aktif (chance + multiplier).
 *
 * IDENTIK dengan struktur yang disimpan/dibaca di main.py
 * load_mutasi_data() / save_mutasi_data().
 *
 * Sumber: main.py baris 730-745
 */
data class MutasiData(
    /** Map nama mutasi → chance (0.0 .. 1.0).
     *  Contoh: {"Shiny": 0.025, "Golden": 0.018, ...} */
    val chance: Map<String, Double>,
    /** Map nama mutasi → multiplier (> 0).
     *  Contoh: {"Shiny": 1.5, "Golden": 2.0, ...} */
    val multiplier: Map<String, Double>,
) {
    companion object {
        /** Default kosong — dipakai sebagai placeholder sebelum load. */
        val EMPTY = MutasiData(emptyMap(), emptyMap())
    }
}
