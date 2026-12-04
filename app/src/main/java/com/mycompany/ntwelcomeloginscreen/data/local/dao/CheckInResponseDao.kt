// NT42 prototype - follows NT42 Android Database Schema & Data Dictionary.
package com.mycompany.ntwelcomeloginscreen.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.mycompany.ntwelcomeloginscreen.data.local.entity.CheckInResponseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CheckInResponseDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertCheckInResponse(item: CheckInResponseEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertCheckInResponses(items: List<CheckInResponseEntity>)

    @Update
    suspend fun updateCheckInResponse(item: CheckInResponseEntity)

    @Delete
    suspend fun deleteCheckInResponse(item: CheckInResponseEntity)

    @Query("SELECT * FROM check_in_responses ORDER BY submittedAt")
    suspend fun getAllCheckInResponses(): List<CheckInResponseEntity>

    @Query("SELECT * FROM check_in_responses ORDER BY submittedAt")
    fun observeAllCheckInResponses(): Flow<List<CheckInResponseEntity>>

    @Query("SELECT * FROM check_in_responses WHERE responseId = :id LIMIT 1")
    suspend fun getCheckInResponseById(id: String): CheckInResponseEntity?

    @Query("SELECT COUNT(*) FROM check_in_responses")
    suspend fun countCheckInResponses(): Int

    @Query("SELECT * FROM check_in_responses WHERE checkInId = :checkInId ORDER BY submittedAt")
    fun observeCheckInResponsesByCheckInId(checkInId: String): Flow<List<CheckInResponseEntity>>

    @Query("SELECT * FROM check_in_responses WHERE userId = :userId ORDER BY submittedAt")
    fun observeCheckInResponsesByUserId(userId: String): Flow<List<CheckInResponseEntity>>
}
