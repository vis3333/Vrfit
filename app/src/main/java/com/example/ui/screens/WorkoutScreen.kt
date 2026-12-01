package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.local.ExerciseEntity
import com.example.data.model.EquipmentType
import com.example.data.model.MuscleGroup
import com.example.data.model.SetTag
import com.example.data.model.WeightUnit
import com.example.ui.components.ExerciseTechniqueDialog
import com.example.ui.components.ExerciseThumbnailPreview
import com.example.ui.components.InteractiveMuscleMapCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.VRfitCard
import com.example.ui.theme.DropSetPurple
import com.example.ui.theme.FailureRed
import com.example.ui.theme.LocalVRfitExtras
import com.example.ui.theme.PRGold
import com.example.ui.theme.WarmUpBlue
import com.example.ui.viewmodel.ActiveExerciseEntry
import com.example.ui.viewmodel.ActiveSetDraft
import com.example.ui.viewmodel.ActiveWorkoutState
import com.example.ui.viewmodel.VRfitDataState

@Composable
fun WorkoutScreen(
    dataState: VRfitDataState,
    activeWorkout: ActiveWorkoutState,
    onStartEmptyWorkout: () -> Unit,
    onFinishWorkout: () -> Unit,
    onDiscardWorkout: () -> Unit,
    onUpdateSessionName: (String) -> Unit,
    onAddExerciseToSession: (ExerciseEntity) -> Unit,
    onRemoveExerciseFromSession: (Long) -> Unit,
    onAddSet: (Long) -> Unit,
    onRemoveSet: (Long, Long) -> Unit,
    onUpdateSetInputs: (Long, Long, String?, String?, Float?, Boolean, Int?, Boolean) -> Unit,
    onCycleSetTag: (Long, Long) -> Unit,
    onToggleSetCompleted: (Long, Long) -> Unit,
    onCreateCustomExercise: (String, MuscleGroup, List<MuscleGroup>, EquipmentType, String) -> Unit,
    onDeleteCustomExercise: (Long) -> Unit,
    onOpenIntervalTimer: () -> Unit,
    onOpenStopwatchForExercise: (ExerciseEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedMuscle by remember { mutableStateOf<MuscleGroup?>(null) }
    var selectedEquipment by remember { mutableStateOf<EquipmentType?>(null) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var showMuscleMap by rememberSaveable { mutableStateOf(true) }
    var showCreateExerciseDialog by remember { mutableStateOf(false) }
    var guideExercise by remember { mutableStateOf<ExerciseEntity?>(null) }

    val filteredExercises = remember(dataState.exercises, selectedMuscle, selectedEquipment, searchQuery) {
        dataState.exercises.filter { ex ->
            val matchesMuscle = selectedMuscle == null ||
                ex.primaryMuscleGroup() == selectedMuscle ||
                selectedMuscle in ex.secondaryMuscleGroups()
            val matchesEquip = selectedEquipment == null || ex.equipmentType() == selectedEquipment
            val q = searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                ex.name.contains(q, ignoreCase = true) ||
                ex.primaryMuscleGroup().displayName.contains(q, ignoreCase = true) ||
                ex.equipmentType().displayName.contains(q, ignoreCase = true)
            matchesMuscle && matchesEquip && matchesQuery
        }
    }

    val weightUnit = dataState.settings.weightUnit

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Quick Action Command Strip
        item(key = "quick_actions") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!activeWorkout.isActive) {
                    Button(
                        onClick = onStartEmptyWorkout,
                        modifier = Modifier
                            .weight(1.3f)
                            .height(48.dp)
                            .testTag("start_workout_btn")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Start Workout")
                    }
                } else {
                    Button(
                        onClick = onFinishWorkout,
                        modifier = Modifier
                            .weight(1.2f)
                            .height(48.dp)
                            .testTag("finish_workout_btn")
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Finish")
                    }
                    OutlinedButton(
                        onClick = onDiscardWorkout,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("discard_workout_btn")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Discard session", modifier = Modifier.size(18.dp))
                    }
                }

                OutlinedButton(
                    onClick = onOpenIntervalTimer,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("open_interval_timer_btn")
                ) {
                    Icon(Icons.Default.Timer, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Timers", maxLines = 1)
                }

                Surface(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(MaterialTheme.shapes.small)
                        .clickable { showMuscleMap = !showMuscleMap }
                        .testTag("toggle_muscle_map_btn"),
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (showMuscleMap) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                            contentDescription = "Toggle muscle map",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Interactive Front/Back Anatomy Muscle Map
        if (showMuscleMap) {
            item(key = "muscle_map") {
                InteractiveMuscleMapCard(
                    selectedMuscle = selectedMuscle,
                    muscleIntensity = dataState.muscleVolumeIntensity,
                    weeklySetsByMuscle = dataState.muscleWeeklySets,
                    onMuscleTapped = { selectedMuscle = it }
                )
            }
        }

        // Active Workout Session Section
        if (activeWorkout.isActive) {
            item(key = "active_header") {
                VRfitCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "ACTIVE SESSION",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            val completedSets = activeWorkout.entries.sumOf { e -> e.sets.count { it.isCompleted } }
                            Text(
                                text = "${activeWorkout.entries.size} exercises • $completedSets sets done",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        BasicTextField(
                            value = activeWorkout.sessionName,
                            onValueChange = onUpdateSessionName,
                            textStyle = MaterialTheme.typography.headlineSmall.copy(
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("active_session_name_input")
                        )
                        if (activeWorkout.entries.isEmpty()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Tap + Log on any exercise below to start logging sets.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            items(
                items = activeWorkout.entries,
                key = { "active_ex_${it.exercise.id}" }
            ) { entry ->
                ActiveExerciseLogCard(
                    entry = entry,
                    weightUnit = weightUnit,
                    onOpenGuide = { guideExercise = entry.exercise },
                    onAddSet = { onAddSet(entry.exercise.id) },
                    onRemoveSet = { setId -> onRemoveSet(entry.exercise.id, setId) },
                    onRemoveExercise = { onRemoveExerciseFromSession(entry.exercise.id) },
                    onUpdateSetInputs = { setId, w, r, rpe, clearRpe, rir, clearRir ->
                        onUpdateSetInputs(entry.exercise.id, setId, w, r, rpe, clearRpe, rir, clearRir)
                    },
                    onCycleTag = { setId -> onCycleSetTag(entry.exercise.id, setId) },
                    onToggleComplete = { setId -> onToggleSetCompleted(entry.exercise.id, setId) }
                )
            }
        }

        // Exercise Library Header & Search/Filter
        item(key = "library_controls") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Exercise Library",
                    subtitle = "${filteredExercises.size} of ${dataState.exercises.size} strength movements",
                    trailing = {
                        OutlinedButton(
                            onClick = { showCreateExerciseDialog = true },
                            modifier = Modifier.testTag("open_custom_exercise_btn"),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Custom", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                )

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search exercises, muscles, equipment...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("exercise_search_input")
                )

                // Equipment filter chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedEquipment == null,
                        onClick = { selectedEquipment = null },
                        label = { Text("All Gear") },
                        modifier = Modifier.testTag("equip_filter_all")
                    )
                    EquipmentType.entries.forEach { eq ->
                        FilterChip(
                            selected = selectedEquipment == eq,
                            onClick = { selectedEquipment = if (selectedEquipment == eq) null else eq },
                            label = { Text(eq.displayName) },
                            modifier = Modifier.testTag("equip_filter_${eq.name.lowercase()}")
                        )
                    }
                }
            }
        }

        // Filtered Exercise Library Items
        items(
            items = filteredExercises,
            key = { "lib_ex_${it.id}" }
        ) { exercise ->
            val isInSession = activeWorkout.entries.any { it.exercise.id == exercise.id }
            ExerciseLibraryRowCard(
                exercise = exercise,
                isInActiveSession = isInSession,
                onOpenGuide = { guideExercise = exercise },
                onLogClick = { onAddExerciseToSession(exercise) },
                onDeleteCustom = if (exercise.isCustom) {
                    { onDeleteCustomExercise(exercise.id) }
                } else null
            )
        }

        item(key = "bottom_spacer") {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    guideExercise?.let { ex ->
        val isInSession = activeWorkout.entries.any { it.exercise.id == ex.id }
        ExerciseTechniqueDialog(
            exercise = ex,
            isInActiveSession = isInSession,
            onAddToWorkout = { onAddExerciseToSession(ex) },
            onStartStopwatchForExercise = { onOpenStopwatchForExercise(ex) },
            onDismiss = { guideExercise = null }
        )
    }

    if (showCreateExerciseDialog) {
        CreateCustomExerciseDialog(
            initialMuscle = selectedMuscle ?: MuscleGroup.CHEST,
            onDismiss = { showCreateExerciseDialog = false },
            onSave = { name, primary, secondary, equip, notes ->
                onCreateCustomExercise(name, primary, secondary, equip, notes)
                showCreateExerciseDialog = false
            }
        )
    }
}

@Composable
private fun ActiveExerciseLogCard(
    entry: ActiveExerciseEntry,
    weightUnit: WeightUnit,
    onOpenGuide: () -> Unit,
    onAddSet: () -> Unit,
    onRemoveSet: (Long) -> Unit,
    onRemoveExercise: () -> Unit,
    onUpdateSetInputs: (Long, String?, String?, Float?, Boolean, Int?, Boolean) -> Unit,
    onCycleTag: (Long) -> Unit,
    onToggleComplete: (Long) -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    var rpePickerSetId by remember { mutableStateOf<Long?>(null) }

    VRfitCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onOpenGuide),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ExerciseThumbnailPreview(
                        exercise = entry.exercise,
                        onClick = onOpenGuide,
                        size = 44.dp
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = entry.exercise.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = primary
                        )
                        Text(
                            text = "${entry.exercise.primaryMuscleGroup().displayName} • Tap for Form & Anim",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(
                    onClick = onRemoveExercise,
                    modifier = Modifier.testTag("remove_ex_${entry.exercise.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Remove exercise",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Table column headers
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("SET", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(36.dp))
                Text("PREVIOUS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                Text(weightUnit.symbol.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.width(66.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("REPS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.width(54.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("RPE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.width(42.dp))
                Spacer(modifier = Modifier.width(44.dp))
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            entry.sets.forEach { setDraft ->
                ActiveSetRow(
                    set = setDraft,
                    onCycleTag = { onCycleTag(setDraft.localId) },
                    onWeightChange = { onUpdateSetInputs(setDraft.localId, it, null, null, false, null, false) },
                    onRepsChange = { onUpdateSetInputs(setDraft.localId, null, it, null, false, null, false) },
                    onOpenRpePicker = {
                        rpePickerSetId = if (rpePickerSetId == setDraft.localId) null else setDraft.localId
                    },
                    onToggleComplete = { onToggleComplete(setDraft.localId) }
                )

                // Inline expandable RPE / RIR quick selector bar
                AnimatedVisibility(visible = rpePickerSetId == setDraft.localId) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("RPE / RIR:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        listOf(
                            6.5f to 4,
                            7.0f to 3,
                            8.0f to 2,
                            8.5f to 1,
                            9.0f to 1,
                            9.5f to 0,
                            10.0f to 0
                        ).forEach { (rpeVal, rirVal) ->
                            val selected = setDraft.rpe == rpeVal
                            Surface(
                                modifier = Modifier
                                    .clip(MaterialTheme.shapes.extraSmall)
                                    .clickable {
                                        onUpdateSetInputs(setDraft.localId, null, null, rpeVal, false, rirVal, false)
                                        rpePickerSetId = null
                                    },
                                shape = MaterialTheme.shapes.extraSmall,
                                color = if (selected) primary else MaterialTheme.colorScheme.surface
                            ) {
                                Text(
                                    text = "${if (rpeVal % 1f == 0f) rpeVal.toInt() else rpeVal} (RIR $rirVal)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                )
                            }
                        }
                        TextButton(
                            onClick = {
                                onRemoveSet(setDraft.localId)
                                rpePickerSetId = null
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                        ) {
                            Text("Delete Set", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = onAddSet,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .testTag("add_set_btn_${entry.exercise.id}"),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add Set", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun ActiveSetRow(
    set: ActiveSetDraft,
    onCycleTag: () -> Unit,
    onWeightChange: (String) -> Unit,
    onRepsChange: (String) -> Unit,
    onOpenRpePicker: () -> Unit,
    onToggleComplete: () -> Unit
) {
    val extras = LocalVRfitExtras.current
    val primary = MaterialTheme.colorScheme.primary
    val tagColor = when (set.tag) {
        SetTag.WARM_UP -> WarmUpBlue
        SetTag.WORKING -> MaterialTheme.colorScheme.onSurfaceVariant
        SetTag.DROP_SET -> DropSetPurple
        SetTag.FAILURE -> FailureRed
    }
    val rowBg = if (set.isCompleted) primary.copy(alpha = 0.12f) else Color.Transparent

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(rowBg)
            .padding(vertical = 6.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Set Tag / Number badge (tap to cycle W / N / D / F)
        Surface(
            modifier = Modifier
                .size(32.dp)
                .clip(MaterialTheme.shapes.extraSmall)
                .clickable(onClick = onCycleTag)
                .testTag("set_tag_btn_${set.localId}"),
            shape = MaterialTheme.shapes.extraSmall,
            color = tagColor.copy(alpha = 0.18f),
            border = BorderStroke(1.dp, tagColor.copy(alpha = 0.55f))
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = if (set.tag == SetTag.WORKING) "${set.setNumber}" else set.tag.shortCode,
                    style = extras.numericStyle.copy(fontSize = 13.sp),
                    color = tagColor
                )
            }
        }

        Spacer(modifier = Modifier.width(6.dp))

        // Previous session inline reference + PR icon
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = set.previousReference ?: "—",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            if (set.isPersonalRecord) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = "New Personal Record",
                        tint = PRGold,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "PR",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = PRGold
                    )
                }
            }
        }

        // Weight input box
        CompactNumericBox(
            value = set.weightInput,
            placeholder = "0",
            onValueChange = { input ->
                val filtered = input.filter { it.isDigit() || it == '.' }.take(6)
                onWeightChange(filtered)
            },
            modifier = Modifier
                .width(66.dp)
                .testTag("set_weight_input_${set.localId}")
        )

        Spacer(modifier = Modifier.width(6.dp))

        // Reps input box
        CompactNumericBox(
            value = set.repsInput,
            placeholder = "0",
            onValueChange = { input ->
                val filtered = input.filter { it.isDigit() }.take(3)
                onRepsChange(filtered)
            },
            modifier = Modifier
                .width(54.dp)
                .testTag("set_reps_input_${set.localId}")
        )

        Spacer(modifier = Modifier.width(6.dp))

        // RPE / RIR quick chip
        Surface(
            modifier = Modifier
                .width(42.dp)
                .height(34.dp)
                .clip(MaterialTheme.shapes.extraSmall)
                .clickable(onClick = onOpenRpePicker)
                .testTag("set_rpe_btn_${set.localId}"),
            shape = MaterialTheme.shapes.extraSmall,
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = set.rpe?.let { if (it % 1f == 0f) "${it.toInt()}" else "$it" } ?: "—",
                    style = extras.numericStyle.copy(fontSize = 12.sp),
                    color = if (set.rpe != null) primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.width(6.dp))

        // Complete Set Checkmark Button
        Surface(
            modifier = Modifier
                .size(38.dp)
                .clip(MaterialTheme.shapes.small)
                .clickable(onClick = onToggleComplete)
                .testTag("set_complete_btn_${set.localId}"),
            shape = MaterialTheme.shapes.small,
            color = if (set.isCompleted) primary else MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(
                width = 1.dp,
                color = if (set.isCompleted) primary else MaterialTheme.colorScheme.outline
            )
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = if (set.isCompleted) "Set completed" else "Complete set",
                    tint = if (set.isCompleted) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun CompactNumericBox(
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val extras = LocalVRfitExtras.current
    Surface(
        modifier = modifier.height(34.dp),
        shape = MaterialTheme.shapes.extraSmall,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    style = extras.numericStyle.copy(fontSize = 14.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    textAlign = TextAlign.Center
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                textStyle = extras.numericStyle.copy(
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ExerciseLibraryRowCard(
    exercise: ExerciseEntity,
    isInActiveSession: Boolean,
    onOpenGuide: () -> Unit,
    onLogClick: () -> Unit,
    onDeleteCustom: (() -> Unit)?
) {
    val primary = MaterialTheme.colorScheme.primary
    VRfitCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenGuide)
            .testTag("exercise_card_${exercise.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ExerciseThumbnailPreview(
                exercise = exercise,
                onClick = onOpenGuide,
                size = 56.dp
            )

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = exercise.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                    if (exercise.isCustom) {
                        Surface(
                            shape = MaterialTheme.shapes.extraSmall,
                            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "CUSTOM",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                val secondaryText = exercise.secondaryMuscleGroups()
                    .takeIf { it.isNotEmpty() }
                    ?.joinToString(", ") { it.displayName }
                Text(
                    text = buildString {
                        append(exercise.primaryMuscleGroup().displayName)
                        if (!secondaryText.isNullOrBlank()) append(" + $secondaryText")
                        append(" • ${exercise.equipmentType().displayName}")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                Text(
                    text = "Tap for picture, animation & trainer cues",
                    style = MaterialTheme.typography.labelSmall,
                    color = primary.copy(alpha = 0.85f),
                    maxLines = 1
                )
            }

            if (onDeleteCustom != null) {
                IconButton(onClick = onDeleteCustom) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Delete custom exercise",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            Button(
                onClick = onLogClick,
                enabled = !isInActiveSession,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isInActiveSession) MaterialTheme.colorScheme.surfaceVariant else primary
                ),
                modifier = Modifier.testTag("log_exercise_btn_${exercise.id}")
            ) {
                Text(
                    text = if (isInActiveSession) "Added" else "+ Log",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CreateCustomExerciseDialog(
    initialMuscle: MuscleGroup,
    onDismiss: () -> Unit,
    onSave: (String, MuscleGroup, List<MuscleGroup>, EquipmentType, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var primaryMuscle by remember { mutableStateOf(initialMuscle) }
    var secondaryMuscles by remember { mutableStateOf(setOf<MuscleGroup>()) }
    var equipment by remember { mutableStateOf(EquipmentType.BARBELL) }
    var instructions by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        VRfitCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Create Custom Exercise",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Exercise Name") },
                    placeholder = { Text("e.g., Seal Row") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_ex_name_input")
                )

                Text("Primary Muscle", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    MuscleGroup.entries.forEach { m ->
                        FilterChip(
                            selected = primaryMuscle == m,
                            onClick = {
                                primaryMuscle = m
                                secondaryMuscles = secondaryMuscles - m
                            },
                            label = { Text(m.displayName, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                Text("Equipment", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    EquipmentType.entries.forEach { eq ->
                        FilterChip(
                            selected = equipment == eq,
                            onClick = { equipment = eq },
                            label = { Text(eq.displayName, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                OutlinedTextField(
                    value = instructions,
                    onValueChange = { instructions = it },
                    label = { Text("Form Cue (Optional)") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (name.isNotBlank()) {
                                onSave(name, primaryMuscle, secondaryMuscles.toList(), equipment, instructions)
                            }
                        },
                        enabled = name.isNotBlank(),
                        modifier = Modifier.testTag("save_custom_ex_btn")
                    ) {
                        Text("Save Exercise")
                    }
                }
            }
        }
    }
}
