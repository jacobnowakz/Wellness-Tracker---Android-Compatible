package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.HealthLogEntity
import com.example.data.local.UserEntity
import com.example.domain.HealthMetric
import com.example.domain.InsightSeverity
import com.example.domain.InsightsTrendMetric
import com.example.domain.WellnessCalculators
import com.example.domain.WellnessInsight
import com.example.ui.components.ChartPoint
import com.example.ui.components.InteractiveLineChart
import com.example.ui.theme.LocalWellnessColors
import com.example.ui.theme.WellnessBlue
import com.example.ui.theme.WellnessGreen
import com.example.ui.theme.WellnessIndigo
import com.example.ui.theme.WellnessOrange
import com.example.ui.theme.WellnessPink
import java.time.LocalDate
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InsightsScreen(
    user: UserEntity,
    allHealthLogs: List<HealthLogEntity>,
    insights: List<WellnessInsight>,
    onOpenTrackerForDate: (HealthMetric, String) -> Unit
) {
    var selectedMetric by remember { mutableStateOf(InsightsTrendMetric.STEPS) }
    var dropdownExpanded by remember { mutableStateOf(false) }

    val cutoff30 = remember { LocalDate.now().minusDays(29) }
    val trendPoints = remember(allHealthLogs, selectedMetric) {
        allHealthLogs
            .filter { !LocalDate.parse(it.logDate).isBefore(cutoff30) }
            .sortedBy { it.logDate }
            .mapNotNull { log ->
                val raw: Double? = when (selectedMetric) {
                    InsightsTrendMetric.STEPS -> log.steps?.toDouble()
                    InsightsTrendMetric.SLEEP_HOURS -> log.sleepHours
                    InsightsTrendMetric.SLEEP_CONSISTENCY -> log.sleepConsistencyScore
                    InsightsTrendMetric.STRESS -> log.stressLevel?.toDouble()
                    InsightsTrendMetric.CALORIES -> log.caloriesConsumed?.toDouble()
                    InsightsTrendMetric.EXERCISE -> {
                        val t = (log.exerciseWeightTrainingMin ?: 0) + (log.exerciseCardioMin ?: 0) + (log.exerciseOutdoorMin ?: 0)
                        if (t > 0) t.toDouble() else null
                    }
                    InsightsTrendMetric.SCREEN_TIME -> log.screenTimeTotalMin?.toDouble()
                    InsightsTrendMetric.HYDRATION -> log.hydrationLevel?.toDouble()
                    InsightsTrendMetric.WEIGHT -> log.weightLbs
                    InsightsTrendMetric.BODY_FAT -> log.bodyFatPct
                }
                raw?.let {
                    ChartPoint(
                        dateIso = log.logDate,
                        label = WellnessCalculators.formatShortDate(log.logDate),
                        value = it,
                        formattedValue = "${if (it % 1.0 == 0.0) it.toInt() else String.format(Locale.US, "%.1f", it)} ${selectedMetric.unit}"
                    )
                }
            }
    }

    val targetMetric = remember(selectedMetric) {
        when (selectedMetric) {
            InsightsTrendMetric.STEPS -> HealthMetric.STEPS
            InsightsTrendMetric.SLEEP_HOURS, InsightsTrendMetric.SLEEP_CONSISTENCY -> HealthMetric.SLEEP
            InsightsTrendMetric.STRESS -> HealthMetric.STRESS
            InsightsTrendMetric.CALORIES -> HealthMetric.CALORIES
            InsightsTrendMetric.EXERCISE -> HealthMetric.EXERCISE
            InsightsTrendMetric.SCREEN_TIME -> HealthMetric.SCREEN_TIME
            InsightsTrendMetric.HYDRATION -> HealthMetric.HYDRATION
            InsightsTrendMetric.WEIGHT, InsightsTrendMetric.BODY_FAT -> HealthMetric.WEIGHT
        }
    }

    val lineColor = when (selectedMetric) {
        InsightsTrendMetric.STEPS -> WellnessGreen
        InsightsTrendMetric.SLEEP_HOURS, InsightsTrendMetric.SLEEP_CONSISTENCY, InsightsTrendMetric.EXERCISE -> WellnessIndigo
        InsightsTrendMetric.STRESS, InsightsTrendMetric.CALORIES -> WellnessOrange
        InsightsTrendMetric.SCREEN_TIME, InsightsTrendMetric.HYDRATION -> WellnessBlue
        InsightsTrendMetric.WEIGHT, InsightsTrendMetric.BODY_FAT -> WellnessPink
    }

    val goalLine = when (selectedMetric) {
        InsightsTrendMetric.STEPS -> user.goalDailySteps.toDouble()
        InsightsTrendMetric.CALORIES -> user.goalCaloriesDaily.toDouble()
        InsightsTrendMetric.EXERCISE -> user.goalExerciseMinPerDay.toDouble()
        InsightsTrendMetric.SCREEN_TIME -> user.goalScreenTimeMax.toDouble()
        else -> null
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("30-Day Trend Explorer", style = MaterialTheme.typography.titleMedium)
        }

        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, LocalWellnessColors.current.borderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ExposedDropdownMenuBox(
                        expanded = dropdownExpanded,
                        onExpandedChange = { dropdownExpanded = !dropdownExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedMetric.title,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Select Tracker") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .testTag("insights_metric_dropdown")
                        )
                        ExposedDropdownMenu(
                            expanded = dropdownExpanded,
                            onDismissRequest = { dropdownExpanded = false }
                        ) {
                            InsightsTrendMetric.entries.forEach { m ->
                                DropdownMenuItem(
                                    text = { Text(m.title) },
                                    onClick = {
                                        selectedMetric = m
                                        dropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    InteractiveLineChart(
                        points = trendPoints,
                        lineColor = lineColor,
                        height = 220.dp,
                        fixedMinY = if (selectedMetric in listOf(InsightsTrendMetric.STRESS, InsightsTrendMetric.HYDRATION, InsightsTrendMetric.SLEEP_CONSISTENCY)) 0.0 else null,
                        fixedMaxY = if (selectedMetric in listOf(InsightsTrendMetric.STRESS, InsightsTrendMetric.HYDRATION, InsightsTrendMetric.SLEEP_CONSISTENCY)) 10.0 else null,
                        goalLineValue = goalLine,
                        emptyMessage = "No ${selectedMetric.title.lowercase()} logs in the last 30 days",
                        testTagPrefix = "insights_trend_chart",
                        onPointClick = { pt -> onOpenTrackerForDate(targetMetric, pt.dateIso) }
                    )

                    Text(
                        text = "Tap any point on the chart to inspect and open that day's ${selectedMetric.title.lowercase()} log.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text("Weekly Overview & Threshold Alerts", style = MaterialTheme.typography.titleMedium)
        }

        if (insights.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, LocalWellnessColors.current.borderLight),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Log more health data to see weekly comparisons and threshold alerts.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(insights, key = { it.id }) { insight ->
                val icon = when (insight.severity) {
                    InsightSeverity.POSITIVE -> Icons.Outlined.CheckCircleOutline
                    InsightSeverity.WARNING -> Icons.Outlined.WarningAmber
                    InsightSeverity.INFO -> Icons.Outlined.Lightbulb
                }
                val tint = when (insight.severity) {
                    InsightSeverity.POSITIVE -> WellnessGreen
                    InsightSeverity.WARNING -> WellnessOrange
                    InsightSeverity.INFO -> MaterialTheme.colorScheme.primary
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, LocalWellnessColors.current.borderLight),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = insight.category,
                            tint = tint,
                            modifier = Modifier.size(22.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = insight.category,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = tint
                            )
                            Text(
                                text = insight.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}
