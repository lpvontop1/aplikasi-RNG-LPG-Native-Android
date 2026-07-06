package org.gachafarm.gachafarm.util

import org.gachafarm.gachafarm.data.constants.GameConstants
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.round

/**
 * Format & alpha helpers — PORT 1:1 dari main.py.
 *
 * ⚠️ Logika formatting IDENTIK dengan main.py. Jangan ubah.
 *
 * Sumber: main.py baris 419-620
 */
object Format {

    // ═══════════════════════════════════════════════════════════════
    //  Alpha helpers — IDENTIK dengan main.py
    // ═══════════════════════════════════════════════════════════════
    // Sumber: main.py baris 419-440

    /** IDENTIK dengan main.py alpha_label(). */
    fun alphaLabel(u: Double): String = when {
        u <= -0.75 -> "Sangat Sulit"
        u <= -0.25 -> "Sulit"
        u < 0.25   -> "Normal"
        u < 0.75   -> "Mudah"
        else       -> "Sangat Mudah"
    }

    /** IDENTIK dengan main.py alpha_label_color(). Return hex string. */
    fun alphaLabelColorHex(u: Double): String = when {
        u <= -0.75 -> "#ef4444"
        u <= -0.25 -> "#f87171"
        u < 0.25   -> GameConstants.LABEL_CLR_HEX
        u < 0.75   -> "#86efac"
        else       -> "#22c55e"
    }

    /** IDENTIK dengan main.py get_alpha_sublabel(). */
    fun getAlphaSublabel(u: Double): String = when {
        u <= -0.75 -> "Hampir mustahil dapat mutasi"
        u <= -0.25 -> "Hasil & mutasi di bawah rata-rata"
        u < 0.25   -> "Peluang standar simulator"
        u < 0.75   -> "Hasil & mutasi di atas rata-rata"
        else       -> "Mutasi mudah, hasil maksimal"
    }

    /** Format user_alpha ke string "+0.50" / "-0.25". IDENTIK dengan main.py _on_alpha_change(). */
    fun formatAlpha(u: Double): String =
        if (u >= 0) "+${"%.2f".format(u)}" else "%.2f".format(u)

    // ═══════════════════════════════════════════════════════════════
    //  format_gram — IDENTIK dengan main.py
    // ═══════════════════════════════════════════════════════════════
    // Sumber: main.py baris 585-588
    //
    // Python: f"{g / 1000:.3f} kg"  → 3 decimal places
    // Python: f"{g:.2f} gram"      → 2 decimal places
    fun formatGram(g: Double): String {
        return if (g >= 1000) {
            // IDENTIK: f"{g / 1000:.3f} kg"
            "%.3f kg".format(g / 1000)
        } else {
            // IDENTIK: f"{g:.2f} gram"
            "%.2f gram".format(g)
        }
    }

    // ═══════════════════════════════════════════════════════════════
    //  format_ribuan — IDENTIK dengan main.py
    // ═══════════════════════════════════════════════════════════════
    // Sumber: main.py baris 591-592
    //
    // Python: f"{round(n):,}".replace(",", ".")
    // round(n) → banker's rounding ke integer, lalu format dengan thousand separator
    // lalu ganti "," dengan "." (Indonesian style)
    fun formatRibuan(n: Double): String {
        // IDENTIK: round(n) → banker's rounding
        val rounded = pythonRound(n)
        // IDENTIK: f"{rounded:,}" → thousand separator dengan ","
        val withCommas = "%,d".format(rounded)
        // IDENTIK: .replace(",", ".")
        return withCommas.replace(",", ".")
    }

