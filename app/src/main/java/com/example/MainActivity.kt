package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.domain.HealthMetric
import com.example.domain.WellnessCalculators
import com.example.ui.components.TrackerModalSheet
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.HealthDashboardScreen
import com.example.ui.screens.InsightsScreen
import com.example.ui.screens.ProductivityScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.LocalWellnessColors
import com.example.ui.theme.WellnessTrackerTheme
import com.example.ui.viewmodel.AuthUiState
import com.example.ui.viewmodel.WellnessViewModel

enum class MainTab(
    val title: String,
    val pageHeader: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HEALTH("Health", "Health Dashboard", Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder),
    PRODUCTIVITY("Productivity", "Productivity", Icons.Filled.Timer, Icons.Outlined.Timer),
    INSIGHTS("Insights", "Insights & Trends", Icons.Filled.BarChart, Icons.Outlined.BarChart),
    SETTINGS("Settings", "Settings", Icons.Filled.Settings, Icons.Outlined.Settings)
}

class MainActivity : ComponentActivity() {

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as WellnessApplication
        setContent {
            val viewModel: WellnessViewModel = viewModel(
                factory = WellnessViewModel.Factory(app.repository)
            )
            val widthSizeClass = calculateWindowSizeClass(this).widthSizeClass
            val selectedTheme by viewModel.selectedTheme.collectAsStateWithLifecycle()
            val authState by viewModel.authState.collectAsStateWithLifecycle()
            val authError by viewModel.authError.collectAsStateWithLifecycle()
            val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

            WellnessTrackerTheme(appTheme = selectedTheme) {
                val snackbarHostState = remember { SnackbarHostState() }

                LaunchedEffect(toastMessage) {
                    toastMessage?.let { msg ->
                        snackbarHostState.showSnackbar(msg)
                        viewModel.clearToast()
                    }
                }

                when (val auth = authState) {
                    AuthUiState.Loading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.background),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }

                    AuthUiState.Unauthenticated -> {
                        Scaffold(
                            snackbarHost = { SnackbarHost(snackbarHostState) },
                            containerColor = MaterialTheme.colorScheme.background,
                            contentWindowInsets = WindowInsets(0, 0, 0, 0)
                        ) { innerPadding ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) {
                                AuthScreen(
                                    authError = authError,
                                    onClearError = viewModel::clearAuthError,
                                    onLogin = viewModel::login,
                                    onRegister = viewModel::register
                                )
                            }
                        }
                    }

