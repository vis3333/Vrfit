package com.example.data.repository

import com.example.data.health.HealthConnectManager
import com.example.data.local.BodyMetricEntity
import com.example.data.local.ExerciseEntity
import com.example.data.local.ExerciseSeedData
import com.example.data.local.RoutineEntity
import com.example.data.local.RoutineExerciseEntity
import com.example.data.local.VRfitDatabase
import com.example.data.local.WorkoutSessionEntity
import com.example.data.local.WorkoutSetEntity
import com.example.data.model.EquipmentType
import com.example.data.model.MuscleGroup
import com.example.data.model.WeightUnit
import com.example.data.preferences.UserSettings
import com.example.data.preferences.VRfitPreferences
import com.example.ui.theme.VRfitThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class VRfitRepository(
    private val database: VRfitDatabase,
    val preferences: VRfitPreferences,
    val healthConnect: HealthConnectManager
) {
    private val exerciseDao = database.exerciseDao()
    private val routineDao = database.routineDao()
    private val workoutDao = database.workoutDao()
    private val bodyMetricDao = database.bodyMetricDao()

    val exercises: Flow<List<ExerciseEntity>> = exerciseDao.getAllExercises()
    val routines: Flow<List<RoutineEntity>> = routineDao.getAllRoutines()
    val routineExercises: Flow<List<RoutineExerciseEntity>> = routineDao.getAllRoutineExercises()
    val sessions: Flow<List<WorkoutSessionEntity>> = workoutDao.getAllSessions()
    val sets: Flow<List<WorkoutSetEntity>> = workoutDao.getAllSets()
    val bodyMetrics: Flow<List<BodyMetricEntity>> = bodyMetricDao.getAllMetrics()
    val userSettings: Flow<UserSettings> = preferences.settingsFlow

    suspend fun ensureSeeded() {
        if (exerciseDao.getExerciseCount() == 0) {
            val defaults = ExerciseSeedData.defaultExercises()
            exerciseDao.insertAll(defaults)
        }
        if (routineDao.getRoutineCount() == 0) {
            val allExercises = exerciseDao.getAllExercises().first()
            val byName = allExercises.associateBy { it.name }
            ExerciseSeedData.starterRoutines().forEach { spec ->
                val routineId = routineDao.insertRoutine(
                    RoutineEntity(name = spec.name, description = spec.description)
                )
                val items = spec.exerciseNames.mapIndexedNotNull { idx, exName ->
                    val ex = byName[exName] ?: return@mapIndexedNotNull null
                    RoutineExerciseEntity(
                        routineId = routineId,
                        exerciseId = ex.id,
                        orderIndex = idx,
                        targetSets = 3,
                        targetReps = "8-12",
                        restSeconds = 90
                    )
                }
                if (items.isNotEmpty()) {
                    routineDao.insertRoutineExercises(items)
                }
            }
        }
    }

    suspend fun createCustomExercise(
        name: String,
        primaryMuscle: MuscleGroup,
        secondaryMuscles: List<MuscleGroup>,
        equipment: EquipmentType,
        instructions: String
    ): Long {
        return exerciseDao.insertExercise(
            ExerciseEntity(
                name = name.trim(),
                primaryMuscle = primaryMuscle.name,
                secondaryMuscles = secondaryMuscles.joinToString(",") { it.name },
                equipment = equipment.name,
                instructions = instructions.trim(),
                isCustom = true
            )
        )
    }

    suspend fun deleteCustomExercise(exerciseId: Long) {
        exerciseDao.deleteCustomExercise(exerciseId)
    }

    suspend fun saveRoutine(
        existingRoutineId: Long?,
        name: String,
        description: String,
        exerciseEntries: List<Triple<Long, Int, String>> // exerciseId, targetSets, targetReps
    ) {
        val routineId = if (existingRoutineId != null && existingRoutineId > 0L) {
            routineDao.insertRoutine(
                RoutineEntity(
                    id = existingRoutineId,
                    name = name.trim(),
                    description = description.trim()
                )
            )
            routineDao.deleteRoutineExercises(existingRoutineId)
            existingRoutineId
        } else {
            routineDao.insertRoutine(
                RoutineEntity(
                    name = name.trim(),
                    description = description.trim()
                )
            )
        }
        val items = exerciseEntries.mapIndexed { idx, (exerciseId, setsCount, repsText) ->
            RoutineExerciseEntity(
                routineId = routineId,
                exerciseId = exerciseId,
                orderIndex = idx,
                targetSets = setsCount.coerceIn(1, 12),
                targetReps = repsText.ifBlank { "8-12" }
            )
        }
        routineDao.insertRoutineExercises(items)
    }

    suspend fun deleteRoutine(routineId: Long) {
        routineDao.deleteRoutineById(routineId)
    }

    suspend fun saveCompletedWorkout(
        session: WorkoutSessionEntity,
        completedSets: List<WorkoutSetEntity>,
        autoExportHealthConnect: Boolean
    ): WorkoutSessionEntity {
        val sessionId = workoutDao.insertSession(session)
        val setsWithSession = completedSets.map { it.copy(sessionId = sessionId) }
        if (setsWithSession.isNotEmpty()) {
            workoutDao.insertSets(setsWithSession)
        }
        var exported = false
        if (autoExportHealthConnect) {
            exported = healthConnect.exportWorkoutSession(
                sessionId = sessionId,
                title = session.name,
                startTimeMillis = session.startTimeMillis,
                endTimeMillis = session.endTimeMillis,
                estimatedCalories = session.estimatedCalories,
                notes = "${completedSets.size} sets • ${session.totalVolumeKg.toInt()} kg volume"
            )
            if (exported) {
                workoutDao.updateSession(session.copy(id = sessionId, exportedToHealthConnect = true))
            }
        }
        return session.copy(id = sessionId, exportedToHealthConnect = exported)
    }

    suspend fun deleteWorkoutSession(sessionId: Long) {
        workoutDao.deleteSession(sessionId)
    }

    suspend fun logBodyMetric(
        weightKg: Double,
        bodyFatPercent: Double?,
        chestCm: Double?,
        waistCm: Double?,
        armsCm: Double?,
        thighsCm: Double?,
        notes: String,
        autoExportHealthConnect: Boolean
    ): Boolean {
        val now = System.currentTimeMillis()
        val id = bodyMetricDao.insertMetric(
            BodyMetricEntity(
                recordedAtMillis = now,
                weightKg = weightKg,
                bodyFatPercent = bodyFatPercent,
                chestCm = chestCm,
                waistCm = waistCm,
                armsCm = armsCm,
                thighsCm = thighsCm,
                notes = notes.trim(),
                exportedToHealthConnect = false
            )
        )
        var exported = false
        if (autoExportHealthConnect && weightKg > 0.0) {
            exported = healthConnect.exportBodyWeight(id, weightKg, now)
            if (exported) {
                bodyMetricDao.insertMetric(
                    BodyMetricEntity(
                        id = id,
                        recordedAtMillis = now,
                        weightKg = weightKg,
                        bodyFatPercent = bodyFatPercent,
                        chestCm = chestCm,
                        waistCm = waistCm,
                        armsCm = armsCm,
                        thighsCm = thighsCm,
                        notes = notes.trim(),
                        exportedToHealthConnect = true
                    )
                )
            }
        }
        return exported
    }

    suspend fun deleteBodyMetric(id: Long) {
        bodyMetricDao.deleteMetric(id)
    }

    suspend fun setThemeMode(mode: VRfitThemeMode) = preferences.setThemeMode(mode)
    suspend fun setWeightUnit(unit: WeightUnit) = preferences.setWeightUnit(unit)
    suspend fun setDefaultRestSeconds(seconds: Int) = preferences.setDefaultRestSeconds(seconds)
    suspend fun setTimerSoundEnabled(enabled: Boolean) = preferences.setTimerSoundEnabled(enabled)
    suspend fun setTimerHapticsEnabled(enabled: Boolean) = preferences.setTimerHapticsEnabled(enabled)
    suspend fun setHealthConnectAutoExport(enabled: Boolean) = preferences.setHealthConnectAutoExport(enabled)
}
