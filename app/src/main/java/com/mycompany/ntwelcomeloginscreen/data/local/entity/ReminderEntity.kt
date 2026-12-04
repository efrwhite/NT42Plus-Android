// NT42 prototype - follows NT42 Android Database Schema & Data Dictionary.
package com.mycompany.ntwelcomeloginscreen.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** A reminder tied to a study enrollment. */
@Entity(
    tableName = "reminders",
    foreignKeys = [
        ForeignKey(
            entity = StudyEnrollmentEntity::class,
            parentColumns = ["enrollmentId"],
            childColumns = ["enrollmentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["enrollmentId"])
    ]
)
data class ReminderEntity(
    @PrimaryKey
    val reminderId: String,
    val enrollmentId: String,
    val reminderType: String,
    val title: String,
    val details: String? = null,
    val scheduledDate: Long,
    val status: String,
    val completedAt: Long? = null,
    val createdAt: Long
)
