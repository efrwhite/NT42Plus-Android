package com.mycompany.ntwelcomeloginscreen.data.repository

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mycompany.ntwelcomeloginscreen.data.local.database.NT42Database
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class UserRepositoryTest {

    private lateinit var db: NT42Database
    private lateinit var repo: UserRepository

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            NT42Database::class.java
        ).allowMainThreadQueries().build()
        repo = UserRepository(db)
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun registerSavesUserProfileAndEnrollment() = runBlocking {
        val result = repo.registerUser("Android", "Test", "androidtest@example.com", "password123")
        assertTrue(result is RegisterResult.Success)

        val user = db.userDao().getUserByEmail("androidtest@example.com")
        assertNotNull(user)
        assertNotEquals("password123", user!!.passwordHash) // never plain text
        assertNotNull(db.participantProfileDao().getProfileForUser(user.userId))
    }

    @Test
    fun duplicateEmailIsBlocked() = runBlocking {
        repo.registerUser("A", "One", "same@example.com", "password123")
        val second = repo.registerUser("B", "Two", "SAME@example.com", "password456")
        assertTrue(second is RegisterResult.EmailTaken)
        assertEquals(1, db.userDao().countUsers())
    }

    @Test
    fun loginWorksOnlyWithTheRightPassword() = runBlocking {
        repo.registerUser("Android", "Test", "androidtest@example.com", "password123")
        assertTrue(repo.loginUser("androidtest@example.com", "password123") is LoginResult.Success)
        assertTrue(repo.loginUser("androidtest@example.com", "wrongpass1") is LoginResult.InvalidLogin)
        assertTrue(repo.loginUser("nobody@example.com", "password123") is LoginResult.InvalidLogin)
    }
}