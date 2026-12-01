package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.health.HealthConnectManager
import com.example.data.health.HealthConnectStatus
import com.example.data.local.BodyMetricEntity
import com.example.data.local.ExerciseEntity
import com.example.data.local.RoutineEntity
import com.example.data.local.RoutineExerciseEntity
import com.example.data.local.VRfitDatabase
import com.example.data.local.WorkoutSessionEntity
import com.example.data.local.WorkoutSetEntity
import com.example.data.model.EquipmentType
import com.example.data.model.IntervalTimerMode
import com.example.data.model.MuscleGroup
import com.example.data.model.SetTag
import com.example.data.model.WeightUnit
import com.example.data.preferences.UserSettings
import com.example.data.preferences.VRfitPreferences
import com.example.data.repository.VRfitRepository
import com.example.ui.theme.VRfitThemeMode
import com.example.util.FeedbackHelper
import com.example.util.Formatters
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import kotlin.math.roundToInt

data class ActiveSetDraft(
    val localId: Long,
    val setNumber: Int,
    val weightInput: String,
    val repsInput: String,
    val rpe: Float? = null,
    val rir: Int? = null,
    val tag: SetTag = SetTag.WORKING,
    val isCompleted: Boolean = false,
    val isPersonalRecord: Boolean = false,
    val previousReference: String? = null
)

data class ActiveExerciseEntry(
    val exercise: ExerciseEntity,
    val sets: List<ActiveSetDraft>
)

data class ActiveWorkoutState(
    val isActive: Boolean = false,
    val sessionName: String = "Strength Session",
    val startTimeMillis: Long = 0L,
    val elapsedSeconds: Long = 0L,
    val entries: List<ActiveExerciseEntry> = emptyList()
)

data class RestTimerState(
    val isActive: Boolean = false,
    val remainingSeconds: Int = 0,
    val totalSeconds: Int = 90,
    val label: String = "Rest Timer"
)

data class IntervalTimerState(
    val mode: IntervalTimerMode = IntervalTimerMode.TABATA,
    val workSeconds: Int = 20,
    val restSeconds: Int = 10,
    val totalRounds: Int = 8,
    val currentRound: Int = 1,
    val isWorkPhase: Boolean = true,
    val remainingSeconds: Int = 20,
    val isRunning: Boolean = false,
    val isFinished: Boolean = false
)

data class StopwatchLap(
    val lapNumber: Int,
    val totalMillis: Long,
    val splitMillis: Long
)

data class StopwatchState(
    val elapsedMillis: Long = 0L,
    val isRunning: Boolean = false,
    val laps: List<StopwatchLap> = emptyList(),
    val linkedExercise: ExerciseEntity? = null
)

data class CompletedWorkoutSummary(
    val session: WorkoutSessionEntity,
    val musclesWorked: List<MuscleGroup>,
    val exerciseCount: Int,
    val bestSetHighlight: String?
)

data class RoutineWithExercises(
    val routine: RoutineEntity,
    val items: List<Pair<RoutineExerciseEntity, ExerciseEntity>>
)

data class OneRmDataPoint(
    val dateMillis: Long,
    val estimated1RmKg: Double,
    val bestWeightKg: Double,
    val bestReps: Int
)

data class ExercisePrRecord(
    val exercise: ExerciseEntity,
    val best1RmKg: Double,
    val bestWeightKg: Double,
    val bestReps: Int,
    val achievedAtMillis: Long
)

data class VRfitDataState(
    val settings: UserSettings = UserSettings(),
    val exercises: List<ExerciseEntity> = emptyList(),
    val routines: List<RoutineWithExercises> = emptyList(),
    val sessions: List<WorkoutSessionEntity> = emptyList(),
    val sets: List<WorkoutSetEntity> = emptyList(),
    val bodyMetrics: List<BodyMetricEntity> = emptyList(),
    val muscleVolumeIntensity: Map<MuscleGroup, Float> = emptyMap(),
    val muscleWeeklySets: Map<MuscleGroup, Int> = emptyMap(),
    val dailyHeatmapVolumeKg: Map<LocalDate, Double> = emptyMap(),
    val personalRecords: List<ExercisePrRecord> = emptyList(),
    val oneRmSeriesByExercise: Map<Long, List<OneRmDataPoint>> = emptyMap(),
    val currentStreakDays: Int = 0
)

class VRfitViewModel(application: Application) : AndroidViewModel(application) {

    private val database = VRfitDatabase.getInstance(application)
    private val preferences = VRfitPreferences(application)
    val healthConnectManager = HealthConnectManager(application)
    private val repository = VRfitRepository(database, preferences, healthConnectManager)
    private val feedback = FeedbackHelper(application)

    private var nextLocalSetId = 1L
    private var stopwatchJob: Job? = null
    private var restTimerJob: Job? = null
    private var intervalTimerJob: Job? = null
    private var activityStopwatchJob: Job? = null
    private var activityStopwatchBaseMillis: Long = 0L

