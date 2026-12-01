package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlipCameraAndroid
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.MuscleGroup
import com.example.ui.theme.LocalVRfitExtras

private data class MuscleRegionPoly(
    val muscle: MuscleGroup,
    val points: List<Pair<Float, Float>> // Normalized 0f..1f in a 220x360 aspect box
)

private fun mirrorX(points: List<Pair<Float, Float>>): List<Pair<Float, Float>> =
    points.map { (x, y) -> (1f - x) to y }

private val FrontRegions: List<MuscleRegionPoly> = buildList {
    // Chest (Pectorals L & R)
    val leftChest = listOf(0.49f to 0.21f, 0.31f to 0.22f, 0.28f to 0.30f, 0.36f to 0.34f, 0.49f to 0.33f)
    add(MuscleRegionPoly(MuscleGroup.CHEST, leftChest))
    add(MuscleRegionPoly(MuscleGroup.CHEST, mirrorX(leftChest)))

    // Shoulders (Front Deltoids L & R)
    val leftDelt = listOf(0.31f to 0.19f, 0.21f to 0.22f, 0.19f to 0.30f, 0.27f to 0.30f, 0.31f to 0.24f)
    add(MuscleRegionPoly(MuscleGroup.SHOULDERS, leftDelt))
    add(MuscleRegionPoly(MuscleGroup.SHOULDERS, mirrorX(leftDelt)))

    // Biceps L & R
    val leftBicep = listOf(0.20f to 0.30f, 0.27f to 0.30f, 0.26f to 0.42f, 0.18f to 0.42f)
    add(MuscleRegionPoly(MuscleGroup.BICEPS, leftBicep))
    add(MuscleRegionPoly(MuscleGroup.BICEPS, mirrorX(leftBicep)))

    // Forearms L & R
    val leftForearm = listOf(0.18f to 0.43f, 0.25f to 0.43f, 0.21f to 0.56f, 0.14f to 0.55f)
    add(MuscleRegionPoly(MuscleGroup.FOREARMS, leftForearm))
    add(MuscleRegionPoly(MuscleGroup.FOREARMS, mirrorX(leftForearm)))

    // Core (Abs & Obliques)
    val corePoly = listOf(
        0.37f to 0.35f, 0.63f to 0.35f,
        0.61f to 0.48f, 0.57f to 0.54f,
        0.43f to 0.54f, 0.39f to 0.48f
    )
    add(MuscleRegionPoly(MuscleGroup.CORE, corePoly))

    // Quads L & R
    val leftQuad = listOf(0.34f to 0.53f, 0.48f to 0.56f, 0.46f to 0.74f, 0.35f to 0.74f, 0.32f to 0.62f)
    add(MuscleRegionPoly(MuscleGroup.QUADS, leftQuad))
    add(MuscleRegionPoly(MuscleGroup.QUADS, mirrorX(leftQuad)))

    // Calves (Front lower leg / Tibialis) L & R
    val leftCalf = listOf(0.36f to 0.76f, 0.45f to 0.76f, 0.43f to 0.93f, 0.37f to 0.93f)
    add(MuscleRegionPoly(MuscleGroup.CALVES, leftCalf))
    add(MuscleRegionPoly(MuscleGroup.CALVES, mirrorX(leftCalf)))
}

