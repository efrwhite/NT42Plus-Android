package com.mycompany.ntwelcomeloginscreen.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mycompany.ntwelcomeloginscreen.data.demo.DemoContent
import com.mycompany.ntwelcomeloginscreen.data.demo.ReminderTypes
import com.mycompany.ntwelcomeloginscreen.data.local.database.NT42Database
import com.mycompany.ntwelcomeloginscreen.data.repository.AuthResult
import com.mycompany.ntwelcomeloginscreen.data.repository.NT42Repository
import com.mycompany.ntwelcomeloginscreen.data.repository.TriviaAnswer
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * End-to-end checks of the Dec 4 features against Room (run on an emulator/device).
 * Most tests use an in-memory database; the persistence test uses a real file.
 */
@RunWith(AndroidJUnit4::class)
class NT42RepositoryTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private lateinit var db: NT42Database
    private lateinit var repo: NT42Repository

    @Before
    fun setUp() = runBlocking {
        db = Room.inMemoryDatabaseBuilder(context, NT42Database::class.java).build()
        repo = NT42Repository(db)
        repo.ensureSeeded()
    }

    @After
    fun tearDown() = db.close()

    private suspend fun registerAndLogin(email: String = "androidtest@example.com") {
        assertTrue(repo.registerUser("Android", "Test", email, "password123") is AuthResult.Success)
        assertTrue(repo.loginUser(email, "password123") is AuthResult.Success)
    }

    @Test
    fun registerSavesHashedPasswordAndLoginWorks() = runBlocking {
        registerAndLogin()
        val user = db.userDao().getUserByEmail("androidtest@example.com")!!
        assertNotNull(user.passwordHash)
        assertFalse(user.passwordHash == "password123")
        assertEquals("Android Test", repo.getProfile().first()!!.fullName)
    }

    @Test
    fun duplicateEmailAndWrongPasswordAreRejected() = runBlocking {
        registerAndLogin()
        repo.logout()
        assertTrue(repo.registerUser("Other", "Person", "ANDROIDTEST@example.com", "password123") is AuthResult.Failure)
        assertTrue(repo.loginUser("androidtest@example.com", "wrongpassword") is AuthResult.Failure)
        assertNull(repo.currentUserId.value)
    }

    @Test
    fun accountSurvivesClosingAndReopeningTheDatabase() = runBlocking {
        val name = "nt42_persistence_test.db"
        context.deleteDatabase(name)
        val first = Room.databaseBuilder(context, NT42Database::class.java, name).build()
        assertTrue(NT42Repository(first).registerUser("Android", "Test", "androidtest@example.com", "password123") is AuthResult.Success)
        first.close()

        val reopened = Room.databaseBuilder(context, NT42Database::class.java, name).build()
        assertTrue(NT42Repository(reopened).loginUser("androidtest@example.com", "password123") is AuthResult.Success)
        reopened.close()
        context.deleteDatabase(name)
        Unit
    }

    @Test
    fun remindersHaveCheckInVitaminAndDeliveryFromRoom() = runBlocking {
        registerAndLogin()
        val snapshot = repo.getReminders().first()!!
        assertEquals(DemoContent.CURRENT_STUDY_WEEK, snapshot.studyWeek)
        assertEquals("open", snapshot.checkIn!!.status)
        val types = snapshot.reminders.map { it.reminderType }.toSet()
        assertEquals(setOf(ReminderTypes.CHECK_IN, ReminderTypes.VITAMIN, ReminderTypes.DELIVERY), types)
        assertEquals("Week ${DemoContent.CURRENT_STUDY_WEEK} Delivery Info", repo.getDeliveryInfo().first()!!.title)
    }

    @Test
    fun completingCheckInSavesResponseAndMarksItDone() = runBlocking {
        registerAndLogin()
        assertTrue(repo.completeCheckIn(mapOf("experience" to "Easy", "follow_up" to "No")))
        assertEquals("completed", repo.getWeeklyCheckIn()!!.status)
        val response = db.checkInResponseDao().getAllCheckInResponses().single()
        assertTrue(response.responseData.contains("Easy"))
        assertNotNull(response.submittedAt)
    }

    @Test
    fun vitaminTakenIsStoredWithTime() = runBlocking {
        registerAndLogin()
        assertTrue(repo.markVitaminTaken())
        val vitamin = repo.getReminders().first()!!.reminders.first { it.reminderType == ReminderTypes.VITAMIN }
        assertNotNull(vitamin.completedAt)
    }

    @Test
    fun chatHasThreeFixedChannelsAndSavesMessages() = runBlocking {
        registerAndLogin()
        val channels = repo.getChatChannels().first()
        assertEquals(listOf("Education", "Group Forum", "Study Notes"), channels.map { it.channelName })
        val forum = channels[1]
        assertTrue(repo.sendMessage(forum.channelId, "Hello everyone."))
        val messages = repo.getMessages(forum.channelId).first()
        assertEquals("Hello everyone.", messages.last().messageText)
        assertEquals("Android Test", messages.last().senderName)
    }

    @Test
    fun tipsComeFromRoom() = runBlocking {
        registerAndLogin()
        assertEquals(DemoContent.TIPS.size, repo.getWeeklyTips().first().size)
    }

    @Test
    fun triviaHasFiveQuestionsAndSavesScore() = runBlocking {
        registerAndLogin()
        val questions = repo.getTriviaQuestions()
        assertEquals(5, questions.size)
        questions.forEach { assertEquals(4, it.options.size) }
        // Answer the first three correctly and the last two wrong.
        val answers = questions.mapIndexed { i, q ->
            TriviaAnswer(q.question.questionId, q.options.first { it.isCorrect == (i < 3) })
        }
        assertEquals(3, repo.finishTrivia(answers))
        assertEquals(3, repo.getLatestTriviaScore().first()!!.score)
        assertEquals(5, db.triviaResponseDao().countTriviaResponses())
    }

    @Test
    fun seedingTwiceDoesNotDuplicateContent() = runBlocking {
        repo.ensureSeeded()
        assertEquals(3, db.communicationChannelDao().countCommunicationChannels())
        assertEquals(5, db.triviaQuestionDao().countTriviaQuestions())
    }
}
