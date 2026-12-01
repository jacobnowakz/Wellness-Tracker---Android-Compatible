package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalWellnessColors
import com.example.ui.theme.WellnessBlue
import com.example.ui.theme.WellnessGreen
import com.example.ui.theme.WellnessOrange
import com.example.ui.theme.WellnessRed
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

data class HeatmapDayCell(
    val date: LocalDate,
    val color: Color?,
    val intensity: Float = 0f, // 0f = empty, 0.1..1.0 = filled
    val tooltip: String = ""
)

@Composable
fun CategoryHeatmapCalendar(
    cells: List<HeatmapDayCell>,
    baseColor: Color,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    showLegend: Boolean = false,
    isSleepLegend: Boolean = false,
    onDayClick: (LocalDate) -> Unit = {}
) {
    val wellnessColors = LocalWellnessColors.current
    val today = LocalDate.now()
    val rows = cells.chunked(7)

    Column(modifier = modifier.fillMaxWidth()) {
        if (!compact && cells.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                cells.take(7).forEach { cell ->
                    Text(
                        text = cell.date.dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.getDefault()),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp)) {
            rows.forEach { week ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp)
                ) {
                    week.forEach { cell ->
                        val resolvedColor = when {
                            cell.color != null -> cell.color
                            cell.intensity > 0f -> baseColor.copy(alpha = (0.28f + 0.72f * cell.intensity).coerceIn(0.28f, 1f))
                            else -> wellnessColors.heatmapEmpty
                        }
                        val isToday = cell.date == today
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(if (compact) 4.dp else 7.dp))
                                .background(resolvedColor)
                                .then(
                                    if (isToday) {
                                        Modifier.border(
                                            width = 1.5.dp,
                                            color = MaterialTheme.colorScheme.primary,
                                            shape = RoundedCornerShape(if (compact) 4.dp else 7.dp)
                                        )
                                    } else Modifier
                                )
                                .clickable { onDayClick(cell.date) }
                                .testTag("heatmap_cell_${cell.date}"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!compact) {
                                Text(
                                    text = cell.date.dayOfMonth.toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                                    color = if (cell.color != null || cell.intensity > 0.45f) {
                                        Color.White
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                            }
                        }
                    }
                    repeat(7 - week.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        if (showLegend) {
            Spacer(modifier = Modifier.height(10.dp))
            if (isSleepLegend) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LegendDot(color = WellnessGreen, label = "Both on time")
                    LegendDot(color = WellnessBlue, label = "Bedtime")
                    LegendDot(color = WellnessOrange, label = "Wake")
                    LegendDot(color = WellnessRed, label = "Missed")
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Less",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    listOf(0f, 0.3f, 0.6f, 1f).forEach { lvl ->
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(
                                    if (lvl == 0f) wellnessColors.heatmapEmpty
                                    else baseColor.copy(alpha = 0.28f + 0.72f * lvl)
                                )
                        )
                    }
                    Text(
                        text = "More",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
