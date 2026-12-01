package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.WellnessCalculators
import com.example.ui.components.TimePickerField
import com.example.ui.theme.LocalWellnessColors

@Composable
fun AuthScreen(
    authError: String?,
    onClearError: () -> Unit,
    onLogin: (String, String) -> Unit,
    onRegister: (
        username: String,
        password: String,
        confirmPassword: String,
        goalDailySteps: Int,
        goalSleepBedtime: String,
        goalSleepWaketime: String,
        goalScreenTimeMax: Int,
        goalCaloriesDaily: Int,
        goalExerciseMinPerDay: Int,
        goalExerciseDaysPerWeek: Int
    ) -> Unit
) {
    var isRegisterMode by remember { mutableStateOf(false) }

    BackHandler(enabled = isRegisterMode) {
        onClearError()
        isRegisterMode = false
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .systemBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, LocalWellnessColors.current.borderLight),
            tonalElevation = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
        ) {
            Column {
                // Hero banner illustration
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_wellness_hero),
                        contentDescription = "Wellness landscape",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Eco,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = stringResource(id = R.string.app_name),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                AnimatedContent(targetState = isRegisterMode, label = "auth_mode") { register ->
                    if (!register) {
                        LoginContent(
                            authError = authError,
                            onLogin = onLogin,
                            onSwitchToRegister = {
                                onClearError()
                                isRegisterMode = true
                            }
                        )
                    } else {
                        RegisterWizardContent(
                            authError = authError,
                            onClearError = onClearError,
                            onRegister = onRegister,
                            onSwitchToLogin = {
                                onClearError()
                                isRegisterMode = false
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LoginContent(
    authError: String?,
    onLogin: (String, String) -> Unit,
    onSwitchToRegister: () -> Unit
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Welcome Back",
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = stringResource(id = R.string.login_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        if (!authError.isNullOrBlank()) {
            ErrorBanner(authError)
        }

        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Username") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("login_username_input")
        )

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            singleLine = true,
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        contentDescription = if (passwordVisible) "Hide password" else "Show password"
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("login_password_input")
        )

        Button(
            onClick = { onLogin(username, password) },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("login_submit_button")
        ) {
            Text("Sign In", style = MaterialTheme.typography.labelLarge)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Don't have an account?",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(
                onClick = onSwitchToRegister,
                modifier = Modifier.testTag("go_to_register_button")
            ) {
                Text("Create one now")
            }
        }
    }
}

@Composable
private fun RegisterWizardContent(
    authError: String?,
    onClearError: () -> Unit,
    onRegister: (
        username: String,
        password: String,
        confirmPassword: String,
        goalDailySteps: Int,
        goalSleepBedtime: String,
        goalSleepWaketime: String,
        goalScreenTimeMax: Int,
        goalCaloriesDaily: Int,
        goalExerciseMinPerDay: Int,
        goalExerciseDaysPerWeek: Int
    ) -> Unit,
    onSwitchToLogin: () -> Unit
) {
    var step by remember { mutableIntStateOf(1) }
    var localError by remember { mutableStateOf<String?>(null) }

    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var stepsGoal by remember { mutableStateOf("10000") }
    var bedtime by remember { mutableStateOf("23:00") }
    var waketime by remember { mutableStateOf("07:00") }
    var screenMax by remember { mutableStateOf("480") }
    var caloriesGoal by remember { mutableStateOf("2000") }
    var exerciseMin by remember { mutableStateOf("30") }
    var exerciseDays by remember { mutableStateOf("5") }

    val displayedError = authError ?: localError

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = stringResource(id = R.string.register_title),
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = "Step $step of 3 · ${
                when (step) {
                    1 -> "Account Information"
                    2 -> "Your Wellness Goals"
                    else -> "Review & Create"
                }
            }",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        LinearProgressIndicator(
            progress = { step / 3f },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
        )

        if (!displayedError.isNullOrBlank()) {
            ErrorBanner(displayedError)
        }

        when (step) {
            1 -> {
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it; localError = null; onClearError() },
                    label = { Text("Username") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("register_username_input")
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; localError = null; onClearError() },
                    label = { Text("Password (min 6 chars)") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("register_password_input")
                )
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it; localError = null; onClearError() },
                    label = { Text("Confirm Password") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("register_confirm_password_input")
                )
                Button(
                    onClick = {
                        when {
                            username.trim().isEmpty() -> localError = "Please enter a username."
                            password.length < 6 -> localError = "Password must be at least 6 characters."
                            password != confirmPassword -> localError = "Passwords do not match."
                            else -> {
                                localError = null
                                step = 2
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("register_step1_continue")
                ) {
                    Text("Continue")
                }
            }

            2 -> {
                OutlinedTextField(
                    value = stepsGoal,
                    onValueChange = { stepsGoal = it.filter(Char::isDigit) },
                    label = { Text("Daily Step Goal") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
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
                        value = screenMax,
                        onValueChange = { screenMax = it.filter(Char::isDigit) },
                        label = { Text("Screen Limit (min)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = caloriesGoal,
                        onValueChange = { caloriesGoal = it.filter(Char::isDigit) },
                        label = { Text("Daily Calories") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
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
                        label = { Text("Days / Week") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { step = 1 },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    ) {
                        Text("Back")
                    }
                    Button(
                        onClick = { step = 3 },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("register_step2_continue")
                    ) {
                        Text("Continue")
                    }
                }
            }

            else -> {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SummaryRow("Username", username.trim())
                        HorizontalDivider(color = LocalWellnessColors.current.borderLight)
                        SummaryRow("Daily Steps", "${WellnessCalculators.formatNumber(stepsGoal.toIntOrNull() ?: 10000)} steps")
                        HorizontalDivider(color = LocalWellnessColors.current.borderLight)
                        SummaryRow("Sleep Schedule", "$bedtime → $waketime")
                        HorizontalDivider(color = LocalWellnessColors.current.borderLight)
                        SummaryRow("Screen Time Limit", "${screenMax.toIntOrNull() ?: 480} min/day")
                        HorizontalDivider(color = LocalWellnessColors.current.borderLight)
                        SummaryRow("Daily Calories", "${WellnessCalculators.formatNumber(caloriesGoal.toIntOrNull() ?: 2000)} cal")
                        HorizontalDivider(color = LocalWellnessColors.current.borderLight)
                        SummaryRow("Exercise Target", "${exerciseMin.toIntOrNull() ?: 30} min/day · ${exerciseDays.toIntOrNull() ?: 5} days/wk")
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { step = 2 },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    ) {
                        Text("Back")
                    }
                    Button(
                        onClick = {
                            onRegister(
                                username,
                                password,
                                confirmPassword,
                                stepsGoal.toIntOrNull() ?: 10000,
                                bedtime,
                                waketime,
                                screenMax.toIntOrNull() ?: 480,
                                caloriesGoal.toIntOrNull() ?: 2000,
                                exerciseMin.toIntOrNull() ?: 30,
                                (exerciseDays.toIntOrNull() ?: 5).coerceIn(1, 7)
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("register_submit_button")
                    ) {
                        Text("Create Account")
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Already have an account?",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(
                onClick = onSwitchToLogin,
                modifier = Modifier.testTag("go_to_login_button")
            ) {
                Text("Sign in")
            }
        }
    }
}

@Composable
private fun ErrorBanner(message: String) {
    Surface(
        color = MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f)),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(12.dp)
        )
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}
