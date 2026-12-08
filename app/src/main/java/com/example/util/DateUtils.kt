package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * MinSDK 24-safe Indonesian date & time formatting utilities.
 */
object DateUtils {
    private val indoDays = arrayOf(
        "Minggu", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu"
    )
    private val indoMonths = arrayOf(
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    )

    fun formatClock(now: Date = Date()): String =
        SimpleDateFormat("HH:mm:ss", Locale.US).format(now)

    fun formatIndonesianDate(now: Date = Date()): String {
        val cal = Calendar.getInstance().apply { time = now }
        val dayName = indoDays[cal.get(Calendar.DAY_OF_WEEK) - 1]
        val dayNum = String.format(Locale.US, "%02d", cal.get(Calendar.DAY_OF_MONTH))
        val monthName = indoMonths[cal.get(Calendar.MONTH)]
        val year = cal.get(Calendar.YEAR)
        return "$dayName, $dayNum $monthName $year"
    }

    fun todayIso(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun currentMonthIso(): String =
        SimpleDateFormat("yyyy-MM", Locale.US).format(Date())

    fun daysAgoIso(days: Int): String {
        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -days) }
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    /** Returns list of pairs (yyyy-MM-dd, dd/MM) for the last [count] days including today. */
    fun lastNDays(count: Int = 7): List<Pair<String, String>> {
        val isoFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val shortFmt = SimpleDateFormat("dd/MM", Locale.US)
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -(count - 1))
        return buildList {
            repeat(count) {
                add(isoFmt.format(cal.time) to shortFmt.format(cal.time))
                cal.add(Calendar.DAY_OF_YEAR, 1)
            }
        }
    }

    fun formatIsoToDisplay(isoDate: String): String {
        val clean = isoDate.take(10)
        val parts = clean.split("-")
        if (parts.size != 3) return isoDate
        return "${parts[2]}/${parts[1]}/${parts[0]}"
    }

    fun millisToIso(millis: Long): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(millis))

    fun shiftMonth(yyyyMm: String, delta: Int): String {
        val fmt = SimpleDateFormat("yyyy-MM", Locale.US)
        val cal = Calendar.getInstance()
        runCatching { fmt.parse(yyyyMm) }.getOrNull()?.let { cal.time = it }
        cal.add(Calendar.MONTH, delta)
        return fmt.format(cal.time)
    }

    fun formatMonthLabel(yyyyMm: String): String {
        val parts = yyyyMm.split("-")
        if (parts.size != 2) return yyyyMm
        val monthIdx = (parts[1].toIntOrNull() ?: 1).coerceIn(1, 12) - 1
        return "${indoMonths[monthIdx]} ${parts[0]}"
    }

    fun isValidRfidHex(value: String): Boolean {
        val clean = value.trim()
        return clean.matches(Regex("^[0-9A-Fa-f]{4,30}$"))
    }

    fun isValidHwidHex(value: String): Boolean {
        val clean = value.trim()
        return clean.matches(Regex("^[0-9A-Fa-f]{4}$"))
    }
}
