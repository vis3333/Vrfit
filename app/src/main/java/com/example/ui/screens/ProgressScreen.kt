package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.health.HealthConnectStatus
import com.example.data.local.BodyMetricEntity
import com.example.data.model.WeightUnit
import com.example.ui.components.MetricBadgeTile
import com.example.ui.components.SectionHeader
import com.example.ui.components.VRfitCard
import com.example.ui.theme.LocalVRfitExtras
import com.example.ui.theme.PRGold
import com.example.ui.viewmodel.OneRmDataPoint
import com.example.ui.viewmodel.VRfitDataState
import com.example.util.Formatters
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import java.util.Locale

@Composable
fun ProgressScreen(
    dataState: VRfitDataState,
    healthStatus: HealthConnectStatus,
    onRefreshHealthConnect: () -> Unit,
    onRequestHealthPermissions: () -> Unit,
    onLogBodyMetric: (Double, Double?, Double?, Double?, Double?, Double?, String) -> Unit,
    onDeleteBodyMetric: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val weightUnit = dataState.settings.weightUnit
    var showLogBodyMetricDialog by remember { mutableStateOf(false) }

    val exercisesWithSeries = remember(dataState.exercises, dataState.oneRmSeriesByExercise) {
        dataState.exercises.filter { dataState.oneRmSeriesByExercise.containsKey(it.id) }
    }
    var selectedChartExerciseId by remember(exercisesWithSeries) {
        mutableStateOf(exercisesWithSeries.firstOrNull()?.id)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Recovery Context Card (Google Health Connect)
        item(key = "health_connect_recovery") {
            RecoveryContextCard(
                healthStatus = healthStatus,
                onRefresh = onRefreshHealthConnect,
                onConnectClick = onRequestHealthPermissions
            )
        }

        // 2. GitHub-Style Workout Consistency Heatmap Calendar
        item(key = "consistency_heatmap") {
            ConsistencyHeatmapCard(
                dailyVolumeKg = dataState.dailyHeatmapVolumeKg,
                streakDays = dataState.currentStreakDays,
                totalSessions = dataState.sessions.size,
                lifetimeVolumeKg = dataState.sessions.sumOf { it.totalVolumeKg },
                weightUnit = weightUnit
            )
        }

        // 3. Estimated 1RM Progression Line Chart
        item(key = "one_rm_chart") {
            val activePoints = selectedChartExerciseId?.let { dataState.oneRmSeriesByExercise[it] }.orEmpty()
            val selectedExercise = exercisesWithSeries.firstOrNull { it.id == selectedChartExerciseId }

            VRfitCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "ESTIMATED 1RM PROGRESSION",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = selectedExercise?.name ?: "Log working sets to unlock 1RM charts",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    if (exercisesWithSeries.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            exercisesWithSeries.forEach { ex ->
                                FilterChip(
                                    selected = selectedChartExerciseId == ex.id,
                                    onClick = { selectedChartExerciseId = ex.id },
                                    label = { Text(ex.name, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (activePoints.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                                .background(
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                    MaterialTheme.shapes.small
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Complete weighted working sets to chart your Epley 1RM curve.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 20.dp)
                            )
                        }
                    } else {
                        OneRmLineChartCanvas(
                            points = activePoints,
                            weightUnit = weightUnit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(175.dp)
                                .testTag("one_rm_progression_chart")
                        )
                    }
                }
            }
        }

        // 4. Automatic Personal Records (PR) Trophy Board
        item(key = "pr_board") {
            VRfitCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "PERSONAL RECORDS",
                                style = MaterialTheme.typography.labelMedium,
                                color = PRGold
                            )
                            Text(
                                text = "Auto-detected Epley 1RM milestones",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = PRGold)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (dataState.personalRecords.isEmpty()) {
                        Text(
                            text = "No PR badges earned yet. Finish your first strength session to start setting records!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        val extras = LocalVRfitExtras.current
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            dataState.personalRecords.take(8).forEach { pr ->
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    border = BorderStroke(1.dp, PRGold.copy(alpha = 0.35f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.EmojiEvents,
                                                contentDescription = "PR badge",
                                                tint = PRGold,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column {
                                                Text(
                                                    text = pr.exercise.name,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = "${Formatters.formatWeight(pr.bestWeightKg, weightUnit)} × ${pr.bestReps} • ${Formatters.formatShortDate(pr.achievedAtMillis)}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = Formatters.formatWeight(pr.best1RmKg, weightUnit),
                                                style = extras.numericStyle.copy(fontSize = 14.sp),
                                                color = PRGold
                                            )
                                            Text(
                                                text = "EST 1RM",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. Bodyweight & Body Measurements Log
        item(key = "body_metrics_header") {
            SectionHeader(
                title = "Bodyweight & Measurements",
                subtitle = "Tracked offline & optionally synced to Health Connect",
                trailing = {
                    Button(
                        onClick = { showLogBodyMetricDialog = true },
                        modifier = Modifier.testTag("log_body_metric_btn"),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Log", style = MaterialTheme.typography.labelLarge)
                    }
                }
            )
        }

        if (dataState.bodyMetrics.isEmpty()) {
            item(key = "body_metrics_empty") {
                VRfitCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MonitorWeight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "No bodyweight or tape measurements recorded yet. Tap Log to add your first entry.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(dataState.bodyMetrics.take(6), key = { "bm_${it.id}" }) { metric ->
                BodyMetricRowCard(
                    metric = metric,
                    weightUnit = weightUnit,
                    onDelete = { onDeleteBodyMetric(metric.id) }
                )
            }
        }

        // 6. Recent Sessions Log
        if (dataState.sessions.isNotEmpty()) {
            item(key = "recent_sessions_header") {
                SectionHeader(
                    title = "Recent Workouts",
                    subtitle = "${dataState.sessions.size} total sessions logged"
                )
            }
            items(dataState.sessions.take(5), key = { "hist_${it.id}" }) { session ->
                VRfitCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(session.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "${Formatters.formatFullDate(session.startTimeMillis)} • ${Formatters.formatDurationHms(session.durationSeconds)} • ${session.totalSetsCompleted} sets",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = Formatters.formatVolume(session.totalVolumeKg, weightUnit),
                                style = LocalVRfitExtras.current.numericStyle.copy(fontSize = 14.sp),
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (session.prCount > 0) {
                                Text(
                                    text = "${session.prCount} PR",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PRGold
                                )
                            }
                        }
                    }
                }
            }
        }

        item(key = "progress_bottom_spacer") {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showLogBodyMetricDialog) {
        LogBodyMetricDialog(
            weightUnit = weightUnit,
            onDismiss = { showLogBodyMetricDialog = false },
            onSave = { weight, bf, chest, waist, arms, thighs, notes ->
                onLogBodyMetric(weight, bf, chest, waist, arms, thighs, notes)
                showLogBodyMetricDialog = false
            }
        )
    }
}

@Composable
private fun RecoveryContextCard(
    healthStatus: HealthConnectStatus,
    onRefresh: () -> Unit,
    onConnectClick: () -> Unit
) {
    val rec = healthStatus.recovery
    val primary = MaterialTheme.colorScheme.primary
    val hasPermissions = healthStatus.grantedPermissions.isNotEmpty()

    VRfitCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("health_recovery_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "RECOVERY CONTEXT • HEALTH CONNECT",
                        style = MaterialTheme.typography.labelMedium,
                        color = primary
                    )
                    Text(
                        text = rec.statusMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier.testTag("refresh_hc_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh Health Connect metrics",
                        tint = primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RecoveryMiniTile(
                    icon = Icons.AutoMirrored.Filled.DirectionsWalk,
                    label = "Steps Today",
                    value = rec.dailySteps?.let { String.format(Locale.US, "%,d", it) } ?: "—",
                    accent = primary,
                    modifier = Modifier.weight(1f)
                )
                RecoveryMiniTile(
                    icon = Icons.Default.Bedtime,
                    label = "Sleep (24h)",
                    value = rec.sleepMinutes?.let { Formatters.formatSleepMinutes(it) } ?: "—",
                    accent = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f)
                )
                RecoveryMiniTile(
                    icon = Icons.Default.Favorite,
                    label = "Resting HR",
                    value = rec.restingHeartRateBpm?.let { "$it bpm" } ?: "—",
                    accent = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )
            }

            if (!hasPermissions) {
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onConnectClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("progress_connect_hc_btn")
                ) {
                    Text("Connect Google Health Connect")
                }
            }
        }
    }
}

@Composable
private fun RecoveryMiniTile(
    icon: ImageVector,
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val extras = LocalVRfitExtras.current
    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), MaterialTheme.shapes.small)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
        Text(
            text = value,
            style = extras.numericStyle.copy(fontSize = 15.sp),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
private fun ConsistencyHeatmapCard(
    dailyVolumeKg: Map<LocalDate, Double>,
    streakDays: Int,
    totalSessions: Int,
    lifetimeVolumeKg: Double,
    weightUnit: WeightUnit
) {
    val extras = LocalVRfitExtras.current
    val primary = MaterialTheme.colorScheme.primary
    val weeksCount = 16
    val today = LocalDate.now()
    val endSunday = today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))
    val startMonday = endSunday.minusWeeks((weeksCount - 1).toLong()).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val maxDayVol = dailyVolumeKg.values.maxOrNull()?.coerceAtLeast(1.0) ?: 1.0

    VRfitCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("consistency_heatmap_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "CONSISTENCY HEATMAP (16 WEEKS)",
                style = MaterialTheme.typography.labelMedium,
                color = primary
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricBadgeTile(
                    label = "Streak",
                    value = "${streakDays}d",
                    accentColor = primary,
                    modifier = Modifier.weight(1f)
                )
                MetricBadgeTile(
                    label = "Workouts",
                    value = "$totalSessions",
                    accentColor = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )
                MetricBadgeTile(
                    label = "Volume",
                    value = Formatters.formatVolume(lifetimeVolumeKg, weightUnit),
                    accentColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1.2f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
            ) {
                val cols = weeksCount
                val rows = 7
                val gap = 4.dp.toPx()
                val cellW = (size.width - gap * (cols - 1)) / cols
                val cellH = (size.height - gap * (rows - 1)) / rows
                val cellSize = minOf(cellW, cellH)
                val gridWidth = cols * cellSize + (cols - 1) * gap
                val offsetX = (size.width - gridWidth) / 2f
                val corner = if (extras.mode.id == "cyberpunk") 1.5.dp.toPx() else 3.dp.toPx()

                for (w in 0 until cols) {
                    for (d in 0 until rows) {
                        val date = startMonday.plusDays((w * 7 + d).toLong())
                        val vol = dailyVolumeKg[date] ?: 0.0
                        val fill = when {
                            date.isAfter(today) -> extras.heatmapEmpty.copy(alpha = 0.35f)
                            vol <= 0.0 -> extras.heatmapEmpty
                            else -> {
                                val ratio = (vol / maxDayVol).coerceIn(0.0, 1.0)
                                val idx = ((ratio * (extras.heatmapLevels.size - 1)).toInt())
                                    .coerceIn(0, extras.heatmapLevels.lastIndex)
                                extras.heatmapLevels[idx]
                            }
                        }
                        drawRoundRect(
                            color = fill,
                            topLeft = Offset(offsetX + w * (cellSize + gap), d * (cellSize + gap)),
                            size = Size(cellSize, cellSize),
                            cornerRadius = CornerRadius(corner, corner)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Mon – Sun", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("Less", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    (listOf(extras.heatmapEmpty) + extras.heatmapLevels).forEach { col ->
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(MaterialTheme.shapes.extraSmall)
                                .background(col)
                        )
                    }
                    Text("More", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun OneRmLineChartCanvas(
    points: List<OneRmDataPoint>,
    weightUnit: WeightUnit,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val extras = LocalVRfitExtras.current

    val values = points.map { weightUnit.fromKg(it.estimated1RmKg) }
    val minVal = (values.minOrNull() ?: 0.0) * 0.92
    val maxVal = ((values.maxOrNull() ?: 100.0) * 1.06).coerceAtLeast(minVal + 5.0)
    val latestVal = values.lastOrNull() ?: 0.0
    val peakVal = values.maxOrNull() ?: 0.0

    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Latest: ${String.format(Locale.US, "%.1f %s", latestVal, weightUnit.symbol)}",
                style = extras.numericStyle.copy(fontSize = 13.sp),
                color = primary
            )
            Text(
                text = "Peak 1RM: ${String.format(Locale.US, "%.1f %s", peakVal, weightUnit.symbol)}",
                style = extras.numericStyle.copy(fontSize = 13.sp),
                color = PRGold
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            val padX = 14.dp.toPx()
            val padY = 12.dp.toPx()
            val chartW = (size.width - padX * 2).coerceAtLeast(1f)
            val chartH = (size.height - padY * 2).coerceAtLeast(1f)

            // Horizontal guide lines
            for (i in 0..3) {
                val y = padY + chartH * (i / 3f)
                drawLine(
                    color = gridColor,
                    start = Offset(padX, y),
                    end = Offset(size.width - padX, y),
                    strokeWidth = 1f
                )
            }

            val coords = values.mapIndexed { idx, v ->
                val x = if (values.size == 1) {
                    padX + chartW / 2f
                } else {
                    padX + chartW * (idx.toFloat() / (values.size - 1).toFloat())
                }
                val normY = ((v - minVal) / (maxVal - minVal)).toFloat().coerceIn(0f, 1f)
                val y = padY + chartH * (1f - normY)
                Offset(x, y)
            }

            if (coords.size >= 2) {
                val linePath = Path().apply {
                    coords.forEachIndexed { idx, pt ->
                        if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                    }
                }
                val fillPath = Path().apply {
                    addPath(linePath)
                    lineTo(coords.last().x, padY + chartH)
                    lineTo(coords.first().x, padY + chartH)
                    close()
                }
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(primary.copy(alpha = 0.30f), Color.Transparent),
                        startY = padY,
                        endY = padY + chartH
                    )
                )
                drawPath(
                    path = linePath,
                    brush = Brush.horizontalGradient(listOf(primary, secondary)),
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }

            coords.forEachIndexed { idx, pt ->
                val isPeak = values[idx] >= peakVal - 0.01
                drawCircle(
                    color = if (isPeak) PRGold else primary,
                    radius = if (isPeak) 5.5.dp.toPx() else 4.dp.toPx(),
                    center = pt
                )
            }
        }
    }
}

@Composable
private fun BodyMetricRowCard(
    metric: BodyMetricEntity,
    weightUnit: WeightUnit,
    onDelete: () -> Unit
) {
    val extras = LocalVRfitExtras.current
    VRfitCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = Formatters.formatWeight(metric.weightKg, weightUnit),
                        style = extras.numericStyle.copy(fontSize = 16.sp),
                        color = MaterialTheme.colorScheme.primary
                    )
                    metric.bodyFatPercent?.let {
                        Text(
                            text = "${String.format(Locale.US, "%.1f", it)}% BF",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    if (metric.exportedToHealthConnect) {
                        Text(
                            text = "HC Synced",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
                val measurements = buildList {
                    metric.chestCm?.let { add("Chest ${it.toInt()}cm") }
                    metric.waistCm?.let { add("Waist ${it.toInt()}cm") }
                    metric.armsCm?.let { add("Arms ${it.toInt()}cm") }
                    metric.thighsCm?.let { add("Thighs ${it.toInt()}cm") }
                }
                Text(
                    text = buildString {
                        append(Formatters.formatFullDate(metric.recordedAtMillis))
                        if (measurements.isNotEmpty()) append(" • ${measurements.joinToString(", ")}")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Delete body metric",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun LogBodyMetricDialog(
    weightUnit: WeightUnit,
    onDismiss: () -> Unit,
    onSave: (Double, Double?, Double?, Double?, Double?, Double?, String) -> Unit
) {
    var weightText by remember { mutableStateOf("") }
    var bfText by remember { mutableStateOf("") }
    var chestText by remember { mutableStateOf("") }
    var waistText by remember { mutableStateOf("") }
    var armsText by remember { mutableStateOf("") }
    var thighsText by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        VRfitCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Log Body Metrics",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = weightText,
                        onValueChange = { weightText = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Weight (${weightUnit.symbol})") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("body_weight_input")
                    )
                    OutlinedTextField(
                        value = bfText,
                        onValueChange = { bfText = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Body Fat %") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Text("Measurements in cm (Optional)", style = MaterialTheme.typography.labelMedium)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = chestText,
                        onValueChange = { chestText = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Chest") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = waistText,
                        onValueChange = { waistText = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Waist") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = armsText,
                        onValueChange = { armsText = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Arms") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = thighsText,
                        onValueChange = { thighsText = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Thighs") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    val parsedWeight = weightText.toDoubleOrNull()
                    Button(
                        onClick = {
                            if (parsedWeight != null && parsedWeight > 0) {
                                onSave(
                                    parsedWeight,
                                    bfText.toDoubleOrNull(),
                                    chestText.toDoubleOrNull(),
                                    waistText.toDoubleOrNull(),
                                    armsText.toDoubleOrNull(),
                                    thighsText.toDoubleOrNull(),
                                    notes
                                )
                            }
                        },
                        enabled = parsedWeight != null && parsedWeight > 0,
                        modifier = Modifier.testTag("save_body_metric_btn")
                    ) {
                        Text("Save")
                    }
                }
            }
        }
    }
}
