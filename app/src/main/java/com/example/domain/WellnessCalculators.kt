package com.example.domain

import java.security.MessageDigest
import java.security.SecureRandom
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Base64
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

data class SleepConsistencyResult(
    val score: Double,
    val bedOnTime: Boolean,
    val wakeOnTime: Boolean
)

object WellnessCalculators {

    private val isoDateFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    private val displayDateFormatter = DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy", Locale.getDefault())
    private val shortDateFormatter = DateTimeFormatter.ofPattern("MM/dd", Locale.getDefault())

    fun todayIso(): String = LocalDate.now().format(isoDateFormatter)

    fun formatDisplayDate(date: LocalDate = LocalDate.now()): String = date.format(displayDateFormatter)

    fun formatShortDate(isoDate: String): String {
        return try {
            LocalDate.parse(isoDate, isoDateFormatter).format(shortDateFormatter)
        } catch (_: Exception) {
            isoDate
        }
    }

    fun calculateSleepConsistency(
        actualBedtime: String?,
        actualWaketime: String?,
        goalBedtime: String,
        goalWaketime: String
    ): SleepConsistencyResult {
        if (actualBedtime.isNullOrBlank() || actualWaketime.isNullOrBlank()) {
            return SleepConsistencyResult(0.0, bedOnTime = false, wakeOnTime = false)
        }
        val actualBedMin = parseMinutesFromMidnight(actualBedtime) ?: return SleepConsistencyResult(0.0, false, false)
        val actualWakeMin = parseMinutesFromMidnight(actualWaketime) ?: return SleepConsistencyResult(0.0, false, false)
        val goalBedMin = parseMinutesFromMidnight(goalBedtime) ?: (23 * 60)
        val goalWakeMin = parseMinutesFromMidnight(goalWaketime) ?: (7 * 60)

        var bedDiff = abs(actualBedMin - goalBedMin)
        if (bedDiff > 720) bedDiff = 1440 - bedDiff

        var wakeDiff = abs(actualWakeMin - goalWakeMin)
        if (wakeDiff > 720) wakeDiff = 1440 - wakeDiff

        val bedOnTime = bedDiff <= 60
        val wakeOnTime = wakeDiff <= 60
        val points = (if (bedOnTime) 1 else 0) + (if (wakeOnTime) 1 else 0)
        val score = ((points / 2.0) * 10.0 * 10.0).roundToInt() / 10.0

        return SleepConsistencyResult(score, bedOnTime, wakeOnTime)
    }

    fun calculateSleepHours(bedtime: String?, waketime: String?): Double? {
        val bedMin = parseMinutesFromMidnight(bedtime) ?: return null
        val wakeMin = parseMinutesFromMidnight(waketime) ?: return null
        var diff = wakeMin - bedMin
        if (diff <= 0) diff += 1440
        return ((diff / 60.0) * 100.0).roundToInt() / 100.0
    }

    fun parseMinutesFromMidnight(hhmm: String?): Int? {
        if (hhmm.isNullOrBlank()) return null
        val parts = hhmm.trim().split(":")
        if (parts.size < 2) return null
        val h = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        if (h !in 0..23 || m !in 0..59) return null
        return h * 60 + m
    }

    fun formatMinutes(minutes: Int?): String {
        if (minutes == null || minutes <= 0) return "—"
        val hours = minutes / 60
        val mins = minutes % 60
        return when {
            hours == 0 -> "${mins}m"
            mins == 0 -> "${hours}h"
            else -> "${hours}h ${mins}m"
        }
    }

    fun formatElapsedSeconds(seconds: Long): String {
        val safe = seconds.coerceAtLeast(0L)
        val hrs = safe / 3600
        val mins = (safe % 3600) / 60
        val secs = safe % 60
        return if (hrs > 0) {
            String.format(Locale.US, "%d:%02d:%02d", hrs, mins, secs)
        } else {
            String.format(Locale.US, "%02d:%02d", mins, secs)
        }
    }

    fun formatNumber(value: Int?): String {
        if (value == null) return "—"
        return String.format(Locale.getDefault(), "%,d", value)
    }

    fun isSaturdayMorningCheckIn(
        nowDate: LocalDate = LocalDate.now(),
        nowTime: LocalTime = LocalTime.now()
    ): Boolean {
        return nowDate.dayOfWeek == DayOfWeek.SATURDAY && nowTime.hour < 13
    }
}

object PasswordHasher {
    fun generateSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return Base64.getEncoder().encodeToString(bytes)
    }

    fun hashPassword(password: String, saltBase64: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(Base64.getDecoder().decode(saltBase64))
        val hashed = digest.digest(password.toByteArray(Charsets.UTF_8))
        return Base64.getEncoder().encodeToString(hashed)
    }

    fun verify(password: String, saltBase64: String, expectedHash: String): Boolean {
        return hashPassword(password, saltBase64) == expectedHash
    }
}
