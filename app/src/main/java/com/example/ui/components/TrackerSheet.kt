package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.MonitorWeight
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.HealthLogEntity
import com.example.data.local.ProgressPhotoEntity
import com.example.data.local.UserEntity
import com.example.domain.HealthMetric
import com.example.domain.WellnessCalculators
import com.example.ui.theme.LocalWellnessColors
import com.example.ui.theme.WellnessBlue
import com.example.ui.theme.WellnessGreen
import com.example.ui.theme.WellnessIndigo
import com.example.ui.theme.WellnessOrange
import com.example.ui.theme.WellnessPink
import com.example.ui.theme.WellnessRed
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackerModalSheet(
    metric: HealthMetric,
    selectedDateIso: String,
    onDateChange: (String) -> Unit,
    user: UserEntity,
    allHealthLogs: List<HealthLogEntity>,
    progressPhotos: List<ProgressPhotoEntity>,
    parsePerAppJson: (String?) -> Map<String, Int>,
    onSaveSleep: (String, String, String, Double?) -> Unit,
    onSaveStress: (String, Int) -> Unit,
    onSaveScreenTime: (String, Int?, Map<String, Int>) -> Unit,
    onSaveSteps: (String, Int) -> Unit,
    onSaveCalories: (String, Int) -> Unit,
    onSaveExercise: (String, Int, Int, Int) -> Unit,
    onSaveHydration: (String, Int) -> Unit,
    onSaveWeight: (String, Double?, Double?) -> Unit,
    onSwitchWeightMode: (String) -> Unit,
    onAddProgressPhoto: (String, Uri, Double?, Double?, String) -> Unit,
    onDeleteProgressPhoto: (ProgressPhotoEntity) -> Unit,
    onDeleteMetric: (String, HealthMetric) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val logForDate = remember(allHealthLogs, selectedDateIso) {
        allHealthLogs.firstOrNull { it.logDate == selectedDateIso }
    }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            // Header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = metricAccentColor(metric).copy(alpha = 0.14f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = metricIcon(metric),
                                contentDescription = metric.title,
                                tint = metricAccentColor(metric),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = metric.title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (selectedDateIso == WellnessCalculators.todayIso()) "Today's Entry" else selectedDateIso,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (logForDate != null) {
                    IconButton(
                        onClick = { showDeleteConfirm = true },
                        modifier = Modifier.testTag("sheet_delete_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Delete entry",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Date selector bar
            DateSwitcherBar(
                selectedDateIso = selectedDateIso,
                onDateChange = onDateChange
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Per-metric editor form
            when (metric) {
                HealthMetric.SLEEP -> SleepForm(
                    user = user,
                    log = logForDate,
                    allHealthLogs = allHealthLogs,
                    onDayClick = { onDateChange(it.toString()) },
                    onSave = { bed, wake, hrs ->
                        onSaveSleep(selectedDateIso, bed, wake, hrs)
                        onDismiss()
                    }
                )
                HealthMetric.STRESS -> RatingScaleForm(
                    prompt = "How would you rate your stress on this day?",
                    lowLabel = "Low / Calm",
                    highLabel = "High Stress",
                    initialValue = logForDate?.stressLevel ?: 0,
                    accentColor = WellnessOrange,
                    buttonLabel = "Save Stress Level",
                    onSave = { level ->
                        onSaveStress(selectedDateIso, level)
                        onDismiss()
                    }
                )
                HealthMetric.SCREEN_TIME -> ScreenTimeForm(
                    log = logForDate,
                    goalMaxMinutes = user.goalScreenTimeMax,
                    parsePerAppJson = parsePerAppJson,
                    onSave = { total, perApp ->
                        onSaveScreenTime(selectedDateIso, total, perApp)
                        onDismiss()
                    }
                )
                HealthMetric.STEPS -> SingleNumberForm(
                    label = "Steps Walked",
                    placeholder = "e.g., 8500",
                    initialValue = logForDate?.steps?.toString() ?: "",
                    goalValue = user.goalDailySteps,
                    goalText = "Goal: ${WellnessCalculators.formatNumber(user.goalDailySteps)} steps",
                    currentNumeric = logForDate?.steps,
                    accentColor = WellnessGreen,
                    buttonLabel = "Save Steps",
                    onSave = { valNum ->
                        onSaveSteps(selectedDateIso, valNum)
                        onDismiss()
                    }
                )
                HealthMetric.CALORIES -> SingleNumberForm(
                    label = "Calories Consumed",
                    placeholder = "e.g., 1950",
                    initialValue = logForDate?.caloriesConsumed?.toString() ?: "",
                    goalValue = user.goalCaloriesDaily,
                    goalText = "Daily goal: ${WellnessCalculators.formatNumber(user.goalCaloriesDaily)} cal",
                    currentNumeric = logForDate?.caloriesConsumed,
                    accentColor = WellnessOrange,
                    buttonLabel = "Save Calories",
                    onSave = { valNum ->
                        onSaveCalories(selectedDateIso, valNum)
                        onDismiss()
                    }
                )
                HealthMetric.EXERCISE -> ExerciseForm(
                    log = logForDate,
                    goalMinPerDay = user.goalExerciseMinPerDay,
                    onSave = { wt, ca, out ->
                        onSaveExercise(selectedDateIso, wt, ca, out)
                        onDismiss()
                    }
                )
                HealthMetric.HYDRATION -> RatingScaleForm(
                    prompt = "How hydrated did you feel?",
                    lowLabel = "Dehydrated",
                    highLabel = "Well Hydrated",
                    initialValue = logForDate?.hydrationLevel ?: 0,
                    accentColor = WellnessBlue,
                    buttonLabel = "Save Hydration Level",
                    onSave = { level ->
                        onSaveHydration(selectedDateIso, level)
                        onDismiss()
                    }
                )
                HealthMetric.WEIGHT -> WeightAndPhotosForm(
                    dateIso = selectedDateIso,
                    user = user,
                    log = logForDate,
                    photos = progressPhotos,
                    onSwitchMode = onSwitchWeightMode,
                    onSaveWeight = { w, bf ->
                        onSaveWeight(selectedDateIso, w, bf)
                        onDismiss()
                    },
                    onAddPhoto = { uri, w, bf, note ->
                        onAddProgressPhoto(selectedDateIso, uri, w, bf, note)
                    },
                    onDeletePhoto = onDeleteProgressPhoto
                )
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Entry?") },
            text = { Text("Remove your ${metric.title.lowercase()} entry for $selectedDateIso?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteMetric(selectedDateIso, metric)
                        showDeleteConfirm = false
                        onDismiss()
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun DateSwitcherBar(
    selectedDateIso: String,
    onDateChange: (String) -> Unit
) {
    val parsed = remember(selectedDateIso) { LocalDate.parse(selectedDateIso) }
    val today = LocalDate.now()
    val formatter = remember { DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault()) }

    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = { onDateChange(parsed.minusDays(1).toString()) },
                modifier = Modifier.testTag("date_prev_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous day")
            }
            Text(
                text = if (parsed == today) "Today · ${parsed.format(formatter)}" else parsed.format(formatter),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            IconButton(
                onClick = { if (parsed.isBefore(today)) onDateChange(parsed.plusDays(1).toString()) },
                enabled = parsed.isBefore(today),
                modifier = Modifier.testTag("date_next_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next day")
            }
        }
    }
}

@Composable
private fun SleepForm(
    user: UserEntity,
    log: HealthLogEntity?,
    allHealthLogs: List<HealthLogEntity>,
    onDayClick: (LocalDate) -> Unit,
    onSave: (String, String, Double?) -> Unit
) {
    var bedtime by remember(log) { mutableStateOf(log?.sleepBedtime ?: user.goalSleepBedtime) }
    var waketime by remember(log) { mutableStateOf(log?.sleepWaketime ?: user.goalSleepWaketime) }
    var hoursText by remember(log) {
        mutableStateOf(
            log?.sleepHours?.toString()
                ?: WellnessCalculators.calculateSleepHours(bedtime, waketime)?.toString()
                ?: ""
        )
    }

    val previewConsistency = remember(bedtime, waketime, user) {
        WellnessCalculators.calculateSleepConsistency(bedtime, waketime, user.goalSleepBedtime, user.goalSleepWaketime)
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TimePickerField(
                label = "Bedtime",
                timeHHmm = bedtime,
                onTimeSelected = {
                    bedtime = it
                    hoursText = WellnessCalculators.calculateSleepHours(bedtime, waketime)?.toString() ?: hoursText
                },
                modifier = Modifier.weight(1f),
                testTag = "sleep_bedtime_field"
            )
            TimePickerField(
                label = "Wake Time",
                timeHHmm = waketime,
                onTimeSelected = {
                    waketime = it
                    hoursText = WellnessCalculators.calculateSleepHours(bedtime, waketime)?.toString() ?: hoursText
                },
                modifier = Modifier.weight(1f),
                testTag = "sleep_waketime_field"
            )
        }

        OutlinedTextField(
            value = hoursText,
            onValueChange = { hoursText = it },
            label = { Text("Hours Slept") },
            placeholder = { Text("e.g., 7.5") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("sleep_hours_input")
        )

        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "Consistency Preview: ${previewConsistency.score} / 10",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "Target: ${user.goalSleepBedtime} → ${user.goalSleepWaketime} (±1 hr window)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // 28-day Sleep consistency heatmap
        Text(
            text = "28-Day Sleep Consistency Heatmap",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        val today = LocalDate.now()
        val logsByDate = remember(allHealthLogs) { allHealthLogs.associateBy { it.logDate } }
        val sleepCells = remember(logsByDate, today) {
            (27 downTo 0).map { offset ->
                val d = today.minusDays(offset.toLong())
                val entry = logsByDate[d.toString()]
                val cellColor = when {
                    entry == null || (entry.sleepBedtime == null && entry.sleepWaketime == null) -> null
                    entry.sleepBedOnTime == true && entry.sleepWakeOnTime == true -> WellnessGreen
                    entry.sleepBedOnTime == true -> WellnessBlue
                    entry.sleepWakeOnTime == true -> WellnessOrange
                    else -> WellnessRed
                }
                HeatmapDayCell(date = d, color = cellColor)
            }
        }
        CategoryHeatmapCalendar(
            cells = sleepCells,
            baseColor = WellnessIndigo,
            compact = false,
            showLegend = true,
            isSleepLegend = true,
            onDayClick = onDayClick
        )

        Button(
            onClick = { onSave(bedtime, waketime, hoursText.toDoubleOrNull()) },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("save_sleep_button")
        ) {
            Text("Save Sleep Data")
        }
    }
}

@Composable
private fun RatingScaleForm(
    prompt: String,
    lowLabel: String,
    highLabel: String,
    initialValue: Int,
    accentColor: Color,
    buttonLabel: String,
    onSave: (Int) -> Unit
) {
    var selected by remember(initialValue) { mutableIntStateOf(initialValue) }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
            text = prompt,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        for (rowIdx in 0..1) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (colIdx in 1..5) {
                    val value = rowIdx * 5 + colIdx
                    val isSelected = selected == value
                    val scale by animateFloatAsState(
                        targetValue = if (isSelected) 1.06f else 1f,
                        animationSpec = spring(),
                        label = "rating_scale"
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) accentColor else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) accentColor else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .scale(scale)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { selected = value }
                            .testTag("rating_btn_$value")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = value.toString(),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(lowLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(highLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Button(
            onClick = { if (selected in 1..10) onSave(selected) },
            enabled = selected in 1..10,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("save_rating_button")
        ) {
            Text(buttonLabel)
        }
    }
}

private data class AppEntryDraft(var name: String, var minutes: String)

@Composable
private fun ScreenTimeForm(
    log: HealthLogEntity?,
    goalMaxMinutes: Int,
    parsePerAppJson: (String?) -> Map<String, Int>,
    onSave: (Int?, Map<String, Int>) -> Unit
) {
    var totalText by remember(log) { mutableStateOf(log?.screenTimeTotalMin?.toString() ?: "") }
    val appEntries = remember(log) {
        mutableStateListOf<AppEntryDraft>().apply {
            val parsed = parsePerAppJson(log?.screenTimePerAppJson)
            if (parsed.isEmpty()) {
                add(AppEntryDraft("", ""))
            } else {
                parsed.forEach { (k, v) -> add(AppEntryDraft(k, v.toString())) }
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = totalText,
            onValueChange = { totalText = it.filter(Char::isDigit) },
            label = { Text("Total Screen Time (minutes)") },
            placeholder = { Text("e.g., 240") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("screen_time_total_input")
        )
        Text(
            text = "Daily limit goal: ${WellnessCalculators.formatMinutes(goalMaxMinutes)} ($goalMaxMinutes min)",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            text = "Per-App Breakdown (optional)",
            style = MaterialTheme.typography.labelLarge
        )
        appEntries.forEachIndexed { idx, entry ->
            var nameState by remember(idx, log) { mutableStateOf(entry.name) }
            var minState by remember(idx, log) { mutableStateOf(entry.minutes) }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = nameState,
                    onValueChange = {
                        nameState = it
                        appEntries[idx].name = it
                    },
                    label = { Text("App") },
                    singleLine = true,
                    modifier = Modifier.weight(2f)
                )
                OutlinedTextField(
                    value = minState,
                    onValueChange = {
                        val digits = it.filter(Char::isDigit)
                        minState = digits
                        appEntries[idx].minutes = digits
                    },
                    label = { Text("Min") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { appEntries.removeAt(idx) }) {
                    Icon(Icons.Default.Close, contentDescription = "Remove app")
                }
            }
        }

        OutlinedButton(
            onClick = { appEntries.add(AppEntryDraft("", "")) },
            modifier = Modifier.testTag("add_app_entry_button")
        ) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Add App")
        }

        Button(
            onClick = {
                val map = appEntries
                    .mapNotNull { draft ->
                        val mins = draft.minutes.toIntOrNull() ?: 0
                        if (draft.name.isNotBlank() && mins > 0) draft.name.trim() to mins else null
                    }
                    .toMap()
                onSave(totalText.toIntOrNull(), map)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("save_screen_time_button")
        ) {
            Text("Save Screen Time")
        }
    }
}

@Composable
private fun SingleNumberForm(
    label: String,
    placeholder: String,
    initialValue: String,
    goalValue: Int,
    goalText: String,
    currentNumeric: Int?,
    accentColor: Color,
    buttonLabel: String,
    onSave: (Int) -> Unit
) {
    var text by remember(initialValue) { mutableStateOf(initialValue) }
    val num = text.toIntOrNull() ?: currentNumeric ?: 0
    val progress = if (goalValue > 0) (num.toFloat() / goalValue).coerceIn(0f, 1f) else 0f

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = text,
            onValueChange = { text = it.filter(Char::isDigit) },
            label = { Text(label) },
            placeholder = { Text(placeholder) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("single_number_input")
        )
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(goalText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("${(progress * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = accentColor)
            }
            LinearProgressIndicator(
                progress = { progress },
                color = accentColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
            )
        }
        Button(
            onClick = { text.toIntOrNull()?.let(onSave) },
            enabled = text.toIntOrNull() != null,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("save_single_number_button")
        ) {
            Text(buttonLabel)
        }
    }
}

@Composable
private fun ExerciseForm(
    log: HealthLogEntity?,
    goalMinPerDay: Int,
    onSave: (Int, Int, Int) -> Unit
) {
    var weightMin by remember(log) { mutableStateOf(log?.exerciseWeightTrainingMin?.toString() ?: "") }
    var cardioMin by remember(log) { mutableStateOf(log?.exerciseCardioMin?.toString() ?: "") }
    var outdoorMin by remember(log) { mutableStateOf(log?.exerciseOutdoorMin?.toString() ?: "") }

    val total = (weightMin.toIntOrNull() ?: 0) + (cardioMin.toIntOrNull() ?: 0) + (outdoorMin.toIntOrNull() ?: 0)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = weightMin,
            onValueChange = { weightMin = it.filter(Char::isDigit) },
            label = { Text("Weight Training (min)") },
            placeholder = { Text("0") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("exercise_weight_input")
        )
        OutlinedTextField(
            value = cardioMin,
            onValueChange = { cardioMin = it.filter(Char::isDigit) },
            label = { Text("Cardio (min)") },
            placeholder = { Text("0") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("exercise_cardio_input")
        )
        OutlinedTextField(
            value = outdoorMin,
            onValueChange = { outdoorMin = it.filter(Char::isDigit) },
            label = { Text("Outdoor Activity (min)") },
            placeholder = { Text("0") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("exercise_outdoor_input")
        )
        Text(
            text = "Total: $total min · Daily goal: $goalMinPerDay min",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Button(
            onClick = {
                onSave(
                    weightMin.toIntOrNull() ?: 0,
                    cardioMin.toIntOrNull() ?: 0,
                    outdoorMin.toIntOrNull() ?: 0
                )
            },
            enabled = total > 0,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("save_exercise_button")
        ) {
            Text("Save Exercise Data")
        }
    }
}

@Composable
private fun WeightAndPhotosForm(
    dateIso: String,
    user: UserEntity,
    log: HealthLogEntity?,
    photos: List<ProgressPhotoEntity>,
    onSwitchMode: (String) -> Unit,
    onSaveWeight: (Double?, Double?) -> Unit,
    onAddPhoto: (Uri, Double?, Double?, String) -> Unit,
    onDeletePhoto: (ProgressPhotoEntity) -> Unit
) {
    var weightText by remember(log) { mutableStateOf(log?.weightLbs?.toString() ?: "") }
    var bodyFatText by remember(log) { mutableStateOf(log?.bodyFatPct?.toString() ?: "") }
    var previewPhoto by remember { mutableStateOf<ProgressPhotoEntity?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onAddPhoto(
                uri,
                weightText.toDoubleOrNull(),
                bodyFatText.toDoubleOrNull(),
                ""
            )
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Mode switch: Weight (lbs) vs Body Fat %
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = user.weightTrackingMode == "WEIGHT",
                onClick = { onSwitchMode("WEIGHT") },
                label = { Text("Total Weight (lbs)") },
                modifier = Modifier.testTag("mode_weight_chip")
            )
            FilterChip(
                selected = user.weightTrackingMode == "BODY_FAT",
                onClick = { onSwitchMode("BODY_FAT") },
                label = { Text("Body Fat %") },
                modifier = Modifier.testTag("mode_bodyfat_chip")
            )
        }

        OutlinedTextField(
            value = weightText,
            onValueChange = { weightText = it },
            label = { Text("Weight (lbs)") },
            placeholder = { Text("e.g., 165.5") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("weight_lbs_input")
        )
        OutlinedTextField(
            value = bodyFatText,
            onValueChange = { bodyFatText = it },
            label = { Text("Body Fat % (optional)") },
            placeholder = { Text("e.g., 18.5") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("bodyfat_pct_input")
        )

        // Goal progress summary if configured
        val isBodyFat = user.weightTrackingMode == "BODY_FAT"
        val targetVal = if (isBodyFat) user.goalTargetBodyFat else user.goalTargetWeight
        val startVal = if (isBodyFat) user.goalStartingBodyFat else user.goalStartingWeight
        if (targetVal != null || startVal != null) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    val unit = if (isBodyFat) "%" else " lbs"
                    if (startVal != null) {
                        Text(
                            text = "Start: $startVal$unit ${user.goalStartDate?.let { "($it)" } ?: ""}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    if (targetVal != null) {
                        Text(
                            text = "Target: $targetVal$unit ${user.goalTargetDate?.let { "by $it" } ?: ""}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    user.goalWeeklyLossRate?.let { rate ->
                        Text(
                            text = "Goal rate: $rate$unit/week",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Button(
            onClick = { onSaveWeight(weightText.toDoubleOrNull(), bodyFatText.toDoubleOrNull()) },
            enabled = weightText.toDoubleOrNull() != null || bodyFatText.toDoubleOrNull() != null,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("save_weight_button")
        ) {
            Text("Save Weight")
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

        // Progress Photos Section (Zero-permission Photo Picker)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Progress Photos", style = MaterialTheme.typography.titleSmall)
                Text(
                    text = "Track visual changes on $dateIso",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            OutlinedButton(
                onClick = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                modifier = Modifier.testTag("upload_progress_photo_button")
            ) {
                Icon(Icons.Outlined.AddAPhoto, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add Photo")
            }
        }

        if (photos.isNotEmpty()) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(photos, key = { it.id }) { photo ->
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { previewPhoto = photo }
                    ) {
                        AsyncImage(
                            model = File(photo.filePath),
                            contentDescription = "Progress photo ${photo.logDate}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Surface(
                            color = Color.Black.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(topEnd = 8.dp),
                            modifier = Modifier.align(Alignment.BottomStart)
                        ) {
                            Text(
                                text = WellnessCalculators.formatShortDate(photo.logDate),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        } else {
            Text(
                text = "No progress photos uploaded yet.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    previewPhoto?.let { photo ->
        AlertDialog(
            onDismissRequest = { previewPhoto = null },
            title = { Text("Progress Photo · ${photo.logDate}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AsyncImage(
                        model = File(photo.filePath),
                        contentDescription = "Progress photo ${photo.logDate}",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    photo.weightLbsAtTime?.let {
                        Text("Weight: $it lbs", style = MaterialTheme.typography.bodyMedium)
                    }
                    photo.bodyFatPctAtTime?.let {
                        Text("Body Fat: $it%", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { previewPhoto = null }) { Text("Close") }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        onDeletePhoto(photo)
                        previewPhoto = null
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            }
        )
    }
}

fun metricIcon(metric: HealthMetric): ImageVector = when (metric) {
    HealthMetric.SLEEP -> Icons.Outlined.Bedtime
    HealthMetric.STRESS -> Icons.Outlined.SelfImprovement
    HealthMetric.SCREEN_TIME -> Icons.Outlined.PhoneAndroid
    HealthMetric.STEPS -> Icons.Outlined.DirectionsWalk
    HealthMetric.CALORIES -> Icons.Outlined.Restaurant
    HealthMetric.EXERCISE -> Icons.Outlined.FitnessCenter
    HealthMetric.HYDRATION -> Icons.Outlined.WaterDrop
    HealthMetric.WEIGHT -> Icons.Outlined.MonitorWeight
}

@Composable
fun metricAccentColor(metric: HealthMetric): Color {
    val wellnessColors = LocalWellnessColors.current
    return when (metric) {
        HealthMetric.SLEEP -> wellnessColors.info
        HealthMetric.STRESS -> wellnessColors.warning
        HealthMetric.SCREEN_TIME -> wellnessColors.accentBlue
        HealthMetric.STEPS -> wellnessColors.success
        HealthMetric.CALORIES -> wellnessColors.warning
        HealthMetric.EXERCISE -> wellnessColors.info
        HealthMetric.HYDRATION -> wellnessColors.accentBlue
        HealthMetric.WEIGHT -> wellnessColors.accentPink
    }
}
