package com.example.util

import com.example.data.model.WeightUnit
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

object Formatters {
    private val shortDateFmt = DateTimeFormatter.ofPattern("MMM d", Locale.US)
    private val fullDateFmt = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US)

    fun formatDurationHms(totalSeconds: Long): String {
        val safe = totalSeconds.coerceAtLeast(0L)
        val hours = safe / 3600
        val mins = (safe % 3600) / 60
        val secs = safe % 60
        return if (hours > 0) {
            String.format(Locale.US, "%02d:%02d:%02d", hours, mins, secs)
        } else {
            String.format(Locale.US, "%02d:%02d", mins, secs)
        }
    }

    fun formatStopwatchMillis(totalMillis: Long): String {
        val safe = totalMillis.coerceAtLeast(0L)
        val totalTenths = safe / 100L
        val tenths = totalTenths % 10L
        val totalSeconds = totalTenths / 10L
        val mins = totalSeconds / 60L
        val secs = totalSeconds % 60L
        return String.format(Locale.US, "%02d:%02d.%d", mins, secs, tenths)
    }

    fun formatWeight(kg: Double, unit: WeightUnit): String {
        val v = unit.fromKg(kg)
        val rounded = (v * 10.0).roundToInt() / 10.0
        return if (rounded % 1.0 == 0.0) {
            "${rounded.toInt()} ${unit.symbol}"
        } else {
            String.format(Locale.US, "%.1f %s", rounded, unit.symbol)
        }
    }

    fun formatWeightNumber(kg: Double, unit: WeightUnit): String {
        val v = unit.fromKg(kg)
        val rounded = (v * 10.0).roundToInt() / 10.0
        return if (rounded % 1.0 == 0.0) {
            rounded.toInt().toString()
        } else {
            String.format(Locale.US, "%.1f", rounded)
        }
    }

    fun formatVolume(kg: Double, unit: WeightUnit): String {
        val v = unit.fromKg(kg)
        return when {
            v >= 1000.0 -> String.format(Locale.US, "%.1fk %s", v / 1000.0, unit.symbol)
            else -> "${v.roundToInt()} ${unit.symbol}"
        }
    }

    fun formatSleepMinutes(minutes: Long): String {
        val hrs = minutes / 60
        val mins = minutes % 60
        return "${hrs}h ${mins}m"
    }

    fun formatShortDate(millis: Long): String {
        val date = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
        return date.format(shortDateFmt)
    }

    fun formatFullDate(millis: Long): String {
        val date = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
        return date.format(fullDateFmt)
    }

    fun millisToLocalDate(millis: Long): LocalDate =
        Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
}
