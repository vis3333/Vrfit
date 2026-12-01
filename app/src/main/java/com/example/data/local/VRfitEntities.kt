package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.data.model.EquipmentType
import com.example.data.model.MuscleGroup
import com.example.data.model.SetTag

@Entity(tableName = "exercises")
data class ExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val primaryMuscle: String, // MuscleGroup.name
    val secondaryMuscles: String = "", // Comma-separated MuscleGroup names
    val equipment: String, // EquipmentType.name
    val instructions: String = "",
    val isCustom: Boolean = false
) {
    fun primaryMuscleGroup(): MuscleGroup = MuscleGroup.fromNameSafe(primaryMuscle)
    fun equipmentType(): EquipmentType = EquipmentType.fromNameSafe(equipment)
    fun secondaryMuscleGroups(): List<MuscleGroup> =
        secondaryMuscles.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .map { MuscleGroup.fromNameSafe(it) }
}

@Entity(tableName = "routines")
data class RoutineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "routine_exercises",
    foreignKeys = [
        ForeignKey(
            entity = RoutineEntity::class,
            parentColumns = ["id"],
            childColumns = ["routineId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ExerciseEntity::class,
            parentColumns = ["id"],
            childColumns = ["exerciseId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("routineId"), Index("exerciseId")]
)
data class RoutineExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val routineId: Long,
    val exerciseId: Long,
    val orderIndex: Int,
    val targetSets: Int = 3,
    val targetReps: String = "8-12",
    val restSeconds: Int = 90
)

@Entity(tableName = "workout_sessions")
data class WorkoutSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val startTimeMillis: Long,
    val endTimeMillis: Long,
    val durationSeconds: Long,
    val totalVolumeKg: Double,
    val totalSetsCompleted: Int,
    val estimatedCalories: Int,
    val prCount: Int = 0,
    val notes: String = "",
    val exportedToHealthConnect: Boolean = false
)

@Entity(
    tableName = "workout_sets",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ExerciseEntity::class,
            parentColumns = ["id"],
            childColumns = ["exerciseId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sessionId"), Index("exerciseId")]
)
data class WorkoutSetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val exerciseId: Long,
    val setNumber: Int,
    val weightKg: Double,
    val reps: Int,
    val rpe: Float? = null,
    val rir: Int? = null,
    val tag: String = SetTag.WORKING.name,
    val isPersonalRecord: Boolean = false,
    val completedAtMillis: Long = System.currentTimeMillis()
) {
    fun estimated1RmKg(): Double {
        if (weightKg <= 0.0 || reps <= 0) return 0.0
        return if (reps == 1) weightKg else weightKg * (1.0 + reps / 30.0)
    }

    fun setTag(): SetTag = SetTag.entries.firstOrNull { it.name == tag } ?: SetTag.WORKING
}

@Entity(tableName = "body_metrics")
data class BodyMetricEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val recordedAtMillis: Long = System.currentTimeMillis(),
    val weightKg: Double,
    val bodyFatPercent: Double? = null,
    val chestCm: Double? = null,
    val waistCm: Double? = null,
    val armsCm: Double? = null,
    val thighsCm: Double? = null,
    val notes: String = "",
    val exportedToHealthConnect: Boolean = false
)
