// NT42 prototype - follows NT42 Android Database Schema & Data Dictionary.
package com.mycompany.ntwelcomeloginscreen.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** An appointment tied to a study enrollment. */
@Entity(
    tableName = "appointments",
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
data class AppointmentEntity(
    @PrimaryKey
    val appointmentId: String,
    val enrollmentId: String,
    val title: String,
    val appointmentDate: Long,
    val appointmentTime: Long,
    val details: String? = null,
    val status: String,
    val createdAt: Long,
    val updatedAt: Long
)
