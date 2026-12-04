// NT42 prototype - follows NT42 Android Database Schema & Data Dictionary.
package com.mycompany.ntwelcomeloginscreen.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** A user's answer to a trivia question. responseTime is nullable because it is TBD. */
@Entity(
    tableName = "trivia_responses",
    foreignKeys = [
        ForeignKey(
            entity = TriviaOptionEntity::class,
            parentColumns = ["optionId"],
            childColumns = ["optionId"],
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
        Index(value = ["optionId"]),
        Index(value = ["userId"])
    ]
)
data class TriviaResponseEntity(
    @PrimaryKey
    val responseId: String,
    val optionId: String,
    val userId: String,
    val isCorrect: Boolean,
    val responseTime: Double? = null,
    val createdAt: Long
)
