package com.example.data.health

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.health.connect.client.records.RestingHeartRateRecord
import androidx.health.connect.client.records.SleepSessionRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.records.TotalCaloriesBurnedRecord
import androidx.health.connect.client.records.WeightRecord
import androidx.health.connect.client.records.metadata.Metadata
import androidx.health.connect.client.request.AggregateRequest
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import androidx.health.connect.client.units.Energy
import androidx.health.connect.client.units.Mass
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

enum class HealthConnectAvailability {
    AVAILABLE,
    UPDATE_REQUIRED,
    UNAVAILABLE
}

data class HealthRecoverySnapshot(
    val dailySteps: Long? = null,
    val sleepMinutes: Long? = null,
    val restingHeartRateBpm: Long? = null,
    val lastSyncedAtMillis: Long? = null,
    val statusMessage: String = "Not synced yet"
)

data class HealthConnectStatus(
    val availability: HealthConnectAvailability = HealthConnectAvailability.UNAVAILABLE,
    val grantedPermissions: Set<String> = emptySet(),
    val allRequiredGranted: Boolean = false,
    val recovery: HealthRecoverySnapshot = HealthRecoverySnapshot()
)

class HealthConnectManager(private val context: Context) {

    val requiredPermissions: Set<String> = setOf(
        HealthPermission.getReadPermission(StepsRecord::class),
        HealthPermission.getReadPermission(SleepSessionRecord::class),
        HealthPermission.getReadPermission(RestingHeartRateRecord::class),
        HealthPermission.getReadPermission(WeightRecord::class),
        HealthPermission.getWritePermission(ExerciseSessionRecord::class),
        HealthPermission.getWritePermission(TotalCaloriesBurnedRecord::class),
        HealthPermission.getWritePermission(WeightRecord::class)
    )

    fun checkAvailability(): HealthConnectAvailability {
        return try {
            when (HealthConnectClient.getSdkStatus(context, PROVIDER_PACKAGE)) {
                HealthConnectClient.SDK_AVAILABLE -> HealthConnectAvailability.AVAILABLE
                HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED -> HealthConnectAvailability.UPDATE_REQUIRED
                else -> HealthConnectAvailability.UNAVAILABLE
            }
        } catch (_: Throwable) {
            HealthConnectAvailability.UNAVAILABLE
        }
    }

    private fun getClientOrNull(): HealthConnectClient? {
        if (checkAvailability() != HealthConnectAvailability.AVAILABLE) return null
        return try {
            HealthConnectClient.getOrCreate(context)
        } catch (_: Throwable) {
            null
        }
    }

    suspend fun getGrantedPermissions(): Set<String> {
        val client = getClientOrNull() ?: return emptySet()
        return try {
            client.permissionController.getGrantedPermissions()
        } catch (_: Throwable) {
            emptySet()
        }
    }

    suspend fun readRecoveryContext(): HealthRecoverySnapshot {
        val client = getClientOrNull() ?: return HealthRecoverySnapshot(
            statusMessage = "Health Connect not available on this device"
        )
        val granted = getGrantedPermissions()
        val zone = ZoneId.systemDefault()
        val now = Instant.now()
        val startOfDay = LocalDate.now(zone).atStartOfDay(zone).toInstant()
        val last24Hours = now.minus(Duration.ofHours(24))
        val last7Days = now.minus(Duration.ofDays(7))

        var steps: Long? = null
        var sleepMins: Long? = null
        var rhr: Long? = null
        val notes = mutableListOf<String>()

        if (HealthPermission.getReadPermission(StepsRecord::class) in granted) {
            runCatching {
                val agg = client.aggregate(
                    AggregateRequest(
                        metrics = setOf(StepsRecord.COUNT_TOTAL),
                        timeRangeFilter = TimeRangeFilter.between(startOfDay, now)
                    )
                )
                steps = agg[StepsRecord.COUNT_TOTAL] ?: 0L
            }.onFailure { notes.add("Steps unavailable") }
        }

        if (HealthPermission.getReadPermission(SleepSessionRecord::class) in granted) {
            runCatching {
                val response = client.readRecords(
                    ReadRecordsRequest(
                        recordType = SleepSessionRecord::class,
                        timeRangeFilter = TimeRangeFilter.between(last24Hours, now)
                    )
                )
                val totalMin = response.records.sumOf { record ->
                    Duration.between(record.startTime, record.endTime).toMinutes().coerceAtLeast(0L)
                }
                sleepMins = if (response.records.isNotEmpty()) totalMin else null
            }.onFailure { notes.add("Sleep unavailable") }
        }

        if (HealthPermission.getReadPermission(RestingHeartRateRecord::class) in granted) {
            runCatching {
                val response = client.readRecords(
                    ReadRecordsRequest(
                        recordType = RestingHeartRateRecord::class,
                        timeRangeFilter = TimeRangeFilter.between(last7Days, now)
                    )
                )
                rhr = response.records.maxByOrNull { it.time }?.beatsPerMinute
            }.onFailure { notes.add("RHR unavailable") }
        }

        val status = when {
            granted.isEmpty() -> "Permissions not granted"
            notes.isNotEmpty() -> notes.joinToString(" • ")
            else -> "Synced with Health Connect"
        }

        return HealthRecoverySnapshot(
            dailySteps = steps,
            sleepMinutes = sleepMins,
            restingHeartRateBpm = rhr,
            lastSyncedAtMillis = System.currentTimeMillis(),
            statusMessage = status
        )
    }

