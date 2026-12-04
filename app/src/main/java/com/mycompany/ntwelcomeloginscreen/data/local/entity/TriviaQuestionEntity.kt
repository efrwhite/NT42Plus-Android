// NT42 prototype - follows NT42 Android Database Schema & Data Dictionary.
package com.mycompany.ntwelcomeloginscreen.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** A trivia question. */
@Entity(
    tableName = "trivia_questions"
)
data class TriviaQuestionEntity(
    @PrimaryKey
    val questionId: String,
    val questionText: String,
    val category: String,
    val difficulty: String? = null,
    val status: String,
    val createdAt: Long,
    val updatedAt: Long
)