private val BackRegions: List<MuscleRegionPoly> = buildList {
    // Upper Back / Traps & Lats
    val upperBack = listOf(
        0.43f to 0.16f, 0.57f to 0.16f,
        0.69f to 0.23f, 0.67f to 0.36f,
        0.60f to 0.47f, 0.50f to 0.49f,
        0.40f to 0.47f, 0.33f to 0.36f,
        0.31f to 0.23f
    )
    add(MuscleRegionPoly(MuscleGroup.BACK, upperBack))

    // Rear Shoulders L & R
    val leftRearDelt = listOf(0.31f to 0.19f, 0.21f to 0.22f, 0.19f to 0.30f, 0.28f to 0.30f)
    add(MuscleRegionPoly(MuscleGroup.SHOULDERS, leftRearDelt))
    add(MuscleRegionPoly(MuscleGroup.SHOULDERS, mirrorX(leftRearDelt)))

    // Triceps L & R
    val leftTricep = listOf(0.20f to 0.31f, 0.27f to 0.31f, 0.26f to 0.43f, 0.18f to 0.43f)
    add(MuscleRegionPoly(MuscleGroup.TRICEPS, leftTricep))
    add(MuscleRegionPoly(MuscleGroup.TRICEPS, mirrorX(leftTricep)))

    // Forearms L & R
    val leftForearm = listOf(0.18f to 0.44f, 0.25f to 0.44f, 0.21f to 0.56f, 0.14f to 0.55f)
    add(MuscleRegionPoly(MuscleGroup.FOREARMS, leftForearm))
    add(MuscleRegionPoly(MuscleGroup.FOREARMS, mirrorX(leftForearm)))

    // Glutes L & R
    val leftGlute = listOf(0.35f to 0.49f, 0.49f to 0.50f, 0.49f to 0.60f, 0.34f to 0.59f, 0.33f to 0.54f)
    add(MuscleRegionPoly(MuscleGroup.GLUTES, leftGlute))
    add(MuscleRegionPoly(MuscleGroup.GLUTES, mirrorX(leftGlute)))

    // Hamstrings L & R
    val leftHam = listOf(0.34f to 0.61f, 0.48f to 0.61f, 0.46f to 0.74f, 0.35f to 0.74f)
    add(MuscleRegionPoly(MuscleGroup.HAMSTRINGS, leftHam))
    add(MuscleRegionPoly(MuscleGroup.HAMSTRINGS, mirrorX(leftHam)))

    // Calves L & R
    val leftCalf = listOf(0.35f to 0.76f, 0.46f to 0.76f, 0.44f to 0.93f, 0.37f to 0.93f)
    add(MuscleRegionPoly(MuscleGroup.CALVES, leftCalf))
    add(MuscleRegionPoly(MuscleGroup.CALVES, mirrorX(leftCalf)))
}

private fun isPointInPolygon(px: Float, py: Float, poly: List<Pair<Float, Float>>): Boolean {
    var inside = false
    var j = poly.lastIndex
    for (i in poly.indices) {
        val (xi, yi) = poly[i]
        val (xj, yj) = poly[j]
        val intersect = ((yi > py) != (yj > py)) &&
            (px < (xj - xi) * (py - yi) / ((yj - yi).takeIf { it != 0f } ?: 0.0001f) + xi)
        if (intersect) inside = !inside
        j = i
    }
    return inside
}

