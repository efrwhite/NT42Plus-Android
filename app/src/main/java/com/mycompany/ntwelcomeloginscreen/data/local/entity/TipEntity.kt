// NT42 prototype - follows NT42 Android Database Schema & Data Dictionary.
package com.mycompany.ntwelcomeloginscreen.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** An educational tip released in a given study week. */
@Entity(
    tableName = "tips",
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
data class TipEntity(
    @PrimaryKey
    val tipId: String,
    val createdByUserId: String,
    val title: String,
    val content: String,
    val releaseWeek: Int,
    val status: String,
    val createdAt: Long,
    val updatedAt: Long
)
