// NT42 prototype - follows NT42 Android Database Schema & Data Dictionary.
package com.mycompany.ntwelcomeloginscreen.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.mycompany.ntwelcomeloginscreen.data.local.entity.MessageEntity
import com.mycompany.ntwelcomeloginscreen.data.local.model.MessageWithSender
import kotlinx.coroutines.flow.Flow

@Dao
interface MessageDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertMessage(item: MessageEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertMessages(items: List<MessageEntity>)

    @Update
    suspend fun updateMessage(item: MessageEntity)

    @Delete
    suspend fun deleteMessage(item: MessageEntity)

    @Query("SELECT * FROM messages ORDER BY sentAt")
    suspend fun getAllMessages(): List<MessageEntity>

    @Query("SELECT * FROM messages ORDER BY sentAt")
    fun observeAllMessages(): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE messageId = :id LIMIT 1")
    suspend fun getMessageById(id: String): MessageEntity?

    @Query("SELECT COUNT(*) FROM messages")
    suspend fun countMessages(): Int

    @Query("SELECT * FROM messages WHERE channelId = :channelId ORDER BY sentAt")
    fun observeMessagesByChannelId(channelId: String): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE senderUserId = :senderUserId ORDER BY sentAt")
    fun observeMessagesBySenderUserId(senderUserId: String): Flow<List<MessageEntity>>

    /** Messages in a channel with the sender's name, oldest first. */
    @Query(
        "SELECT m.messageId, m.channelId, m.senderUserId, m.messageText, m.sentAt, " +
            "u.firstName || ' ' || u.lastName AS senderName, u.role AS senderRole " +
            "FROM messages m INNER JOIN users u ON u.userId = m.senderUserId " +
            "WHERE m.channelId = :channelId ORDER BY m.sentAt"
    )
    fun observeMessagesWithSender(channelId: String): Flow<List<MessageWithSender>>
}