@Composable
fun InteractiveMuscleMapCard(
    selectedMuscle: MuscleGroup?,
    muscleIntensity: Map<MuscleGroup, Float>,
    weeklySetsByMuscle: Map<MuscleGroup, Int>,
    onMuscleTapped: (MuscleGroup?) -> Unit,
    modifier: Modifier = Modifier
) {
    var isFrontView by remember { mutableStateOf(true) }
    val extras = LocalVRfitExtras.current
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant

    val activeRegions = if (isFrontView) FrontRegions else BackRegions

    VRfitCard(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "ANATOMY MUSCLE MAP",
                        style = MaterialTheme.typography.labelMedium,
                        color = primary
                    )
                    Text(
                        text = selectedMuscle?.let { "Filtered: ${it.displayName}" }
                            ?: "Tap any muscle to filter exercises",
                        style = MaterialTheme.typography.titleMedium,
                        color = onSurface
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (selectedMuscle != null) {
                        Surface(
                            modifier = Modifier
                                .clip(MaterialTheme.shapes.small)
                                .clickable { onMuscleTapped(null) }
                                .testTag("muscle_clear_filter_btn"),
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear muscle filter",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .clip(MaterialTheme.shapes.small)
                            .clickable { isFrontView = !isFrontView }
                            .testTag("muscle_map_flip_button"),
                        shape = MaterialTheme.shapes.small,
                        color = primary.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, primary.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.FlipCameraAndroid,
                                contentDescription = "Toggle front and back view",
                                tint = primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (isFrontView) "FRONT" else "BACK",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = primary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Interactive Canvas Diagram
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(260.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(
                        modifier = Modifier
                            .aspectRatio(0.66f)
                            .fillMaxSize()
                            .testTag("interactive_muscle_canvas")
                            .pointerInput(isFrontView, selectedMuscle) {
                                detectTapGestures { tapOffset ->
                                    val nx = (tapOffset.x / size.width.toFloat()).coerceIn(0f, 1f)
                                    val ny = (tapOffset.y / size.height.toFloat()).coerceIn(0f, 1f)
                                    val hit = activeRegions.firstOrNull { region ->
                                        isPointInPolygon(nx, ny, region.points)
                                    }
                                    if (hit != null) {
                                        val next = if (selectedMuscle == hit.muscle) null else hit.muscle
                                        onMuscleTapped(next)
                                    }
                                }
                            }
                    ) {
                        drawAnatomyBackgroundAura(primary, secondary)
                        drawBodySilhouette(
                            fillColor = surfaceVariant.copy(alpha = 0.45f),
                            strokeColor = extras.muscleStroke.copy(alpha = 0.7f)
                        )
                        activeRegions.forEach { region ->
                            val intensity = muscleIntensity[region.muscle] ?: 0f
                            val isSelected = selectedMuscle == region.muscle
                            val baseFill = when {
                                intensity <= 0.01f -> extras.muscleBaseFill
                                intensity < 0.55f -> lerp(extras.muscleBaseFill, primary, 0.35f + intensity * 0.55f)
                                else -> lerp(primary, secondary, (intensity - 0.55f) / 0.45f)
                            }
                            val finalFill = if (isSelected) primary else baseFill
                            val strokeCol = if (isSelected) onSurface else extras.muscleStroke
                            val strokeW = if (isSelected) 3.4f else 1.4f

                            val path = Path().apply {
                                region.points.forEachIndexed { i, (nx, ny) ->
                                    val x = nx * size.width
                                    val y = ny * size.height
                                    if (i == 0) moveTo(x, y) else lineTo(x, y)
                                }
                                close()
                            }
                            drawPath(path = path, color = finalFill, style = Fill)
                            drawPath(
                                path = path,
                                color = strokeCol,
                                style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                        }
                        // Center midline for abdominal / back symmetry detail
                        drawLine(
                            color = extras.muscleStroke.copy(alpha = 0.5f),
                            start = Offset(size.width * 0.5f, size.height * 0.20f),
                            end = Offset(size.width * 0.5f, size.height * 0.53f),
                            strokeWidth = 1.2f
                        )
                    }
                }

                // Side Quick-Tap Muscle Breakdown Panel
                Column(
                    modifier = Modifier.weight(0.95f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (isFrontView) "FRONT GROUPS" else "POSTERIOR GROUPS",
                        style = MaterialTheme.typography.labelSmall,
                        color = onSurfaceVariant
                    )
                    val visibleGroups = if (isFrontView) {
                        listOf(
                            MuscleGroup.CHEST,
                            MuscleGroup.SHOULDERS,
                            MuscleGroup.BICEPS,
                            MuscleGroup.FOREARMS,
                            MuscleGroup.CORE,
                            MuscleGroup.QUADS,
                            MuscleGroup.CALVES
                        )
                    } else {
                        listOf(
                            MuscleGroup.BACK,
                            MuscleGroup.SHOULDERS,
                            MuscleGroup.TRICEPS,
                            MuscleGroup.FOREARMS,
                            MuscleGroup.GLUTES,
                            MuscleGroup.HAMSTRINGS,
                            MuscleGroup.CALVES
                        )
                    }

                    visibleGroups.forEach { muscle ->
                        val isSelected = selectedMuscle == muscle
                        val intensity = muscleIntensity[muscle] ?: 0f
                        val setsCount = weeklySetsByMuscle[muscle] ?: 0
                        val dotColor = when {
                            isSelected -> primary
                            intensity <= 0.01f -> extras.muscleBaseFill
                            intensity < 0.55f -> primary.copy(alpha = 0.7f)
                            else -> secondary
                        }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.small)
                                .clickable {
                                    onMuscleTapped(if (isSelected) null else muscle)
                                }
                                .testTag("muscle_chip_${muscle.name.lowercase()}"),
                            shape = MaterialTheme.shapes.small,
                            color = if (isSelected) primary.copy(alpha = 0.18f) else surfaceVariant.copy(alpha = 0.45f),
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isSelected) primary else Color.Transparent
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(dotColor)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = muscle.displayName,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isSelected) primary else onSurface
                                    )
                                }
                                Text(
                                    text = "${setsCount}s",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 7-day volume intensity legend
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "7-Day Volume Load",
                    style = MaterialTheme.typography.labelSmall,
                    color = onSurfaceVariant
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text("Rested", style = MaterialTheme.typography.labelSmall, color = onSurfaceVariant)
                    listOf(
                        extras.muscleBaseFill,
                        lerp(extras.muscleBaseFill, primary, 0.45f),
                        primary,
                        secondary
                    ).forEach { col ->
                        Box(
                            modifier = Modifier
                                .size(width = 14.dp, height = 8.dp)
                                .clip(MaterialTheme.shapes.extraSmall)
                                .background(col)
                        )
                    }
                    Text("Peak", style = MaterialTheme.typography.labelSmall, color = onSurfaceVariant)
                }
            }
        }
    }
}