    private val _activeWorkout = MutableStateFlow(ActiveWorkoutState())
    val activeWorkout: StateFlow<ActiveWorkoutState> = _activeWorkout.asStateFlow()

    private val _restTimer = MutableStateFlow(RestTimerState())
    val restTimer: StateFlow<RestTimerState> = _restTimer.asStateFlow()

    private val _intervalTimer = MutableStateFlow(IntervalTimerState())
    val intervalTimer: StateFlow<IntervalTimerState> = _intervalTimer.asStateFlow()

    private val _stopwatch = MutableStateFlow(StopwatchState())
    val stopwatch: StateFlow<StopwatchState> = _stopwatch.asStateFlow()

    private val _completedSummary = MutableStateFlow<CompletedWorkoutSummary?>(null)
    val completedSummary: StateFlow<CompletedWorkoutSummary?> = _completedSummary.asStateFlow()

    private val _healthStatus = MutableStateFlow(HealthConnectStatus())
    val healthStatus: StateFlow<HealthConnectStatus> = _healthStatus.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    val dataState: StateFlow<VRfitDataState> = combine(
        combine(repository.userSettings, repository.exercises, repository.routines, repository.routineExercises) { settings, exercises, routines, routineItems ->
            Quad(settings, exercises, routines, routineItems)
        },
        combine(repository.sessions, repository.sets, repository.bodyMetrics) { sessions, sets, metrics ->
            Triple(sessions, sets, metrics)
        }
    ) { left, right ->
        val (settings, exercises, routines, routineItems) = left
        val (sessions, sets, metrics) = right
        buildDerivedState(settings, exercises, routines, routineItems, sessions, sets, metrics)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = VRfitDataState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            refreshHealthConnectStatus()
        }
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    private fun postMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    // --- SETTINGS & LIVE THEME ENGINE ---

    fun selectTheme(mode: VRfitThemeMode) {
        viewModelScope.launch { repository.setThemeMode(mode) }
    }

    fun selectWeightUnit(unit: WeightUnit) {
        viewModelScope.launch { repository.setWeightUnit(unit) }
    }

    fun setDefaultRestSeconds(seconds: Int) {
        viewModelScope.launch { repository.setDefaultRestSeconds(seconds) }
    }

