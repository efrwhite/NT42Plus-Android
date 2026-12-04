// NT42 prototype - the only place the app talks to Room.
// Architecture: UI -> ViewModel -> NT42Repository -> DAO -> Room (Dec 4 plan, section 15).
package com.mycompany.ntwelcomeloginscreen.data.repository

import android.content.Context
import androidx.room.withTransaction
import com.mycompany.ntwelcomeloginscreen.data.demo.DemoContent
import com.mycompany.ntwelcomeloginscreen.data.demo.DemoSeeder
import com.mycompany.ntwelcomeloginscreen.data.demo.ReminderTypes
import com.mycompany.ntwelcomeloginscreen.data.local.database.NT42Database
import com.mycompany.ntwelcomeloginscreen.data.local.entity.CheckInEntity
import com.mycompany.ntwelcomeloginscreen.data.local.entity.CheckInResponseEntity
import com.mycompany.ntwelcomeloginscreen.data.local.entity.MessageEntity
import com.mycompany.ntwelcomeloginscreen.data.local.entity.ParticipantProfileEntity
import com.mycompany.ntwelcomeloginscreen.data.local.entity.ReminderEntity
import com.mycompany.ntwelcomeloginscreen.data.local.entity.StudyEnrollmentEntity
import com.mycompany.ntwelcomeloginscreen.data.local.entity.TipEntity
import com.mycompany.ntwelcomeloginscreen.data.local.entity.TriviaOptionEntity
import com.mycompany.ntwelcomeloginscreen.data.local.entity.TriviaQuestionEntity
import com.mycompany.ntwelcomeloginscreen.data.local.entity.TriviaResponseEntity
import com.mycompany.ntwelcomeloginscreen.data.local.entity.TriviaScoreEntity
import com.mycompany.ntwelcomeloginscreen.data.local.entity.UserEntity
import com.mycompany.ntwelcomeloginscreen.data.local.model.ChannelSummary
import com.mycompany.ntwelcomeloginscreen.data.local.model.MessageWithSender
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.util.UUID

sealed interface AuthResult {
    data class Success(val userId: String) : AuthResult
    data class Failure(val message: String) : AuthResult
}

data class ProfileInfo(val fullName: String, val email: String)

/** Everything the Reminders screen needs for the current participant. */
data class RemindersSnapshot(
    val studyWeek: Int,
    val checkIn: CheckInEntity?,
    val reminders: List<ReminderEntity>
)

data class TriviaQuestionWithOptions(
    val question: TriviaQuestionEntity,
    val options: List<TriviaOptionEntity>
)

/** One answered trivia question. */
data class TriviaAnswer(val questionId: String, val option: TriviaOptionEntity)

@OptIn(ExperimentalCoroutinesApi::class)
class NT42Repository(private val db: NT42Database) {

    // ---------------- Session ----------------

    private val _currentUserId = MutableStateFlow<String?>(null)

    /** Logged-in user's id, or null. Kept in memory: closing the app logs the user out. */
    val currentUserId: StateFlow<String?> = _currentUserId.asStateFlow()

    private fun requireUserId(): String =
        _currentUserId.value ?: throw IllegalStateException("No user is logged in.")

    /** Adds the shared demo content (channels, tips, trivia) the first time the app runs. */
    suspend fun ensureSeeded() = DemoSeeder.ensureSharedContent(db)

    // ---------------- Registration & login ----------------

    suspend fun registerUser(
        firstName: String,
        lastName: String,
        email: String,
        password: String
    ): AuthResult {
        val first = firstName.trim()
        val last = lastName.trim()
        val cleanEmail = normalizeEmail(email)
        when {
            first.isEmpty() || last.isEmpty() -> return AuthResult.Failure("First and last name are required.")
            !EMAIL_REGEX.matches(cleanEmail) -> return AuthResult.Failure("Enter a valid email address.")
            password.length < MIN_PASSWORD_LENGTH ->
                return AuthResult.Failure("Password must be at least $MIN_PASSWORD_LENGTH characters.")
        }

        val hashed = withContext(Dispatchers.Default) { PasswordHasher.hash(password) }

        return try {
            db.withTransaction<AuthResult> {
                if (db.userDao().getUserByEmail(cleanEmail) != null) {
                    return@withTransaction AuthResult.Failure("An account with this email already exists.")
                }
                val now = System.currentTimeMillis()
                val user = UserEntity(
                    userId = UUID.randomUUID().toString(),
                    firstName = first,
                    lastName = last,
                    email = cleanEmail,
                    authProvider = "email",
                    role = "participant",
                    accountStatus = "active",
                    createdAt = now,
                    updatedAt = now,
                    passwordHash = hashed.hash,
                    passwordSalt = hashed.salt
                )
                db.userDao().insertUser(user)
                db.participantProfileDao().insertParticipantProfile(
                    ParticipantProfileEntity(
                        profileId = UUID.randomUUID().toString(),
                        userId = user.userId,
                        displayName = "$first $last",
                        profileStatus = "active",
                        createdAt = now,
                        updatedAt = now
                    )
                )
                DemoSeeder.seedParticipantStudyData(db, user.userId, now)

                // Confirm the insert actually landed before reporting success.
                if (db.userDao().getUserById(user.userId) == null) {
                    AuthResult.Failure("Couldn't save your account. Please try again.")
                } else {
                    AuthResult.Success(user.userId)
                }
            }
        } catch (e: Exception) {
            AuthResult.Failure("Couldn't save your account. Please try again.")
        }
    }

