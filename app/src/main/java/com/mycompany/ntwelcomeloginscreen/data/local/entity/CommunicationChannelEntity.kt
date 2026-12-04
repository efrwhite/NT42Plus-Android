// NT42 prototype - follows NT42 Android Database Schema & Data Dictionary.
package com.mycompany.ntwelcomeloginscreen.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** A message channel. */
@Entity(
    tableName = "communication_channels",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["createdByUserId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["createdByUserId"])
    ]
)
data class CommunicationChannelEntity(
    @PrimaryKey
    val channelId: String,
    val createdByUserId: String,
    val channelName: String,
    val channelDetails: String? = null,
    val status: String,
    val createdAt: Long,
    val updatedAt: Long
)
