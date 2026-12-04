// NT42 prototype - follows NT42 Android Database Schema & Data Dictionary.
package com.mycompany.ntwelcomeloginscreen.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** A user's answer to a check-in. responseData holds mock response text/JSON. */
@Entity(
    tableName = "check_in_responses",
    foreignKeys = [
        ForeignKey(
            entity = CheckInEntity::class,
            parentColumns = ["checkInId"],
            childColumns = ["checkInId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["checkInId"]),
        Index(value = ["userId"])
    ]
)
data class CheckInResponseEntity(
    @PrimaryKey
    val responseId: String,
    val checkInId: String,
    val userId: String,
    val responseData: String,
    val submittedAt: Long? = null,
    val responseStatus: String
)