    suspend fun loginUser(email: String, password: String): AuthResult {
        val user = db.userDao().getUserByEmail(normalizeEmail(email))
        val hash = user?.passwordHash
        val salt = user?.passwordSalt
        val ok = user != null && hash != null && salt != null &&
            user.accountStatus == "active" &&
            withContext(Dispatchers.Default) { PasswordHasher.verify(password, hash, salt) }
        if (!ok || user == null) {
            return AuthResult.Failure("Incorrect email or password.")
        }
        _currentUserId.value = user.userId
        return AuthResult.Success(user.userId)
    }

    fun logout() {
        _currentUserId.value = null
    }

    // ---------------- Profile ----------------

    fun getCurrentUser(): Flow<UserEntity?> = _currentUserId.flatMapLatest { id ->
        if (id == null) flowOf<UserEntity?>(null) else db.userDao().observeUserById(id)
    }

    fun getProfile(): Flow<ProfileInfo?> = _currentUserId.flatMapLatest { id ->
        if (id == null) {
            flowOf<ProfileInfo?>(null)
        } else {
            combine(
                db.userDao().observeUserById(id),
                db.participantProfileDao().observeProfileForUser(id)
            ) { user, profile ->
                user?.let {
                    ProfileInfo(
                        fullName = profile?.displayName ?: "${it.firstName} ${it.lastName}",
                        email = it.email
                    )
                }
            }
        }
    }

    // ---------------- Reminders, check-in, vitamin, delivery ----------------

    private suspend fun currentEnrollment(): StudyEnrollmentEntity? {
        val userId = _currentUserId.value ?: return null
        return db.studyEnrollmentDao().getEnrollmentForUserWithStatus(userId, "active")
    }

    fun getReminders(): Flow<RemindersSnapshot?> = _currentUserId.flatMapLatest { id ->
        if (id == null) {
            flowOf<RemindersSnapshot?>(null)
        } else {
            flow<RemindersSnapshot?> {
                val enrollment = db.studyEnrollmentDao().getEnrollmentForUserWithStatus(id, "active")
                if (enrollment == null) {
                    emit(null)
                } else {
                    val week = enrollment.studyWeek ?: DemoContent.CURRENT_STUDY_WEEK
                    emitAll(
                        combine(
                            db.reminderDao().observeRemindersByEnrollmentId(enrollment.enrollmentId),
                            db.checkInDao().observeCheckInForWeek(enrollment.enrollmentId, week)
                        ) { reminders, checkIn -> RemindersSnapshot(week, checkIn, reminders) }
                    )
                }
            }
        }
    }

    fun getDeliveryInfo(): Flow<ReminderEntity?> = getReminders().map { snapshot ->
        snapshot?.reminders?.firstOrNull { it.reminderType == ReminderTypes.DELIVERY }
    }

    /** Saves "taken" with the current time. The UI treats it as taken only on that calendar day. */
    suspend fun markVitaminTaken(): Boolean {
        val enrollment = currentEnrollment() ?: return false
        val vitamin = db.reminderDao().getReminderOfType(enrollment.enrollmentId, ReminderTypes.VITAMIN)
            ?: return false
        db.reminderDao().updateReminder(
            vitamin.copy(status = "taken", completedAt = System.currentTimeMillis())
        )
        return true
    }

    suspend fun getWeeklyCheckIn(): CheckInEntity? {
        val enrollment = currentEnrollment() ?: return null
        val week = enrollment.studyWeek ?: DemoContent.CURRENT_STUDY_WEEK
        return db.checkInDao().getCheckInForWeek(enrollment.enrollmentId, week)
    }

    /** Stores the answers (user, week, answers, timestamp) as JSON in check_in_responses. */
    suspend fun saveCheckInResponse(checkIn: CheckInEntity, answers: Map<String, String>, submittedAt: Long) {
        val data = JSONObject()
        data.put("studyWeek", checkIn.studyWeek)
        val answersJson = JSONObject()
        answers.forEach { (questionId, answer) -> answersJson.put(questionId, answer) }
        data.put("answers", answersJson)

        db.checkInResponseDao().insertCheckInResponse(
            CheckInResponseEntity(
                responseId = UUID.randomUUID().toString(),
                checkInId = checkIn.checkInId,
                userId = requireUserId(),
                responseData = data.toString(),
                submittedAt = submittedAt,
                responseStatus = "submitted"
            )
        )
    }

