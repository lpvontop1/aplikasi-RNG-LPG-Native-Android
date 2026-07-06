package org.gachafarm.gachafarm.simulation

import org.gachafarm.gachafarm.data.model.MutasiResult
import org.gachafarm.gachafarm.data.model.Plant
import org.gachafarm.gachafarm.data.model.SimulasiBerkaliResult
import org.gachafarm.gachafarm.data.model.SimulasiSekaliResult
import org.gachafarm.gachafarm.data.model.SimulasiOutput
import org.gachafarm.gachafarm.data.model.FruitCountRow
import org.gachafarm.gachafarm.data.model.WeightRow
import org.gachafarm.gachafarm.data.model.HarvestRow
import org.gachafarm.gachafarm.data.model.MutasiDetail
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.min
import kotlin.random.Random

/**
 * Simulator utama — PORT 1:1 dari main.py simulasi_berkali() & simulasi_sekali().
 *
 * ⚠️ KRITIS: Logika perhitungan IDENTIK dengan main.py.
 * Hanya perubahan:
 *   - Python global ACTIVE_MUTASI / RARITY_MULTIPLIER → pass sebagai parameter
 *   - Python dict → Kotlin data class
 *
 * Sumber: main.py baris 482-578
 */
class Simulator(
    /** Chance aktif (bisa diubah dari editor katalog). Default: GameConstants.DEFAULT_MUTASI. */
    private val activeMutasi: Map<String, Double>,
    /** Multiplier aktif (bisa diubah dari editor katalog). Default: GameConstants.DEFAULT_MULTIPLIER. */
    private val rarityMultiplier: Map<String, Double>,
    /** RNG — inject agar bisa di-seed untuk testing. Default: Random.Default. */
    private val rng: Random = Random.Default,
) {

    // ═══════════════════════════════════════════════════════════════
    //  simulasi_berkali — IDENTIK dengan main.py
    // ═══════════════════════════════════════════════════════════════
    // Sumber: main.py baris 482-533
    fun simulasiBerkali(
        plant: Plant,
        iterasi: Int,
        userAlpha: Double,
    ): SimulasiBerkaliResult {
        // IDENTIK: alpha = user_alpha_to_internal(user_alpha)
        val alpha = Distribution.userAlphaToInternal(userAlpha)

        // ── Step 1: jumlah buah per iterasi ──────────────────────
        // IDENTIK dengan main.py baris 486-491
        val fruitCountResults = ArrayList<FruitCountRow>(iterasi)
        var totalFruits = 0
        for (i in 1..iterasi) {
            val count = Distribution.generateFruitCount(plant.minBuah, plant.maxBuah, userAlpha)
            fruitCountResults.add(FruitCountRow(iterasi = i, jumlah = count))
            totalFruits += count
        }

        // ── Step 2: simulasi mutasi (satu cek per buah) ─────────
        // IDENTIK: mutasi_result = simulasi_mutasi(alpha, total_fruits)
        val mutasiResult = Distribution.simulasiMutasi(alpha, totalFruits, activeMutasi)

        // ── Step 3: berat & harga setiap buah ───────────────────
        // IDENTIK dengan main.py baris 497-517
        val maxBerat = plant.beratRataRataGram * 1000
        val weightResults = ArrayList<WeightRow>(totalFruits)
        var totalBerat = 0.0
        var totalHarga = 0

        for (i in 1..totalFruits) {
            val berat = Distribution.kalkulasiBeratEksponensial(
                plant.beratRataRataGram, alpha, maxBerat
            )
            var harga = Distribution.kalkulasiHargaDinamis(
                berat, plant.beratRataRataGram, plant.hargaJual
            )

            // IDENTIK: detail = mutasi_result["details"][i - 1]
            // IDENTIK: if detail and detail["mutasi"]:
            //             harga = math.floor(harga * RARITY_MULTIPLIER[detail["mutasi"]])
            val detail: MutasiDetail? = mutasiResult.details.getOrNull(i - 1)
            if (detail != null && detail.mutasi != null) {
                val mult = rarityMultiplier[detail.mutasi] ?: 1.0
                harga = floor(harga.toDouble() * mult).toInt()
            }

            weightResults.add(WeightRow(
                no = i,
                beratGram = berat,
                harga = harga,
                mutasi = detail?.mutasi,
            ))
            totalBerat += berat
            totalHarga += harga
        }

        // IDENTIK: avg_berat = total_berat / total_fruits if total_fruits > 0 else 0
        val avgBerat = if (totalFruits > 0) totalBerat / totalFruits else 0.0
        // IDENTIK: avg_harga = total_harga / total_fruits if total_fruits > 0 else 0
        val avgHarga = if (totalFruits > 0) totalHarga.toDouble() / totalFruits else 0.0

        return SimulasiBerkaliResult(
            userAlpha = userAlpha,
            alpha = alpha,
            fruitCountResults = fruitCountResults,
            totalFruits = totalFruits,
            mutasiResult = mutasiResult,
            weightResults = weightResults,
            totalBeratGram = totalBerat,
            avgBeratGram = avgBerat,
            totalHarga = totalHarga,
            avgHarga = avgHarga,
        )
    }

    // ═══════════════════════════════════════════════════════════════
    //  simulasi_sekali — IDENTIK dengan main.py
    // ═══════════════════════════════════════════════════════════════
    // Sumber: main.py baris 536-578
    fun simulasiSekali(
        plant: Plant,
        iterasi: Int,
        userAlpha: Double,
    ): SimulasiSekaliResult {
        // IDENTIK: alpha = user_alpha_to_internal(user_alpha)
        val alpha = Distribution.userAlphaToInternal(userAlpha)
        // IDENTIK: hasil_gram = plant["hasilPanenGram"]
        val hasilGram = plant.hasilPanenGram

        // IDENTIK: mean_yield_factor = 0.5 + (user_alpha + 1) * 0.5
        val meanYieldFactor = 0.5 + (userAlpha + 1) * 0.5
        // IDENTIK: mean_yield = hasil_gram * mean_yield_factor
        val meanYield = hasilGram * meanYieldFactor

        val harvests = ArrayList<HarvestRow>(iterasi)
        var totalHarga = 0

        // IDENTIK: for i in range(1, iterasi + 1):
        for (i in 1..iterasi) {
            // IDENTIK: scale = mean_yield * alpha
            val scale = meanYield * alpha
            // IDENTIK: r = random.random()
            val r = rng.nextDouble()
            // IDENTIK: aktual = min(mean_yield + (-math.log(1 - r + 1e-10) * scale), hasil_gram * 5)
            val aktual = min(
                meanYield + (-ln(1 - r + 1e-10) * scale),
                hasilGram * 5,
            )

            // IDENTIK: mu_check = simulasi_mutasi(alpha, 1)
            val muCheck = Distribution.simulasiMutasi(alpha, 1, activeMutasi)
            // IDENTIK: mutasi = None
            // IDENTIK: if mu_check["totalMutasi"] > 0:
            //             for k, v in mu_check["hasil"].items():
            //                 if v > 0:
            //                     mutasi = k
            //                     break
            var mutasi: String? = null
            if (muCheck.totalMutasi > 0) {
                for ((k, v) in muCheck.hasil) {
                    if (v > 0) {
                        mutasi = k
                        break
                    }
                }
            }

            // IDENTIK: pct_gram = aktual / hasil_gram
            val pctGram = aktual / hasilGram
            // IDENTIK: harga = math.floor(plant["hargaJual"] * pct_gram)
            var harga = floor(plant.hargaJual * pctGram).toInt()
            // IDENTIK: if mutasi: harga = math.floor(harga * RARITY_MULTIPLIER[mutasi])
            if (mutasi != null) {
                val mult = rarityMultiplier[mutasi] ?: 1.0
                harga = floor(harga.toDouble() * mult).toInt()
            }

            // IDENTIK: harvests.append({"no": i, "aktualGram": round(aktual, 2), "mutasi": mutasi, "harga": harga})
            harvests.add(HarvestRow(
                no = i,
                aktualGram = roundTo(aktual, 2),
                mutasi = mutasi,
                harga = harga,
            ))
            totalHarga += harga
        }

        return SimulasiSekaliResult(
            userAlpha = userAlpha,
            alpha = alpha,
            harvests = harvests,
            totalHarga = totalHarga,
            // IDENTIK: avg_harga = total_harga / iterasi
            avgHarga = if (iterasi > 0) totalHarga.toDouble() / iterasi else 0.0,
        )
    }

    /** Dispatch ke simulasiBerkali / simulasiSekali berdasarkan plant.isBerkali. */
    fun simulate(plant: Plant, iterasi: Int, userAlpha: Double): SimulasiOutput {
        return if (plant.isBerkali) {
            SimulasiOutput.Berkali(simulasiBerkali(plant, iterasi, userAlpha))
        } else {
            SimulasiOutput.Sekali(simulasiSekali(plant, iterasi, userAlpha))
        }
    }

    // ── Python-compatible round to n decimal places (banker's rounding) ──
    // Sama dengan pythonRound(x, n) di Distribution.kt — diduplikasi di sini
    // agar Simulator self-contained.
    private fun roundTo(x: Double, n: Int): Double {
        if (n <= 0) return kotlin.math.round(x)
        val factor = Math.pow(10.0, n.toDouble())
        val scaled = x * factor
        val floor = kotlin.math.floor(scaled)
        val frac = scaled - floor
        val rounded = when {
            frac < 0.5 -> floor
            frac > 0.5 -> floor + 1
            else -> {
                val floorInt = floor.toLong()
                if (floorInt % 2 == 0L) floor else floor + 1
            }
        }
        return rounded / factor
    }
}
