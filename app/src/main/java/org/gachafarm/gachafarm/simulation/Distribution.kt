package org.gachafarm.gachafarm.simulation

import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.round
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * Distribusi & algoritma perhitungan — PORT 1:1 dari main.py (versi Kivy).
 *
 * ⚠️ KRITIS: Setiap baris di file ini adalah port langsung dari main.py.
 * Jangan "perbaiki", "optimasi", atau "refactor" apapun — itu akan
 * mengubah hasil simulasi dan melanggar syarat user:
 *   "tidak mengubah logika pemrogramannya (atau perhitungan simulasi nya)"
 *
 * Catatan: Python `random.random()` menghasilkan float [0.0, 1.0).
 *           Kotlin `Random.nextDouble()` juga [0.0, 1.0).
 *           Algoritma identik; nilai aktual berbeda per run (PRNG berbeda),
 *           tapi distribusi statistik sama.
 *
 * Sumber: main.py baris 380-475
 */
object Distribution {

    private val rng = Random.Default

    // ═══════════════════════════════════════════════════════════════
    //  get_poisson_random — IDENTIK dengan main.py
    //  Poisson random (Knuth algorithm) — identik dengan JS.
    // ═══════════════════════════════════════════════════════════════
    // Sumber: main.py baris 380-399
    fun getPoissonRandom(mean: Double): Int {
        // IDENTIK: if mean <= 0: return 0
        if (mean <= 0) return 0

        // IDENTIK: if mean > 30: normal approximation
        if (mean > 30) {
            val stdDev = sqrt(mean)
            // IDENTIK: 6x random.random() - 3 (sum of 6 uniforms, shifted)
            val result = mean + stdDev * (
                rng.nextDouble() + rng.nextDouble() + rng.nextDouble() +
                rng.nextDouble() + rng.nextDouble() + rng.nextDouble() - 3
            )
            // IDENTIK: return max(0, round(result))
            // Catatan: Python round() = banker's rounding (round half to even).
            // Kotlin Math.round() = round half up. Untuk konsistensi dengan Python,
            // gunakan pythonRound() helper.
            return max(0, pythonRound(result))
        }

        // IDENTIK: Knuth algorithm
        val L = exp(-mean)
        var k = 0
        var p = 1.0
        while (true) {
            k += 1
            p *= rng.nextDouble()
            if (p <= L) break
        }
        // IDENTIK: return k - 1
        return k - 1
    }

    // ═══════════════════════════════════════════════════════════════
    //  generate_fruit_count — IDENTIK dengan main.py
    //  Hitung jumlah buah dengan distribusi Poisson terbobot luck.
    // ═══════════════════════════════════════════════════════════════
    // Sumber: main.py baris 402-408
    fun generateFruitCount(minB: Int, maxB: Int, luck: Double): Int {
        // IDENTIK: base_mean = (min_b + max_b) / 2
        val baseMean = (minB + maxB) / 2.0
        // IDENTIK: extra_boost = (max_b - base_mean) * luck if luck >= 0 else (base_mean - min_b) * luck
        val extraBoost = if (luck >= 0) {
            (maxB - baseMean) * luck
        } else {
            (baseMean - minB) * luck
        }
        // IDENTIK: mean_count = max(0.5, base_mean + extra_boost)
        val meanCount = max(0.5, baseMean + extraBoost)
        // IDENTIK: raw_count = get_poisson_random(mean_count)
        val rawCount = getPoissonRandom(meanCount)
        // IDENTIK: return max(min_b, min(raw_count, max_b))
        return max(minB, min(rawCount, maxB))
    }

    // ═══════════════════════════════════════════════════════════════
    //  user_alpha_to_internal — IDENTIK dengan main.py
    //  -1.0→0.001, 0→0.125, +1.0→2.0
    // ═══════════════════════════════════════════════════════════════
    // Sumber: main.py baris 411-416
    fun userAlphaToInternal(u: Double): Double {
        // IDENTIK
        return if (u >= 0) {
            0.125 + u * 1.875
        } else {
            0.001 + (u + 1) * 0.124
        }
    }

    // ═══════════════════════════════════════════════════════════════
    //  kalkulasi_berat_eksponensial — IDENTIK dengan main.py
    //  Hitung berat buah secara eksponensial — identik dengan JS.
    // ═══════════════════════════════════════════════════════════════
    // Sumber: main.py baris 443-448
    fun kalkulasiBeratEksponensial(beratRata: Double, alpha: Double, maxBerat: Double): Double {
        // IDENTIK: scale = berat_rata * alpha
        val scale = beratRata * alpha
        // IDENTIK: r = random.random()
        val r = rng.nextDouble()
        // IDENTIK: berat = berat_rata + (-math.log(1 - r + 1e-10) * scale)
        val berat = beratRata + (-ln(1 - r + 1e-10) * scale)
        // IDENTIK: return min(round(berat, 4), max_berat)
        // Python round(x, 4) = round to 4 decimal places (banker's rounding).
        return min(pythonRound(berat, 4), maxBerat)
    }

