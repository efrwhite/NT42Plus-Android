package com.mycompany.ntwelcomeloginscreen

import android.graphics.drawable.AdaptiveIconDrawable
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/**
 * Drives the real app on the emulator, through the real screens and the real Room database:
 * Splash -> Welcome -> Register -> Account created -> Login (wrong, then right password) -> Reminders.
 * Uses a new email each run so it can be repeated.
 */
class AppFlowTest {

    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private fun waitForText(text: String, timeoutMs: Long = 15_000) {
        compose.waitUntil(timeoutMs) {
            compose.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
        }
    }

    /** Click a button; [scroll] only on screens that scroll (Register, Login). */
    private fun clickButton(text: String, scroll: Boolean = true) {
        val node = compose.onNode(hasText(text) and hasClickAction())
        if (scroll) node.performScrollTo()
        node.performClick()
    }

    private fun typeIntoField(index: Int, text: String) {
        compose.onAllNodes(hasSetTextAction())[index].performScrollTo().performTextInput(text)
    }

    @Test
    fun registerThenLoginReachesReminders() {
        val email = "uitest${System.currentTimeMillis()}@example.com"
        val password = "password123"

        // Splash -> Welcome
        waitForText("Healthy Moms, Healthy Families.")
        clickButton("Register", scroll = false)

        // Register: First Name, Last Name, E-mail, Password, Confirm Password
        waitForText("Create Account")
        typeIntoField(0, "Test")
        typeIntoField(1, "Participant")
        typeIntoField(2, email)
        typeIntoField(3, password)
        typeIntoField(4, password)
        clickButton("Create Account")

        // Saved to Room -> success message -> Login
        waitForText("Account created")
        clickButton("Continue to Login", scroll = false)

        // Login screen: email is pre-filled; field 1 is the password.
        waitForText("Email address")
        typeIntoField(1, "wrongpassword")
        clickButton("Login")
        waitForText("Incorrect email or password.")

        // Correct password -> Reminders with data from Room.
        compose.onAllNodes(hasSetTextAction())[1].performScrollTo().performTextReplacement(password)
        clickButton("Login")
        waitForText("Vitamin Reminder")
        waitForText("Week 10 Delivery Info")
    }

    @Test
    fun installedAppUsesLogoIconAndName() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val info = context.applicationInfo
        assertEquals(R.mipmap.ic_launcher, info.icon)
        assertEquals("Nourish for Two", context.packageManager.getApplicationLabel(info).toString())
        // The launcher icon is the adaptive icon built from the NT logo (mipmap-anydpi/ic_launcher.xml).
        assertTrue(context.packageManager.getApplicationIcon(info) is AdaptiveIconDrawable)
    }
}
