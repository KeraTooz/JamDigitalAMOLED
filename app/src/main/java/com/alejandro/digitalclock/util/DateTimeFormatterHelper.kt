package com.alejandro.digitalclock.util

import java.util.Calendar
import java.util.Locale

class DateTimeFormatterHelper {

    private val indonesianMonths = listOf(
        "Januari",
        "Februari",
        "Maret",
        "April",
        "Mei",
        "Juni",
        "Juli",
        "Agustus",
        "September",
        "Oktober",
        "November",
        "Desember"
    )

    fun formatCurrentTime(calendar: Calendar = Calendar.getInstance()): String {
        val hour24 = calendar.get(Calendar.HOUR_OF_DAY)
        val minute = calendar.get(Calendar.MINUTE)
        val second = calendar.get(Calendar.SECOND)
        val amPm = if (calendar.get(Calendar.AM_PM) == Calendar.AM) "AM" else "PM"

        return String.format(
            Locale.US,
            "%02d:%02d:%02d %s",
            hour24,
            minute,
            second,
            amPm
        )
    }

    fun formatCurrentDate(calendar: Calendar = Calendar.getInstance()): String {
        val dayName = resolveIndonesianDayName(calendar.get(Calendar.DAY_OF_WEEK))
        val dayOfMonth = String.format(Locale.US, "%02d", calendar.get(Calendar.DAY_OF_MONTH))
        val monthIndex = calendar.get(Calendar.MONTH)
        val monthName = indonesianMonths.getOrElse(monthIndex) { "Januari" }
        val year = calendar.get(Calendar.YEAR)

        return "$dayName $dayOfMonth:$monthName:$year"
    }

    private fun resolveIndonesianDayName(dayOfWeek: Int): String {
        return when (dayOfWeek) {
            Calendar.SUNDAY -> "Minggu"
            Calendar.MONDAY -> "Senin"
            Calendar.TUESDAY -> "Selasa"
            Calendar.WEDNESDAY -> "Rabu"
            Calendar.THURSDAY -> "Kamis"
            Calendar.FRIDAY -> "Jum'at"
            Calendar.SATURDAY -> "Sabtu"
            else -> "Minggu"
        }
    }
}
