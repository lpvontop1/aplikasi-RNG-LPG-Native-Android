package org.gachafarm.gachafarm.data.parser

import org.gachafarm.gachafarm.data.model.Plant
import org.gachafarm.gachafarm.data.model.ShopData
import org.gachafarm.gachafarm.data.storage.JsonCodec
import java.util.regex.Pattern

/**
 * Parser untuk data shop.json.
 *
 * ⚠️ SEMUA fungsi di file ini adalah port 1:1 dari main.py (versi Kivy).
 * Regex, logika, dan fallback values HARUS identik dengan aslinya.
 * Jangan "perbaiki" atau "optimasi" apapun — itu akan mengubah hasil simulasi.
 *
 * Sumber: main.py baris 292-372
 */
object ShopParser {

    // ═══════════════════════════════════════════════════════════════
    //  parse_panen_range — IDENTIK dengan main.py
    //  '15 - 20 buah' → {min:15, max:20, satuan:'buah'}
    // ═══════════════════════════════════════════════════════════════
    // Sumber: main.py baris 292-297
    // Python: re.match(r'(\d+)\s*-\s*(\d+)\s*(.+)', s)
    private val PANEN_RANGE_PATTERN = Pattern.compile("(\\d+)\\s*-\\s*(\\d+)\\s*(.+)")

    data class PanenRange(val min: Int, val max: Int, val satuan: String)

    fun parsePanenRange(s: String): PanenRange {
        val m = PANEN_RANGE_PATTERN.matcher(s)
        if (!m.find()) {
            // IDENTIK fallback: {"min": 1, "max": 1, "satuan": "unit"}
            return PanenRange(1, 1, "unit")
        }
        return PanenRange(
            min = m.group(1)!!.toInt(),
            max = m.group(2)!!.toInt(),
            satuan = m.group(3)!!.trim(),
        )
    }

    // ═══════════════════════════════════════════════════════════════
    //  parse_berat_rata_rata — IDENTIK dengan main.py
    //  '20 gram / buah' → {valueGram:20, display:'20 gram'}
    // ═══════════════════════════════════════════════════════════════
    // Sumber: main.py baris 300-308
    // Python: re.match(r'([\d.]+)\s*(gram|kg)\s*/\s*(.+)', s, re.IGNORECASE)
    private val BERAT_PATTERN = Pattern.compile("([\\d.]+)\\s*(gram|kg)\\s*/\\s*(.+)", Pattern.CASE_INSENSITIVE)

    data class BeratRataRata(val valueGram: Double, val display: String)

    fun parseBeratRataRata(s: String): BeratRataRata {
        val m = BERAT_PATTERN.matcher(s)
        if (!m.find()) {
            // IDENTIK fallback: {"valueGram": 100, "display": "100 gram"}
            return BeratRataRata(100.0, "100 gram")
        }
        val valueStr = m.group(1)!!
        val unit = m.group(2)!!.lowercase()
        val value = valueStr.toDouble()
        // IDENTIK: vg = val * 1000 if unit == "kg" else val
        val vg = if (unit == "kg") value * 1000 else value
        // IDENTIK: display = f"{m.group(1)} {m.group(2)}"  (original case)
        return BeratRataRata(vg, "$valueStr $unit")
    }

    // ═══════════════════════════════════════════════════════════════
    //  parse_harga_jual — IDENTIK dengan main.py
    //  '2 / buah' → 2.0
    // ═══════════════════════════════════════════════════════════════
    // Sumber: main.py baris 311-314
    // Python: re.search(r'([\d.]+)', s)
    private val HARGA_JUAL_PATTERN = Pattern.compile("([\\d.]+)")

    fun parseHargaJual(s: String): Double {
        val m = HARGA_JUAL_PATTERN.matcher(s)
        // IDENTIK: return float(m.group(1)) if m else 1.0
        return if (m.find()) m.group(1)!!.toDouble() else 1.0
    }

    // ═══════════════════════════════════════════════════════════════
    //  parse_durasi — IDENTIK dengan main.py
    //  '7 Jam' → 7.0
    // ═══════════════════════════════════════════════════════════════
    // Sumber: main.py baris 317-320
    // Python: re.search(r'([\d.]+)', s)
    fun parseDurasi(s: String): Double {
        val m = HARGA_JUAL_PATTERN.matcher(s)  // pattern sama:([\d.]+)
        // IDENTIK: return float(m.group(1)) if m else 1.0
        return if (m.find()) m.group(1)!!.toDouble() else 1.0
    }

    // ═══════════════════════════════════════════════════════════════
    //  parse_hasil_panen — IDENTIK dengan main.py
    //  '1 kg' → {valueGram:1000, display:'1 kg'}
    // ═══════════════════════════════════════════════════════════════
    // Sumber: main.py baris 323-331
    // Python: re.match(r'([\d.]+)\s*(kg|gr|g)\b', s, re.IGNORECASE)
    // Catatan: \b di Python = word boundary. Di Java regex juga \b.
    private val HASIL_PANEN_PATTERN = Pattern.compile("([\\d.]+)\\s*(kg|gr|g)\\b", Pattern.CASE_INSENSITIVE)

