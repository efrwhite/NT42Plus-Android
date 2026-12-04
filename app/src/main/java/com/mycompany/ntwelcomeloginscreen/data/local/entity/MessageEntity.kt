// NT42 prototype - follows NT42 Android Database Schema & Data Dictionary.
package com.mycompany.ntwelcomeloginscreen.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** A message posted in a communication channel. */
@Entity(
    tableName = "messages",
    foreignKeys = [
        ForeignKey(
            entity = CommunicationChannelEntity::class,
            parentColumns = ["channelId"],
            childColumns = ["channelId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["senderUserId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["channelId"]),
        Index(value = ["senderUserId"])
    ]
)
data class MessageEntity(
    @PrimaryKey
    val messageId: String,
    val channelId: String,
    val senderUserId: String,
    val messageText: String,
    val sentAt: Long,
    val status: String
)
