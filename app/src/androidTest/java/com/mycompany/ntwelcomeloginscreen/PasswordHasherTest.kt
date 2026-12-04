package com.mycompany.ntwelcomeloginscreen

import com.mycompany.ntwelcomeloginscreen.data.local.PasswordHasher
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordHasherTest {

    @Test
    fun correctPasswordMatches() {
        val saved = PasswordHasher.hash("password123")
        assertTrue(PasswordHasher.matches("password123", saved))
    }

    @Test
    fun wrongPasswordDoesNotMatch() {
        val saved = PasswordHasher.hash("password123")
        assertFalse(PasswordHasher.matches("password124", saved))
    }

    @Test
    fun samePasswordGivesDifferentHashes() {
        assertNotEquals(PasswordHasher.hash("password123"), PasswordHasher.hash("password123"))
    }
}