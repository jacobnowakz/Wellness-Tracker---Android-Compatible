package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.outlined.ShowChart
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.WellnessCalculators
import com.example.ui.theme.LocalWellnessColors
import kotlin.math.abs
import kotlin.math.roundToInt

data class ChartPoint(
    val dateIso: String,
    val label: String,
    val value: Double,
    val formattedValue: String
)

@Composable
fun InteractiveLineChart(
    points: List<ChartPoint>,
    lineColor: Color,
    modifier: Modifier = Modifier,
    height: Dp = 180.dp,
    fixedMinY: Double? = null,
    fixedMaxY: Double? = null,
    goalLineValue: Double? = null,
    emptyMessage: String = "No data logged yet",
    testTagPrefix: String = "line_chart",
    onPointClick: (ChartPoint) -> Unit = {}
) {
    val wellnessColors = LocalWellnessColors.current
    val surfaceColor = MaterialTheme.colorScheme.surface
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val gridColor = wellnessColors.borderLight

    var selectedPoint by remember(points) { mutableStateOf<ChartPoint?>(null) }

    if (points.isEmpty()) {
        ChartEmptyState(
            message = emptyMessage,
            height = height,
            modifier = modifier
        )
        return
    }

    val rawMin = fixedMinY ?: (points.minOf { it.value } * 0.9).coerceAtLeast(0.0)
    val rawMax = fixedMaxY ?: (points.maxOf { it.value }.coerceAtLeast(rawMin + 1.0) * 1.1)
    val yMin = if (rawMax - rawMin < 0.1) rawMin - 1.0 else rawMin
    val yMax = if (rawMax - rawMin < 0.1) rawMax + 1.0 else rawMax

    Column(modifier = modifier.fillMaxWidth()) {
        // Interactive tooltip banner when a point is selected
        selectedPoint?.let { pt ->
            Surface(
                color = lineColor.copy(alpha = 0.12f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onPointClick(pt) }
                    .testTag("${testTagPrefix}_tooltip")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${WellnessCalculators.formatShortDate(pt.dateIso)}: ${pt.formattedValue}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Open Log",
                            style = MaterialTheme.typography.labelMedium,
                            color = lineColor
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = "Open day log",
                            tint = lineColor,
                            modifier = Modifier
                                .padding(start = 4.dp)
                                .size(15.dp)
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
        ) {
            // Y-axis min/max labels
            Column(
                modifier = Modifier
                    .padding(end = 6.dp, top = 6.dp, bottom = 22.dp)
                    .height(height - 28.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = formatAxisVal(yMax),
                    style = MaterialTheme.typography.labelSmall,
                    color = labelColor
                )
                Text(
                    text = formatAxisVal((yMin + yMax) / 2.0),
                    style = MaterialTheme.typography.labelSmall,
                    color = labelColor
                )
                Text(
                    text = formatAxisVal(yMin),
                    style = MaterialTheme.typography.labelSmall,
                    color = labelColor
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 20.dp, top = 8.dp, start = 8.dp, end = 8.dp)
                        .testTag(testTagPrefix)
                        .pointerInput(points) {
                            detectTapGestures { tapOffset ->
                                val w = size.width.toFloat()
                                if (points.size == 1) {
                                    selectedPoint = points.first()
                                    onPointClick(points.first())
                                    return@detectTapGestures
                                }
                                val stepX = w / (points.size - 1).coerceAtLeast(1)
                                val idx = ((tapOffset.x / stepX).roundToInt()).coerceIn(0, points.lastIndex)
                                val tapped = points[idx]
                                if (selectedPoint?.dateIso == tapped.dateIso) {
                                    onPointClick(tapped)
                                } else {
                                    selectedPoint = tapped
                                }
                            }
                        }
                ) {
                    val w = size.width
                    val h = size.height
                    val range = (yMax - yMin).coerceAtLeast(0.001)

                    // Horizontal grid lines
                    for (i in 0..2) {
                        val gy = h * (i / 2f)
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, gy),
                            end = Offset(w, gy),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    // Optional goal reference line
                    if (goalLineValue != null && goalLineValue in yMin..yMax) {
                        val goalY = h - (((goalLineValue - yMin) / range).toFloat() * h)
                        drawLine(
                            color = lineColor.copy(alpha = 0.45f),
                            start = Offset(0f, goalY),
                            end = Offset(w, goalY),
                            strokeWidth = 1.5.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
                        )
                    }

                    val coords = points.mapIndexed { index, pt ->
                        val x = if (points.size == 1) w / 2f else (index.toFloat() / (points.size - 1)) * w
                        val normY = ((pt.value - yMin) / range).toFloat().coerceIn(0f, 1f)
                        val y = h - normY * h
                        Offset(x, y)
                    }

                    if (coords.size >= 2) {
                        val linePath = Path().apply {
                            moveTo(coords.first().x, coords.first().y)
                            for (i in 0 until coords.lastIndex) {
                                val p0 = coords[i]
                                val p1 = coords[i + 1]
                                val cx = (p0.x + p1.x) / 2f
                                cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
                            }
                        }

                        val fillPath = Path().apply {
                            addPath(linePath)
                            lineTo(coords.last().x, h)
                            lineTo(coords.first().x, h)
                            close()
                        }

                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(lineColor.copy(alpha = 0.24f), lineColor.copy(alpha = 0.0f)),
                                startY = 0f,
                                endY = h
                            )
                        )

                        drawPath(
                            path = linePath,
                            color = lineColor,
                            style = Stroke(
                                width = 2.8.dp.toPx(),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }

                    // Draw interactive data points
                    coords.forEachIndexed { idx, center ->
                        val isSelected = selectedPoint?.dateIso == points[idx].dateIso
                        if (isSelected) {
                            drawCircle(
                                color = lineColor.copy(alpha = 0.25f),
                                radius = 10.dp.toPx(),
                                center = center
                            )
                        }
                        drawCircle(
                            color = surfaceColor,
                            radius = if (isSelected) 5.5.dp.toPx() else 4.dp.toPx(),
                            center = center
                        )
                        drawCircle(
                            color = lineColor,
                            radius = if (isSelected) 5.5.dp.toPx() else 4.dp.toPx(),
                            center = center,
                            style = Stroke(width = 2.2.dp.toPx())
                        )
                    }
                }

                // Bottom X-axis sparse labels
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val firstLabel = points.first().label
                    val midLabel = if (points.size >= 3) points[points.size / 2].label else ""
                    val lastLabel = if (points.size >= 2) points.last().label else ""
                    Text(text = firstLabel, style = MaterialTheme.typography.labelSmall, color = labelColor)
                    if (midLabel.isNotEmpty()) {
                        Text(text = midLabel, style = MaterialTheme.typography.labelSmall, color = labelColor)
                    }
                    if (lastLabel.isNotEmpty()) {
                        Text(text = lastLabel, style = MaterialTheme.typography.labelSmall, color = labelColor)
                    }
                }
            }
        }
    }
}

