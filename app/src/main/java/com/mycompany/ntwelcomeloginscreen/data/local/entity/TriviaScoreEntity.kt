// NT42 prototype - added for the Dec 4 plan (Task 10): "Store score, completion date".
package com.mycompany.ntwelcomeloginscreen.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** One finished trivia round: the user's score out of totalQuestions. */
@Entity(
    tableName = "trivia_scores",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["userId"])
    ]
)
data class TriviaScoreEntity(
    @PrimaryKey
    val scoreId: String,
    val userId: String,
    val score: Int,
    val totalQuestions: Int,
    val completedAt: Long
)
