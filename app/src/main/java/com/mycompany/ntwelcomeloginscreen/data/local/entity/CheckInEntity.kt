// NT42 prototype - follows NT42 Android Database Schema & Data Dictionary.
package com.mycompany.ntwelcomeloginscreen.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** A weekly check-in for a study enrollment. */
@Entity(
    tableName = "check_ins",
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
data class CheckInEntity(
    @PrimaryKey
    val checkInId: String,
    val enrollmentId: String,
    val title: String,
    val studyWeek: Int,
    val availableDate: Long,
    val dueDate: Long,
    val status: String,
    val createdAt: Long
)
