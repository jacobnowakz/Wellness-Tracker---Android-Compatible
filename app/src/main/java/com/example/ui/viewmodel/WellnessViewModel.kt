package com.example.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppTheme
import com.example.data.local.HealthLogEntity
import com.example.data.local.ProductivityLogEntity
import com.example.data.local.ProgressPhotoEntity
import com.example.data.local.UserEntity
import com.example.data.repository.AuthResult
import com.example.data.repository.WellnessRepository
import com.example.domain.HealthMetric
import com.example.domain.InsightsEngine
import com.example.domain.ProductivitySummaryStats
import com.example.domain.WellnessCalculators
import com.example.domain.WellnessInsight
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.LocalDate

sealed interface AuthUiState {
    data object Loading : AuthUiState
    data object Unauthenticated : AuthUiState
    data class Authenticated(val user: UserEntity) : AuthUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class WellnessViewModel(
    private val repository: WellnessRepository
) : ViewModel() {

    private val json = Json { ignoreUnknownKeys = true }

    val selectedTheme: StateFlow<AppTheme> = repository.selectedThemeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppTheme.SAGE)

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage

    val authState: StateFlow<AuthUiState> = repository.currentUserIdFlow
        .flatMapLatest { userId ->
            if (userId == null) {
                flowOf(AuthUiState.Unauthenticated)
            } else {
                repository.observeUser(userId).map { user ->
                    if (user == null) AuthUiState.Unauthenticated
                    else AuthUiState.Authenticated(user)
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AuthUiState.Loading)

    val allHealthLogs: StateFlow<List<HealthLogEntity>> = repository.currentUserIdFlow
        .flatMapLatest { userId ->
            if (userId == null) flowOf(emptyList())
            else repository.observeAllHealthLogs(userId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayHealthLog: StateFlow<HealthLogEntity?> = repository.currentUserIdFlow
        .flatMapLatest { userId ->
            if (userId == null) flowOf(null)
            else repository.observeHealthLogForDate(userId, WellnessCalculators.todayIso())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allProductivityLogs: StateFlow<List<ProductivityLogEntity>> = repository.currentUserIdFlow
        .flatMapLatest { userId ->
            if (userId == null) flowOf(emptyList())
            else repository.observeAllProductivityLogs(userId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val runningTimers: StateFlow<List<ProductivityLogEntity>> = repository.currentUserIdFlow
        .flatMapLatest { userId ->
            if (userId == null) flowOf(emptyList())
            else repository.observeRunningTimers(userId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val progressPhotos: StateFlow<List<ProgressPhotoEntity>> = repository.currentUserIdFlow
        .flatMapLatest { userId ->
            if (userId == null) flowOf(emptyList())
            else repository.observeProgressPhotos(userId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val healthInsights: StateFlow<List<WellnessInsight>> = combine(
        authState,
        allHealthLogs
    ) { auth, logs ->
        if (auth is AuthUiState.Authenticated) {
            InsightsEngine.generateHealthInsights(auth.user, logs)
        } else {
            emptyList()
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val productivityStats: StateFlow<ProductivitySummaryStats> = allProductivityLogs
        .map { logs -> InsightsEngine.calculateProductivityStats(logs) }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            ProductivitySummaryStats(0, 0, null, null, null)
        )

    val showSaturdayReminder: StateFlow<Boolean> = combine(
        repository.dismissedSaturdayDateFlow,
        todayHealthLog,
        progressPhotos
    ) { dismissedDate, todayLog, photos ->
        val todayIso = WellnessCalculators.todayIso()
        val isSatMorning = WellnessCalculators.isSaturdayMorningCheckIn()
        val alreadyLoggedToday = todayLog?.weightLbs != null || todayLog?.bodyFatPct != null ||
            photos.any { it.logDate == todayIso }
        isSatMorning && dismissedDate != todayIso && !alreadyLoggedToday
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    // 1-second ticker for running productivity timers
    val currentTimeMillis: StateFlow<Long> = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(1000L)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), System.currentTimeMillis())

    private fun currentUser(): UserEntity? = (authState.value as? AuthUiState.Authenticated)?.user

    fun clearAuthError() {
        _authError.value = null
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _authError.value = null
            when (val res = repository.login(username, password)) {
                is AuthResult.Success -> _toastMessage.value = "Welcome back, ${res.user.username}!"
                is AuthResult.Error -> _authError.value = res.message
            }
        }
    }

    fun register(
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
    ) {
        viewModelScope.launch {
            _authError.value = null
            if (password != confirmPassword) {
                _authError.value = "Passwords do not match."
                return@launch
            }
            when (
                val res = repository.register(
                    username = username,
                    password = password,
                    goalDailySteps = goalDailySteps,
                    goalSleepBedtime = goalSleepBedtime,
                    goalSleepWaketime = goalSleepWaketime,
                    goalScreenTimeMax = goalScreenTimeMax,
                    goalCaloriesDaily = goalCaloriesDaily,
                    goalExerciseMinPerDay = goalExerciseMinPerDay,
                    goalExerciseDaysPerWeek = goalExerciseDaysPerWeek
                )
            ) {
                is AuthResult.Success -> _toastMessage.value = "Account created! Welcome, ${res.user.username}."
                is AuthResult.Error -> _authError.value = res.message
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _toastMessage.value = "Logged out."
        }
    }

    fun setTheme(theme: AppTheme) {
        viewModelScope.launch {
            repository.setTheme(theme)
        }
    }

    fun dismissSaturdayReminder() {
        viewModelScope.launch {
            repository.dismissSaturdayReminder(WellnessCalculators.todayIso())
        }
    }

    fun updateUserGoals(updatedUser: UserEntity) {
        viewModelScope.launch {
            repository.updateUserGoals(updatedUser)
            _toastMessage.value = "Goals saved successfully!"
        }
    }

    fun saveSleep(dateIso: String, bedtime: String, waketime: String, hoursInput: Double?) {
        val user = currentUser() ?: return
        viewModelScope.launch {
            val computedHours = hoursInput ?: WellnessCalculators.calculateSleepHours(bedtime, waketime)
            val consistency = WellnessCalculators.calculateSleepConsistency(
                actualBedtime = bedtime,
                actualWaketime = waketime,
                goalBedtime = user.goalSleepBedtime,
                goalWaketime = user.goalSleepWaketime
            )
            val log = repository.getOrCreateHealthLog(user.id, dateIso)
            repository.saveHealthLog(
                log.copy(
                    sleepBedtime = bedtime.ifBlank { null },
                    sleepWaketime = waketime.ifBlank { null },
                    sleepHours = computedHours,
                    sleepConsistencyScore = consistency.score,
                    sleepBedOnTime = consistency.bedOnTime,
                    sleepWakeOnTime = consistency.wakeOnTime
                )
            )
            _toastMessage.value = "Sleep data saved!"
        }
    }

    fun saveStress(dateIso: String, level: Int) {
        val user = currentUser() ?: return
        viewModelScope.launch {
            val log = repository.getOrCreateHealthLog(user.id, dateIso)
            repository.saveHealthLog(log.copy(stressLevel = level.coerceIn(1, 10)))
            _toastMessage.value = "Stress level saved!"
        }
    }

    fun saveScreenTime(dateIso: String, totalMinutes: Int?, perApp: Map<String, Int>) {
        val user = currentUser() ?: return
        viewModelScope.launch {
            val cleanPerApp = perApp.filter { it.key.isNotBlank() && it.value > 0 }
            val perAppJson = if (cleanPerApp.isNotEmpty()) json.encodeToString(cleanPerApp) else null
            val resolvedTotal = totalMinutes ?: cleanPerApp.values.sum().takeIf { it > 0 }
            val log = repository.getOrCreateHealthLog(user.id, dateIso)
            repository.saveHealthLog(
                log.copy(
                    screenTimeTotalMin = resolvedTotal,
                    screenTimePerAppJson = perAppJson
                )
            )
            _toastMessage.value = "Screen time saved!"
        }
    }

    fun saveSteps(dateIso: String, steps: Int) {
        val user = currentUser() ?: return
        viewModelScope.launch {
            val log = repository.getOrCreateHealthLog(user.id, dateIso)
            repository.saveHealthLog(log.copy(steps = steps.coerceAtLeast(0)))
            _toastMessage.value = "Steps saved!"
        }
    }

    fun saveCalories(dateIso: String, calories: Int) {
        val user = currentUser() ?: return
        viewModelScope.launch {
            val log = repository.getOrCreateHealthLog(user.id, dateIso)
            repository.saveHealthLog(log.copy(caloriesConsumed = calories.coerceAtLeast(0)))
            _toastMessage.value = "Calories saved!"
        }
    }

    fun saveExercise(dateIso: String, weightTrainingMin: Int, cardioMin: Int, outdoorMin: Int) {
        val user = currentUser() ?: return
        viewModelScope.launch {
            val log = repository.getOrCreateHealthLog(user.id, dateIso)
            repository.saveHealthLog(
                log.copy(
                    exerciseWeightTrainingMin = weightTrainingMin.coerceAtLeast(0),
                    exerciseCardioMin = cardioMin.coerceAtLeast(0),
                    exerciseOutdoorMin = outdoorMin.coerceAtLeast(0)
                )
            )
            _toastMessage.value = "Exercise data saved!"
        }
    }

    fun saveHydration(dateIso: String, level: Int) {
        val user = currentUser() ?: return
        viewModelScope.launch {
            val log = repository.getOrCreateHealthLog(user.id, dateIso)
            repository.saveHealthLog(log.copy(hydrationLevel = level.coerceIn(1, 10)))
            _toastMessage.value = "Hydration saved!"
        }
    }

    fun saveWeight(dateIso: String, weightLbs: Double?, bodyFatPct: Double?) {
        val user = currentUser() ?: return
        viewModelScope.launch {
            val log = repository.getOrCreateHealthLog(user.id, dateIso)
            repository.saveHealthLog(
                log.copy(
                    weightLbs = weightLbs,
                    bodyFatPct = bodyFatPct
                )
            )
            // Initialize starting weight/date if not set yet
            if (user.goalStartingWeight == null && weightLbs != null) {
                repository.updateUserGoals(
                    user.copy(
                        goalStartingWeight = weightLbs,
                        goalStartDate = user.goalStartDate ?: dateIso
                    )
                )
            } else if (user.goalStartingBodyFat == null && bodyFatPct != null) {
                repository.updateUserGoals(
                    user.copy(
                        goalStartingBodyFat = bodyFatPct,
                        goalStartDate = user.goalStartDate ?: dateIso
                    )
                )
            }
            _toastMessage.value = "Weight data saved!"
        }
    }

    fun switchWeightMode(mode: String) {
        val user = currentUser() ?: return
        viewModelScope.launch {
            repository.updateUserGoals(user.copy(weightTrackingMode = mode))
        }
    }

    fun deleteMetricForDate(dateIso: String, metric: HealthMetric) {
        val user = currentUser() ?: return
        viewModelScope.launch {
            repository.deleteMetricForDate(user.id, dateIso) { log ->
                when (metric) {
                    HealthMetric.SLEEP -> log.copy(
                        sleepBedtime = null,
                        sleepWaketime = null,
                        sleepHours = null,
                        sleepConsistencyScore = null,
                        sleepBedOnTime = null,
                        sleepWakeOnTime = null
                    )
                    HealthMetric.STRESS -> log.copy(stressLevel = null)
                    HealthMetric.SCREEN_TIME -> log.copy(screenTimeTotalMin = null, screenTimePerAppJson = null)
                    HealthMetric.STEPS -> log.copy(steps = null)
                    HealthMetric.CALORIES -> log.copy(caloriesConsumed = null)
                    HealthMetric.EXERCISE -> log.copy(
                        exerciseWeightTrainingMin = null,
                        exerciseCardioMin = null,
                        exerciseOutdoorMin = null
                    )
                    HealthMetric.HYDRATION -> log.copy(hydrationLevel = null)
                    HealthMetric.WEIGHT -> log.copy(weightLbs = null, bodyFatPct = null)
                }
            }
            _toastMessage.value = "${metric.title} entry deleted for $dateIso."
        }
    }

    fun addProgressPhoto(dateIso: String, uri: Uri, weightLbs: Double?, bodyFatPct: Double?, note: String) {
        val user = currentUser() ?: return
        viewModelScope.launch {
            val saved = repository.saveProgressPhoto(user.id, dateIso, uri, weightLbs, bodyFatPct, note)
            _toastMessage.value = if (saved != null) "Progress photo saved!" else "Could not import photo."
        }
    }

    fun deleteProgressPhoto(photo: ProgressPhotoEntity) {
        viewModelScope.launch {
            repository.deleteProgressPhoto(photo)
            _toastMessage.value = "Progress photo deleted."
        }
    }

    fun startTimer(category: String) {
        val user = currentUser() ?: return
        viewModelScope.launch {
            repository.startProductivityTimer(user.id, category)
            _toastMessage.value = "Started $category timer."
        }
    }

    fun stopTimer(logId: Long) {
        viewModelScope.launch {
            repository.stopProductivityTimer(logId)
            _toastMessage.value = "Timer stopped & saved!"
        }
    }

    fun cancelTimer(logId: Long) {
        viewModelScope.launch {
            repository.cancelProductivityTimer(logId)
            _toastMessage.value = "Timer discarded."
        }
    }

    fun addManualProductivity(dateIso: String, category: String, minutes: Int) {
        val user = currentUser() ?: return
        viewModelScope.launch {
            repository.addManualProductivityEntry(user.id, dateIso, category, minutes)
            _toastMessage.value = "Added $minutes min to $category."
        }
    }

    fun updateProductivityEntry(entry: ProductivityLogEntity) {
        viewModelScope.launch {
            repository.updateProductivityEntry(entry)
            _toastMessage.value = "Productivity entry updated."
        }
    }

    fun deleteProductivityEntry(logId: Long) {
        viewModelScope.launch {
            repository.deleteProductivityEntry(logId)
            _toastMessage.value = "Productivity entry deleted."
        }
    }

    fun parsePerAppJson(raw: String?): Map<String, Int> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching { json.decodeFromString<Map<String, Int>>(raw) }.getOrDefault(emptyMap())
    }

    class Factory(private val repository: WellnessRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return WellnessViewModel(repository) as T
        }
    }
}
