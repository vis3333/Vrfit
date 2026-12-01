package com.example.ui.components

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.ExerciseEntity
import com.example.data.model.IntervalTimerMode
import com.example.data.model.WeightUnit
import com.example.ui.theme.LocalVRfitExtras
import com.example.ui.theme.PRGold
import com.example.ui.viewmodel.CompletedWorkoutSummary
import com.example.ui.viewmodel.IntervalTimerState
import com.example.ui.viewmodel.RestTimerState
import com.example.ui.viewmodel.StopwatchState
import com.example.util.Formatters

@Composable
fun PersistentRestTimerBanner(
    restTimer: RestTimerState,
    onAdjustSeconds: (Int) -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extras = LocalVRfitExtras.current
    val primary = MaterialTheme.colorScheme.primary
    AnimatedVisibility(
        visible = restTimer.isActive,
        enter = expandVertically(),
        exit = shrinkVertically(),
        modifier = modifier
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .testTag("rest_timer_banner"),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.5.dp, primary)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = "Active rest countdown",
                            tint = primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = restTimer.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                            Text(
                                text = Formatters.formatDurationHms(restTimer.remainingSeconds.toLong()),
                                style = extras.numericStyle.copy(fontSize = 20.sp),
                                color = primary
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier
                                .clip(MaterialTheme.shapes.small)
                                .clickable { onAdjustSeconds(-15) }
                                .testTag("rest_minus_15_btn"),
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = "-15s",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                        Surface(
                            modifier = Modifier
                                .clip(MaterialTheme.shapes.small)
                                .clickable { onAdjustSeconds(15) }
                                .testTag("rest_plus_15_btn"),
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = "+15s",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                        IconButton(
                            onClick = onSkip,
                            modifier = Modifier.testTag("rest_skip_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Skip rest timer",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                val progress = if (restTimer.totalSeconds > 0) {
                    restTimer.remainingSeconds.toFloat() / restTimer.totalSeconds.toFloat()
                } else 0f
                LinearProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(MaterialTheme.shapes.extraSmall),
                    color = primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }
        }
    }
}

@Composable
fun PersistentStopwatchBanner(
    stopwatch: StopwatchState,
    onOpenTimer: () -> Unit,
    onToggleRunning: () -> Unit,
    onLogHold: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extras = LocalVRfitExtras.current
    val secondary = MaterialTheme.colorScheme.secondary
    AnimatedVisibility(
        visible = stopwatch.isRunning || stopwatch.elapsedMillis > 0L,
        enter = expandVertically(),
        exit = shrinkVertically(),
        modifier = modifier
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .clip(MaterialTheme.shapes.medium)
                .clickable(onClick = onOpenTimer)
                .testTag("stopwatch_banner"),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.2.dp, secondary.copy(alpha = 0.75f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = "Active stopwatch",
                        tint = secondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = stopwatch.linkedExercise?.name ?: "Hold Stopwatch",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                        Text(
                            text = Formatters.formatStopwatchMillis(stopwatch.elapsedMillis),
                            style = extras.numericStyle.copy(fontSize = 18.sp),
                            color = secondary
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        modifier = Modifier
                            .clip(MaterialTheme.shapes.small)
                            .clickable(onClick = onToggleRunning),
                        shape = MaterialTheme.shapes.small,
                        color = secondary.copy(alpha = 0.16f)
                    ) {
                        Icon(
                            imageVector = if (stopwatch.isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (stopwatch.isRunning) "Pause stopwatch" else "Resume stopwatch",
                            tint = secondary,
                            modifier = Modifier.padding(8.dp).size(18.dp)
                        )
                    }
                    if (stopwatch.elapsedMillis >= 1000L) {
                        Surface(
                            modifier = Modifier
                                .clip(MaterialTheme.shapes.small)
                                .clickable(onClick = onLogHold),
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Text(
                                text = "Log ${(stopwatch.elapsedMillis / 1000L)}s",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TrainingTimerDialog(
    initialTab: Int = 0, // 0 = Stopwatch, 1 = Intervals
    stopwatchState: StopwatchState,
    intervalState: IntervalTimerState,
    timedExercises: List<ExerciseEntity>,
    onToggleStopwatch: () -> Unit,
    onRecordStopwatchLap: () -> Unit,
    onResetStopwatch: () -> Unit,
    onSelectStopwatchExercise: (ExerciseEntity?) -> Unit,
    onLogStopwatchHold: (ExerciseEntity?) -> Unit,
    onSelectIntervalMode: (IntervalTimerMode) -> Unit,
    onUpdateIntervalConfig: (workSec: Int, restSec: Int, rounds: Int) -> Unit,
    onToggleIntervalRunning: () -> Unit,
    onResetInterval: () -> Unit,
    onDismiss: () -> Unit
) {
    var activeTab by rememberSaveable(initialTab) { mutableIntStateOf(initialTab) }
    val primary = MaterialTheme.colorScheme.primary

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        VRfitCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("training_timer_dialog"),
            borderColor = primary.copy(alpha = 0.7f)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "VRfit Training Timer",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close training timer")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Top Mode Switcher: Stopwatch vs Intervals (Tabata / EMOM / Hold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = activeTab == 0,
                        onClick = { activeTab = 0 },
                        label = { Text("Stopwatch (Planks / Holds)") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("timer_tab_stopwatch")
                    )
                    FilterChip(
                        selected = activeTab == 1,
                        onClick = { activeTab = 1 },
                        label = { Text("Tabata / EMOM") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("timer_tab_intervals")
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (activeTab == 0) {
                    StopwatchTimerBody(
                        state = stopwatchState,
                        timedExercises = timedExercises,
                        onToggleRunning = onToggleStopwatch,
                        onRecordLap = onRecordStopwatchLap,
                        onReset = onResetStopwatch,
                        onSelectExercise = onSelectStopwatchExercise,
                        onLogHold = {
                            onLogStopwatchHold(stopwatchState.linkedExercise)
                            onDismiss()
                        }
                    )
                } else {
                    IntervalTimerBody(
                        state = intervalState,
                        onSelectMode = onSelectIntervalMode,
                        onUpdateConfig = onUpdateIntervalConfig,
                        onToggleRunning = onToggleIntervalRunning,
                        onReset = onResetInterval
                    )
                }
            }
        }
    }
}

@Composable
private fun StopwatchTimerBody(
    state: StopwatchState,
    timedExercises: List<ExerciseEntity>,
    onToggleRunning: () -> Unit,
    onRecordLap: () -> Unit,
    onReset: () -> Unit,
    onSelectExercise: (ExerciseEntity?) -> Unit,
    onLogHold: () -> Unit
) {
    val extras = LocalVRfitExtras.current
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Quick link to timed hold exercises (Plank, Dead Hang, Farmer's Walk)
        if (timedExercises.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                timedExercises.forEach { ex ->
                    val selected = state.linkedExercise?.id == ex.id
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectExercise(if (selected) null else ex) },
                        label = { Text(ex.name, style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.testTag("stopwatch_ex_${ex.id}")
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Circular 60-second sweeping stopwatch gauge
        val secInMinute = ((state.elapsedMillis % 60_000L) / 60_000f)
        val sweep = secInMinute * 360f
        val accent = if (state.isRunning) primary else secondary

        Box(
            modifier = Modifier.size(184.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(174.dp)) {
                drawArc(
                    color = trackColor,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = 13f, cap = StrokeCap.Round)
                )
                if (state.elapsedMillis > 0L) {
                    drawArc(
                        color = accent,
                        startAngle = -90f,
                        sweepAngle = sweep.coerceAtLeast(4f),
                        useCenter = false,
                        style = Stroke(width = 13f, cap = StrokeCap.Round)
                    )
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (state.isRunning) "TIMING HOLD" else if (state.elapsedMillis > 0L) "PAUSED" else "READY",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = accent
                )
                Text(
                    text = Formatters.formatStopwatchMillis(state.elapsedMillis),
                    style = extras.numericStyle.copy(fontSize = 32.sp),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.testTag("stopwatch_readout")
                )
                Text(
                    text = state.linkedExercise?.name ?: "Plank / Isometric Hold",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Start / Lap / Reset Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onReset,
                enabled = state.elapsedMillis > 0L,
                modifier = Modifier
                    .weight(0.9f)
                    .testTag("stopwatch_reset_btn"),
                contentPadding = PaddingValues(vertical = 10.dp)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Reset")
            }

            OutlinedButton(
                onClick = onRecordLap,
                enabled = state.isRunning || state.elapsedMillis > 0L,
                modifier = Modifier
                    .weight(0.9f)
                    .testTag("stopwatch_lap_btn"),
                contentPadding = PaddingValues(vertical = 10.dp)
            ) {
                Icon(Icons.Default.Flag, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Lap")
            }

            Button(
                onClick = onToggleRunning,
                modifier = Modifier
                    .weight(1.25f)
                    .testTag("stopwatch_play_pause_btn"),
                contentPadding = PaddingValues(vertical = 10.dp)
            ) {
                Icon(
                    imageVector = if (state.isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (state.isRunning) "Pause" else "Start")
            }
        }

        // Direct "Log Hold to Workout" CTA once >= 1 second has elapsed
        if (state.elapsedMillis >= 1000L) {
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = onLogHold,
                colors = ButtonDefaults.buttonColors(containerColor = secondary),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("stopwatch_log_hold_btn")
            ) {
                Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                val secs = (state.elapsedMillis / 1000L).toInt()
                val targetName = state.linkedExercise?.name ?: "Weighted Plank Hold"
                Text("Log ${secs}s Hold → $targetName", maxLines = 1)
            }
        }

        // Recorded Lap Splits
        if (state.laps.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(6.dp))
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 120.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(state.laps, key = { "lap_${it.lapNumber}" }) { lap ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                MaterialTheme.shapes.extraSmall
                            )
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "LAP ${lap.lapNumber}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = primary
                        )
                        Text(
                            text = "+${Formatters.formatStopwatchMillis(lap.splitMillis)}",
                            style = extras.numericStyle.copy(fontSize = 12.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = Formatters.formatStopwatchMillis(lap.totalMillis),
                            style = extras.numericStyle.copy(fontSize = 13.sp),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun IntervalTimerBody(
    state: IntervalTimerState,
    onSelectMode: (IntervalTimerMode) -> Unit,
    onUpdateConfig: (workSec: Int, restSec: Int, rounds: Int) -> Unit,
    onToggleRunning: () -> Unit,
    onReset: () -> Unit
) {
    val extras = LocalVRfitExtras.current
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val phaseColor = when {
        state.isFinished -> PRGold
        state.isWorkPhase -> primary
        else -> secondary
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Mode selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IntervalTimerMode.entries.forEach { mode ->
                FilterChip(
                    selected = state.mode == mode,
                    onClick = { onSelectMode(mode) },
                    label = {
                        Text(
                            text = mode.displayName,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("interval_mode_${mode.name.lowercase()}")
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        val phaseTotal = (if (state.isWorkPhase) state.workSeconds else state.restSeconds).coerceAtLeast(1)
        val sweep = (state.remainingSeconds.toFloat() / phaseTotal.toFloat()).coerceIn(0f, 1f) * 360f
        val trackColor = MaterialTheme.colorScheme.surfaceVariant

        Box(
            modifier = Modifier.size(176.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(168.dp)) {
                drawArc(
                    color = trackColor,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = 14f, cap = StrokeCap.Round)
                )
                drawArc(
                    color = phaseColor,
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    style = Stroke(width = 14f, cap = StrokeCap.Round)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = when {
                        state.isFinished -> "COMPLETE"
                        state.isWorkPhase -> "WORK"
                        else -> "REST"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = phaseColor
                )
                Text(
                    text = Formatters.formatDurationHms(state.remainingSeconds.toLong()),
                    style = extras.numericStyle.copy(fontSize = 34.sp),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "ROUND ${state.currentRound} / ${state.totalRounds}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TimerStepperCell(
                label = "Work (s)",
                value = state.workSeconds,
                onDec = { onUpdateConfig(state.workSeconds - 5, state.restSeconds, state.totalRounds) },
                onInc = { onUpdateConfig(state.workSeconds + 5, state.restSeconds, state.totalRounds) },
                modifier = Modifier.weight(1f)
            )
            TimerStepperCell(
                label = "Rest (s)",
                value = state.restSeconds,
                onDec = { onUpdateConfig(state.workSeconds, state.restSeconds - 5, state.totalRounds) },
                onInc = { onUpdateConfig(state.workSeconds, state.restSeconds + 5, state.totalRounds) },
                modifier = Modifier.weight(1f)
            )
            TimerStepperCell(
                label = "Rounds",
                value = state.totalRounds,
                onDec = { onUpdateConfig(state.workSeconds, state.restSeconds, state.totalRounds - 1) },
                onInc = { onUpdateConfig(state.workSeconds, state.restSeconds, state.totalRounds + 1) },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onReset,
                modifier = Modifier
                    .weight(1f)
                    .testTag("interval_reset_btn")
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Reset")
            }
            Button(
                onClick = onToggleRunning,
                modifier = Modifier
                    .weight(1.4f)
                    .testTag("interval_play_pause_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = phaseColor)
            ) {
                Icon(
                    imageVector = if (state.isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (state.isRunning) "Pause" else "Start")
            }
        }
    }
}

@Composable
private fun TimerStepperCell(
    label: String,
    value: Int,
    onDec: () -> Unit,
    onInc: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extras = LocalVRfitExtras.current
    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), MaterialTheme.shapes.small)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            IconButton(onClick = onDec, modifier = Modifier.size(30.dp)) {
                Icon(Icons.Default.Remove, contentDescription = "Decrease $label", modifier = Modifier.size(14.dp))
            }
            Text(
                text = value.toString(),
                style = extras.numericStyle.copy(fontSize = 14.sp),
                color = MaterialTheme.colorScheme.onSurface
            )
            IconButton(onClick = onInc, modifier = Modifier.size(30.dp)) {
                Icon(Icons.Default.Add, contentDescription = "Increase $label", modifier = Modifier.size(14.dp))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WorkoutSummaryShareDialog(
    summary: CompletedWorkoutSummary,
    weightUnit: WeightUnit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val primary = MaterialTheme.colorScheme.primary
    val session = summary.session

    Dialog(onDismissRequest = onDismiss) {
        VRfitCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("workout_summary_card"),
            borderColor = primary
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    VRfitBrandLogo()
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = primary.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = "SESSION COMPLETE",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = session.name,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = Formatters.formatFullDate(session.endTimeMillis),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricBadgeTile(
                        label = "Duration",
                        value = Formatters.formatDurationHms(session.durationSeconds),
                        accentColor = primary,
                        modifier = Modifier.weight(1f)
                    )
                    MetricBadgeTile(
                        label = "Volume",
                        value = Formatters.formatVolume(session.totalVolumeKg, weightUnit),
                        accentColor = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricBadgeTile(
                        label = "Sets Logged",
                        value = "${session.totalSetsCompleted}",
                        accentColor = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    MetricBadgeTile(
                        label = "Est. Burn",
                        value = "${session.estimatedCalories} kcal",
                        accentColor = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (session.prCount > 0) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.small,
                        color = PRGold.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, PRGold.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = PRGold)
                            Text(
                                text = "${session.prCount} New Personal Record${if (session.prCount > 1) "s" else ""} Smashed!",
                                style = MaterialTheme.typography.labelLarge,
                                color = PRGold
                            )
                        }
                    }
                }

                if (!summary.bestSetHighlight.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Top Set: ${summary.bestSetHighlight}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                if (summary.musclesWorked.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        summary.musclesWorked.take(6).forEach { m ->
                            Surface(
                                shape = MaterialTheme.shapes.extraSmall,
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = m.displayName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                if (session.exportedToHealthConnect) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Exported to Google Health Connect",
                            style = MaterialTheme.typography.bodySmall,
                            color = primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val shareText = buildString {
                                appendLine("VRfit Workout Summary — ${session.name}")
                                appendLine("Duration: ${Formatters.formatDurationHms(session.durationSeconds)}")
                                appendLine("Total Volume: ${Formatters.formatVolume(session.totalVolumeKg, weightUnit)}")
                                appendLine("Sets: ${session.totalSetsCompleted} • Est. Burn: ${session.estimatedCalories} kcal")
                                if (session.prCount > 0) appendLine("New PRs: ${session.prCount}")
                                if (!summary.bestSetHighlight.isNullOrBlank()) appendLine("Top Set: ${summary.bestSetHighlight}")
                                appendLine("Muscles: ${summary.musclesWorked.joinToString { it.displayName }}")
                                append("#VRfit #StrengthTraining")
                            }
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "VRfit Workout: ${session.name}")
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share VRfit Summary"))
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("share_workout_summary_btn")
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share")
                    }
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("close_workout_summary_btn")
                    ) {
                        Text("Done")
                    }
                }
            }
        }
    }
}
