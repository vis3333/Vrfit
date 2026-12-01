package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalVRfitExtras

@Composable
fun VRfitCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val extras = LocalVRfitExtras.current
    val resolvedBorder = borderColor ?: extras.cardBorderColor
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(extras.cardBorderWidth, resolvedBorder),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (extras.isLight) 0.dp else 2.dp
        )
    ) {
        Column(content = content)
    }
}

@Composable
fun VRfitBrandLogo(
    modifier: Modifier = Modifier,
    showWordmark: Boolean = true
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val onSurface = MaterialTheme.colorScheme.onSurface
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(32.dp),
            shape = MaterialTheme.shapes.small,
            color = primary.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, primary.copy(alpha = 0.6f))
        ) {
            Canvas(modifier = Modifier.padding(5.dp)) {
                val w = size.width
                val h = size.height
                // Hexagonal weight plate outline
                val hex = Path().apply {
                    moveTo(w * 0.5f, 0f)
                    lineTo(w * 0.96f, h * 0.25f)
                    lineTo(w * 0.96f, h * 0.75f)
                    lineTo(w * 0.5f, h)
                    lineTo(w * 0.04f, h * 0.75f)
                    lineTo(w * 0.04f, h * 0.25f)
                    close()
                }
                drawPath(
                    path = hex,
                    color = secondary.copy(alpha = 0.45f),
                    style = Stroke(width = 1.6f)
                )
                // Bold V emblem
                val vPath = Path().apply {
                    moveTo(w * 0.2f, h * 0.24f)
                    lineTo(w * 0.5f, h * 0.80f)
                    lineTo(w * 0.8f, h * 0.24f)
                }
                drawPath(
                    path = vPath,
                    color = primary,
                    style = Stroke(width = 3.2f, cap = StrokeCap.Round, join = StrokeJoin.Miter)
                )
                drawLine(
                    color = onSurface.copy(alpha = 0.7f),
                    start = Offset(w * 0.05f, h * 0.5f),
                    end = Offset(w * 0.22f, h * 0.5f),
                    strokeWidth = 2f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = onSurface.copy(alpha = 0.7f),
                    start = Offset(w * 0.78f, h * 0.5f),
                    end = Offset(w * 0.95f, h * 0.5f),
                    strokeWidth = 2f,
                    cap = StrokeCap.Round
                )
            }
        }
        if (showWordmark) {
            Spacer(modifier = Modifier.width(10.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "VR",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp
                    ),
                    color = primary
                )
                Text(
                    text = "fit",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.4.sp
                    ),
                    color = onSurface
                )
            }
        }
    }
}

@Composable
fun MetricBadgeTile(
    label: String,
    value: String,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    val extras = LocalVRfitExtras.current
    Column(
        modifier = modifier
            .background(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                shape = MaterialTheme.shapes.small
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
        Text(
            text = value,
            style = extras.numericStyle.copy(fontSize = 16.sp),
            color = accentColor,
            maxLines = 1
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (trailing != null) {
            Box { trailing() }
        }
    }
}
