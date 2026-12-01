package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface WellnessDao {

    // User queries
    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun getUserByUsername(username: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    fun observeUserById(userId: Long): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    suspend fun getUserById(userId: Long): UserEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity): Long

    @Update
    suspend fun updateUser(user: UserEntity)

    // HealthLog queries
    @Query("SELECT * FROM health_logs WHERE userId = :userId AND logDate = :logDate LIMIT 1")
    suspend fun getHealthLogForDate(userId: Long, logDate: String): HealthLogEntity?

    @Query("SELECT * FROM health_logs WHERE userId = :userId AND logDate = :logDate LIMIT 1")
    fun observeHealthLogForDate(userId: Long, logDate: String): Flow<HealthLogEntity?>

    @Query("SELECT * FROM health_logs WHERE userId = :userId AND logDate >= :startDate ORDER BY logDate ASC")
    fun observeHealthLogsSince(userId: Long, startDate: String): Flow<List<HealthLogEntity>>

    @Query("SELECT * FROM health_logs WHERE userId = :userId ORDER BY logDate DESC")
    fun observeAllHealthLogs(userId: Long): Flow<List<HealthLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHealthLog(log: HealthLogEntity): Long

    @Query("DELETE FROM health_logs WHERE userId = :userId AND logDate = :logDate")
    suspend fun deleteHealthLogForDate(userId: Long, logDate: String)

    // ProductivityLog queries
    @Query("SELECT * FROM productivity_logs WHERE userId = :userId AND logDate = :logDate ORDER BY id DESC")
    fun observeProductivityLogsForDate(userId: Long, logDate: String): Flow<List<ProductivityLogEntity>>

    @Query("SELECT * FROM productivity_logs WHERE userId = :userId AND isRunning = 1 ORDER BY startedAtEpochMs DESC")
    fun observeRunningTimers(userId: Long): Flow<List<ProductivityLogEntity>>

    @Query("SELECT * FROM productivity_logs WHERE userId = :userId AND logDate >= :startDate ORDER BY logDate ASC, id ASC")
    fun observeProductivityLogsSince(userId: Long, startDate: String): Flow<List<ProductivityLogEntity>>

    @Query("SELECT * FROM productivity_logs WHERE userId = :userId ORDER BY logDate DESC, id DESC")
    fun observeAllProductivityLogs(userId: Long): Flow<List<ProductivityLogEntity>>

    @Query("SELECT * FROM productivity_logs WHERE id = :id LIMIT 1")
    suspend fun getProductivityLogById(id: Long): ProductivityLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProductivityLog(log: ProductivityLogEntity): Long

    @Update
    suspend fun updateProductivityLog(log: ProductivityLogEntity)

    @Query("DELETE FROM productivity_logs WHERE id = :id")
    suspend fun deleteProductivityLogById(id: Long)

    // ProgressPhoto queries
    @Query("SELECT * FROM progress_photos WHERE userId = :userId ORDER BY logDate DESC, createdAtEpochMs DESC")
    fun observeProgressPhotos(userId: Long): Flow<List<ProgressPhotoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgressPhoto(photo: ProgressPhotoEntity): Long

    @Query("DELETE FROM progress_photos WHERE id = :photoId")
    suspend fun deleteProgressPhotoById(photoId: Long)
}
