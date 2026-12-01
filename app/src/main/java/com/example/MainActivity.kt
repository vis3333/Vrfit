package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.automirrored.outlined.ListAlt
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.health.connect.client.PermissionController
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.AppTab
import com.example.ui.components.PersistentRestTimerBanner
import com.example.ui.components.PersistentStopwatchBanner
import com.example.ui.components.TrainingTimerDialog
import com.example.ui.components.VRfitBrandLogo
import com.example.ui.components.WorkoutSummaryShareDialog
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.RoutinesScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.WorkoutScreen
import com.example.ui.theme.LocalVRfitExtras
import com.example.ui.theme.VRfitTheme
import com.example.ui.viewmodel.VRfitViewModel
import com.example.util.Formatters

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VRfitApp()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VRfitApp(viewModel: VRfitViewModel = viewModel()) {
    val dataState by viewModel.dataState.collectAsStateWithLifecycle()
    val activeWorkout by viewModel.activeWorkout.collectAsStateWithLifecycle()
    val restTimer by viewModel.restTimer.collectAsStateWithLifecycle()
    val intervalTimer by viewModel.intervalTimer.collectAsStateWithLifecycle()
    val stopwatchState by viewModel.stopwatch.collectAsStateWithLifecycle()
    val completedSummary by viewModel.completedSummary.collectAsStateWithLifecycle()
    val healthStatus by viewModel.healthStatus.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    var currentTab by rememberSaveable { mutableStateOf(AppTab.WORKOUT) }
    var showTimerDialog by rememberSaveable { mutableStateOf(false) }
    var timerInitialTab by rememberSaveable { mutableIntStateOf(0) }

    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    val healthPermissionLauncher = rememberLauncherForActivityResult(
        contract = PermissionController.createRequestPermissionResultContract()
    ) { granted ->
        viewModel.onHealthPermissionsResult(granted)
    }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    // Back press from secondary tabs returns cleanly to Workout home tab
    BackHandler(enabled = currentTab != AppTab.WORKOUT) {
        currentTab = AppTab.WORKOUT
    }

    VRfitTheme(themeMode = dataState.settings.themeMode) {
        val extras = LocalVRfitExtras.current
        val primary = MaterialTheme.colorScheme.primary

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = { VRfitBrandLogo() },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    actions = {
                        // Live Session Stopwatch pill in Top App Bar when workout is active
                        if (activeWorkout.isActive) {
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = primary.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, primary.copy(alpha = 0.65f)),
                                modifier = Modifier
                                    .padding(end = 6.dp)
                                    .testTag("session_stopwatch_pill")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Text(
                                        text = "LIVE",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = primary
                                    )
                                    Text(
                                        text = Formatters.formatDurationHms(activeWorkout.elapsedSeconds),
                                        style = extras.numericStyle.copy(fontSize = 14.sp),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        IconButton(
                            onClick = {
                                timerInitialTab = if (intervalTimer.isRunning) 1 else 0
                                showTimerDialog = true
                            },
                            modifier = Modifier.testTag("topbar_interval_timer_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Timer,
                                contentDescription = "Open stopwatch and interval timer",
                                tint = if (intervalTimer.isRunning || stopwatchState.isRunning) primary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    windowInsets = WindowInsets.navigationBars,
                    tonalElevation = 0.dp
                ) {
                    AppTab.entries.forEach { tab ->
                        val selected = currentTab == tab
                        val icon = when (tab) {
                            AppTab.WORKOUT -> if (selected) Icons.Filled.FitnessCenter else Icons.Outlined.FitnessCenter
                            AppTab.ROUTINES -> if (selected) Icons.AutoMirrored.Filled.ListAlt else Icons.AutoMirrored.Outlined.ListAlt
                            AppTab.PROGRESS -> if (selected) Icons.Filled.Insights else Icons.Outlined.Insights
                            AppTab.SETTINGS -> if (selected) Icons.Filled.Settings else Icons.Outlined.Settings
                        }
                        NavigationBarItem(
                            selected = selected,
                            onClick = { currentTab = tab },
                            icon = {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = tab.label,
                                    modifier = Modifier.size(22.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = primary,
                                selectedTextColor = primary,
                                indicatorColor = primary.copy(alpha = 0.16f),
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 720.dp)
                ) {
                    // Persistent Auto-Rest Countdown Banner visible across all tabs
                    PersistentRestTimerBanner(
                        restTimer = restTimer,
                        onAdjustSeconds = viewModel::adjustRestTimer,
                        onSkip = viewModel::stopRestTimer
                    )

                    // Persistent Hold Stopwatch Banner visible when stopwatch is active/paused
                    PersistentStopwatchBanner(
                        stopwatch = stopwatchState,
                        onOpenTimer = {
                            timerInitialTab = 0
                            showTimerDialog = true
                        },
                        onToggleRunning = viewModel::toggleActivityStopwatchRunning,
                        onLogHold = { viewModel.logStopwatchHoldToWorkout(stopwatchState.linkedExercise) }
                    )

                    when (currentTab) {
                        AppTab.WORKOUT -> WorkoutScreen(
                            dataState = dataState,
                            activeWorkout = activeWorkout,
                            onStartEmptyWorkout = { viewModel.startEmptyWorkout() },
                            onFinishWorkout = viewModel::finishActiveWorkout,
                            onDiscardWorkout = viewModel::discardActiveWorkout,
                            onUpdateSessionName = viewModel::updateActiveSessionName,
                            onAddExerciseToSession = viewModel::addExerciseToActiveWorkout,
                            onRemoveExerciseFromSession = viewModel::removeExerciseFromActiveWorkout,
                            onAddSet = viewModel::addSetToExercise,
                            onRemoveSet = viewModel::removeSetFromExercise,
                            onUpdateSetInputs = viewModel::updateSetInputs,
                            onCycleSetTag = viewModel::cycleSetTag,
                            onToggleSetCompleted = viewModel::toggleSetCompleted,
                            onCreateCustomExercise = viewModel::createCustomExercise,
                            onDeleteCustomExercise = viewModel::deleteCustomExercise,
                            onOpenIntervalTimer = {
                                timerInitialTab = 0
                                showTimerDialog = true
                            },
                            onOpenStopwatchForExercise = { ex ->
                                viewModel.linkExerciseToStopwatch(ex)
                                timerInitialTab = 0
                                showTimerDialog = true
                            },
                            modifier = Modifier.weight(1f)
                        )

                        AppTab.ROUTINES -> RoutinesScreen(
                            dataState = dataState,
                            onStartRoutine = { routine ->
                                viewModel.startRoutineWorkout(routine)
                                currentTab = AppTab.WORKOUT
                            },
                            onSaveRoutine = viewModel::saveRoutine,
                            onDeleteRoutine = viewModel::deleteRoutine,
                            onOpenStopwatchForExercise = { ex ->
                                viewModel.linkExerciseToStopwatch(ex)
                                timerInitialTab = 0
                                showTimerDialog = true
                            },
                            onAddExerciseToSession = { ex ->
                                viewModel.addExerciseToActiveWorkout(ex)
                                currentTab = AppTab.WORKOUT
                            },
                            modifier = Modifier.weight(1f)
                        )

                        AppTab.PROGRESS -> ProgressScreen(
                            dataState = dataState,
                            healthStatus = healthStatus,
                            onRefreshHealthConnect = viewModel::refreshHealthConnectStatus,
                            onRequestHealthPermissions = {
                                runCatching {
                                    healthPermissionLauncher.launch(viewModel.healthConnectManager.requiredPermissions)
                                }
                            },
                            onLogBodyMetric = viewModel::logBodyMetric,
                            onDeleteBodyMetric = viewModel::deleteBodyMetric,
                            modifier = Modifier.weight(1f)
                        )

                        AppTab.SETTINGS -> SettingsScreen(
                            dataState = dataState,
                            healthStatus = healthStatus,
                            onSelectTheme = viewModel::selectTheme,
                            onSelectWeightUnit = viewModel::selectWeightUnit,
                            onSetDefaultRestSeconds = viewModel::setDefaultRestSeconds,
                            onSetTimerSound = viewModel::setTimerSoundEnabled,
                            onSetTimerHaptics = viewModel::setTimerHapticsEnabled,
                            onSetHealthConnectAutoExport = viewModel::setHealthConnectAutoExport,
                            onRequestHealthPermissions = {
                                runCatching {
                                    healthPermissionLauncher.launch(viewModel.healthConnectManager.requiredPermissions)
                                }
                            },
                            onRefreshHealthConnect = viewModel::refreshHealthConnectStatus,
                            onInstallHealthConnect = {
                                runCatching {
                                    context.startActivity(viewModel.healthConnectManager.buildHealthConnectInstallIntent())
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (showTimerDialog) {
                val timedExercises = remember(dataState.exercises) {
                    dataState.exercises.filter { ex ->
                        val n = ex.name.lowercase()
                        "plank" in n || "hang" in n || "farmer" in n || "hold" in n
                    }
                }
                TrainingTimerDialog(
                    initialTab = timerInitialTab,
                    stopwatchState = stopwatchState,
                    intervalState = intervalTimer,
                    timedExercises = timedExercises,
                    onToggleStopwatch = viewModel::toggleActivityStopwatchRunning,
                    onRecordStopwatchLap = viewModel::recordStopwatchLap,
                    onResetStopwatch = viewModel::resetActivityStopwatch,
                    onSelectStopwatchExercise = viewModel::linkExerciseToStopwatch,
                    onLogStopwatchHold = viewModel::logStopwatchHoldToWorkout,
                    onSelectIntervalMode = viewModel::configureIntervalMode,
                    onUpdateIntervalConfig = viewModel::updateIntervalCustomConfig,
                    onToggleIntervalRunning = viewModel::toggleIntervalTimerRunning,
                    onResetInterval = viewModel::resetIntervalTimer,
                    onDismiss = { showTimerDialog = false }
                )
            }

            completedSummary?.let { summary ->
                WorkoutSummaryShareDialog(
                    summary = summary,
                    weightUnit = dataState.settings.weightUnit,
                    onDismiss = viewModel::dismissCompletedSummary
                )
            }
        }
    }
}
