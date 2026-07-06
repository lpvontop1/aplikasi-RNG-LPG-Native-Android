package org.gachafarm.gachafarm.data.model

/**
 * Hasil simulasi — IDENTIK dengan struktur dict yang dikembalikan
 * oleh simulasi_berkali() dan simulasi_sekali() di main.py.
 *
 * Sumber: main.py baris 482-578
 */

// ── Hasil simulasi mutasi (simulasi_mutasi) ────────────────────────
// Sumber: main.py baris 461-475
data class MutasiResult(
    /** Map nama mutasi → jumlah terjadi. IDENTIK `hasil` di Python. */
    val hasil: Map<String, Int>,
    /** Total mutasi yang terjadi. */
    val totalMutasi: Int,
    /** Detail per percobaan: list of {no, mutasi}. */
    val details: List<MutasiDetail>,
)

data class MutasiDetail(
    val no: Int,
    val mutasi: String?,     // null = tidak ada mutasi
)

// ── Hasil simulasi berkali (simulasi_berkali) ──────────────────────
// Sumber: main.py baris 482-533
data class FruitCountRow(
    val iterasi: Int,
    val jumlah: Int,
)

data class WeightRow(
    val no: Int,
    val beratGram: Double,
    val harga: Int,
    val mutasi: String?,
)

data class SimulasiBerkaliResult(
    val userAlpha: Double,
    val alpha: Double,
    val fruitCountResults: List<FruitCountRow>,
    val totalFruits: Int,
    val mutasiResult: MutasiResult,
    val weightResults: List<WeightRow>,
    val totalBeratGram: Double,
    val avgBeratGram: Double,
    val totalHarga: Int,
    val avgHarga: Double,
)

// ── Hasil simulasi sekali (simulasi_sekali) ────────────────────────
// Sumber: main.py baris 536-578
data class HarvestRow(
    val no: Int,
    val aktualGram: Double,
    val mutasi: String?,
    val harga: Int,
)

data class SimulasiSekaliResult(
    val userAlpha: Double,
    val alpha: Double,
    val harvests: List<HarvestRow>,
    val totalHarga: Int,
    val avgHarga: Double,
)

// ── Wrapper union untuk kedua jenis hasil ──────────────────────────
sealed class SimulasiOutput {
    data class Berkali(val data: SimulasiBerkaliResult) : SimulasiOutput()
    data class Sekali(val data: SimulasiSekaliResult) : SimulasiOutput()
}