    data class HasilPanen(val valueGram: Double, val display: String)

    fun parseHasilPanen(s: String): HasilPanen {
        val m = HASIL_PANEN_PATTERN.matcher(s)
        if (!m.find()) {
            // IDENTIK fallback: {"valueGram": 1000, "display": s}
            return HasilPanen(1000.0, s)
        }
        val valueStr = m.group(1)!!
        val unit = m.group(2)!!.lowercase()
        val value = valueStr.toDouble()
        // IDENTIK: vg = val * 1000 if unit == "kg" else val
        val vg = if (unit == "kg") value * 1000 else value
        // IDENTIK: display = s (string asli)
        return HasilPanen(vg, s)
    }

    // ═══════════════════════════════════════════════════════════════
    //  build_plant_info — IDENTIK dengan main.py
    //  Bangun objek Plant dari raw JSON item.
    // ═══════════════════════════════════════════════════════════════
    // Sumber: main.py baris 334-372
    fun buildPlantInfo(item: Map<String, Any>, category: String): Plant {
        if (category == "berkali") {
            // IDENTIK dengan main.py build_plant_info untuk kategori "berkali"
            val panen = parsePanenRange(asString(item["hasil_panen_range"]))
            val berat = parseBeratRataRata(asString(item["berat_rata_rata"]))
            val harga = parseHargaJual(asString(item["harga_jual"]))
            val durasi = parseDurasi(asString(item["durasi"]))
            return Plant(
                nama = asString(item["nama_tanaman"]),
                tier = asString(item["tier"]),
                kategori = "Sekali Tanam, Panen Berkali-kali",
                durasi = durasi,
                minBuah = panen.min,
                maxBuah = panen.max,
                satuan = panen.satuan,
                beratRataRataGram = berat.valueGram,
                beratDisplay = berat.display,
                hargaJual = harga,
                hargaBibit = asInt(item["harga_bibit"]),
                hargaJualStr = asString(item["harga_jual"]),
                isBerkali = true,
                raw = item,
            )
        } else {
            // IDENTIK dengan main.py build_plant_info untuk kategori "sekali"
            val hasil = parseHasilPanen(asString(item["hasil_panen"]))
            val durasi = parseDurasi(asString(item["durasi_panen"]))
            return Plant(
                nama = asString(item["nama_tanaman"]),
                tier = asString(item["tier"]),
                kategori = "Sekali Tanam, Sekali Panen",
                durasi = durasi,
                hasilPanenGram = hasil.valueGram,
                hasilPanenDisplay = hasil.display,
                hargaJual = asDouble(item["harga_jual_lpg"]),
                hargaBibit = asInt(item["harga_bibit_lpg"]),
                isBerkali = false,
                raw = item,
            )
        }
    }

    // ═══════════════════════════════════════════════════════════════
    //  parse shop.json → ShopData
    // ═══════════════════════════════════════════════════════════════
    /**
     * Parse string JSON shop.json → ShopData.
     * Menggunakan JsonCodec untuk konsistensi dengan save/load.
     */
    fun parseShopJson(jsonString: String): ShopData {
        val root = JsonCodec.parseJsonObject(jsonString)
        val berkali = JsonCodec.getAsListOfMaps(root, "tanaman_sekali_tanam_panen_berkali_kali")
        val sekali = JsonCodec.getAsListOfMaps(root, "tanaman_sekali_tanam_sekali_panen")
        return ShopData(berkali = berkali, sekali = sekali)
    }

    /** Build list of Plant dari ShopData. */
    fun buildAllPlants(shop: ShopData): Pair<List<Plant>, List<Plant>> {
        val berkali = shop.berkali.map { buildPlantInfo(it, "berkali") }
        val sekali = shop.sekali.map { buildPlantInfo(it, "sekali") }
        return berkali to sekali
    }

    // ── Helper konversi Map<String, Any> → typed values ─────────────
    // Digunakan karena JSON parsing menghasilkan Any (bisa String/Int/Double).

    private fun asString(v: Any?): String = when (v) {
        is String -> v
        is Number -> v.toString()
        null -> ""
        else -> v.toString()
    }

    private fun asInt(v: Any?): Int = when (v) {
        is Int -> v
        is Long -> v.toInt()
        is Double -> v.toInt()
        is Number -> v.toInt()
        is String -> v.toIntOrNull() ?: 0
        null -> 0
        else -> 0
    }

    private fun asDouble(v: Any?): Double = when (v) {
        is Double -> v
        is Int -> v.toDouble()
        is Long -> v.toDouble()
        is Number -> v.toDouble()
        is String -> v.toDoubleOrNull() ?: 0.0
        null -> 0.0
        else -> 0.0
    }
}
