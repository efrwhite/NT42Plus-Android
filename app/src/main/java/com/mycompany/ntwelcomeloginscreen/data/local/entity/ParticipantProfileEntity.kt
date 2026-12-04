// NT42 prototype - follows NT42 Android Database Schema & Data Dictionary.
package com.mycompany.ntwelcomeloginscreen.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** Display profile for a user. One-to-one with User (unique index on userId). */
@Entity(
    tableName = "participant_profiles",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["userId"], unique = true)
    ]
)
data class ParticipantProfileEntity(
    @PrimaryKey
    val profileId: String,
    val userId: String,
    val displayName: String,
    val profileStatus: String,
    val createdAt: Long,
    val updatedAt: Long
)
