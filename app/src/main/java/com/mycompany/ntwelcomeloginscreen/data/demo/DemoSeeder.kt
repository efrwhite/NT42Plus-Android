// NT42 prototype - copies DemoContent into Room.
package com.mycompany.ntwelcomeloginscreen.data.demo

import androidx.room.withTransaction
import com.mycompany.ntwelcomeloginscreen.data.local.database.NT42Database
import com.mycompany.ntwelcomeloginscreen.data.local.entity.CheckInEntity
import com.mycompany.ntwelcomeloginscreen.data.local.entity.CommunicationChannelEntity
import com.mycompany.ntwelcomeloginscreen.data.local.entity.MessageEntity
import com.mycompany.ntwelcomeloginscreen.data.local.entity.ReminderEntity
import com.mycompany.ntwelcomeloginscreen.data.local.entity.StudyEnrollmentEntity
import com.mycompany.ntwelcomeloginscreen.data.local.entity.TipEntity
import com.mycompany.ntwelcomeloginscreen.data.local.entity.TriviaOptionEntity
import com.mycompany.ntwelcomeloginscreen.data.local.entity.TriviaQuestionEntity
import com.mycompany.ntwelcomeloginscreen.data.local.entity.UserEntity
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID

object DemoSeeder {

    private const val DAY_MS = 24L * 60 * 60 * 1000

    private fun newId() = UUID.randomUUID().toString()

    /**
     * Content shared by everyone: the study-team account, chat channels with a welcome
     * message, weekly tips and trivia questions. Runs at app start; does nothing if already seeded.
     */
    suspend fun ensureSharedContent(db: NT42Database) {
        db.withTransaction {
            if (db.userDao().getUserByEmail(DemoContent.STUDY_TEAM_EMAIL) != null) return@withTransaction

            val now = System.currentTimeMillis()
            val team = UserEntity(
                userId = newId(),
                firstName = "Study",
                lastName = "Team",
                email = DemoContent.STUDY_TEAM_EMAIL,
                authProvider = "none",
                role = "research_staff",
                accountStatus = "active",
                createdAt = now,
                updatedAt = now
            )
            db.userDao().insertUser(team)

            // "+ index" keeps the seed order when sorting by createdAt.
            DemoContent.CHAT_CHANNELS.forEachIndexed { index, demo ->
                val channel = CommunicationChannelEntity(
                    channelId = newId(),
                    createdByUserId = team.userId,
                    channelName = demo.name,
                    channelDetails = demo.description,
                    status = "active",
                    createdAt = now + index,
                    updatedAt = now + index
                )
                db.communicationChannelDao().insertCommunicationChannel(channel)
                db.messageDao().insertMessage(
                    MessageEntity(
                        messageId = newId(),
                        channelId = channel.channelId,
                        senderUserId = team.userId,
                        messageText = demo.welcomeMessage,
                        sentAt = now + index,
                        status = "sent"
                    )
                )
            }

            db.tipDao().insertTips(
                DemoContent.TIPS.mapIndexed { index, demo ->
                    TipEntity(
                        tipId = newId(),
                        createdByUserId = team.userId,
                        title = demo.title,
                        content = demo.content,
                        releaseWeek = demo.releaseWeek,
                        status = "published",
                        createdAt = now + index,
                        updatedAt = now + index
                    )
                }
            )

            DemoContent.TRIVIA_QUESTIONS.forEachIndexed { questionIndex, demo ->
                val question = TriviaQuestionEntity(
                    questionId = newId(),
                    questionText = demo.text,
                    category = "nutrition",
                    difficulty = "easy",
                    status = "active",
                    createdAt = now + questionIndex,
                    updatedAt = now + questionIndex
                )
                db.triviaQuestionDao().insertTriviaQuestion(question)
                db.triviaOptionDao().insertTriviaOptions(
                    demo.options.mapIndexed { optionIndex, text ->
                        TriviaOptionEntity(
                            optionId = newId(),
                            questionId = question.questionId,
                            optionText = text,
                            isCorrect = optionIndex == demo.correctIndex,
                            createdAt = now + optionIndex,
                            updatedAt = now + optionIndex
                        )
                    }
                )
            }
        }
    }

    /**
     * A new participant's study records: enrollment, this week's check-in, and the
     * three Reminders cards (weekly check-in, vitamin, delivery info).
     * Call inside the registration transaction.
     */
    suspend fun seedParticipantStudyData(db: NT42Database, userId: String, now: Long) {
        val week = DemoContent.CURRENT_STUDY_WEEK
        val enrollment = StudyEnrollmentEntity(
            enrollmentId = newId(),
            userId = userId,
            studyWeek = week,
            enrollmentDate = now,
            enrollmentStatus = "active",
            createdAt = now,
            updatedAt = now
        )
        db.studyEnrollmentDao().insertStudyEnrollment(enrollment)

        db.checkInDao().insertCheckIn(
            CheckInEntity(
                checkInId = newId(),
                enrollmentId = enrollment.enrollmentId,
                title = "Week $week check-in",
                studyWeek = week,
                availableDate = now,
                dueDate = now + 7 * DAY_MS,
                status = "open",
                createdAt = now
            )
        )

        val deliveryAt = LocalDate.now()
            .plusDays(DemoContent.DELIVERY_DAYS_AFTER_REGISTRATION)
            .atTime(DemoContent.DELIVERY_HOUR, DemoContent.DELIVERY_MINUTE)
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

        db.reminderDao().insertReminders(
            listOf(
                ReminderEntity(
                    reminderId = newId(),
                    enrollmentId = enrollment.enrollmentId,
                    reminderType = ReminderTypes.CHECK_IN,
                    title = "Weekly check-in is open",
                    details = "Your Week $week check-in is ready",
                    scheduledDate = now,
                    status = "open",
                    completedAt = null,
                    createdAt = now
                ),
                ReminderEntity(
                    reminderId = newId(),
                    enrollmentId = enrollment.enrollmentId,
                    reminderType = ReminderTypes.VITAMIN,
                    title = "Vitamin Reminder",
                    details = "Don't forget today's dose",
                    scheduledDate = now,
                    status = "active",
                    completedAt = null,
                    createdAt = now
                ),
                ReminderEntity(
                    reminderId = newId(),
                    enrollmentId = enrollment.enrollmentId,
                    reminderType = ReminderTypes.DELIVERY,
                    title = "Week $week Delivery Info",
                    details = "Delivery details from the study team",
                    scheduledDate = deliveryAt,
                    status = "scheduled",
                    completedAt = null,
                    createdAt = now
                )
            )
        )
    }
}
