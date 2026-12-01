package com.example.data.repository

import android.content.Context
import android.net.Uri
import com.example.data.local.AppTheme
import com.example.data.local.HealthLogEntity
import com.example.data.local.PreferencesManager
import com.example.data.local.ProductivityLogEntity
import com.example.data.local.ProgressPhotoEntity
import com.example.data.local.UserEntity
import com.example.data.local.WellnessDao
import com.example.domain.PasswordHasher
import com.example.domain.WellnessCalculators
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDate

sealed interface AuthResult {
    data class Success(val user: UserEntity) : AuthResult
    data class Error(val message: String) : AuthResult
}

class WellnessRepository(
    private val context: Context,
    private val dao: WellnessDao,
    private val prefs: PreferencesManager
) {
    val currentUserIdFlow: Flow<Long?> = prefs.currentUserIdFlow
    val selectedThemeFlow: Flow<AppTheme> = prefs.selectedThemeFlow
    val dismissedSaturdayDateFlow: Flow<String?> = prefs.dismissedSaturdayDateFlow

    fun observeUser(userId: Long): Flow<UserEntity?> = dao.observeUserById(userId)

    fun observeHealthLogForDate(userId: Long, dateIso: String): Flow<HealthLogEntity?> =
        dao.observeHealthLogForDate(userId, dateIso)

    fun observeHealthLogsSince(userId: Long, startDateIso: String): Flow<List<HealthLogEntity>> =
        dao.observeHealthLogsSince(userId, startDateIso)

    fun observeAllHealthLogs(userId: Long): Flow<List<HealthLogEntity>> =
        dao.observeAllHealthLogs(userId)

    fun observeProductivityLogsForDate(userId: Long, dateIso: String): Flow<List<ProductivityLogEntity>> =
        dao.observeProductivityLogsForDate(userId, dateIso)

    fun observeRunningTimers(userId: Long): Flow<List<ProductivityLogEntity>> =
        dao.observeRunningTimers(userId)

    fun observeProductivityLogsSince(userId: Long, startDateIso: String): Flow<List<ProductivityLogEntity>> =
        dao.observeProductivityLogsSince(userId, startDateIso)

    fun observeAllProductivityLogs(userId: Long): Flow<List<ProductivityLogEntity>> =
        dao.observeAllProductivityLogs(userId)

    fun observeProgressPhotos(userId: Long): Flow<List<ProgressPhotoEntity>> =
        dao.observeProgressPhotos(userId)

    suspend fun login(username: String, password: String): AuthResult {
        val cleanName = username.trim()
        if (cleanName.isBlank() || password.isBlank()) {
            return AuthResult.Error("Username and password are required.")
        }
        val user = dao.getUserByUsername(cleanName)
            ?: return AuthResult.Error("Invalid username or password.")
        if (!PasswordHasher.verify(password, user.passwordSalt, user.passwordHash)) {
            return AuthResult.Error("Invalid username or password.")
        }
        prefs.setCurrentUserId(user.id)
        return AuthResult.Success(user)
    }

    suspend fun register(
        username: String,
        password: String,
        goalDailySteps: Int,
        goalSleepBedtime: String,
        goalSleepWaketime: String,
        goalScreenTimeMax: Int,
        goalCaloriesDaily: Int,
        goalExerciseMinPerDay: Int,
        goalExerciseDaysPerWeek: Int
    ): AuthResult {
        val cleanName = username.trim()
        if (cleanName.isBlank() || password.isBlank()) {
            return AuthResult.Error("Username and password are required.")
        }
        if (password.length < 6) {
            return AuthResult.Error("Password must be at least 6 characters.")
        }
        if (dao.getUserByUsername(cleanName) != null) {
            return AuthResult.Error("Username already exists.")
        }
        val salt = PasswordHasher.generateSalt()
        val hash = PasswordHasher.hashPassword(password, salt)
        val user = UserEntity(
            username = cleanName,
            passwordSalt = salt,
            passwordHash = hash,
            goalDailySteps = goalDailySteps,
            goalSleepBedtime = goalSleepBedtime,
            goalSleepWaketime = goalSleepWaketime,
            goalScreenTimeMax = goalScreenTimeMax,
            goalCaloriesDaily = goalCaloriesDaily,
            goalExerciseMinPerDay = goalExerciseMinPerDay,
            goalExerciseDaysPerWeek = goalExerciseDaysPerWeek
        )
        val newId = dao.insertUser(user)
        val saved = user.copy(id = newId)
        prefs.setCurrentUserId(newId)
        return AuthResult.Success(saved)
    }

    suspend fun logout() {
        prefs.setCurrentUserId(null)
    }

    suspend fun setTheme(theme: AppTheme) {
        prefs.setSelectedTheme(theme)
    }

    suspend fun dismissSaturdayReminder(dateIso: String) {
        prefs.dismissSaturdayReminder(dateIso)
    }

    suspend fun updateUserGoals(user: UserEntity) {
        dao.updateUser(user)
        // Recompute sleep consistency scores if sleep targets changed
        val today = LocalDate.now()
        val start = today.minusDays(90).toString()
        // Recompute recent logs on goal update if needed
        val existingToday = dao.getHealthLogForDate(user.id, WellnessCalculators.todayIso())
        if (existingToday?.sleepBedtime != null && existingToday.sleepWaketime != null) {
            val result = WellnessCalculators.calculateSleepConsistency(
                existingToday.sleepBedtime,
                existingToday.sleepWaketime,
                user.goalSleepBedtime,
                user.goalSleepWaketime
            )
            dao.upsertHealthLog(
                existingToday.copy(
                    sleepConsistencyScore = result.score,
                    sleepBedOnTime = result.bedOnTime,
                    sleepWakeOnTime = result.wakeOnTime,
                    updatedAtEpochMs = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun getOrCreateHealthLog(userId: Long, dateIso: String): HealthLogEntity {
        return dao.getHealthLogForDate(userId, dateIso)
            ?: HealthLogEntity(userId = userId, logDate = dateIso)
    }

    suspend fun saveHealthLog(log: HealthLogEntity) {
        dao.upsertHealthLog(log.copy(updatedAtEpochMs = System.currentTimeMillis()))
    }

    suspend fun deleteMetricForDate(userId: Long, dateIso: String, clearBlock: (HealthLogEntity) -> HealthLogEntity) {
        val existing = dao.getHealthLogForDate(userId, dateIso) ?: return
        val updated = clearBlock(existing).copy(updatedAtEpochMs = System.currentTimeMillis())
        val isEmpty = updated.steps == null &&
            updated.sleepBedtime == null &&
            updated.sleepWaketime == null &&
            updated.sleepHours == null &&
            updated.stressLevel == null &&
            updated.caloriesConsumed == null &&
            updated.exerciseWeightTrainingMin == null &&
            updated.exerciseCardioMin == null &&
            updated.exerciseOutdoorMin == null &&
            updated.screenTimeTotalMin == null &&
            updated.weightLbs == null &&
            updated.bodyFatPct == null &&
            updated.hydrationLevel == null
        if (isEmpty) {
            dao.deleteHealthLogForDate(userId, dateIso)
        } else {
            dao.upsertHealthLog(updated)
        }
    }

    suspend fun startProductivityTimer(userId: Long, category: String): Long {
        val log = ProductivityLogEntity(
            userId = userId,
            logDate = WellnessCalculators.todayIso(),
            category = category.trim().ifBlank { "Work" },
            minutesTracked = 0,
            startedAtEpochMs = System.currentTimeMillis(),
            isRunning = true
        )
        return dao.insertProductivityLog(log)
    }

    suspend fun stopProductivityTimer(logId: Long) {
        val existing = dao.getProductivityLogById(logId) ?: return
        val now = System.currentTimeMillis()
        val start = existing.startedAtEpochMs ?: now
        val elapsedMinutes = ((now - start) / 60000L).toInt().coerceAtLeast(1)
        dao.updateProductivityLog(
            existing.copy(
                endedAtEpochMs = now,
                minutesTracked = elapsedMinutes,
                isRunning = false
            )
        )
    }

    suspend fun cancelProductivityTimer(logId: Long) {
        dao.deleteProductivityLogById(logId)
    }

    suspend fun addManualProductivityEntry(
        userId: Long,
        dateIso: String,
        category: String,
        minutes: Int
    ) {
        if (minutes <= 0) return
        val now = System.currentTimeMillis()
        dao.insertProductivityLog(
            ProductivityLogEntity(
                userId = userId,
                logDate = dateIso,
                category = category.trim().ifBlank { "Work" },
                minutesTracked = minutes,
                startedAtEpochMs = now,
                endedAtEpochMs = now,
                isRunning = false
            )
        )
    }

    suspend fun updateProductivityEntry(log: ProductivityLogEntity) {
        dao.updateProductivityLog(log)
    }

    suspend fun deleteProductivityEntry(logId: Long) {
        dao.deleteProductivityLogById(logId)
    }

    suspend fun saveProgressPhoto(
        userId: Long,
        dateIso: String,
        sourceUri: Uri,
        weightLbs: Double?,
        bodyFatPct: Double?,
        note: String = ""
    ): ProgressPhotoEntity? = withContext(Dispatchers.IO) {
        val dir = File(context.filesDir, "progress_photos").apply { mkdirs() }
        val fileName = "photo_${userId}_${dateIso}_${System.currentTimeMillis()}.jpg"
        val destFile = File(dir, fileName)
        context.contentResolver.openInputStream(sourceUri)?.use { input ->
            destFile.outputStream().use { output ->
                input.copyTo(output)
            }
        } ?: return@withContext null

        val entity = ProgressPhotoEntity(
            userId = userId,
            logDate = dateIso,
            filePath = destFile.absolutePath,
            weightLbsAtTime = weightLbs,
            bodyFatPctAtTime = bodyFatPct,
            note = note
        )
        val id = dao.insertProgressPhoto(entity)
        entity.copy(id = id)
    }

    suspend fun deleteProgressPhoto(photo: ProgressPhotoEntity) = withContext(Dispatchers.IO) {
        runCatching { File(photo.filePath).delete() }
        dao.deleteProgressPhotoById(photo.id)
    }
}