    suspend fun exportWorkoutSession(
        sessionId: Long,
        title: String,
        startTimeMillis: Long,
        endTimeMillis: Long,
        estimatedCalories: Int,
        notes: String
    ): Boolean {
        val client = getClientOrNull() ?: return false
        val granted = getGrantedPermissions()
        val canWriteExercise = HealthPermission.getWritePermission(ExerciseSessionRecord::class) in granted
        val canWriteCalories = HealthPermission.getWritePermission(TotalCaloriesBurnedRecord::class) in granted
        if (!canWriteExercise && !canWriteCalories) return false

        val start = Instant.ofEpochMilli(startTimeMillis)
        val safeEndMillis = if (endTimeMillis <= startTimeMillis) startTimeMillis + 60_000L else endTimeMillis
        val end = Instant.ofEpochMilli(safeEndMillis)
        val zone = ZoneId.systemDefault()
        val startOffset = zone.rules.getOffset(start)
        val endOffset = zone.rules.getOffset(end)

        val records = buildList {
            if (canWriteExercise) {
                add(
                    ExerciseSessionRecord(
                        startTime = start,
                        startZoneOffset = startOffset,
                        endTime = end,
                        endZoneOffset = endOffset,
                        exerciseType = ExerciseSessionRecord.EXERCISE_TYPE_STRENGTH_TRAINING,
                        title = "VRfit: $title",
                        notes = notes.ifBlank { "Logged offline with VRfit" },
                        metadata = Metadata.manualEntry(clientRecordId = "vrfit_workout_$sessionId")
                    )
                )
            }
            if (canWriteCalories && estimatedCalories > 0) {
                add(
                    TotalCaloriesBurnedRecord(
                        startTime = start,
                        startZoneOffset = startOffset,
                        endTime = end,
                        endZoneOffset = endOffset,
                        energy = Energy.kilocalories(estimatedCalories.toDouble()),
                        metadata = Metadata.manualEntry(clientRecordId = "vrfit_cal_$sessionId")
                    )
                )
            }
        }

        if (records.isEmpty()) return false
        return runCatching {
            client.insertRecords(records)
            true
        }.getOrDefault(false)
    }

    suspend fun exportBodyWeight(metricId: Long, weightKg: Double, recordedAtMillis: Long): Boolean {
        val client = getClientOrNull() ?: return false
        val granted = getGrantedPermissions()
        if (HealthPermission.getWritePermission(WeightRecord::class) !in granted) return false
        val instant = Instant.ofEpochMilli(recordedAtMillis)
        val offset = ZoneId.systemDefault().rules.getOffset(instant)
        val record = WeightRecord(
            time = instant,
            zoneOffset = offset,
            weight = Mass.kilograms(weightKg),
            metadata = Metadata.manualEntry(clientRecordId = "vrfit_weight_$metricId")
        )
        return runCatching {
            client.insertRecords(listOf(record))
            true
        }.getOrDefault(false)
    }

    fun buildHealthConnectInstallIntent(): Intent {
        val uriString =
            "market://details?id=$PROVIDER_PACKAGE&url=healthconnect%3A%2F%2Fonboarding"
        return Intent(Intent.ACTION_VIEW).apply {
            setPackage("com.android.vending")
            data = Uri.parse(uriString)
            putExtra("overlay", true)
            putExtra("callerId", context.packageName)
        }
    }

    companion object {
        const val PROVIDER_PACKAGE = "com.google.android.apps.healthdata"
    }
}
