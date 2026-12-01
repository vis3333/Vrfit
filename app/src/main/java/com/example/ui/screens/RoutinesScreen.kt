package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.local.ExerciseEntity
import com.example.ui.components.ExerciseTechniqueDialog
import com.example.ui.components.ExerciseThumbnailPreview
import com.example.ui.components.SectionHeader
import com.example.ui.components.VRfitCard
import com.example.ui.viewmodel.RoutineWithExercises
import com.example.ui.viewmodel.VRfitDataState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RoutinesScreen(
    dataState: VRfitDataState,
    onStartRoutine: (RoutineWithExercises) -> Unit,
    onSaveRoutine: (Long?, String, String, List<Triple<Long, Int, String>>) -> Unit,
    onDeleteRoutine: (Long) -> Unit,
    onOpenStopwatchForExercise: (ExerciseEntity) -> Unit,
    onAddExerciseToSession: (ExerciseEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var editingRoutine by remember { mutableStateOf<RoutineWithExercises?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var guideExercise by remember { mutableStateOf<ExerciseEntity?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "routines_header") {
            SectionHeader(
                title = "Training Routines",
                subtitle = "Offline strength templates ready in one tap",
                trailing = {
                    Button(
                        onClick = {
                            editingRoutine = null
                            showCreateDialog = true
                        },
                        modifier = Modifier.testTag("create_routine_btn"),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("New Routine")
                    }
                }
            )
        }

        if (dataState.routines.isEmpty()) {
            item(key = "empty_routines") {
                VRfitCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .padding(24.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No Routines Yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Build a Push/Pull/Legs split or Upper/Lower template to start sessions faster.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        items(
            items = dataState.routines,
            key = { "routine_${it.routine.id}" }
        ) { routineBundle ->
            val primary = MaterialTheme.colorScheme.primary
            val muscles = routineBundle.items
                .map { it.second.primaryMuscleGroup() }
                .distinct()

            VRfitCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("routine_card_${routineBundle.routine.id}")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = routineBundle.routine.name,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (routineBundle.routine.description.isNotBlank()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = routineBundle.routine.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Row {
                            IconButton(
                                onClick = {
                                    editingRoutine = routineBundle
                                    showCreateDialog = true
                                },
                                modifier = Modifier.testTag("edit_routine_${routineBundle.routine.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit routine",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = { onDeleteRoutine(routineBundle.routine.id) },
                                modifier = Modifier.testTag("delete_routine_${routineBundle.routine.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = "Delete routine",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        muscles.forEach { muscle ->
                            Surface(
                                shape = MaterialTheme.shapes.extraSmall,
                                color = primary.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, primary.copy(alpha = 0.4f))
                            ) {
                                Text(
                                    text = muscle.displayName,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = primary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(modifier = Modifier.height(8.dp))

                    routineBundle.items.forEach { (spec, exercise) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { guideExercise = exercise }
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ExerciseThumbnailPreview(
                                exercise = exercise,
                                onClick = { guideExercise = exercise },
                                size = 36.dp
                            )
                            Text(
                                text = exercise.name,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${spec.targetSets} × ${spec.targetReps}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { onStartRoutine(routineBundle) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .testTag("start_routine_btn_${routineBundle.routine.id}")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Start ${routineBundle.routine.name}")
                    }
                }
            }
        }
    }

    guideExercise?.let { ex ->
        ExerciseTechniqueDialog(
            exercise = ex,
            isInActiveSession = false,
            onAddToWorkout = { onAddExerciseToSession(ex) },
            onStartStopwatchForExercise = { onOpenStopwatchForExercise(ex) },
            onDismiss = { guideExercise = null }
        )
    }

    if (showCreateDialog) {
        RoutineBuilderDialog(
            existing = editingRoutine,
            allExercises = dataState.exercises,
            onDismiss = { showCreateDialog = false },
            onSave = { id, name, desc, selected ->
                onSaveRoutine(id, name, desc, selected)
                showCreateDialog = false
            }
        )
    }
}

private data class DraftRoutineExercise(
    val exercise: ExerciseEntity,
    val sets: Int = 3,
    val reps: String = "8-12"
)

@Composable
private fun RoutineBuilderDialog(
    existing: RoutineWithExercises?,
    allExercises: List<ExerciseEntity>,
    onDismiss: () -> Unit,
    onSave: (Long?, String, String, List<Triple<Long, Int, String>>) -> Unit
) {
    var name by remember { mutableStateOf(existing?.routine?.name ?: "") }
    var description by remember { mutableStateOf(existing?.routine?.description ?: "") }
    var search by remember { mutableStateOf("") }
    val selectedList = remember {
        mutableStateListOf<DraftRoutineExercise>().apply {
            existing?.items?.forEach { (spec, ex) ->
                add(DraftRoutineExercise(ex, spec.targetSets, spec.targetReps))
            }
        }
    }

    val filteredLibrary = remember(allExercises, search) {
        val q = search.trim()
        allExercises.filter { ex ->
            q.isEmpty() || ex.name.contains(q, ignoreCase = true) ||
                ex.primaryMuscleGroup().displayName.contains(q, ignoreCase = true)
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        VRfitCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (existing == null) "Build Routine" else "Edit Routine",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Routine Name") },
                    placeholder = { Text("e.g., Upper Strength A") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("routine_name_input")
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Exercises Selected (${selectedList.size})",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )

                if (selectedList.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        selectedList.forEachIndexed { idx, draft ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = draft.exercise.name,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = {
                                            if (draft.sets > 1) selectedList[idx] = draft.copy(sets = draft.sets - 1)
                                        },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Default.Remove, contentDescription = "Less sets", modifier = Modifier.size(14.dp))
                                    }
                                    Text("${draft.sets} sets", style = MaterialTheme.typography.labelSmall)
                                    IconButton(
                                        onClick = {
                                            if (draft.sets < 10) selectedList[idx] = draft.copy(sets = draft.sets + 1)
                                        },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = "More sets", modifier = Modifier.size(14.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("Filter exercises to toggle...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 180.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(filteredLibrary, key = { "pick_${it.id}" }) { ex ->
                        val isPicked = selectedList.any { it.exercise.id == ex.id }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.small)
                                .clickable {
                                    if (isPicked) {
                                        selectedList.removeAll { it.exercise.id == ex.id }
                                    } else {
                                        selectedList.add(DraftRoutineExercise(ex))
                                    }
                                },
                            shape = MaterialTheme.shapes.small,
                            color = if (isPicked) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ex.name, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                                    Text(
                                        "${ex.primaryMuscleGroup().displayName} • ${ex.equipmentType().displayName}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (isPicked) {
                                    Icon(
                                        Icons.Default.Check,
                                        contentDescription = "Selected",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedButton(
                        onClick = {
                            onSave(
                                existing?.routine?.id,
                                name,
                                description,
                                selectedList.map { Triple(it.exercise.id, it.sets, it.reps) }
                            )
                        },
                        enabled = name.isNotBlank() && selectedList.isNotEmpty(),
                        modifier = Modifier.testTag("save_routine_btn")
                    ) {
                        Text("Save Routine")
                    }
                }
            }
        }
    }
}
