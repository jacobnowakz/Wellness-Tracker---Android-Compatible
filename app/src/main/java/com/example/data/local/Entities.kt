package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [Index(value = ["username"], unique = true)]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val username: String,
    val passwordSalt: String,
    val passwordHash: String,
    val createdAtEpochMs: Long = System.currentTimeMillis(),
    val goalDailySteps: Int = 10000,
    val goalSleepBedtime: String = "23:00",
    val goalSleepWaketime: String = "07:00",
    val goalStressTarget: Int = 5,
    val goalScreenTimeMax: Int = 480,
    val goalCaloriesDaily: Int = 2000,
    val goalExerciseMinPerDay: Int = 30,
    val goalExerciseDaysPerWeek: Int = 5,
    val weightTrackingMode: String = "WEIGHT", // "WEIGHT" or "BODY_FAT"
    val goalStartingWeight: Double? = null,
    val goalStartingBodyFat: Double? = null,
    val goalStartDate: String? = null,
    val goalTargetWeight: Double? = null,
    val goalTargetBodyFat: Double? = null,
    val goalWeeklyLossRate: Double? = null,
    val goalTargetDate: String? = null
)

@Entity(
    tableName = "health_logs",
    indices = [Index(value = ["userId", "logDate"], unique = true)]
)
data class HealthLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val logDate: String, // yyyy-MM-dd
    val steps: Int? = null,
    val sleepBedtime: String? = null, // HH:mm
    val sleepWaketime: String? = null, // HH:mm
    val sleepHours: Double? = null,
    val sleepConsistencyScore: Double? = null,
    val sleepBedOnTime: Boolean? = null,
    val sleepWakeOnTime: Boolean? = null,
    val stressLevel: Int? = null,
    val caloriesConsumed: Int? = null,
    val exerciseWeightTrainingMin: Int? = null,
    val exerciseCardioMin: Int? = null,
    val exerciseOutdoorMin: Int? = null,
    val screenTimeTotalMin: Int? = null,
    val screenTimePerAppJson: String? = null,
    val weightLbs: Double? = null,
    val bodyFatPct: Double? = null,
    val hydrationLevel: Int? = null,
    val updatedAtEpochMs: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "productivity_logs",
    indices = [Index(value = ["userId", "logDate"])]
)
data class ProductivityLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val logDate: String, // yyyy-MM-dd
    val category: String,
    val minutesTracked: Int = 0,
    val startedAtEpochMs: Long? = null,
    val endedAtEpochMs: Long? = null,
    val isRunning: Boolean = false
)

@Entity(
    tableName = "progress_photos",
    indices = [Index(value = ["userId", "logDate"])]
)
data class ProgressPhotoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val logDate: String,
    val filePath: String,
    val weightLbsAtTime: Double? = null,
    val bodyFatPctAtTime: Double? = null,
    val note: String = "",
    val createdAtEpochMs: Long = System.currentTimeMillis()
)