@Composable
fun InteractiveBarChart(
    points: List<ChartPoint>,
    barColor: Color,
    modifier: Modifier = Modifier,
    height: Dp = 180.dp,
    goalLineValue: Double? = null,
    emptyMessage: String = "No data logged yet",
    testTagPrefix: String = "bar_chart",
    onBarClick: (ChartPoint) -> Unit = {}
) {
    val wellnessColors = LocalWellnessColors.current
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val gridColor = wellnessColors.borderLight

    var selectedPoint by remember(points) { mutableStateOf<ChartPoint?>(null) }

    if (points.isEmpty()) {
        ChartEmptyState(
            message = emptyMessage,
            height = height,
            modifier = modifier
        )
        return
    }

    val yMax = maxOf(
        points.maxOf { it.value },
        goalLineValue ?: 0.0,
        1.0
    ) * 1.12

    Column(modifier = modifier.fillMaxWidth()) {
        selectedPoint?.let { pt ->
            Surface(
                color = barColor.copy(alpha = 0.12f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onBarClick(pt) }
                    .testTag("${testTagPrefix}_tooltip")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${WellnessCalculators.formatShortDate(pt.dateIso)}: ${pt.formattedValue}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Open Log",
                            style = MaterialTheme.typography.labelMedium,
                            color = barColor
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = "Open day log",
                            tint = barColor,
                            modifier = Modifier
                                .padding(start = 4.dp)
                                .size(15.dp)
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
        ) {
            Column(
                modifier = Modifier
                    .padding(end = 6.dp, top = 6.dp, bottom = 22.dp)
                    .height(height - 28.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End
            ) {
                Text(text = formatAxisVal(yMax), style = MaterialTheme.typography.labelSmall, color = labelColor)
                Text(text = formatAxisVal(yMax / 2.0), style = MaterialTheme.typography.labelSmall, color = labelColor)
                Text(text = "0", style = MaterialTheme.typography.labelSmall, color = labelColor)
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 20.dp, top = 8.dp, start = 4.dp, end = 4.dp)
                        .testTag(testTagPrefix)
                        .pointerInput(points) {
                            detectTapGestures { tapOffset ->
                                val w = size.width.toFloat()
                                val slotWidth = w / points.size.coerceAtLeast(1)
                                val idx = (tapOffset.x / slotWidth).toInt().coerceIn(0, points.lastIndex)
                                val tapped = points[idx]
                                if (selectedPoint?.dateIso == tapped.dateIso) {
                                    onBarClick(tapped)
                                } else {
                                    selectedPoint = tapped
                                }
                            }
                        }
                ) {
                    val w = size.width
                    val h = size.height

                    for (i in 0..2) {
                        val gy = h * (i / 2f)
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, gy),
                            end = Offset(w, gy),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    if (goalLineValue != null && goalLineValue in 0.0..yMax) {
                        val goalY = h - ((goalLineValue / yMax).toFloat() * h)
                        drawLine(
                            color = barColor.copy(alpha = 0.5f),
                            start = Offset(0f, goalY),
                            end = Offset(w, goalY),
                            strokeWidth = 1.5.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
                        )
                    }

                    val slotWidth = w / points.size.coerceAtLeast(1)
                    val barWidth = (slotWidth * 0.58f).coerceIn(6.dp.toPx(), 28.dp.toPx())

                    points.forEachIndexed { idx, pt ->
                        val ratio = (pt.value / yMax).toFloat().coerceIn(0f, 1f)
                        val barHeight = (ratio * h).coerceAtLeast(if (pt.value > 0) 4.dp.toPx() else 0f)
                        val left = idx * slotWidth + (slotWidth - barWidth) / 2f
                        val top = h - barHeight
                        val isSelected = selectedPoint?.dateIso == pt.dateIso

                        if (barHeight > 0f) {
                            drawRoundRect(
                                color = if (isSelected) barColor else barColor.copy(alpha = 0.78f),
                                topLeft = Offset(left, top),
                                size = Size(barWidth, barHeight),
                                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val firstLabel = points.first().label
                    val midLabel = if (points.size >= 3) points[points.size / 2].label else ""
                    val lastLabel = if (points.size >= 2) points.last().label else ""
                    Text(text = firstLabel, style = MaterialTheme.typography.labelSmall, color = labelColor)
                    if (midLabel.isNotEmpty()) {
                        Text(text = midLabel, style = MaterialTheme.typography.labelSmall, color = labelColor)
                    }
                    if (lastLabel.isNotEmpty()) {
                        Text(text = lastLabel, style = MaterialTheme.typography.labelSmall, color = labelColor)
                    }
                }
            }
        }
    }
}

@Composable
private fun ChartEmptyState(
    message: String,
    height: Dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Outlined.ShowChart,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun formatAxisVal(value: Double): String {
    return when {
        abs(value) >= 1000 -> "${(value / 1000.0).let { String.format("%.1fk", it) }}"
        abs(value - value.roundToInt()) < 0.05 -> value.roundToInt().toString()
        else -> String.format("%.1f", value)
    }
}
