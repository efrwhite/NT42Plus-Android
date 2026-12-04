// NT42 prototype - follows NT42 Android Database Schema & Data Dictionary.
package com.mycompany.ntwelcomeloginscreen.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.mycompany.ntwelcomeloginscreen.data.local.entity.ParticipantProfileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ParticipantProfileDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertParticipantProfile(item: ParticipantProfileEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertParticipantProfiles(items: List<ParticipantProfileEntity>)

    @Update
    suspend fun updateParticipantProfile(item: ParticipantProfileEntity)

    @Delete
    suspend fun deleteParticipantProfile(item: ParticipantProfileEntity)

    @Query("SELECT * FROM participant_profiles")
    suspend fun getAllParticipantProfiles(): List<ParticipantProfileEntity>

    @Query("SELECT * FROM participant_profiles")
    fun observeAllParticipantProfiles(): Flow<List<ParticipantProfileEntity>>

    @Query("SELECT * FROM participant_profiles WHERE profileId = :id LIMIT 1")
    suspend fun getParticipantProfileById(id: String): ParticipantProfileEntity?

    @Query("SELECT COUNT(*) FROM participant_profiles")
    suspend fun countParticipantProfiles(): Int

    @Query("SELECT * FROM participant_profiles WHERE userId = :userId LIMIT 1")
    suspend fun getProfileForUser(userId: String): ParticipantProfileEntity?

    @Query("SELECT * FROM participant_profiles WHERE userId = :userId LIMIT 1")
    fun observeProfileForUser(userId: String): Flow<ParticipantProfileEntity?>
}
