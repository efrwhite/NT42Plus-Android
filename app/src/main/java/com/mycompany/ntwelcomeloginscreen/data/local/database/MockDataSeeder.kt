// NT42 prototype - MOCK/TEST DATA ONLY. Never put real participant data here.
package com.mycompany.ntwelcomeloginscreen.data.local.database

import androidx.room.withTransaction
import com.mycompany.ntwelcomeloginscreen.data.local.entity.AppointmentEntity
import com.mycompany.ntwelcomeloginscreen.data.local.entity.CheckInEntity
import com.mycompany.ntwelcomeloginscreen.data.local.entity.CheckInResponseEntity
import com.mycompany.ntwelcomeloginscreen.data.local.entity.CommunicationChannelEntity
import com.mycompany.ntwelcomeloginscreen.data.local.entity.MessageEntity
import com.mycompany.ntwelcomeloginscreen.data.local.entity.ParticipantProfileEntity
import com.mycompany.ntwelcomeloginscreen.data.local.entity.ReminderEntity
import com.mycompany.ntwelcomeloginscreen.data.local.entity.StudyEnrollmentEntity
import com.mycompany.ntwelcomeloginscreen.data.local.entity.TipEntity
import com.mycompany.ntwelcomeloginscreen.data.local.entity.TriviaOptionEntity
import com.mycompany.ntwelcomeloginscreen.data.local.entity.TriviaQuestionEntity
import com.mycompany.ntwelcomeloginscreen.data.local.entity.TriviaResponseEntity
import com.mycompany.ntwelcomeloginscreen.data.local.entity.UserEntity
import java.util.UUID

/**
 * Inserts mock data. Both functions are safe to call on every app launch:
 * they check for existing records first and do nothing if they're already there.
 *
 * Status/role strings below ("participant", "active", "scheduled", ...) are placeholders —
 * the data dictionary doesn't fix their allowed values yet.
 */
object MockDataSeeder {

    const val TEST_USER_EMAIL = "test@example.com"
    const val STAFF_USER_EMAIL = "staff@example.com"

    private const val DAY = 24L * 60 * 60 * 1000
    private fun id() = UUID.randomUUID().toString()

    /** Guide section 16: one mock participant user. Returns that user's id. */
    suspend fun seedTestUser(db: NT42Database): String {
        val dao = db.userDao()
        dao.getUserByEmail(TEST_USER_EMAIL)?.let { return it.userId }
        val now = System.currentTimeMillis()
        val user = UserEntity(
            userId = id(),
            firstName = "Test",
            lastName = "User",
            email = TEST_USER_EMAIL,
            authProvider = "email",
            role = "participant",
            accountStatus = "active",
            createdAt = now,
            updatedAt = now
        )
        dao.insertUser(user)
        return user.userId
    }

    /**
     * A small connected data set covering all 13 tables, for building screens against.
     * Run it only after seedTestUser has been checked (guide: test one user first).
     */
    suspend fun seedFullMockData(db: NT42Database) = db.withTransaction {
        if (db.userDao().getUserByEmail(STAFF_USER_EMAIL) != null) return@withTransaction

        val now = System.currentTimeMillis()
        val participantId = seedTestUser(db)

        val staff = UserEntity(id(), "Research", "Staff", STAFF_USER_EMAIL, "email",
            "research_staff", "active", now, now)
        db.userDao().insertUser(staff)

        if (db.participantProfileDao().getProfileForUser(participantId) == null) {
            db.participantProfileDao().insertParticipantProfile(
                ParticipantProfileEntity(id(), participantId, "Test U.", "active", now, now)
            )
        }

        val enrollment = StudyEnrollmentEntity(id(), participantId, studyWeek = 1,
            enrollmentDate = now, enrollmentStatus = "active", createdAt = now, updatedAt = now)
        db.studyEnrollmentDao().insertStudyEnrollment(enrollment)
        val eid = enrollment.enrollmentId

        db.reminderDao().insertReminders(listOf(
            ReminderEntity(id(), eid, "check_in", "Weekly check-in is ready",
                "Takes about 5 minutes", now + DAY, "scheduled", null, now),
            ReminderEntity(id(), eid, "appointment", "Appointment tomorrow",
                null, now + 2 * DAY, "scheduled", null, now)
        ))

        db.appointmentDao().insertAppointment(
            AppointmentEntity(id(), eid, "Study intake visit", appointmentDate = now + 3 * DAY,
                appointmentTime = now + 3 * DAY + 10 * 60 * 60 * 1000, details = "Mock appointment",
                status = "scheduled", createdAt = now, updatedAt = now)
        )

        val week1 = CheckInEntity(id(), eid, "Week 1 check-in", 1, now, now + 7 * DAY, "open", now)
        val week2 = CheckInEntity(id(), eid, "Week 2 check-in", 2, now + 7 * DAY, now + 14 * DAY, "locked", now)
        db.checkInDao().insertCheckIns(listOf(week1, week2))

        db.checkInResponseDao().insertCheckInResponse(
            CheckInResponseEntity(id(), week1.checkInId, participantId,
                responseData = """{"mood":"good","mealsShared":4}""", submittedAt = now,
                responseStatus = "submitted")
        )

        db.tipDao().insertTips(listOf(
            TipEntity(id(), staff.userId, "Plan meals together",
                "Pick two meals this week to plan and cook as a pair.", 1, "published", now, now),
            TipEntity(id(), staff.userId, "Add a vegetable",
                "Try adding one extra vegetable to dinner.", 2, "published", now, now)
        ))

        val channel = CommunicationChannelEntity(id(), staff.userId, "Study announcements",
            "Updates from the research team", "active", now, now)
        db.communicationChannelDao().insertCommunicationChannel(channel)
        db.messageDao().insertMessages(listOf(
            MessageEntity(id(), channel.channelId, staff.userId, "Welcome to the study!", now, "sent"),
            MessageEntity(id(), channel.channelId, participantId, "Thanks, excited to start.", now + 1000, "sent")
        ))

        val question = TriviaQuestionEntity(id(), "Which food group are lentils in?",
            "nutrition", "easy", "active", now, now)
        db.triviaQuestionDao().insertTriviaQuestion(question)
        val right = TriviaOptionEntity(id(), question.questionId, "Protein foods", true, now, now)
        db.triviaOptionDao().insertTriviaOptions(listOf(
            right,
            TriviaOptionEntity(id(), question.questionId, "Dairy", false, now, now),
            TriviaOptionEntity(id(), question.questionId, "Fruits", false, now, now)
        ))
        db.triviaResponseDao().insertTriviaResponse(
            TriviaResponseEntity(id(), right.optionId, participantId, isCorrect = true,
                responseTime = 4.2, createdAt = now)
        )
    }
}