    // ═══════════════════════════════════════════════════════════════
    //  kalkulasi_harga_dinamis — IDENTIK dengan main.py
    //  Harga dinamis berdasarkan berat relatif terhadap rata-rata.
    // ═══════════════════════════════════════════════════════════════
    // Sumber: main.py baris 451-458
    fun kalkulasiHargaDinamis(berat: Double, beratRata: Double, hargaDasar: Double): Int {
        // IDENTIK: if berat <= berat_rata: return int(harga_dasar)
        if (berat <= beratRata) {
            return hargaDasar.toInt()    // Python int() truncates toward zero
        }
        // IDENTIK: selisih = berat - berat_rata
        val selisih = berat - beratRata
        // IDENTIK: pct_excess = selisih / berat_rata
        val pctExcess = selisih / beratRata
        // IDENTIK: multiplier = 1 + pct_excess * 1.5
        val multiplier = 1 + pctExcess * 1.5
        // IDENTIK: return math.floor(harga_dasar * multiplier)
        return floor(hargaDasar * multiplier).toInt()
    }

    // ═══════════════════════════════════════════════════════════════
    //  simulasi_mutasi — IDENTIK dengan main.py
    //  Simulasi mutasi untuk setiap percobaan — pakai chance AKTIF.
    // ═══════════════════════════════════════════════════════════════
    // Sumber: main.py baris 461-475
    //
    // Catatan: di Python, ACTIVE_MUTASI adalah dict global yang bisa diubah.
    // Di Kotlin, kita pass activeMutasi sebagai parameter agar tidak ada
    // global mutable state — TAPI logika iterasinya IDENTIK.
    fun simulasiMutasi(
        alpha: Double,
        percobaan: Int,
        activeMutasi: Map<String, Double>,
    ): org.gachafarm.gachafarm.data.model.MutasiResult {
        // IDENTIK: hasil = {k: 0 for k in ACTIVE_MUTASI}
        val hasil = LinkedHashMap<String, Int>()
        for (k in activeMutasi.keys) hasil[k] = 0

        var totalMutasi = 0
        val details = ArrayList<org.gachafarm.gachafarm.data.model.MutasiDetail>(percobaan)

        // IDENTIK: for i in range(percobaan):
        for (i in 0 until percobaan) {
            var found: String? = null
            // IDENTIK: for nama, chance in ACTIVE_MUTASI.items():
            // Penting: LinkedHashMap menjaga insertion order sama seperti Python dict (3.7+).
            for ((nama, chance) in activeMutasi) {
                // IDENTIK: if random.random() < chance * alpha:
                if (rng.nextDouble() < chance * alpha) {
                    hasil[nama] = (hasil[nama] ?: 0) + 1
                    totalMutasi += 1
                    found = nama
                    break
                }
            }
            // IDENTIK: details.append({"no": i + 1, "mutasi": found})
            details.add(org.gachafarm.gachafarm.data.model.MutasiDetail(no = i + 1, mutasi = found))
        }

        return org.gachafarm.gachafarm.data.model.MutasiResult(
            hasil = hasil,
            totalMutasi = totalMutasi,
            details = details,
        )
    }

    // ═══════════════════════════════════════════════════════════════
    //  Python-compatible rounding helpers
    // ═══════════════════════════════════════════════════════════════
    //
    // Python 3 round() menggunakan "banker's rounding" (round half to even):
    //   round(0.5)  → 0
    //   round(1.5)  → 2
    //   round(2.5)  → 2
    //   round(2.4)  → 2
    //   round(2.6)  → 3
    //
    // Kotlin Math.round() menggunakan "round half up":
    //   Math.round(0.5) → 1
    //   Math.round(1.5) → 2
    //   Math.round(2.5) → 3
    //
    // Untuk replikasi yang paling akurat, implementasi pythonRound() mengikuti
    // perilaku Python round(). Dalam praktiknya, perbedaan ini sangat jarang
    // mempengaruhi hasil (hanya pada exact 0.5), tapi kita implementasikan
    // agar algorithm IDENTIK.

    /** Python round(x) → Int (banker's rounding, half to even). */
    private fun pythonRound(x: Double): Int {
        val floor = kotlin.math.floor(x)
        val frac = x - floor
        return when {
            frac < 0.5 -> floor.toInt()
            frac > 0.5 -> (floor + 1).toInt()
            else -> {
                // Exact 0.5 → round to even
                val floorInt = floor.toInt()
                if (floorInt % 2 == 0) floorInt else floorInt + 1
            }
        }
    }

    /** Python round(x, n) → Double (banker's rounding, half to even, n decimal places). */
    private fun pythonRound(x: Double, n: Int): Double {
        if (n <= 0) return pythonRound(x).toDouble()
        val factor = Math.pow(10.0, n.toDouble())
        val scaled = x * factor
        val floor = kotlin.math.floor(scaled)
        val frac = scaled - floor
        val rounded = when {
            frac < 0.5 -> floor
            frac > 0.5 -> floor + 1
            else -> {
                // Exact 0.5 → round to even
                val floorInt = floor.toLong()
                if (floorInt % 2 == 0L) floor else floor + 1
            }
        }
        return rounded / factor
    }
}