private fun DrawScope.drawAnatomyBackgroundAura(primary: Color, secondary: Color) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                primary.copy(alpha = 0.12f),
                secondary.copy(alpha = 0.04f),
                Color.Transparent
            ),
            center = Offset(size.width * 0.5f, size.height * 0.45f),
            radius = size.maxDimension * 0.55f
        ),
        radius = size.maxDimension * 0.55f,
        center = Offset(size.width * 0.5f, size.height * 0.45f)
    )
}

private fun DrawScope.drawBodySilhouette(fillColor: Color, strokeColor: Color) {
    val w = size.width
    val h = size.height
    // Head
    drawCircle(
        color = fillColor,
        radius = w * 0.115f,
        center = Offset(w * 0.5f, h * 0.095f)
    )
    drawCircle(
        color = strokeColor,
        radius = w * 0.115f,
        center = Offset(w * 0.5f, h * 0.095f),
        style = Stroke(width = 1.5f)
    )
    // Neck
    val neckPath = Path().apply {
        moveTo(w * 0.43f, h * 0.155f)
        lineTo(w * 0.57f, h * 0.155f)
        lineTo(w * 0.60f, h * 0.205f)
        lineTo(w * 0.40f, h * 0.205f)
        close()
    }
    drawPath(neckPath, fillColor)
    drawPath(neckPath, strokeColor, style = Stroke(width = 1.2f))

    // Hands & Feet subtle anchors
    drawCircle(fillColor, radius = w * 0.036f, center = Offset(w * 0.16f, h * 0.585f))
    drawCircle(fillColor, radius = w * 0.036f, center = Offset(w * 0.84f, h * 0.585f))
    drawCircle(fillColor, radius = w * 0.04f, center = Offset(w * 0.40f, h * 0.96f))
    drawCircle(fillColor, radius = w * 0.04f, center = Offset(w * 0.60f, h * 0.96f))
}
