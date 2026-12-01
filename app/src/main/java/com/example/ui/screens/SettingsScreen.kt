package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.AppTheme
import com.example.data.local.UserEntity
import com.example.ui.components.TimePickerField
import com.example.ui.theme.AmberBg
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.CharcoalBg
import com.example.ui.theme.CharcoalPrimary
import com.example.ui.theme.EmberBg
import com.example.ui.theme.EmberPrimary
import com.example.ui.theme.LocalWellnessColors
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.MidnightPrimary
import com.example.ui.theme.OceanBg
import com.example.ui.theme.OceanPrimary
import com.example.ui.theme.SageBg
import com.example.ui.theme.SagePrimary

@Composable
fun SettingsScreen(
    user: UserEntity,
    selectedTheme: AppTheme,
    onSaveGoals: (UserEntity) -> Unit,
    onSelectTheme: (AppTheme) -> Unit,
    onLogout: () -> Unit
) {
    var steps by remember(user) { mutableStateOf(user.goalDailySteps.toString()) }
    var bedtime by remember(user) { mutableStateOf(user.goalSleepBedtime) }
    var waketime by remember(user) { mutableStateOf(user.goalSleepWaketime) }
    var stressTarget by remember(user) { mutableStateOf(user.goalStressTarget.toString()) }
    var screenMax by remember(user) { mutableStateOf(user.goalScreenTimeMax.toString()) }
    var caloriesDaily by remember(user) { mutableStateOf(user.goalCaloriesDaily.toString()) }
    var exerciseMin by remember(user) { mutableStateOf(user.goalExerciseMinPerDay.toString()) }
    var exerciseDays by remember(user) { mutableStateOf(user.goalExerciseDaysPerWeek.toString()) }

    var weightMode by remember(user) { mutableStateOf(user.weightTrackingMode) }
    var startWeight by remember(user) {
        mutableStateOf(
            if (user.weightTrackingMode == "BODY_FAT") user.goalStartingBodyFat?.toString() ?: ""
            else user.goalStartingWeight?.toString() ?: ""
        )
    }
    var targetWeight by remember(user) {
        mutableStateOf(
            if (user.weightTrackingMode == "BODY_FAT") user.goalTargetBodyFat?.toString() ?: ""
            else user.goalTargetWeight?.toString() ?: ""
        )
    }
    var weeklyRate by remember(user) { mutableStateOf(user.goalWeeklyLossRate?.toString() ?: "") }
    var targetDate by remember(user) { mutableStateOf(user.goalTargetDate ?: "") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Goals Section
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, LocalWellnessColors.current.borderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.TrackChanges, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("Your Wellness Goals", style = MaterialTheme.typography.titleMedium)
                    }

                    OutlinedTextField(
                        value = steps,
                        onValueChange = { steps = it.filter(Char::isDigit) },
                        label = { Text("Daily Step Goal") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_steps_input")
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        TimePickerField(
                            label = "Target Bedtime",
                            timeHHmm = bedtime,
                            onTimeSelected = { bedtime = it },
                            modifier = Modifier.weight(1f)
                        )
                        TimePickerField(
                            label = "Target Wake Time",
                            timeHHmm = waketime,
                            onTimeSelected = { waketime = it },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = stressTarget,
                            onValueChange = { stressTarget = it.filter(Char::isDigit) },
                            label = { Text("Stress Target (1-10)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = screenMax,
                            onValueChange = { screenMax = it.filter(Char::isDigit) },
                            label = { Text("Screen Max (min)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = caloriesDaily,
                        onValueChange = { caloriesDaily = it.filter(Char::isDigit) },
                        label = { Text("Daily Calorie Goal") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = exerciseMin,
                            onValueChange = { exerciseMin = it.filter(Char::isDigit) },
                            label = { Text("Exercise (min/day)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = exerciseDays,
                            onValueChange = { exerciseDays = it.filter(Char::isDigit) },
                            label = { Text("Exercise Days/Wk") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Text("Weight / Body Fat Goal", style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = weightMode == "WEIGHT",
                            onClick = {
                                weightMode = "WEIGHT"
                                startWeight = user.goalStartingWeight?.toString() ?: ""
                                targetWeight = user.goalTargetWeight?.toString() ?: ""
                            },
                            label = { Text("Total Weight (lbs)") }
                        )
                        FilterChip(
                            selected = weightMode == "BODY_FAT",
                            onClick = {
                                weightMode = "BODY_FAT"
                                startWeight = user.goalStartingBodyFat?.toString() ?: ""
                                targetWeight = user.goalTargetBodyFat?.toString() ?: ""
                            },
                            label = { Text("Body Fat %") }
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = startWeight,
                            onValueChange = { startWeight = it },
                            label = { Text(if (weightMode == "BODY_FAT") "Start %" else "Start lbs") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = targetWeight,
                            onValueChange = { targetWeight = it },
                            label = { Text(if (weightMode == "BODY_FAT") "Target %" else "Target lbs") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = weeklyRate,
                            onValueChange = { weeklyRate = it },
                            label = { Text("Rate / week") },
                            placeholder = { Text("e.g., 1.0") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = targetDate,
                            onValueChange = { targetDate = it },
                            label = { Text("Target Date") },
                            placeholder = { Text("YYYY-MM-DD") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Button(
                        onClick = {
                            val updated = user.copy(
                                goalDailySteps = steps.toIntOrNull() ?: user.goalDailySteps,
                                goalSleepBedtime = bedtime,
                                goalSleepWaketime = waketime,
                                goalStressTarget = (stressTarget.toIntOrNull() ?: user.goalStressTarget).coerceIn(1, 10),
                                goalScreenTimeMax = screenMax.toIntOrNull() ?: user.goalScreenTimeMax,
                                goalCaloriesDaily = caloriesDaily.toIntOrNull() ?: user.goalCaloriesDaily,
                                goalExerciseMinPerDay = exerciseMin.toIntOrNull() ?: user.goalExerciseMinPerDay,
                                goalExerciseDaysPerWeek = (exerciseDays.toIntOrNull() ?: user.goalExerciseDaysPerWeek).coerceIn(1, 7),
                                weightTrackingMode = weightMode,
                                goalStartingWeight = if (weightMode == "WEIGHT") startWeight.toDoubleOrNull() else user.goalStartingWeight,
                                goalTargetWeight = if (weightMode == "WEIGHT") targetWeight.toDoubleOrNull() else user.goalTargetWeight,
                                goalStartingBodyFat = if (weightMode == "BODY_FAT") startWeight.toDoubleOrNull() else user.goalStartingBodyFat,
                                goalTargetBodyFat = if (weightMode == "BODY_FAT") targetWeight.toDoubleOrNull() else user.goalTargetBodyFat,
                                goalWeeklyLossRate = weeklyRate.toDoubleOrNull(),
                                goalTargetDate = targetDate.trim().ifBlank { null }
                            )
                            onSaveGoals(updated)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("save_goals_button")
                    ) {
                        Text("Save Goals")
                    }
                }
            }
        }

        // Theme Selector Section
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, LocalWellnessColors.current.borderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("Appearance & Themes", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        text = "Choose a theme that suits your style. Changes apply immediately.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val cols = if (maxWidth > 540.dp) 3 else 2
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            AppTheme.entries.chunked(cols).forEach { rowThemes ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    rowThemes.forEach { theme ->
                                        ThemeOptionCard(
                                            theme = theme,
                                            isSelected = theme == selectedTheme,
                                            onClick = { onSelectTheme(theme) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Account & Logout
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = user.username.firstOrNull()?.uppercase() ?: "U",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column {
                            Text(user.username, style = MaterialTheme.typography.titleSmall)
                            Text("Signed in locally", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Button(
                        onClick = onLogout,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("logout_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Logout")
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeOptionCard(
    theme: AppTheme,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (bgSwatch, accentSwatch) = when (theme) {
        AppTheme.SAGE -> SageBg to SagePrimary
        AppTheme.AMBER -> AmberBg to AmberPrimary
        AppTheme.OCEAN -> OceanBg to OceanPrimary
        AppTheme.CHARCOAL -> CharcoalBg to CharcoalPrimary
        AppTheme.MIDNIGHT -> MidnightBg to MidnightPrimary
        AppTheme.EMBER -> EmberBg to EmberPrimary
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.background,
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary else LocalWellnessColors.current.border
        ),
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("theme_card_${theme.name.lowercase()}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(listOf(accentSwatch, bgSwatch))
                    )
            )
            Text(
                text = theme.displayName,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = theme.description,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}
