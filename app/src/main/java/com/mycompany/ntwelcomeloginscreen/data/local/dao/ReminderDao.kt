// NT42 prototype - follows NT42 Android Database Schema & Data Dictionary.
package com.mycompany.ntwelcomeloginscreen.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.mycompany.ntwelcomeloginscreen.data.local.entity.ReminderEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ReminderDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertReminder(item: ReminderEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertReminders(items: List<ReminderEntity>)

    @Update
    suspend fun updateReminder(item: ReminderEntity)

    @Delete
    suspend fun deleteReminder(item: ReminderEntity)

    @Query("SELECT * FROM reminders ORDER BY scheduledDate")
    suspend fun getAllReminders(): List<ReminderEntity>

    @Query("SELECT * FROM reminders ORDER BY scheduledDate")
    fun observeAllReminders(): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders WHERE reminderId = :id LIMIT 1")
    suspend fun getReminderById(id: String): ReminderEntity?

    @Query("SELECT COUNT(*) FROM reminders")
    suspend fun countReminders(): Int

    @Query("SELECT * FROM reminders WHERE enrollmentId = :enrollmentId ORDER BY scheduledDate")
    fun observeRemindersByEnrollmentId(enrollmentId: String): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders WHERE enrollmentId = :enrollmentId AND status = :status ORDER BY scheduledDate")
    fun observeRemindersByStatus(enrollmentId: String, status: String): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders WHERE enrollmentId = :enrollmentId AND reminderType = :reminderType LIMIT 1")
    suspend fun getReminderOfType(enrollmentId: String, reminderType: String): ReminderEntity?
}
