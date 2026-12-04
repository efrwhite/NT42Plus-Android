// NT42 prototype - follows NT42 Android Database Schema & Data Dictionary.
package com.mycompany.ntwelcomeloginscreen.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** An answer option for a trivia question. */
@Entity(
    tableName = "trivia_options",
    foreignKeys = [
        ForeignKey(
            entity = TriviaQuestionEntity::class,
            parentColumns = ["questionId"],
            childColumns = ["questionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["questionId"])
    ]
)
data class TriviaOptionEntity(
    @PrimaryKey
    val optionId: String,
    val questionId: String,
    val optionText: String,
    val isCorrect: Boolean,
    val createdAt: Long,
    val updatedAt: Long
)
