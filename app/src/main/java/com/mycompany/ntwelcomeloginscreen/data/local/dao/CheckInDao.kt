// NT42 prototype - follows NT42 Android Database Schema & Data Dictionary.
package com.mycompany.ntwelcomeloginscreen.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.mycompany.ntwelcomeloginscreen.data.local.entity.CheckInEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CheckInDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertCheckIn(item: CheckInEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertCheckIns(items: List<CheckInEntity>)

    @Update
    suspend fun updateCheckIn(item: CheckInEntity)

    @Delete
    suspend fun deleteCheckIn(item: CheckInEntity)

    @Query("SELECT * FROM check_ins ORDER BY dueDate")
    suspend fun getAllCheckIns(): List<CheckInEntity>

    @Query("SELECT * FROM check_ins ORDER BY dueDate")
    fun observeAllCheckIns(): Flow<List<CheckInEntity>>

    @Query("SELECT * FROM check_ins WHERE checkInId = :id LIMIT 1")
    suspend fun getCheckInById(id: String): CheckInEntity?

    @Query("SELECT COUNT(*) FROM check_ins")
    suspend fun countCheckIns(): Int

    @Query("SELECT * FROM check_ins WHERE enrollmentId = :enrollmentId ORDER BY dueDate")
    fun observeCheckInsByEnrollmentId(enrollmentId: String): Flow<List<CheckInEntity>>

    @Query("SELECT * FROM check_ins WHERE enrollmentId = :enrollmentId AND studyWeek = :studyWeek ORDER BY dueDate")
    suspend fun getCheckInsForWeek(enrollmentId: String, studyWeek: Int): List<CheckInEntity>

    @Query("SELECT * FROM check_ins WHERE enrollmentId = :enrollmentId AND studyWeek = :studyWeek LIMIT 1")
    fun observeCheckInForWeek(enrollmentId: String, studyWeek: Int): Flow<CheckInEntity?>

    @Query("SELECT * FROM check_ins WHERE enrollmentId = :enrollmentId AND studyWeek = :studyWeek LIMIT 1")
    suspend fun getCheckInForWeek(enrollmentId: String, studyWeek: Int): CheckInEntity?
}
