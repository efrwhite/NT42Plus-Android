package com.mycompany.ntwelcomeloginscreen.data.local

import android.database.sqlite.SQLiteConstraintException
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mycompany.ntwelcomeloginscreen.data.local.database.MockDataSeeder
import com.mycompany.ntwelcomeloginscreen.data.local.database.NT42Database
import com.mycompany.ntwelcomeloginscreen.data.local.entity.ReminderEntity
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Runs on an emulator/device: Run > 'NT42DatabaseTest'. Uses a throwaway in-memory DB. */
@RunWith(AndroidJUnit4::class)
class NT42DatabaseTest {

    private lateinit var db: NT42Database

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            NT42Database::class.java
        ).allowMainThreadQueries().build()
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun insertAndReadMockUser() = runBlocking {
        val id = MockDataSeeder.seedTestUser(db)
        val user = db.userDao().getUserById(id)
        assertNotNull(user)
        assertEquals("test@example.com", user!!.email)
        // Calling again must not create a duplicate.
        MockDataSeeder.seedTestUser(db)
        assertEquals(1, db.userDao().countUsers())
    }

    @Test
    fun foreignKeysAreEnforced() {
        assertThrows(SQLiteConstraintException::class.java) {
            runBlocking {
                db.reminderDao().insertReminder(
                    ReminderEntity("r1", "no-such-enrollment", "check_in", "x", null, 0L, "scheduled", null, 0L)
                )
            }
        }
    }

    @Test
    fun fullMockDataFillsEveryTable() = runBlocking {
        MockDataSeeder.seedFullMockData(db)
        MockDataSeeder.seedFullMockData(db) // second call is a no-op
        assertEquals(2, db.userDao().countUsers())
        assertEquals(1, db.participantProfileDao().countParticipantProfiles())
        assertEquals(1, db.studyEnrollmentDao().countStudyEnrollments())
        assertEquals(2, db.reminderDao().countReminders())
        assertEquals(1, db.appointmentDao().countAppointments())
        assertEquals(2, db.checkInDao().countCheckIns())
        assertEquals(1, db.checkInResponseDao().countCheckInResponses())
        assertEquals(2, db.tipDao().countTips())
        assertEquals(1, db.communicationChannelDao().countCommunicationChannels())
        assertEquals(2, db.messageDao().countMessages())
        assertEquals(1, db.triviaQuestionDao().countTriviaQuestions())
        assertEquals(3, db.triviaOptionDao().countTriviaOptions())
        assertEquals(1, db.triviaResponseDao().countTriviaResponses())
    }
}