    /** Saves the responses and marks this week's check-in (and its reminder card) completed. */
    suspend fun completeCheckIn(answers: Map<String, String>): Boolean {
        val enrollment = currentEnrollment() ?: return false
        val checkIn = getWeeklyCheckIn() ?: return false
        if (checkIn.status == "completed") return true
        val now = System.currentTimeMillis()
        db.withTransaction {
            saveCheckInResponse(checkIn, answers, now)
            db.checkInDao().updateCheckIn(checkIn.copy(status = "completed"))
            val reminder = db.reminderDao().getReminderOfType(enrollment.enrollmentId, ReminderTypes.CHECK_IN)
            if (reminder != null) {
                db.reminderDao().updateReminder(reminder.copy(status = "completed", completedAt = now))
            }
        }
        return true
    }

    // ---------------- Tips ----------------

    /** Published tips released up to the participant's current study week, newest first. */
    fun getWeeklyTips(): Flow<List<TipEntity>> = _currentUserId.flatMapLatest { id ->
        if (id == null) {
            flowOf<List<TipEntity>>(emptyList())
        } else {
            flow<List<TipEntity>> {
                val enrollment = db.studyEnrollmentDao().getEnrollmentForUserWithStatus(id, "active")
                val week = enrollment?.studyWeek ?: DemoContent.CURRENT_STUDY_WEEK
                emitAll(db.tipDao().observeReleasedTips(week, "published"))
            }
        }
    }

    fun getTip(tipId: String): Flow<TipEntity?> = db.tipDao().observeTipById(tipId)

    // ---------------- Chat ----------------

    fun getChatChannels(): Flow<List<ChannelSummary>> = db.communicationChannelDao().observeChannelSummaries()

    fun getMessages(channelId: String): Flow<List<MessageWithSender>> =
        db.messageDao().observeMessagesWithSender(channelId)

    suspend fun sendMessage(channelId: String, text: String): Boolean {
        val clean = text.trim()
        val userId = _currentUserId.value ?: return false
        if (clean.isEmpty()) return false
        db.messageDao().insertMessage(
            MessageEntity(
                messageId = UUID.randomUUID().toString(),
                channelId = channelId,
                senderUserId = userId,
                messageText = clean,
                sentAt = System.currentTimeMillis(),
                status = "sent"
            )
        )
        return true
    }

    // ---------------- Trivia ----------------

    suspend fun getTriviaQuestions(): List<TriviaQuestionWithOptions> =
        db.triviaQuestionDao().getActiveQuestions(TRIVIA_QUESTION_COUNT).map { question ->
            TriviaQuestionWithOptions(question, db.triviaOptionDao().getOptionsForQuestion(question.questionId))
        }

    suspend fun saveTriviaResponse(answer: TriviaAnswer, answeredAt: Long) {
        db.triviaResponseDao().insertTriviaResponse(
            TriviaResponseEntity(
                responseId = UUID.randomUUID().toString(),
                optionId = answer.option.optionId,
                userId = requireUserId(),
                isCorrect = answer.option.isCorrect,
                responseTime = null,
                createdAt = answeredAt
            )
        )
    }

    suspend fun saveTriviaScore(score: Int, totalQuestions: Int, completedAt: Long) {
        db.triviaScoreDao().insertTriviaScore(
            TriviaScoreEntity(
                scoreId = UUID.randomUUID().toString(),
                userId = requireUserId(),
                score = score,
                totalQuestions = totalQuestions,
                completedAt = completedAt
            )
        )
    }

    /** Saves every answer and the final score together. Returns the score (1 point per correct answer). */
    suspend fun finishTrivia(answers: List<TriviaAnswer>): Int {
        val score = answers.count { it.option.isCorrect }
        val now = System.currentTimeMillis()
        db.withTransaction {
            answers.forEach { saveTriviaResponse(it, now) }
            saveTriviaScore(score, answers.size, now)
        }
        return score
    }

    fun getLatestTriviaScore(): Flow<TriviaScoreEntity?> = _currentUserId.flatMapLatest { id ->
        if (id == null) flowOf<TriviaScoreEntity?>(null) else db.triviaScoreDao().observeLatestScore(id)
    }

    companion object {
        const val MIN_PASSWORD_LENGTH = 8
        const val TRIVIA_QUESTION_COUNT = 5
        private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$")

        fun normalizeEmail(email: String) = email.trim().lowercase()

        @Volatile
        private var INSTANCE: NT42Repository? = null

        /** The one shared repository (and so one shared login session) for the app. */
        fun getInstance(context: Context): NT42Repository =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: NT42Repository(NT42Database.getInstance(context)).also { INSTANCE = it }
            }
    }
}
