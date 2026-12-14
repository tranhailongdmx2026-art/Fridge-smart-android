package com.example.util

import com.example.data.ExpiryStatus
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToInt

object DateUtils {
    private val isoFormat: SimpleDateFormat
        get() = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            isLenient = false
        }

    private val viDisplayFormat: SimpleDateFormat
        get() = SimpleDateFormat("dd/MM/yyyy", Locale("vi", "VN"))

    fun todayIso(): String {
        return isoFormat.format(Calendar.getInstance().time)
    }

    fun isValidIso(date: String): Boolean {
        return try {
            val parsed = isoFormat.parse(date)
            parsed != null && isoFormat.format(parsed) == date
        } catch (_: Exception) {
            false
        }
    }

    fun addDays(baseIso: String, days: Int): String {
        val cal = Calendar.getInstance()
        try {
            val parsed = isoFormat.parse(baseIso)
            if (parsed != null) cal.time = parsed
        } catch (_: Exception) {
            // Fall back to today
        }
        cal.add(Calendar.DAY_OF_YEAR, days)
        return isoFormat.format(cal.time)
    }

    fun daysLeft(expiryIso: String, todayIso: String = todayIso()): Int {
        return try {
            val today = isoFormat.parse(todayIso) ?: return 0
            val expiry = isoFormat.parse(expiryIso) ?: return 0
            val calToday = Calendar.getInstance().apply {
                time = today
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val calExpiry = Calendar.getInstance().apply {
                time = expiry
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val diffMillis = calExpiry.timeInMillis - calToday.timeInMillis
            (diffMillis.toDouble() / 86_400_000.0).roundToInt()
        } catch (_: Exception) {
            0
        }
    }

    fun expiryStatus(expiryIso: String, todayIso: String = todayIso()): ExpiryStatus {
        val remaining = daysLeft(expiryIso, todayIso)
        return when {
            remaining < 0 -> ExpiryStatus.LATE
            remaining <= 2 -> ExpiryStatus.SOON
            else -> ExpiryStatus.OK
        }
    }

    fun formatVi(iso: String): String {
        return if (iso.isBlank()) {
            "—"
        } else {
            try {
                val parsed = isoFormat.parse(iso) ?: return iso
                viDisplayFormat.format(parsed)
            } catch (_: Exception) {
                iso
            }
        }
    }

    fun countdownText(expiryIso: String, todayIso: String = todayIso()): String {
        val days = daysLeft(expiryIso, todayIso)
        return when {
            days < 0 -> "Quá ${-days} ngày"
            days == 0 -> "Hôm nay"
            days == 1 -> "Còn 1 ngày"
            else -> "Còn $days ngày"
        }
    }

    /**
     * Converts yyyy-MM-dd to UTC midnight epoch millis expected by Material3 DatePicker.
     */
    fun isoToUtcPickerMillis(iso: String): Long? {
        return try {
            val utcIso = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
                isLenient = false
            }
            utcIso.parse(iso)?.time
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Converts UTC midnight epoch millis returned by Material3 DatePicker to yyyy-MM-dd.
     */
    fun utcPickerMillisToIso(millis: Long): String {
        val utcIso = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return utcIso.format(Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = millis
        }.time)
    }
}