    // ═══════════════════════════════════════════════════════════════
    //  hitung_waktu_panen — IDENTIK dengan main.py
    // ═══════════════════════════════════════════════════════════════
    // Sumber: main.py baris 595-601
    //
    // Python: datetime.strptime(dt_str.strip(), "%Y-%m-%d %H:%M")
    //         selesai = now + timedelta(hours=durasi_jam)
    //
    // Return: Calendar? (null jika format invalid)
    fun hitungWaktuPanen(dtStr: String, durasiJam: Double): Calendar? {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
            sdf.isLenient = false
            val date = sdf.parse(dtStr.trim()) ?: return null
            val cal = Calendar.getInstance()
            cal.time = date
            // IDENTIK: now + timedelta(hours=durasi_jam)
            cal.add(Calendar.HOUR_OF_DAY, durasiJam.toInt())
            // tambahkan sisa menit jika durasiJam bukan integer (mis. 7.5 jam)
            val fractionalHours = durasiJam - durasiJam.toInt()
            if (fractionalHours > 0) {
                val minutes = (fractionalHours * 60).toInt()
                cal.add(Calendar.MINUTE, minutes)
            }
            cal
        } catch (e: Exception) {
            // IDENTIK: return None
            null
        }
    }

    // ═══════════════════════════════════════════════════════════════
    //  format_datetime_id — IDENTIK dengan main.py
    // ═══════════════════════════════════════════════════════════════
    // Sumber: main.py baris 604-609
    //
    // Python: DAYS = ["Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"]
    //         MONTHS = ["Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des"]
    //         f"{DAYS[d.weekday()]}, {d.day:02d} {MONTHS[d.month-1]} {d.year} {d.hour:02d}:{d.minute:02d}"
    //
    // Catatan: Python weekday() → Senin=0, Minggu=6 (sama dengan Calendar.DAY_OF_WEEK perlu adjust)
    fun formatDatetimeId(cal: Calendar?): String {
        if (cal == null) return "—"
        val days = arrayOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")
        val months = arrayOf("Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des")
        // Python: d.weekday() → Senin=0..Minggu=6
        // Calendar: DAY_OF_WEEK → Minggu=1..Sabtu=7
        // Konversi: (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7 → Senin=0..Minggu=6
        val pyWeekday = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7
        val dayName = days[pyWeekday]
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val monthName = months[cal.get(Calendar.MONTH)]
        val year = cal.get(Calendar.YEAR)
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        val minute = cal.get(Calendar.MINUTE)
        // IDENTIK: f"{DAYS[d.weekday()]}, {d.day:02d} {MONTHS[d.month-1]} {d.year} {d.hour:02d}:{d.minute:02d}"
        return "$dayName, ${"%02d".format(day)} $monthName $year ${"%02d".format(hour)}:${"%02d".format(minute)}"
    }

    // ═══════════════════════════════════════════════════════════════
    //  format_countdown — IDENTIK dengan main.py
    // ═══════════════════════════════════════════════════════════════
    // Sumber: main.py baris 612-620
    //
    // Python: diff = selesai - datetime.now()
    //         if diff.total_seconds() <= 0: return "Sudah bisa panen!"
    //         total_s = int(diff.total_seconds())
    //         h = total_s // 3600
    //         m = (total_s % 3600) // 60
    //         s = total_s % 60
    //         return f"{h}j {m}m {s}d"
    fun formatCountdown(selesai: Calendar?): String {
        if (selesai == null) return ""
        val now = System.currentTimeMillis()
        val selesaiMs = selesai.timeInMillis
        val diffMs = selesaiMs - now
        if (diffMs <= 0) return "Sudah bisa panen!"
        val totalS = (diffMs / 1000).toInt()
        val h = totalS / 3600
        val m = (totalS % 3600) / 60
        val s = totalS % 60
        // IDENTIK: f"{h}j {m}m {s}d"
        return "${h}j ${m}m ${s}d"
    }

    /** Get current datetime string in "YYYY-MM-DD HH:MM" format. */
    fun nowString(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
        return sdf.format(java.util.Date())
    }

    // ── Python-compatible round (banker's rounding) ──────────────────
    // Sama dengan Distribution.pythonRound() — diduplikasi agar Format self-contained.
    private fun pythonRound(x: Double): Int {
        val floor = kotlin.math.floor(x)
        val frac = x - floor
        return when {
            frac < 0.5 -> floor.toInt()
            frac > 0.5 -> (floor + 1).toInt()
            else -> {
                val floorInt = floor.toInt()
                if (floorInt % 2 == 0) floorInt else floorInt + 1
            }
        }
    }
}
