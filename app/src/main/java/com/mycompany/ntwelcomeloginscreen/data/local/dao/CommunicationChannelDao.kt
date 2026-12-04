// NT42 prototype - follows NT42 Android Database Schema & Data Dictionary.
package com.mycompany.ntwelcomeloginscreen.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.mycompany.ntwelcomeloginscreen.data.local.entity.CommunicationChannelEntity
import com.mycompany.ntwelcomeloginscreen.data.local.model.ChannelSummary
import kotlinx.coroutines.flow.Flow

@Dao
interface CommunicationChannelDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertCommunicationChannel(item: CommunicationChannelEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertCommunicationChannels(items: List<CommunicationChannelEntity>)

    @Update
    suspend fun updateCommunicationChannel(item: CommunicationChannelEntity)

    @Delete
    suspend fun deleteCommunicationChannel(item: CommunicationChannelEntity)

    @Query("SELECT * FROM communication_channels")
    suspend fun getAllCommunicationChannels(): List<CommunicationChannelEntity>

    @Query("SELECT * FROM communication_channels")
    fun observeAllCommunicationChannels(): Flow<List<CommunicationChannelEntity>>

    @Query("SELECT * FROM communication_channels WHERE channelId = :id LIMIT 1")
    suspend fun getCommunicationChannelById(id: String): CommunicationChannelEntity?

    @Query("SELECT COUNT(*) FROM communication_channels")
    suspend fun countCommunicationChannels(): Int

    @Query("SELECT * FROM communication_channels WHERE createdByUserId = :createdByUserId")
    fun observeCommunicationChannelsByCreatedByUserId(createdByUserId: String): Flow<List<CommunicationChannelEntity>>

    /** Active channels in seed order, each with its newest message text. */
    @Query(
        "SELECT c.channelId, c.channelName, " +
            "(SELECT m.messageText FROM messages m WHERE m.channelId = c.channelId " +
            "ORDER BY m.sentAt DESC LIMIT 1) AS latestMessage " +
            "FROM communication_channels c WHERE c.status = 'active' ORDER BY c.createdAt"
    )
    fun observeChannelSummaries(): Flow<List<ChannelSummary>>

    @Query("SELECT * FROM communication_channels WHERE channelName = :channelName LIMIT 1")
    suspend fun getChannelByName(channelName: String): CommunicationChannelEntity?
}