                    is AuthUiState.Authenticated -> {
                        AuthenticatedAppShell(
                            viewModel = viewModel,
                            user = auth.user,
                            widthSizeClass = widthSizeClass,
                            snackbarHostState = snackbarHostState
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthenticatedAppShell(
    viewModel: WellnessViewModel,
    user: com.example.data.local.UserEntity,
    widthSizeClass: WindowWidthSizeClass,
    snackbarHostState: SnackbarHostState
) {
    var activeTab by rememberSaveable { mutableStateOf(MainTab.HEALTH) }
    var activeSheetMetric by remember { mutableStateOf<HealthMetric?>(null) }
    var activeSheetDateIso by remember { mutableStateOf(WellnessCalculators.todayIso()) }

    val selectedTheme by viewModel.selectedTheme.collectAsStateWithLifecycle()
    val allHealthLogs by viewModel.allHealthLogs.collectAsStateWithLifecycle()
    val todayHealthLog by viewModel.todayHealthLog.collectAsStateWithLifecycle()
    val healthInsights by viewModel.healthInsights.collectAsStateWithLifecycle()
    val allProductivityLogs by viewModel.allProductivityLogs.collectAsStateWithLifecycle()
    val runningTimers by viewModel.runningTimers.collectAsStateWithLifecycle()
    val productivityStats by viewModel.productivityStats.collectAsStateWithLifecycle()
    val progressPhotos by viewModel.progressPhotos.collectAsStateWithLifecycle()
    val showSaturdayReminder by viewModel.showSaturdayReminder.collectAsStateWithLifecycle()
    val currentTimeMillis by viewModel.currentTimeMillis.collectAsStateWithLifecycle()

    val useNavigationRail = widthSizeClass != WindowWidthSizeClass.Compact

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                ),
                title = {
                    Column {
                        Text(
                            text = activeTab.pageHeader,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = WellnessCalculators.formatDisplayDate(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = CircleShape,
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = user.username.firstOrNull()?.uppercase() ?: "U",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = user.username,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            if (!useNavigationRail) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp
                ) {
                    MainTab.entries.forEach { tab ->
                        val selected = tab == activeTab
                        NavigationBarItem(
                            selected = selected,
                            onClick = { activeTab = tab },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.title
                                )
                            },
                            label = { Text(tab.title) },
                            modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (useNavigationRail) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxHeight()
                ) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Icon(
                        imageVector = Icons.Outlined.Eco,
                        contentDescription = "Wellness Tracker",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(28.dp)
                            .padding(bottom = 8.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    MainTab.entries.forEach { tab ->
                        val selected = tab == activeTab
                        NavigationRailItem(
                            selected = selected,
                            onClick = { activeTab = tab },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.title
                                )
                            },
                            label = { Text(tab.title) },
                            modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}")
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                when (activeTab) {
                    MainTab.HEALTH -> HealthDashboardScreen(
                        user = user,
                        todayLog = todayHealthLog,
                        allHealthLogs = allHealthLogs,
                        insights = healthInsights,
                        showSaturdayReminder = showSaturdayReminder,
                        onDismissSaturdayReminder = viewModel::dismissSaturdayReminder,
                        onOpenTracker = { metric, dateIso ->
                            activeSheetMetric = metric
                            activeSheetDateIso = dateIso
                        },
                        onDeleteTodayMetric = { metric ->
                            viewModel.deleteMetricForDate(WellnessCalculators.todayIso(), metric)
                        }
                    )

                    MainTab.PRODUCTIVITY -> ProductivityScreen(
                        allLogs = allProductivityLogs,
                        runningTimers = runningTimers,
                        stats = productivityStats,
                        currentTimeMillis = currentTimeMillis,
                        onStartTimer = viewModel::startTimer,
                        onStopTimer = viewModel::stopTimer,
                        onCancelTimer = viewModel::cancelTimer,
                        onAddManualEntry = viewModel::addManualProductivity,
                        onUpdateEntry = viewModel::updateProductivityEntry,
                        onDeleteEntry = viewModel::deleteProductivityEntry
                    )

                    MainTab.INSIGHTS -> InsightsScreen(
                        user = user,
                        allHealthLogs = allHealthLogs,
                        insights = healthInsights,
                        onOpenTrackerForDate = { metric, dateIso ->
                            activeSheetMetric = metric
                            activeSheetDateIso = dateIso
                        }
                    )

                    MainTab.SETTINGS -> SettingsScreen(
                        user = user,
                        selectedTheme = selectedTheme,
                        onSaveGoals = viewModel::updateUserGoals,
                        onSelectTheme = viewModel::setTheme,
                        onLogout = viewModel::logout
                    )
                }
            }
        }
    }

    activeSheetMetric?.let { metric ->
        TrackerModalSheet(
            metric = metric,
            selectedDateIso = activeSheetDateIso,
            onDateChange = { activeSheetDateIso = it },
            user = user,
            allHealthLogs = allHealthLogs,
            progressPhotos = progressPhotos,
            parsePerAppJson = viewModel::parsePerAppJson,
            onSaveSleep = viewModel::saveSleep,
            onSaveStress = viewModel::saveStress,
            onSaveScreenTime = viewModel::saveScreenTime,
            onSaveSteps = viewModel::saveSteps,
            onSaveCalories = viewModel::saveCalories,
            onSaveExercise = viewModel::saveExercise,
            onSaveHydration = viewModel::saveHydration,
            onSaveWeight = viewModel::saveWeight,
            onSwitchWeightMode = viewModel::switchWeightMode,
            onAddProgressPhoto = viewModel::addProgressPhoto,
            onDeleteProgressPhoto = viewModel::deleteProgressPhoto,
            onDeleteMetric = viewModel::deleteMetricForDate,
            onDismiss = { activeSheetMetric = null }
        )
    }
}
