// NT42 prototype - follows NT42 Android Database Schema & Data Dictionary.
package com.mycompany.ntwelcomeloginscreen.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** A user's enrollment in the study. studyWeek is nullable because it is TBD in the data dictionary. */
@Entity(
    tableName = "study_enrollments",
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
data class StudyEnrollmentEntity(
    @PrimaryKey
    val enrollmentId: String,
    val userId: String,
    val studyWeek: Int? = null,
    val enrollmentDate: Long,
    val enrollmentStatus: String,
    val createdAt: Long,
    val updatedAt: Long
)
