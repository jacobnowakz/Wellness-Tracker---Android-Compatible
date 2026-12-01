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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.ProductivityLogEntity
import com.example.domain.ProductivitySummaryStats
import com.example.domain.WellnessCalculators
import com.example.ui.components.CategoryHeatmapCalendar
import com.example.ui.components.ChartPoint
import com.example.ui.components.HeatmapDayCell
import com.example.ui.components.InteractiveBarChart
import com.example.ui.theme.LocalWellnessColors
import com.example.ui.theme.WellnessBlue
import java.time.LocalDate
import java.util.Locale

private val DEFAULT_CATEGORIES = listOf("Work", "Studying", "Chores")

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProductivityScreen(
    allLogs: List<ProductivityLogEntity>,
    runningTimers: List<ProductivityLogEntity>,
    stats: ProductivitySummaryStats,
    currentTimeMillis: Long,
    onStartTimer: (String) -> Unit,
    onStopTimer: (Long) -> Unit,
    onCancelTimer: (Long) -> Unit,
    onAddManualEntry: (String, String, Int) -> Unit,
    onUpdateEntry: (ProductivityLogEntity) -> Unit,
    onDeleteEntry: (Long) -> Unit
) {
    val todayIso = WellnessCalculators.todayIso()
    val allCategories = remember(allLogs) {
        (DEFAULT_CATEGORIES + allLogs.map { it.category }).distinct()
    }

    var selectedCategoryFilter by remember { mutableStateOf("All Categories") }
    var filterDropdownExpanded by remember { mutableStateOf(false) }

    var showNewTimerDialog by remember { mutableStateOf(false) }
    var showManualAddDialog by remember { mutableStateOf(false) }
    var selectedDaySheetDate by remember { mutableStateOf<String?>(null) }
    var editingEntry by remember { mutableStateOf<ProductivityLogEntity?>(null) }

    val completedLogs = remember(allLogs) { allLogs.filter { !it.isRunning && it.minutesTracked > 0 } }
    val filteredLogs = remember(completedLogs, selectedCategoryFilter) {
        if (selectedCategoryFilter == "All Categories") completedLogs
        else completedLogs.filter { it.category.equals(selectedCategoryFilter, ignoreCase = true) }
    }

    val todayLogs = remember(completedLogs, todayIso) {
        completedLogs.filter { it.logDate == todayIso }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Action Bar: Start Timer & Add Manual Entry
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { showNewTimerDialog = true },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("new_timer_button")
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("New Timer")
                }
                OutlinedButton(
                    onClick = { showManualAddDialog = true },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("add_manual_time_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Log Time")
                }
            }
        }

        // Active Timers
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, LocalWellnessColors.current.borderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("Active Timers", style = MaterialTheme.typography.titleMedium)
                    }
                    if (runningTimers.isEmpty()) {
                        Text(
                            text = "No active timers. Tap \"New Timer\" to start tracking.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        runningTimers.forEach { timer ->
                            val startMs = timer.startedAtEpochMs ?: currentTimeMillis
                            val elapsedSec = ((currentTimeMillis - startMs) / 1000L).coerceAtLeast(0L)
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(
                                            text = timer.category,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        Text(
                                            text = "${WellnessCalculators.formatElapsedSeconds(elapsedSec)} elapsed",
                                            style = MaterialTheme.typography.headlineSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Button(
                                            onClick = { onStopTimer(timer.id) },
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                            modifier = Modifier.testTag("stop_timer_${timer.id}")
                                        ) {
                                            Icon(Icons.Default.Stop, contentDescription = "Stop", modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Stop")
                                        }
                                        IconButton(onClick = { onCancelTimer(timer.id) }) {
                                            Icon(Icons.Default.DeleteOutline, contentDescription = "Discard timer")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Category Filter Dropdown + Bar Chart (14 days, clickable bars)
        item {
            val today = LocalDate.now()
            val last14Days = remember(today) { (13 downTo 0).map { today.minusDays(it.toLong()) } }
            val minutesByDay = remember(filteredLogs) {
                filteredLogs.groupBy { it.logDate }.mapValues { (_, list) -> list.sumOf { it.minutesTracked } }
            }
            val barPoints = remember(last14Days, minutesByDay) {
                last14Days.map { d ->
                    val iso = d.toString()
                    val mins = minutesByDay[iso] ?: 0
                    ChartPoint(
                        dateIso = iso,
                        label = WellnessCalculators.formatShortDate(iso),
                        value = mins.toDouble(),
                        formattedValue = if (mins > 0) WellnessCalculators.formatMinutes(mins) else "0m"
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, LocalWellnessColors.current.borderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("14-Day Activity", style = MaterialTheme.typography.titleMedium)
                    }

                    ExposedDropdownMenuBox(
                        expanded = filterDropdownExpanded,
                        onExpandedChange = { filterDropdownExpanded = !filterDropdownExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedCategoryFilter,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Category Filter") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = filterDropdownExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .testTag("productivity_category_dropdown")
                        )
                        ExposedDropdownMenu(
                            expanded = filterDropdownExpanded,
                            onDismissRequest = { filterDropdownExpanded = false }
                        ) {
                            (listOf("All Categories") + allCategories).forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text(cat) },
                                    onClick = {
                                        selectedCategoryFilter = cat
                                        filterDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    InteractiveBarChart(
                        points = barPoints,
                        barColor = WellnessBlue,
                        height = 190.dp,
                        emptyMessage = "No tracked sessions yet",
                        testTagPrefix = "productivity_bar_chart",
                        onBarClick = { pt -> selectedDaySheetDate = pt.dateIso }
                    )
                    Text(
                        text = "Tap any bar to view or adjust that day's entries.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Intensity Heatmap Calendar (28 days)
        item {
            val today = LocalDate.now()
            val minutesByDay = remember(filteredLogs) {
                filteredLogs.groupBy { it.logDate }.mapValues { (_, list) -> list.sumOf { it.minutesTracked } }
            }
            val maxDailyMins = (minutesByDay.values.maxOrNull() ?: 120).coerceAtLeast(60)
            val cells = remember(minutesByDay, today, maxDailyMins) {
                (27 downTo 0).map { offset ->
                    val d = today.minusDays(offset.toLong())
                    val mins = minutesByDay[d.toString()] ?: 0
                    val intensity = if (mins <= 0) 0f else (mins.toFloat() / maxDailyMins).coerceIn(0.15f, 1f)
                    HeatmapDayCell(date = d, color = null, intensity = intensity)
                }
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, LocalWellnessColors.current.borderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "28-Day Heatmap · $selectedCategoryFilter",
                        style = MaterialTheme.typography.titleMedium
                    )
                    CategoryHeatmapCalendar(
                        cells = cells,
                        baseColor = WellnessBlue,
                        compact = false,
                        showLegend = true,
                        onDayClick = { d -> selectedDaySheetDate = d.toString() }
                    )
                }
            }
        }

        // Productivity Insights
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, LocalWellnessColors.current.borderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.Analytics, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("Productivity Insights", style = MaterialTheme.typography.titleMedium)
                    }
                    InsightStatRow("7-Day Average", WellnessCalculators.formatMinutes(stats.sevenDayAvgMinutes).let { if (it == "—") "0m/day" else "$it/day" })
                    HorizontalDivider(color = LocalWellnessColors.current.borderLight)
                    InsightStatRow("Avg per Work Day", WellnessCalculators.formatMinutes(stats.workdayAvgMinutes).let { if (it == "—") "0m/day" else "$it/day" })
                    HorizontalDivider(color = LocalWellnessColors.current.borderLight)
                    InsightStatRow("Most Productive Day", stats.mostProductiveDay ?: "Log more days")
                    HorizontalDivider(color = LocalWellnessColors.current.borderLight)
                    InsightStatRow("Least Productive Day", stats.leastProductiveDay ?: "Log more days")
                    HorizontalDivider(color = LocalWellnessColors.current.borderLight)
                    InsightStatRow("Most Productive Time", stats.mostProductiveTimeOfDay ?: "Use timers to detect")
                }
            }
        }

        // Today's Logged Sessions
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, LocalWellnessColors.current.borderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Today's Sessions", style = MaterialTheme.typography.titleMedium)
                        TextButton(onClick = { selectedDaySheetDate = todayIso }) {
                            Text("Manage All")
                        }
                    }
                    if (todayLogs.isEmpty()) {
                        Text(
                            text = "No completed sessions logged today.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        todayLogs.forEach { entry ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { editingEntry = entry }
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Icon(Icons.Outlined.AccessTime, contentDescription = null, tint = WellnessBlue, modifier = Modifier.size(18.dp))
                                    Text(entry.category, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = WellnessCalculators.formatMinutes(entry.minutesTracked),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    IconButton(onClick = { editingEntry = entry }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit entry", modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(onClick = { onDeleteEntry(entry.id) }) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete entry", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Start New Timer Dialog
    if (showNewTimerDialog) {
        var selectedCat by remember { mutableStateOf("Work") }
        var customCat by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewTimerDialog = false },
            title = { Text("Start Focus Timer") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Choose or enter a category:", style = MaterialTheme.typography.bodySmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        allCategories.forEach { cat ->
                            FilterChip(
                                selected = selectedCat == cat && customCat.isBlank(),
                                onClick = {
                                    selectedCat = cat
                                    customCat = ""
                                },
                                label = { Text(cat) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = customCat,
                        onValueChange = { customCat = it },
                        label = { Text("Or custom category") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val cat = customCat.trim().ifBlank { selectedCat }
                        onStartTimer(cat)
                        showNewTimerDialog = false
                    },
                    modifier = Modifier.testTag("confirm_start_timer_button")
                ) {
                    Text("Start Timer")
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewTimerDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Add Manual Entry Dialog
    if (showManualAddDialog) {
        var selectedCat by remember { mutableStateOf("Work") }
        var customCat by remember { mutableStateOf("") }
        var minutesText by remember { mutableStateOf("30") }
        AlertDialog(
            onDismissRequest = { showManualAddDialog = false },
            title = { Text("Log Productivity Time") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        allCategories.forEach { cat ->
                            FilterChip(
                                selected = selectedCat == cat && customCat.isBlank(),
                                onClick = {
                                    selectedCat = cat
                                    customCat = ""
                                },
                                label = { Text(cat) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = customCat,
                        onValueChange = { customCat = it },
                        label = { Text("Or custom category") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = minutesText,
                        onValueChange = { minutesText = it.filter(Char::isDigit) },
                        label = { Text("Minutes tracked") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("manual_minutes_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val mins = minutesText.toIntOrNull() ?: 0
                        if (mins > 0) {
                            onAddManualEntry(todayIso, customCat.trim().ifBlank { selectedCat }, mins)
                            showManualAddDialog = false
                        }
                    },
                    enabled = (minutesText.toIntOrNull() ?: 0) > 0,
                    modifier = Modifier.testTag("confirm_manual_time_button")
                ) {
                    Text("Save Entry")
                }
            },
            dismissButton = {
                TextButton(onClick = { showManualAddDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Day Log Bottom Sheet (opened by clicking any bar or heatmap cell)
    selectedDaySheetDate?.let { dateIso ->
        val dayLogs = completedLogs.filter { it.logDate == dateIso }
        ModalBottomSheet(
            onDismissRequest = { selectedDaySheetDate = null },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Productivity · $dateIso", style = MaterialTheme.typography.headlineSmall)
                    OutlinedButton(
                        onClick = {
                            onAddManualEntry(dateIso, if (selectedCategoryFilter == "All Categories") "Work" else selectedCategoryFilter, 30)
                        }
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("+30m")
                    }
                }
                if (dayLogs.isEmpty()) {
                    Text(
                        text = "No entries logged for $dateIso. Tap +30m to add one.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    dayLogs.forEach { entry ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(entry.category, style = MaterialTheme.typography.titleSmall)
                                    Text(WellnessCalculators.formatMinutes(entry.minutesTracked), style = MaterialTheme.typography.bodySmall)
                                }
                                Row {
                                    IconButton(onClick = { editingEntry = entry }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit")
                                    }
                                    IconButton(onClick = { onDeleteEntry(entry.id) }) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Edit Entry Dialog
    editingEntry?.let { entry ->
        var catText by remember(entry) { mutableStateOf(entry.category) }
        var minsText by remember(entry) { mutableStateOf(entry.minutesTracked.toString()) }
        AlertDialog(
            onDismissRequest = { editingEntry = null },
            title = { Text("Adjust Time Entry") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = catText,
                        onValueChange = { catText = it },
                        label = { Text("Category") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = minsText,
                        onValueChange = { minsText = it.filter(Char::isDigit) },
                        label = { Text("Minutes") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val mins = minsText.toIntOrNull() ?: entry.minutesTracked
                        onUpdateEntry(entry.copy(category = catText.trim().ifBlank { entry.category }, minutesTracked = mins.coerceAtLeast(1)))
                        editingEntry = null
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingEntry = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun InsightStatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
    }
}
