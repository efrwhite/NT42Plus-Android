// NT42 prototype - follows NT42 Android Database Schema & Data Dictionary.
package com.mycompany.ntwelcomeloginscreen.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * An app user (participant, research staff, admin).
 * The plain password is never stored: only a salted PBKDF2 hash (see PasswordHasher).
 * Both password fields are null for seeded study-team accounts that can't log in.
 */
@Entity(
    tableName = "users",
    indices = [
        Index(value = ["email"], unique = true)
    ]
)
data class UserEntity(
    @PrimaryKey
    val userId: String,
    val firstName: String,
    val lastName: String,
    val email: String,
    val authProvider: String,
    val role: String,
    val accountStatus: String,
    val createdAt: Long,
    val updatedAt: Long,
    val passwordHash: String? = null,
    val passwordSalt: String? = null
)