    fun setTimerSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setTimerSoundEnabled(enabled) }
    }

    fun setTimerHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setTimerHapticsEnabled(enabled) }
    }

    fun setHealthConnectAutoExport(enabled: Boolean) {
        viewModelScope.launch { repository.setHealthConnectAutoExport(enabled) }
    }

    // --- EXERCISE LIBRARY ---

    fun createCustomExercise(
        name: String,
        primaryMuscle: MuscleGroup,
        secondaryMuscles: List<MuscleGroup>,
        equipment: EquipmentType,
        instructions: String
    ) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.createCustomExercise(name, primaryMuscle, secondaryMuscles, equipment, instructions)
            postMessage("Added custom exercise: ${name.trim()}")
        }
    }

    fun deleteCustomExercise(exerciseId: Long) {
        viewModelScope.launch {
            repository.deleteCustomExercise(exerciseId)
            postMessage("Deleted custom exercise")
        }
    }

    // --- ROUTINES ---

    fun saveRoutine(
        existingRoutineId: Long?,
        name: String,
        description: String,
        exercises: List<Triple<Long, Int, String>>
    ) {
        if (name.isBlank() || exercises.isEmpty()) return
        viewModelScope.launch {
            repository.saveRoutine(existingRoutineId, name, description, exercises)
            postMessage(if (existingRoutineId == null) "Routine created: $name" else "Routine updated: $name")
        }
    }

    fun deleteRoutine(routineId: Long) {
        viewModelScope.launch {
            repository.deleteRoutine(routineId)
            postMessage("Routine deleted")
        }
    }

    // --- ACTIVE WORKOUT SESSION ---

    fun startEmptyWorkout(title: String = "VRfit Strength Session") {
        val now = System.currentTimeMillis()
        _activeWorkout.value = ActiveWorkoutState(
            isActive = true,
            sessionName = title,
            startTimeMillis = now,
            elapsedSeconds = 0L,
            entries = emptyList()
        )
        startStopwatchLoop()
    }

    fun startRoutineWorkout(routine: RoutineWithExercises) {
        val now = System.currentTimeMillis()
        val unit = dataState.value.settings.weightUnit
        val previousSetsByExercise = latestSessionSetsByExercise()
        val entries = routine.items.map { (spec, exercise) ->
            val prevSets = previousSetsByExercise[exercise.id].orEmpty()
            val drafts = (1..spec.targetSets).map { idx ->
                val prev = prevSets.getOrNull(idx - 1) ?: prevSets.lastOrNull()
                val prevRef = prev?.let {
                    "${Formatters.formatWeightNumber(it.weightKg, unit)}${unit.symbol} × ${it.reps}"
                }
                ActiveSetDraft(
                    localId = nextLocalSetId++,
                    setNumber = idx,
                    weightInput = prev?.let { Formatters.formatWeightNumber(it.weightKg, unit) } ?: "",
                    repsInput = prev?.reps?.toString() ?: spec.targetReps.substringBefore("-").filter { it.isDigit() }.ifEmpty { "10" },
                    tag = SetTag.WORKING,
                    previousReference = prevRef
                )
            }
            ActiveExerciseEntry(exercise = exercise, sets = drafts)
        }
        _activeWorkout.value = ActiveWorkoutState(
            isActive = true,
            sessionName = routine.routine.name,
            startTimeMillis = now,
            elapsedSeconds = 0L,
            entries = entries
        )
        startStopwatchLoop()
        postMessage("Started ${routine.routine.name}")
    }

    fun addExerciseToActiveWorkout(exercise: ExerciseEntity) {
        if (!_activeWorkout.value.isActive) {
            startEmptyWorkout("${exercise.primaryMuscleGroup().displayName} Workout")
        }
        val current = _activeWorkout.value
        if (current.entries.any { it.exercise.id == exercise.id }) {
            postMessage("${exercise.name} is already in your session")
            return
        }
        val unit = dataState.value.settings.weightUnit
        val prevSets = latestSessionSetsByExercise()[exercise.id].orEmpty()
        val initialSetCount = prevSets.size.coerceIn(1, 3)
        val drafts = (1..initialSetCount).map { idx ->
            val prev = prevSets.getOrNull(idx - 1) ?: prevSets.lastOrNull()
            val prevRef = prev?.let {
                "${Formatters.formatWeightNumber(it.weightKg, unit)}${unit.symbol} × ${it.reps}"
            }
            ActiveSetDraft(
                localId = nextLocalSetId++,
                setNumber = idx,
                weightInput = prev?.let { Formatters.formatWeightNumber(it.weightKg, unit) } ?: "",
                repsInput = prev?.reps?.toString() ?: "10",
                tag = SetTag.WORKING,
                previousReference = prevRef
            )
        }
        _activeWorkout.update { state ->
            state.copy(entries = state.entries + ActiveExerciseEntry(exercise, drafts))
        }
    }

    fun removeExerciseFromActiveWorkout(exerciseId: Long) {
        _activeWorkout.update { state ->
            state.copy(entries = state.entries.filterNot { it.exercise.id == exerciseId })
        }
    }

    fun updateActiveSessionName(name: String) {
        _activeWorkout.update { it.copy(sessionName = name) }
    }

    fun addSetToExercise(exerciseId: Long) {
        val unit = dataState.value.settings.weightUnit
        val prevSets = latestSessionSetsByExercise()[exerciseId].orEmpty()
        _activeWorkout.update { state ->
            state.copy(
                entries = state.entries.map { entry ->
                    if (entry.exercise.id != exerciseId) entry
                    else {
                        val nextNum = entry.sets.size + 1
                        val lastDraft = entry.sets.lastOrNull()
                        val prev = prevSets.getOrNull(nextNum - 1) ?: prevSets.lastOrNull()
                        val prevRef = prev?.let {
                            "${Formatters.formatWeightNumber(it.weightKg, unit)}${unit.symbol} × ${it.reps}"
                        }
                        val newSet = ActiveSetDraft(
                            localId = nextLocalSetId++,
                            setNumber = nextNum,
                            weightInput = lastDraft?.weightInput ?: "",
                            repsInput = lastDraft?.repsInput ?: "10",
                            tag = SetTag.WORKING,
                            previousReference = prevRef
                        )
                        entry.copy(sets = entry.sets + newSet)
                    }
                }
            )
        }
    }

    fun removeSetFromExercise(exerciseId: Long, localSetId: Long) {
        _activeWorkout.update { state ->
            state.copy(
                entries = state.entries.map { entry ->
                    if (entry.exercise.id != exerciseId) entry
                    else {
                        val remaining = entry.sets.filterNot { it.localId == localSetId }
                            .mapIndexed { idx, s -> s.copy(setNumber = idx + 1) }
                        entry.copy(sets = remaining)
                    }
                }
            )
        }
    }

    fun updateSetInputs(
        exerciseId: Long,
        localSetId: Long,
        weightInput: String? = null,
        repsInput: String? = null,
        rpe: Float? = null,
        clearRpe: Boolean = false,
        rir: Int? = null,
        clearRir: Boolean = false
    ) {
        _activeWorkout.update { state ->
            state.copy(
                entries = state.entries.map { entry ->
                    if (entry.exercise.id != exerciseId) entry
                    else entry.copy(
                        sets = entry.sets.map { s ->
                            if (s.localId != localSetId) s
                            else s.copy(
                                weightInput = weightInput ?: s.weightInput,
                                repsInput = repsInput ?: s.repsInput,
                                rpe = if (clearRpe) null else (rpe ?: s.rpe),
                                rir = if (clearRir) null else (rir ?: s.rir)
                            )
                        }
                    )
                }
            )
        }
    }

    fun cycleSetTag(exerciseId: Long, localSetId: Long) {
        _activeWorkout.update { state ->
            state.copy(
                entries = state.entries.map { entry ->
                    if (entry.exercise.id != exerciseId) entry
                    else entry.copy(
                        sets = entry.sets.map { s ->
                            if (s.localId != localSetId) s else s.copy(tag = s.tag.next())
                        }
                    )
                }
            )
        }
    }

    fun toggleSetCompleted(exerciseId: Long, localSetId: Long) {
        val settings = dataState.value.settings
        val historicalBest1Rm = dataState.value.sets
            .filter { it.exerciseId == exerciseId && it.tag != SetTag.WARM_UP.name }
            .maxOfOrNull { it.estimated1RmKg() } ?: 0.0

        var justCompleted = false
        var hitNewPr = false
        var completedExerciseName = ""

        _activeWorkout.update { state ->
            state.copy(
                entries = state.entries.map { entry ->
                    if (entry.exercise.id != exerciseId) entry
                    else {
                        completedExerciseName = entry.exercise.name
                        val currentSessionBest = entry.sets
                            .filter { it.isCompleted && it.localId != localSetId && it.tag != SetTag.WARM_UP }
                            .maxOfOrNull { draft ->
                                val w = settings.weightUnit.toKg(draft.weightInput.toDoubleOrNull() ?: 0.0)
                                val r = draft.repsInput.toIntOrNull() ?: 0
                                if (w > 0 && r > 0) if (r == 1) w else w * (1.0 + r / 30.0) else 0.0
                            } ?: 0.0
                        val bestToBeat = maxOf(historicalBest1Rm, currentSessionBest)

                        entry.copy(
                            sets = entry.sets.map { s ->
                                if (s.localId != localSetId) s
                                else {
                                    val newCompleted = !s.isCompleted
                                    val wDisplay = s.weightInput.toDoubleOrNull() ?: 0.0
                                    val wKg = settings.weightUnit.toKg(wDisplay)
                                    val reps = s.repsInput.toIntOrNull() ?: 0
                                    val est1Rm = if (wKg > 0 && reps > 0) {
                                        if (reps == 1) wKg else wKg * (1.0 + reps / 30.0)
                                    } else 0.0
                                    val isPr = newCompleted && s.tag != SetTag.WARM_UP && est1Rm > 0.0 && est1Rm > bestToBeat
                                    if (newCompleted) {
                                        justCompleted = true
                                        if (isPr) hitNewPr = true
                                    }
                                    s.copy(isCompleted = newCompleted, isPersonalRecord = isPr)
                                }
                            }
                        )
                    }
                }
            )
        }

        if (justCompleted) {
            if (hitNewPr) {
                feedback.playPrCelebration(settings.timerSoundEnabled, settings.timerHapticsEnabled)
                postMessage("NEW PR on $completedExerciseName!")
            }
            startRestTimer(settings.defaultRestSeconds, "Rest • $completedExerciseName")
        }
    }

    fun finishActiveWorkout() {
        val current = _activeWorkout.value
        if (!current.isActive) return
        val settings = dataState.value.settings
        val endTime = System.currentTimeMillis()
        val durationSec = current.elapsedSeconds.coerceAtLeast(1L)

        val completedEntities = mutableListOf<WorkoutSetEntity>()
        val musclesWorked = linkedSetOf<MuscleGroup>()
        var totalVolumeKg = 0.0
        var prCount = 0
        var bestSetText: String? = null
        var bestSet1Rm = 0.0

        current.entries.forEach { entry ->
            val doneSets = entry.sets.filter { it.isCompleted }
            if (doneSets.isNotEmpty()) {
                musclesWorked.add(entry.exercise.primaryMuscleGroup())
                musclesWorked.addAll(entry.exercise.secondaryMuscleGroups())
            }
            doneSets.forEachIndexed { idx, s ->
                val weightKg = settings.weightUnit.toKg(s.weightInput.toDoubleOrNull() ?: 0.0)
                val reps = s.repsInput.toIntOrNull() ?: 0
                val volume = (weightKg * reps).coerceAtLeast(0.0)
                totalVolumeKg += volume
                if (s.isPersonalRecord) prCount++
                val entity = WorkoutSetEntity(
                    sessionId = 0L,
                    exerciseId = entry.exercise.id,
                    setNumber = idx + 1,
                    weightKg = weightKg,
                    reps = reps,
                    rpe = s.rpe,
                    rir = s.rir,
                    tag = s.tag.name,
                    isPersonalRecord = s.isPersonalRecord,
                    completedAtMillis = endTime
                )
                val est1Rm = entity.estimated1RmKg()
                if (est1Rm > bestSet1Rm) {
                    bestSet1Rm = est1Rm
                    bestSetText = "${entry.exercise.name}: ${Formatters.formatWeight(weightKg, settings.weightUnit)} × $reps"
                }
                completedEntities.add(entity)
            }
        }

        if (completedEntities.isEmpty()) {
            discardActiveWorkout()
            postMessage("Session discarded (no completed sets)")
            return
        }

        // Strength training kcal estimate (~5.5 kcal/min + volume factor)
        val estimatedCalories = ((durationSec / 60.0) * 5.5 + (totalVolumeKg / 120.0)).roundToInt().coerceAtLeast(15)

        val sessionEntity = WorkoutSessionEntity(
            name = current.sessionName.ifBlank { "VRfit Strength Session" },
            startTimeMillis = current.startTimeMillis,
            endTimeMillis = endTime,
            durationSeconds = durationSec,
            totalVolumeKg = totalVolumeKg,
            totalSetsCompleted = completedEntities.size,
            estimatedCalories = estimatedCalories,
            prCount = prCount
        )

        stopwatchJob?.cancel()
        stopRestTimer()
        _activeWorkout.value = ActiveWorkoutState()

        viewModelScope.launch {
            val saved = repository.saveCompletedWorkout(
                session = sessionEntity,
                completedSets = completedEntities,
                autoExportHealthConnect = settings.healthConnectAutoExport
            )
            _completedSummary.value = CompletedWorkoutSummary(
                session = saved,
                musclesWorked = musclesWorked.toList(),
                exerciseCount = current.entries.count { e -> e.sets.any { it.isCompleted } },
                bestSetHighlight = bestSetText
            )
        }
    }

    fun discardActiveWorkout() {
        stopwatchJob?.cancel()
        stopRestTimer()
        _activeWorkout.value = ActiveWorkoutState()
    }

    fun dismissCompletedSummary() {
        _completedSummary.value = null
    }

    private fun startStopwatchLoop() {
        stopwatchJob?.cancel()
        stopwatchJob = viewModelScope.launch {
            while (_activeWorkout.value.isActive) {
                delay(1000L)
                _activeWorkout.update { state ->
                    if (!state.isActive) state
                    else {
                        val elapsed = ((System.currentTimeMillis() - state.startTimeMillis) / 1000L).coerceAtLeast(0L)
                        state.copy(elapsedSeconds = elapsed)
                    }
                }
            }
        }
    }

    // --- AUTO-REST COUNTDOWN TIMER ---

    fun startRestTimer(seconds: Int, label: String = "Rest Timer") {
        val safeSec = seconds.coerceAtLeast(5)
        restTimerJob?.cancel()
        _restTimer.value = RestTimerState(
            isActive = true,
            remainingSeconds = safeSec,
            totalSeconds = safeSec,
            label = label
        )
        restTimerJob = viewModelScope.launch {
            while (_restTimer.value.isActive && _restTimer.value.remainingSeconds > 0) {
                delay(1000L)
                val next = _restTimer.value.remainingSeconds - 1
                if (next <= 0) {
                    _restTimer.value = RestTimerState(isActive = false)
                    val s = dataState.value.settings
                    feedback.playTimerComplete(s.timerSoundEnabled, s.timerHapticsEnabled)
                    postMessage("Rest complete — next set!")
                    break
                } else {
                    _restTimer.update { it.copy(remainingSeconds = next) }
                }
            }
        }
    }

    fun adjustRestTimer(deltaSeconds: Int) {
        _restTimer.update { state ->
            if (!state.isActive) return@update state
            val updated = (state.remainingSeconds + deltaSeconds).coerceIn(5, 600)
            val newTotal = maxOf(state.totalSeconds, updated)
            state.copy(remainingSeconds = updated, totalSeconds = newTotal)
        }
    }

    fun stopRestTimer() {
        restTimerJob?.cancel()
        _restTimer.value = RestTimerState(isActive = false)
    }

    // --- INTERVAL / EMOM / TABATA / TIMED HOLD TIMER ---

    fun configureIntervalMode(mode: IntervalTimerMode) {
        intervalTimerJob?.cancel()
        _intervalTimer.value = IntervalTimerState(
            mode = mode,
            workSeconds = mode.defaultWorkSec,
            restSeconds = mode.defaultRestSec,
            totalRounds = mode.defaultRounds,
            currentRound = 1,
            isWorkPhase = true,
            remainingSeconds = mode.defaultWorkSec,
            isRunning = false,
            isFinished = false
        )
    }

    fun updateIntervalCustomConfig(workSec: Int, restSec: Int, rounds: Int) {
        intervalTimerJob?.cancel()
        val w = workSec.coerceIn(5, 600)
        val r = restSec.coerceIn(0, 300)
        val rnd = rounds.coerceIn(1, 30)
        _intervalTimer.update {
            it.copy(
                workSeconds = w,
                restSeconds = r,
                totalRounds = rnd,
                currentRound = 1,
                isWorkPhase = true,
                remainingSeconds = w,
                isRunning = false,
                isFinished = false
            )
        }
    }

    fun toggleIntervalTimerRunning() {
        val current = _intervalTimer.value
        if (current.isRunning) {
            intervalTimerJob?.cancel()
            _intervalTimer.update { it.copy(isRunning = false) }
            return
        }
        if (current.isFinished) {
            resetIntervalTimer()
        }
        _intervalTimer.update { it.copy(isRunning = true, isFinished = false) }
        intervalTimerJob?.cancel()
        intervalTimerJob = viewModelScope.launch {
            while (_intervalTimer.value.isRunning) {
                delay(1000L)
                val state = _intervalTimer.value
                if (!state.isRunning) break
                val settings = dataState.value.settings
                if (state.remainingSeconds > 1) {
                    _intervalTimer.update { it.copy(remainingSeconds = it.remainingSeconds - 1) }
                } else {
                    // Transition phase
                    if (state.isWorkPhase) {
                        if (state.currentRound >= state.totalRounds && state.restSeconds == 0) {
                            feedback.playTimerComplete(settings.timerSoundEnabled, settings.timerHapticsEnabled)
                            _intervalTimer.update { it.copy(remainingSeconds = 0, isRunning = false, isFinished = true) }
                            break
                        } else if (state.restSeconds > 0) {
                            feedback.playPhaseSwitch(settings.timerSoundEnabled, settings.timerHapticsEnabled)
                            _intervalTimer.update {
                                it.copy(isWorkPhase = false, remainingSeconds = it.restSeconds)
                            }
                        } else {
                            feedback.playPhaseSwitch(settings.timerSoundEnabled, settings.timerHapticsEnabled)
                            _intervalTimer.update {
                                it.copy(
                                    currentRound = it.currentRound + 1,
                                    isWorkPhase = true,
                                    remainingSeconds = it.workSeconds
                                )
                            }
                        }
                    } else {
                        if (state.currentRound >= state.totalRounds) {
                            feedback.playTimerComplete(settings.timerSoundEnabled, settings.timerHapticsEnabled)
                            _intervalTimer.update { it.copy(remainingSeconds = 0, isRunning = false, isFinished = true) }
                            break
                        } else {
                            feedback.playPhaseSwitch(settings.timerSoundEnabled, settings.timerHapticsEnabled)
                            _intervalTimer.update {
                                it.copy(
                                    currentRound = it.currentRound + 1,
                                    isWorkPhase = true,
                                    remainingSeconds = it.workSeconds
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    fun resetIntervalTimer() {
        intervalTimerJob?.cancel()
        _intervalTimer.update {
            it.copy(
                currentRound = 1,
                isWorkPhase = true,
                remainingSeconds = it.workSeconds,
                isRunning = false,
                isFinished = false
            )
        }
    }

    // --- PRECISION ACTIVITY STOPWATCH (Planks, Dead Hangs, Isometric Holds) ---

    fun linkExerciseToStopwatch(exercise: ExerciseEntity?) {
        _stopwatch.update { it.copy(linkedExercise = exercise) }
    }

    fun toggleActivityStopwatchRunning() {
        val current = _stopwatch.value
        if (current.isRunning) {
            activityStopwatchJob?.cancel()
            _stopwatch.update { it.copy(isRunning = false) }
            return
        }
        val startWall = System.currentTimeMillis()
        activityStopwatchBaseMillis = current.elapsedMillis
        _stopwatch.update { it.copy(isRunning = true) }
        activityStopwatchJob?.cancel()
        activityStopwatchJob = viewModelScope.launch {
            while (_stopwatch.value.isRunning) {
                delay(100L)
                val elapsed = activityStopwatchBaseMillis + (System.currentTimeMillis() - startWall)
                _stopwatch.update { it.copy(elapsedMillis = elapsed) }
            }
        }
    }

    fun recordStopwatchLap() {
        val current = _stopwatch.value
        if (current.elapsedMillis <= 0L) return
        val prevTotal = current.laps.firstOrNull()?.totalMillis ?: 0L
        val split = (current.elapsedMillis - prevTotal).coerceAtLeast(0L)
        val lap = StopwatchLap(
            lapNumber = current.laps.size + 1,
            totalMillis = current.elapsedMillis,
            splitMillis = split
        )
        val settings = dataState.value.settings
        feedback.playPhaseSwitch(settings.timerSoundEnabled, settings.timerHapticsEnabled)
        _stopwatch.update { it.copy(laps = listOf(lap) + it.laps) }
    }

    fun resetActivityStopwatch() {
        activityStopwatchJob?.cancel()
        activityStopwatchBaseMillis = 0L
        _stopwatch.update {
            it.copy(elapsedMillis = 0L, isRunning = false, laps = emptyList())
        }
    }

    fun logStopwatchHoldToWorkout(preferredExercise: ExerciseEntity? = null) {
        val state = _stopwatch.value
        val heldSeconds = (state.elapsedMillis / 1000L).toInt().coerceAtLeast(1)
        val targetExercise = preferredExercise
            ?: state.linkedExercise
            ?: dataState.value.exercises.firstOrNull { it.name.contains("Plank", ignoreCase = true) }
            ?: dataState.value.exercises.firstOrNull()
            ?: return

        if (state.isRunning) {
            toggleActivityStopwatchRunning()
        }

        if (!_activeWorkout.value.isActive) {
            startEmptyWorkout("${targetExercise.primaryMuscleGroup().displayName} Hold Session")
        }

        val currentEntries = _activeWorkout.value.entries
        val existingEntry = currentEntries.firstOrNull { it.exercise.id == targetExercise.id }
        val newDraft = ActiveSetDraft(
            localId = nextLocalSetId++,
            setNumber = (existingEntry?.sets?.size ?: 0) + 1,
            weightInput = "0",
            repsInput = heldSeconds.toString(),
            tag = SetTag.WORKING,
            isCompleted = true,
            isPersonalRecord = false,
            previousReference = "Hold: ${heldSeconds}s"
        )

        _activeWorkout.update { workout ->
            if (existingEntry == null) {
                workout.copy(
                    entries = workout.entries + ActiveExerciseEntry(
                        exercise = targetExercise,
                        sets = listOf(newDraft)
                    )
                )
            } else {
                workout.copy(
                    entries = workout.entries.map { entry ->
                        if (entry.exercise.id != targetExercise.id) entry
                        else entry.copy(sets = entry.sets + newDraft)
                    }
                )
            }
        }

        val settings = dataState.value.settings
        feedback.playTimerComplete(settings.timerSoundEnabled, settings.timerHapticsEnabled)
        postMessage("Logged ${heldSeconds}s hold for ${targetExercise.name}")
    }

    // --- BODY METRICS ---

    fun logBodyMetric(
        weightInput: Double,
        bodyFatPercent: Double?,
        chestCm: Double?,
        waistCm: Double?,
        armsCm: Double?,
        thighsCm: Double?,
        notes: String
    ) {
        val settings = dataState.value.settings
        val weightKg = settings.weightUnit.toKg(weightInput)
        if (weightKg <= 0.0) return
        viewModelScope.launch {
            val exported = repository.logBodyMetric(
                weightKg = weightKg,
                bodyFatPercent = bodyFatPercent,
                chestCm = chestCm,
                waistCm = waistCm,
                armsCm = armsCm,
                thighsCm = thighsCm,
                notes = notes,
                autoExportHealthConnect = settings.healthConnectAutoExport
            )
            postMessage(
                if (exported) "Body metric logged & synced to Health Connect"
                else "Body metric logged offline"
            )
        }
    }

    fun deleteBodyMetric(id: Long) {
        viewModelScope.launch { repository.deleteBodyMetric(id) }
    }

    // --- GOOGLE HEALTH CONNECT ---

    fun refreshHealthConnectStatus() {
        viewModelScope.launch {
            val availability = healthConnectManager.checkAvailability()
            val granted = healthConnectManager.getGrantedPermissions()
            val allGranted = healthConnectManager.requiredPermissions.all { it in granted }
            val recovery = if (granted.isNotEmpty()) {
                healthConnectManager.readRecoveryContext()
            } else {
                _healthStatus.value.recovery.copy(
                    statusMessage = when (availability) {
                        com.example.data.health.HealthConnectAvailability.AVAILABLE ->
                            "Grant Health Connect permissions to load Steps, Sleep & RHR"
                        com.example.data.health.HealthConnectAvailability.UPDATE_REQUIRED ->
                            "Health Connect app update required"
                        com.example.data.health.HealthConnectAvailability.UNAVAILABLE ->
                            "Health Connect unavailable on this device"
                    }
                )
            }
            _healthStatus.value = HealthConnectStatus(
                availability = availability,
                grantedPermissions = granted,
                allRequiredGranted = allGranted,
                recovery = recovery
            )
        }
    }

    fun onHealthPermissionsResult(granted: Set<String>) {
        viewModelScope.launch {
            refreshHealthConnectStatus()
            if (granted.isNotEmpty()) {
                postMessage("Health Connect linked (${granted.size} permissions active)")
            } else {
                postMessage("Health Connect permissions not granted")
            }
        }
    }

    // --- ANALYTICS COMPUTATION ---

    private fun latestSessionSetsByExercise(): Map<Long, List<WorkoutSetEntity>> {
        val allSets = dataState.value.sets
        return allSets
            .groupBy { it.exerciseId }
            .mapValues { (_, list) ->
                val latestSessionId = list.maxByOrNull { it.completedAtMillis }?.sessionId
                list.filter { it.sessionId == latestSessionId }.sortedBy { it.setNumber }
            }
    }

    private fun buildDerivedState(
        settings: UserSettings,
        exercises: List<ExerciseEntity>,
        routines: List<RoutineEntity>,
        routineItems: List<RoutineExerciseEntity>,
        sessions: List<WorkoutSessionEntity>,
        sets: List<WorkoutSetEntity>,
        metrics: List<BodyMetricEntity>
    ): VRfitDataState {
        val exerciseById = exercises.associateBy { it.id }

        val joinedRoutines = routines.map { r ->
            val items = routineItems
                .filter { it.routineId == r.id }
                .sortedBy { it.orderIndex }
                .mapNotNull { re -> exerciseById[re.exerciseId]?.let { re to it } }
            RoutineWithExercises(r, items)
        }

        // 7-day muscle volume intensity for Interactive Muscle Map
        val sevenDaysAgo = System.currentTimeMillis() - 7L * 24L * 60L * 60L * 1000L
        val rawScores = mutableMapOf<MuscleGroup, Double>()
        val weeklySets = mutableMapOf<MuscleGroup, Int>()
        sets.filter { it.completedAtMillis >= sevenDaysAgo && it.tag != SetTag.WARM_UP.name }.forEach { s ->
            val ex = exerciseById[s.exerciseId] ?: return@forEach
            val baseVol = (s.weightKg * s.reps).coerceAtLeast(s.reps * 15.0)
            val primary = ex.primaryMuscleGroup()
            rawScores[primary] = (rawScores[primary] ?: 0.0) + baseVol
            weeklySets[primary] = (weeklySets[primary] ?: 0) + 1
            ex.secondaryMuscleGroups().forEach { sec ->
                rawScores[sec] = (rawScores[sec] ?: 0.0) + baseVol * 0.4
            }
        }
        val maxScore = rawScores.values.maxOrNull()?.takeIf { it > 0.0 } ?: 1.0
        val normalizedIntensity = MuscleGroup.entries.associateWith { m ->
            val score = rawScores[m] ?: 0.0
            if (score <= 0.0) 0f else (score / maxScore).toFloat().coerceIn(0.2f, 1f)
        }

        // Daily heatmap volume
        val dailyVolume = mutableMapOf<LocalDate, Double>()
        sessions.forEach { session ->
            val day = Formatters.millisToLocalDate(session.startTimeMillis)
            dailyVolume[day] = (dailyVolume[day] ?: 0.0) + session.totalVolumeKg.coerceAtLeast(100.0)
        }

        // Streak calculation (consecutive days ending today or yesterday)
        var streak = 0
        var cursor = LocalDate.now()
        if (!dailyVolume.containsKey(cursor) && dailyVolume.containsKey(cursor.minusDays(1))) {
            cursor = cursor.minusDays(1)
        }
        while (dailyVolume.containsKey(cursor)) {
            streak++
            cursor = cursor.minusDays(1)
        }

        // Estimated 1RM progression series & PRs per exercise
        val workingSets = sets.filter { it.tag != SetTag.WARM_UP.name && it.weightKg > 0 && it.reps > 0 }
        val byExercise = workingSets.groupBy { it.exerciseId }
        val prList = mutableListOf<ExercisePrRecord>()
        val seriesMap = mutableMapOf<Long, List<OneRmDataPoint>>()

        byExercise.forEach { (exId, exSets) ->
            val ex = exerciseById[exId] ?: return@forEach
            val best = exSets.maxByOrNull { it.estimated1RmKg() } ?: return@forEach
            prList.add(
                ExercisePrRecord(
                    exercise = ex,
                    best1RmKg = best.estimated1RmKg(),
                    bestWeightKg = best.weightKg,
                    bestReps = best.reps,
                    achievedAtMillis = best.completedAtMillis
                )
            )
            val points = exSets
                .groupBy { it.sessionId }
                .values
                .mapNotNull { sessionSets ->
                    val top = sessionSets.maxByOrNull { it.estimated1RmKg() } ?: return@mapNotNull null
                    OneRmDataPoint(
                        dateMillis = top.completedAtMillis,
                        estimated1RmKg = top.estimated1RmKg(),
                        bestWeightKg = top.weightKg,
                        bestReps = top.reps
                    )
                }
                .sortedBy { it.dateMillis }
            if (points.isNotEmpty()) {
                seriesMap[exId] = points
            }
        }

        return VRfitDataState(
            settings = settings,
            exercises = exercises,
            routines = joinedRoutines,
            sessions = sessions,
            sets = sets,
            bodyMetrics = metrics,
            muscleVolumeIntensity = normalizedIntensity,
            muscleWeeklySets = weeklySets,
            dailyHeatmapVolumeKg = dailyVolume,
            personalRecords = prList.sortedByDescending { it.best1RmKg },
            oneRmSeriesByExercise = seriesMap,
            currentStreakDays = streak
        )
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
