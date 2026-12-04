// NT42 prototype - follows NT42 Android Database Schema & Data Dictionary.
package com.mycompany.ntwelcomeloginscreen.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.mycompany.ntwelcomeloginscreen.data.local.dao.UserDao
import com.mycompany.ntwelcomeloginscreen.data.local.dao.ParticipantProfileDao
import com.mycompany.ntwelcomeloginscreen.data.local.dao.StudyEnrollmentDao
import com.mycompany.ntwelcomeloginscreen.data.local.dao.ReminderDao
import com.mycompany.ntwelcomeloginscreen.data.local.dao.AppointmentDao
import com.mycompany.ntwelcomeloginscreen.data.local.dao.CheckInDao
import com.mycompany.ntwelcomeloginscreen.data.local.dao.CheckInResponseDao
import com.mycompany.ntwelcomeloginscreen.data.local.dao.TipDao
import com.mycompany.ntwelcomeloginscreen.data.local.dao.CommunicationChannelDao
import com.mycompany.ntwelcomeloginscreen.data.local.dao.MessageDao
import com.mycompany.ntwelcomeloginscreen.data.local.dao.TriviaQuestionDao
import com.mycompany.ntwelcomeloginscreen.data.local.dao.TriviaOptionDao
import com.mycompany.ntwelcomeloginscreen.data.local.dao.TriviaResponseDao
import com.mycompany.ntwelcomeloginscreen.data.local.dao.TriviaScoreDao
import com.mycompany.ntwelcomeloginscreen.data.local.entity.UserEntity
import com.mycompany.ntwelcomeloginscreen.data.local.entity.ParticipantProfileEntity
import com.mycompany.ntwelcomeloginscreen.data.local.entity.StudyEnrollmentEntity
import com.mycompany.ntwelcomeloginscreen.data.local.entity.ReminderEntity
import com.mycompany.ntwelcomeloginscreen.data.local.entity.AppointmentEntity
import com.mycompany.ntwelcomeloginscreen.data.local.entity.CheckInEntity
import com.mycompany.ntwelcomeloginscreen.data.local.entity.CheckInResponseEntity
import com.mycompany.ntwelcomeloginscreen.data.local.entity.TipEntity
import com.mycompany.ntwelcomeloginscreen.data.local.entity.CommunicationChannelEntity
import com.mycompany.ntwelcomeloginscreen.data.local.entity.MessageEntity
import com.mycompany.ntwelcomeloginscreen.data.local.entity.TriviaQuestionEntity
import com.mycompany.ntwelcomeloginscreen.data.local.entity.TriviaOptionEntity
import com.mycompany.ntwelcomeloginscreen.data.local.entity.TriviaResponseEntity
import com.mycompany.ntwelcomeloginscreen.data.local.entity.TriviaScoreEntity

/**
 * The single shared Room database for the NT42 app.
 *
 * Get it with NT42Database.getInstance(context). Never build a second instance.
 * Bump [version] whenever an entity changes (guide section 21).
 *
 * Version history:
 *  1 - the 13 tables from the NT42 schema
 *  2 - users.passwordHash/passwordSalt, new trivia_scores table (Dec 4 plan)
 *
 * PROTOTYPE ONLY: fallbackToDestructiveMigration wipes the local demo data when the
 * version changes. Replace it with real Migrations before any real participant data exists.
 */
@Database(
    entities = [
        UserEntity::class,
        ParticipantProfileEntity::class,
        StudyEnrollmentEntity::class,
        ReminderEntity::class,
        AppointmentEntity::class,
        CheckInEntity::class,
        CheckInResponseEntity::class,
        TipEntity::class,
        CommunicationChannelEntity::class,
        MessageEntity::class,
        TriviaQuestionEntity::class,
        TriviaOptionEntity::class,
        TriviaResponseEntity::class,
        TriviaScoreEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class NT42Database : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun participantProfileDao(): ParticipantProfileDao
    abstract fun studyEnrollmentDao(): StudyEnrollmentDao
    abstract fun reminderDao(): ReminderDao
    abstract fun appointmentDao(): AppointmentDao
    abstract fun checkInDao(): CheckInDao
    abstract fun checkInResponseDao(): CheckInResponseDao
    abstract fun tipDao(): TipDao
    abstract fun communicationChannelDao(): CommunicationChannelDao
    abstract fun messageDao(): MessageDao
    abstract fun triviaQuestionDao(): TriviaQuestionDao
    abstract fun triviaOptionDao(): TriviaOptionDao
    abstract fun triviaResponseDao(): TriviaResponseDao
    abstract fun triviaScoreDao(): TriviaScoreDao

    companion object {
        const val DATABASE_NAME = "nt42_database"

        @Volatile
        private var INSTANCE: NT42Database? = null

        fun getInstance(context: Context): NT42Database =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NT42Database::class.java,
                    DATABASE_NAME
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build().also { INSTANCE = it }
            }
    }
}
