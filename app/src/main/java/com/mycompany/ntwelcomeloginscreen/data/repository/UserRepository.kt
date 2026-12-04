package com.mycompany.ntwelcomeloginscreen.data.repository

import androidx.room.withTransaction
import com.mycompany.ntwelcomeloginscreen.data.local.PasswordHasher
import com.mycompany.ntwelcomeloginscreen.data.local.database.NT42Database
import com.mycompany.ntwelcomeloginscreen.data.local.entity.ParticipantProfileEntity
import com.mycompany.ntwelcomeloginscreen.data.local.entity.StudyEnrollmentEntity
import com.mycompany.ntwelcomeloginscreen.data.local.entity.UserEntity
import java.util.UUID

/** What happens when someone tries to register */

sealed class RegisterResult{
    object Success:RegisterResult()
    object EmailTaken:RegisterResult()
    data class Error(val message: String):RegisterResult()
}

/** What happens when someone tries to login */
sealed class LoginResult{
    data class Success(val user: UserEntity):LoginResult()
    object InvalidLogin:LoginResult()
}



class UserRepository(private val db: NT42Database){
    suspend fun registerUser(
        firstName: String,
        lastName: String,
        email: String,
        password: String
    ): RegisterResult{
        val cleanEmail = email.trim().lowercase()

        //stop duplicate accounts
        if(db.userDao().getUserByEmail(cleanEmail) != null){
            return RegisterResult.EmailTaken
        }

        val now = System.currentTimeMillis()
        val userId = UUID.randomUUID().toString()

        return try{
            //save all three rows together, or none of them
            db.withTransaction{
                db.userDao().insertUser(
                    UserEntity(
                        userId = userId,
                        firstName = firstName.trim(),
                        lastName = lastName.trim(),
                        email = cleanEmail,
                        authProvider = "email",
                        role = "participant",
                        accountStatus = "active",
                        createdAt = now,
                        updatedAt = now,
                        passwordHash = PasswordHasher.hash(password)
                    )
                )
                db.participantProfileDao().insertParticipantProfile(
                    ParticipantProfileEntity(
                        profileId = UUID.randomUUID().toString(),
                        userId = userId,
                        displayName = firstName.trim() + " " + lastName.trim(),
                        profileStatus = "active",
                        createdAt = now,
                        updatedAt = now,
                    )
                )
                db.studyEnrollmentDao().insertStudyEnrollment(
                    StudyEnrollmentEntity(
                        enrollmentId = UUID.randomUUID().toString(),
                        userId = userId,
                        studyWeek = 1,
                        enrollmentDate = now,
                        enrollmentStatus = "active",
                        createdAt = now,
                        updatedAt = now
                    )
                    )
            }

            RegisterResult.Success
        } catch(e: Exception){
            RegisterResult.Error(e.message ?: "Could not create the account.")
        }
    }

    suspend fun loginUser(email:String, password:String):LoginResult{
        val user = db.userDao().getUserByEmail(email.trim().lowercase())
        val savedHash = user?.passwordHash

        return if(user != null && savedHash != null && PasswordHasher.matches(password, savedHash)){
            LoginResult.Success(user)
        }
        else{
            LoginResult.InvalidLogin
        }
    }
}