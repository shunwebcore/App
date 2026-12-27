package com.example.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object DateTimeUtils {
    private val spanishLocale = Locale.forLanguageTag("es-MX")

    /** Returns 1 = Lunes .. 7 = Domingo */
    fun todayDayOfWeek(): Int {
        val cal = Calendar.getInstance()
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 1
            Calendar.TUESDAY -> 2
            Calendar.WEDNESDAY -> 3
            Calendar.THURSDAY -> 4
            Calendar.FRIDAY -> 5
            Calendar.SATURDAY -> 6
            else -> 7
        }
    }

    fun currentMinuteOfDay(): Int {
        val cal = Calendar.getInstance()
        return cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
    }

    fun todayMidnightMillis(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    /** Converts a Material3 DatePicker UTC midnight millis to local midnight millis. */
    fun utcPickerToLocalMidnight(utcMillis: Long): Long {
        val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = utcMillis
        }
        return Calendar.getInstance().apply {
            set(
                utcCal.get(Calendar.YEAR),
                utcCal.get(Calendar.MONTH),
                utcCal.get(Calendar.DAY_OF_MONTH),
                0, 0, 0
            )
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    /** Converts local millis to UTC midnight for initializing Material3 DatePicker. */
    fun localToUtcPickerMillis(localMillis: Long): Long {
        val localCal = Calendar.getInstance().apply { timeInMillis = localMillis }
        return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            set(
                localCal.get(Calendar.YEAR),
                localCal.get(Calendar.MONTH),
                localCal.get(Calendar.DAY_OF_MONTH),
                0, 0, 0
            )
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    fun dayShortLabel(dayOfWeek: Int): String = when (dayOfWeek) {
        1 -> "Lun"
        2 -> "Mar"
        3 -> "Mié"
        4 -> "Jue"
        5 -> "Vie"
        6 -> "Sáb"
        7 -> "Dom"
        else -> "Lun"
    }

    fun dayFullLabel(dayOfWeek: Int): String = when (dayOfWeek) {
        1 -> "Lunes"
        2 -> "Martes"
        3 -> "Miércoles"
        4 -> "Jueves"
        5 -> "Viernes"
        6 -> "Sábado"
        7 -> "Domingo"
        else -> "Lunes"
    }

    fun formatMinutes(totalMinutes: Int): String {
        val h = (totalMinutes / 60).coerceIn(0, 23)
        val m = (totalMinutes % 60).coerceIn(0, 59)
        return String.format(spanishLocale, "%02d:%02d", h, m)
    }

    fun formatDuration(minutes: Int): String {
        if (minutes <= 0) return ""
        val h = minutes / 60
        val m = minutes % 60
        return when {
            h > 0 && m > 0 -> "${h}h ${m}m"
            h > 0 -> "${h}h"
            else -> "${m} min"
        }
    }

    fun formatTodayHeader(): String {
        val formatter = SimpleDateFormat("EEEE, d 'de' MMMM", spanishLocale)
        val text = formatter.format(Date())
        return text.replaceFirstChar { if (it.isLowerCase()) it.titlecase(spanishLocale) else it.toString() }
    }

    fun greetingForNow(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 5..11 -> "Buenos días"
            in 12..18 -> "Buenas tardes"
            else -> "Buenas noches"
        }
    }

    fun formatDueDate(dueMillis: Long): String {
        if (dueMillis <= 0L) return "Sin fecha"
        val today = todayMidnightMillis()
        val dayMs = 86_400_000L
        val targetCal = Calendar.getInstance().apply {
            timeInMillis = dueMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val diffDays = Math.round((targetCal.timeInMillis - today).toDouble() / dayMs).toInt()
        return when (diffDays) {
            0 -> "Hoy"
            1 -> "Mañana"
            -1 -> "Ayer"
            in -30..-2 -> "Hace ${-diffDays} días"
            else -> {
                val fmt = SimpleDateFormat("d MMM", spanishLocale)
                fmt.format(Date(dueMillis))
            }
        }
    }

    fun isOverdue(dueMillis: Long, done: Boolean): Boolean {
        if (done || dueMillis <= 0L) return false
        return dueMillis < todayMidnightMillis()
    }

    fun isDueToday(dueMillis: Long): Boolean {
        if (dueMillis <= 0L) return false
        val today = todayMidnightMillis()
        return dueMillis >= today && dueMillis < today + 86_400_000L
    }

    fun isDueSoon(dueMillis: Long): Boolean {
        if (dueMillis <= 0L) return false
        val today = todayMidnightMillis()
        return dueMillis >= today + 86_400_000L && dueMillis < today + 7 * 86_400_000L
    }
}
