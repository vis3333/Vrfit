package com.example.data.model

enum class MuscleGroup(val displayName: String, val isFrontDefault: Boolean) {
    CHEST("Chest", true),
    BACK("Back", false),
    SHOULDERS("Shoulders", true),
    BICEPS("Biceps", true),
    TRICEPS("Triceps", false),
    FOREARMS("Forearms", true),
    CORE("Core", true),
    QUADS("Quads", true),
    HAMSTRINGS("Hamstrings", false),
    GLUTES("Glutes", false),
    CALVES("Calves", false);

    companion object {
        fun fromNameSafe(name: String): MuscleGroup =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: CHEST
    }
}

enum class EquipmentType(val displayName: String) {
    BARBELL("Barbell"),
    DUMBBELL("Dumbbell"),
    MACHINE("Machine"),
    BODYWEIGHT("Bodyweight"),
    CABLE("Cable");

    companion object {
        fun fromNameSafe(name: String): EquipmentType =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: BARBELL
    }
}

enum class SetTag(val shortCode: String, val label: String) {
    WARM_UP("W", "Warm-up"),
    WORKING("N", "Working"),
    DROP_SET("D", "Drop Set"),
    FAILURE("F", "Failure");

    fun next(): SetTag {
        val all = entries
        return all[(ordinal + 1) % all.size]
    }
}

enum class WeightUnit(val symbol: String) {
    KG("kg"),
    LB("lb");

    fun fromKg(kg: Double): Double = if (this == KG) kg else kg * 2.20462262
    fun toKg(value: Double): Double = if (this == KG) value else value / 2.20462262
}

enum class IntervalTimerMode(
    val displayName: String,
    val defaultWorkSec: Int,
    val defaultRestSec: Int,
    val defaultRounds: Int
) {
    TABATA("Tabata", 20, 10, 8),
    EMOM("EMOM", 50, 10, 10),
    TIMED_HOLD("Timed Hold", 60, 30, 3),
    CUSTOM("Custom", 40, 20, 6)
}

enum class AppTab(val label: String) {
    WORKOUT("Workout"),
    ROUTINES("Routines"),
    PROGRESS("Progress"),
    SETTINGS("Settings")
}
