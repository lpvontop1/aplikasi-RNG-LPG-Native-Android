package org.gachafarm.gachafarm.data.model

/**
 * Model data tanaman — representasi internal setelah parsing shop.json.
 *
 * IDENTIK dengan struktur dict `plant` di main.py `build_plant_info()`.
 * Field-field ini HARUS sama persis dengan versi Kivy karena digunakan
 * oleh algoritma simulasi (simulasi_berkali / simulasi_sekali).
 *
 * Sumber: main.py baris 334-372
 */
data class Plant(
    /** Nama tanaman, mis. "Abelmoschus (Okra)" */
    val nama: String,
    /** Tier: E / D / C / B / A */
    val tier: String,
    /** "Sekali Tanam, Panen Berkali-kali" atau "Sekali Tanam, Sekali Panen" */
    val kategori: String,
    /** Durasi panen dalam jam (Float). Mis. 7.0 */
    val durasi: Double,
    // ── Khusus berkali (isBerkali = true) ──────────────────────────
    val minBuah: Int = 0,
    val maxBuah: Int = 0,
    val satuan: String = "",
    val beratRataRataGram: Double = 0.0,
    val beratDisplay: String = "",
    val hargaJualStr: String = "",
    // ── Khusus sekali (isBerkali = false) ──────────────────────────
    val hasilPanenGram: Double = 0.0,
    val hasilPanenDisplay: String = "",
    // ── Umum ───────────────────────────────────────────────────────
    val hargaJual: Double = 0.0,
    val hargaBibit: Int = 0,
    val isBerkali: Boolean = true,
    /** Simpan field mentah dari JSON agar editor katalog bisa menyimpan ulang.
     *  IDENTIK dengan `_raw` di main.py build_plant_info(). */
    val raw: Map<String, Any> = emptyMap(),
)
