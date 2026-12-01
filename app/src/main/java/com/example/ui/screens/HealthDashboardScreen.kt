package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.HealthLogEntity
import com.example.data.local.UserEntity
import com.example.domain.ChartType
import com.example.domain.HealthMetric
import com.example.domain.InsightSeverity
import com.example.domain.WellnessCalculators
import com.example.domain.WellnessInsight
import com.example.ui.components.CategoryHeatmapCalendar
import com.example.ui.components.ChartPoint
import com.example.ui.components.HeatmapDayCell
import com.example.ui.components.InteractiveBarChart
import com.example.ui.components.InteractiveLineChart
import com.example.ui.components.metricAccentColor
import com.example.ui.components.metricIcon
import com.example.ui.theme.LocalWellnessColors
import com.example.ui.theme.WellnessBlue
import com.example.ui.theme.WellnessGreen
import com.example.ui.theme.WellnessOrange
import com.example.ui.theme.WellnessRed
import java.time.LocalDate
import java.util.Locale

@Composable
fun HealthDashboardScreen(
    user: UserEntity,
    todayLog: HealthLogEntity?,
    allHealthLogs: List<HealthLogEntity>,
    insights: List<WellnessInsight>,
    showSaturdayReminder: Boolean,
    onDismissSaturdayReminder: () -> Unit,
    onOpenTracker: (HealthMetric, String) -> Unit,
    onDeleteTodayMetric: (HealthMetric) -> Unit
) {
    val todayIso = WellnessCalculators.todayIso()
    var showHeatmapsInsteadOfCharts by remember { mutableStateOf(false) }
    var pendingDeleteMetric by remember { mutableStateOf<HealthMetric?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Saturday Morning Weekly Weight & Progress Photo Reminder
        if (showSaturdayReminder) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("saturday_reminder_card")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.NotificationsActive,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(id = R.string.saturday_reminder_title),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = stringResource(id = R.string.saturday_reminder_body),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Button(
                                onClick = { onOpenTracker(HealthMetric.WEIGHT, todayIso) },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Text("Log Weight & Photo", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        IconButton(onClick = onDismissSaturdayReminder) {
                            Icon(Icons.Default.Close, contentDescription = "Dismiss reminder")
                        }
                    }
                }
            }
        }

        // Quick Actions Strip
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Quick Log",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(HealthMetric.entries) { metric ->
                        val accent = metricAccentColor(metric)
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, LocalWellnessColors.current.borderLight),
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onOpenTracker(metric, todayIso) }
                                .testTag("quick_action_${metric.name.lowercase()}")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    color = accent.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = metricIcon(metric),
                                            contentDescription = metric.quickLabel,
                                            tint = accent,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = metric.quickLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4 Quick Stat Cards
        item {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val columns = if (maxWidth > 620.dp) 4 else 2
                val stats = listOf(
                    QuickStatItem(
                        metric = HealthMetric.SLEEP,
                        label = "Sleep Score",
                        value = todayLog?.sleepConsistencyScore?.toString() ?: "—",
                        subtitle = "out of 10"
                    ),
                    QuickStatItem(
                        metric = HealthMetric.STRESS,
                        label = "Stress Level",
                        value = todayLog?.stressLevel?.let { "$it/10" } ?: "—",
                        subtitle = "today's rating"
                    ),
                    QuickStatItem(
                        metric = HealthMetric.SCREEN_TIME,
                        label = "Screen Time",
                        value = WellnessCalculators.formatMinutes(todayLog?.screenTimeTotalMin),
                        subtitle = "of ${WellnessCalculators.formatMinutes(user.goalScreenTimeMax)} max"
                    ),
                    QuickStatItem(
                        metric = HealthMetric.STEPS,
                        label = "Steps",
                        value = WellnessCalculators.formatNumber(todayLog?.steps),
                        subtitle = "of ${WellnessCalculators.formatNumber(user.goalDailySteps)} goal"
                    )
                )
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    stats.chunked(columns).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { stat ->
                                QuickStatCard(
                                    stat = stat,
                                    onClick = { onOpenTracker(stat.metric, todayIso) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Today's Progress Summary Card
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, LocalWellnessColors.current.borderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Today's Progress",
                        style = MaterialTheme.typography.titleMedium
                    )
                    val summaryEntries = listOf(
                        Triple(HealthMetric.SLEEP, "Sleep", formatSleepSummary(todayLog)),
                        Triple(HealthMetric.STRESS, "Stress", todayLog?.stressLevel?.let { "$it / 10" } ?: "Not logged"),
                        Triple(HealthMetric.SCREEN_TIME, "Screen Time", todayLog?.screenTimeTotalMin?.let { WellnessCalculators.formatMinutes(it) } ?: "Not logged"),
                        Triple(HealthMetric.STEPS, "Steps", todayLog?.steps?.let { WellnessCalculators.formatNumber(it) } ?: "Not logged"),
                        Triple(HealthMetric.CALORIES, "Calories", todayLog?.caloriesConsumed?.let { "$it cal" } ?: "Not logged"),
                        Triple(HealthMetric.EXERCISE, "Exercise", formatExerciseSummary(todayLog)),
                        Triple(HealthMetric.HYDRATION, "Hydration", todayLog?.hydrationLevel?.let { "$it / 10" } ?: "Not logged"),
                        Triple(HealthMetric.WEIGHT, if (user.weightTrackingMode == "BODY_FAT") "Body Fat" else "Weight", formatWeightSummary(todayLog, user))
                    )
                    summaryEntries.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { (metric, label, value) ->
                                Surface(
                                    color = MaterialTheme.colorScheme.background,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onOpenTracker(metric, todayIso) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = metricIcon(metric),
                                            contentDescription = label,
                                            tint = metricAccentColor(metric),
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = value,
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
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

        // Today's Insights Preview
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, LocalWellnessColors.current.borderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(
                            imageVector = Icons.Outlined.Lightbulb,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text("Today's Insights", style = MaterialTheme.typography.titleMedium)
                    }
                    if (insights.isEmpty()) {
                        Text(
                            text = "Log your health metrics today to unlock personalized insights.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        insights.take(3).forEachIndexed { idx, insight ->
                            if (idx > 0) HorizontalDivider(color = LocalWellnessColors.current.borderLight)
                            Row(
                                modifier = Modifier.padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = if (insight.severity == InsightSeverity.WARNING) Icons.Outlined.WarningAmber else Icons.Outlined.Lightbulb,
                                    contentDescription = null,
                                    tint = when (insight.severity) {
                                        InsightSeverity.POSITIVE -> WellnessGreen
                                        InsightSeverity.WARNING -> WellnessOrange
                                        InsightSeverity.INFO -> MaterialTheme.colorScheme.primary
                                    },
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = insight.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        // Trackers Header + Chart / Heatmap Toggle
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Trackers (14-Day & Heatmap)",
                    style = MaterialTheme.typography.titleMedium
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = !showHeatmapsInsteadOfCharts,
                        onClick = { showHeatmapsInsteadOfCharts = false },
                        label = { Text("Charts") },
                        leadingIcon = {
                            Icon(Icons.Outlined.ShowChart, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        modifier = Modifier.testTag("toggle_charts_view")
                    )
                    FilterChip(
                        selected = showHeatmapsInsteadOfCharts,
                        onClick = { showHeatmapsInsteadOfCharts = true },
                        label = { Text("Heatmaps") },
                        leadingIcon = {
                            Icon(Icons.Outlined.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        modifier = Modifier.testTag("toggle_heatmaps_view")
                    )
                }
            }
        }

        // 8 Tracker Cards
        items(HealthMetric.entries, key = { it.name }) { metric ->
            TrackerDashboardCard(
                metric = metric,
                user = user,
                todayLog = todayLog,
                allHealthLogs = allHealthLogs,
                showHeatmap = showHeatmapsInsteadOfCharts || metric == HealthMetric.SLEEP,
                onCardClick = { onOpenTracker(metric, todayIso) },
                onDateSelected = { dateIso -> onOpenTracker(metric, dateIso) },
                onRequestDeleteToday = { pendingDeleteMetric = metric }
            )
        }
    }

    pendingDeleteMetric?.let { metric ->
        AlertDialog(
            onDismissRequest = { pendingDeleteMetric = null },
            title = { Text("Delete Today's ${metric.title}?") },
            text = { Text("This will remove today's logged ${metric.title.lowercase()} entry.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteTodayMetric(metric)
                        pendingDeleteMetric = null
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteMetric = null }) { Text("Cancel") }
            }
        )
    }
}

private data class QuickStatItem(
    val metric: HealthMetric,
    val label: String,
    val value: String,
    val subtitle: String
)

@Composable
private fun QuickStatCard(
    stat: QuickStatItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = metricAccentColor(stat.metric)
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, LocalWellnessColors.current.borderLight),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("stat_card_${stat.metric.name.lowercase()}")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                color = accent.copy(alpha = 0.14f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = metricIcon(stat.metric),
                        contentDescription = stat.label,
                        tint = accent,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Column {
                Text(
                    text = stat.label.uppercase(Locale.getDefault()),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = stat.value,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stat.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun TrackerDashboardCard(
    metric: HealthMetric,
    user: UserEntity,
    todayLog: HealthLogEntity?,
    allHealthLogs: List<HealthLogEntity>,
    showHeatmap: Boolean,
    onCardClick: () -> Unit,
    onDateSelected: (String) -> Unit,
    onRequestDeleteToday: () -> Unit
) {
    val accent = metricAccentColor(metric)
    val today = LocalDate.now()
    val cutoff14 = today.minusDays(13)
    val logsByDate = remember(allHealthLogs) { allHealthLogs.associateBy { it.logDate } }

    val chartPoints = remember(allHealthLogs, metric, user.weightTrackingMode) {
        allHealthLogs
            .filter { !LocalDate.parse(it.logDate).isBefore(cutoff14) }
            .sortedBy { it.logDate }
            .mapNotNull { log ->
                val value: Double? = when (metric) {
                    HealthMetric.SLEEP -> log.sleepHours
                    HealthMetric.STRESS -> log.stressLevel?.toDouble()
                    HealthMetric.SCREEN_TIME -> log.screenTimeTotalMin?.toDouble()
                    HealthMetric.STEPS -> log.steps?.toDouble()
                    HealthMetric.CALORIES -> log.caloriesConsumed?.toDouble()
                    HealthMetric.EXERCISE -> {
                        val total = (log.exerciseWeightTrainingMin ?: 0) +
                            (log.exerciseCardioMin ?: 0) +
                            (log.exerciseOutdoorMin ?: 0)
                        if (total > 0) total.toDouble() else null
                    }
                    HealthMetric.HYDRATION -> log.hydrationLevel?.toDouble()
                    HealthMetric.WEIGHT -> if (user.weightTrackingMode == "BODY_FAT") log.bodyFatPct else log.weightLbs
                }
                value?.let {
                    val unitLabel = if (metric == HealthMetric.WEIGHT && user.weightTrackingMode == "BODY_FAT") "%" else metric.unit
                    ChartPoint(
                        dateIso = log.logDate,
                        label = WellnessCalculators.formatShortDate(log.logDate),
                        value = it,
                        formattedValue = "${if (it % 1.0 == 0.0) it.toInt() else String.format(Locale.US, "%.1f", it)} $unitLabel"
                    )
                }
            }
    }

    val hasTodayValue = remember(todayLog, metric) {
        when (metric) {
            HealthMetric.SLEEP -> todayLog?.sleepHours != null || todayLog?.sleepBedtime != null
            HealthMetric.STRESS -> todayLog?.stressLevel != null
            HealthMetric.SCREEN_TIME -> todayLog?.screenTimeTotalMin != null
            HealthMetric.STEPS -> todayLog?.steps != null
            HealthMetric.CALORIES -> todayLog?.caloriesConsumed != null
            HealthMetric.EXERCISE -> ((todayLog?.exerciseWeightTrainingMin ?: 0) + (todayLog?.exerciseCardioMin ?: 0) + (todayLog?.exerciseOutdoorMin ?: 0)) > 0
            HealthMetric.HYDRATION -> todayLog?.hydrationLevel != null
            HealthMetric.WEIGHT -> todayLog?.weightLbs != null || todayLog?.bodyFatPct != null
        }
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, LocalWellnessColors.current.borderLight),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onCardClick)
            .testTag("tracker_card_${metric.name.lowercase()}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = metricIcon(metric),
                    contentDescription = metric.title,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = if (metric == HealthMetric.WEIGHT && user.weightTrackingMode == "BODY_FAT") "Body Fat %" else metric.title,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                if (hasTodayValue) {
                    IconButton(
                        onClick = onRequestDeleteToday,
                        modifier = Modifier.testTag("delete_today_${metric.name.lowercase()}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Delete today's ${metric.title}",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (showHeatmap) {
                val cells = remember(logsByDate, metric, today) {
                    (27 downTo 0).map { offset ->
                        val d = today.minusDays(offset.toLong())
                        val entry = logsByDate[d.toString()]
                        if (metric == HealthMetric.SLEEP) {
                            val color = when {
                                entry == null || (entry.sleepBedtime == null && entry.sleepWaketime == null) -> null
                                entry.sleepBedOnTime == true && entry.sleepWakeOnTime == true -> WellnessGreen
                                entry.sleepBedOnTime == true -> WellnessBlue
                                entry.sleepWakeOnTime == true -> WellnessOrange
                                else -> WellnessRed
                            }
                            HeatmapDayCell(date = d, color = color)
                        } else {
                            val logged = when (metric) {
                                HealthMetric.STRESS -> entry?.stressLevel != null
                                HealthMetric.SCREEN_TIME -> entry?.screenTimeTotalMin != null
                                HealthMetric.STEPS -> entry?.steps != null
                                HealthMetric.CALORIES -> entry?.caloriesConsumed != null
                                HealthMetric.EXERCISE -> ((entry?.exerciseWeightTrainingMin ?: 0) + (entry?.exerciseCardioMin ?: 0) + (entry?.exerciseOutdoorMin ?: 0)) > 0
                                HealthMetric.HYDRATION -> entry?.hydrationLevel != null
                                HealthMetric.WEIGHT -> entry?.weightLbs != null || entry?.bodyFatPct != null
                                HealthMetric.SLEEP -> false
                            }
                            HeatmapDayCell(
                                date = d,
                                color = if (logged) accent else null,
                                intensity = if (logged) 1f else 0f
                            )
                        }
                    }
                }
                CategoryHeatmapCalendar(
                    cells = cells,
                    baseColor = accent,
                    compact = true,
                    showLegend = metric == HealthMetric.SLEEP,
                    isSleepLegend = metric == HealthMetric.SLEEP,
                    onDayClick = { onDateSelected(it.toString()) }
                )
                if (metric == HealthMetric.SLEEP) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = formatSleepSummary(todayLog),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                val goalLine = when (metric) {
                    HealthMetric.STEPS -> user.goalDailySteps.toDouble()
                    HealthMetric.CALORIES -> user.goalCaloriesDaily.toDouble()
                    HealthMetric.EXERCISE -> user.goalExerciseMinPerDay.toDouble()
                    HealthMetric.SCREEN_TIME -> user.goalScreenTimeMax.toDouble()
                    else -> null
                }
                if (metric.chartType == ChartType.LINE) {
                    InteractiveLineChart(
                        points = chartPoints,
                        lineColor = accent,
                        height = 150.dp,
                        fixedMinY = if (metric == HealthMetric.STRESS || metric == HealthMetric.HYDRATION) 0.0 else null,
                        fixedMaxY = if (metric == HealthMetric.STRESS || metric == HealthMetric.HYDRATION) 10.0 else null,
                        goalLineValue = goalLine,
                        emptyMessage = "Tap to log your first ${metric.title.lowercase()} entry",
                        testTagPrefix = "chart_${metric.name.lowercase()}",
                        onPointClick = { pt -> onDateSelected(pt.dateIso) }
                    )
                } else {
                    InteractiveBarChart(
                        points = chartPoints,
                        barColor = accent,
                        height = 150.dp,
                        goalLineValue = goalLine,
                        emptyMessage = "Tap to log your first ${metric.title.lowercase()} entry",
                        testTagPrefix = "chart_${metric.name.lowercase()}",
                        onBarClick = { pt -> onDateSelected(pt.dateIso) }
                    )
                }
            }
        }
    }
}

private fun formatSleepSummary(log: HealthLogEntity?): String {
    if (log == null) return "Not logged"
    val parts = mutableListOf<String>()
    log.sleepBedtime?.let { parts.add("Bed $it") }
    log.sleepWaketime?.let { parts.add("Wake $it") }
    log.sleepHours?.let { parts.add("${it}h") }
    return if (parts.isEmpty()) "Not logged" else parts.joinToString(" · ")
}

private fun formatExerciseSummary(log: HealthLogEntity?): String {
    if (log == null) return "Not logged"
    val total = (log.exerciseWeightTrainingMin ?: 0) +
        (log.exerciseCardioMin ?: 0) +
        (log.exerciseOutdoorMin ?: 0)
    return if (total > 0) "$total min" else "Not logged"
}

private fun formatWeightSummary(log: HealthLogEntity?, user: UserEntity): String {
    if (log == null) return "Not logged"
    return if (user.weightTrackingMode == "BODY_FAT") {
        log.bodyFatPct?.let { "$it%" } ?: "Not logged"
    } else {
        log.weightLbs?.let { "$it lbs" } ?: "Not logged"
    }
}
