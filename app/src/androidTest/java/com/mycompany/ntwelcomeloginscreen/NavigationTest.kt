package com.mycompany.ntwelcomeloginscreen

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.mycompany.ntwelcomeloginscreen.ui.theme.NTWelcomeLoginScreenTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/** UI checks that don't need the database. NT42RepositoryTest covers the data side. */
class NavigationTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun welcomeShowsAppTitleAndButtons() {
        compose.setContent { NTWelcomeLoginScreenTheme { WelcomeScreen(onLoginClick = {}, onRegisterClick = {}) } }
        compose.onNodeWithContentDescription("Nourish for Two").assertIsDisplayed()
        compose.onNodeWithText("Healthy Moms, Healthy Families.").assertIsDisplayed()
        compose.onNodeWithText("Login").assertIsDisplayed()
        compose.onNodeWithText("Register").assertIsDisplayed()
    }

    @Test
    fun profileShowsAccountAndOnlyTheKeptSections() {
        compose.setContent {
            NTWelcomeLoginScreenTheme {
                ProfileScreen(name = "Ved Sabanayagam", email = "ved@example.com", onLogout = {})
            }
        }
        compose.onNodeWithText("Ved Sabanayagam").assertIsDisplayed()
        compose.onNodeWithText("ved@example.com").assertIsDisplayed()
        listOf("Community guidelines", "Contact study team").forEach { section ->
            compose.onNodeWithText(section).performClick()
            compose.onNodeWithText("Close").assertIsDisplayed().performClick()
        }
        compose.onNodeWithText("Settings").assertDoesNotExist()
        compose.onNodeWithText("Study week").assertDoesNotExist()
    }

    @Test
    fun bottomNavigationHasFiveTabsInOrder() {
        var selected = AppTab.Reminders
        compose.setContent {
            NTWelcomeLoginScreenTheme { AppNavigationBar(selectedTab = selected, onTabSelected = { selected = it }) }
        }
        assertEquals(listOf("Profile", "Reminders", "Chat", "Tips", "Trivia"), AppTab.entries.map { it.label })
        compose.onNode(hasText("Reminders") and isSelectable()).assertIsSelected()
        compose.onNode(hasText("Trivia") and isSelectable()).performClick()
        assertEquals(AppTab.Trivia, selected)
    }
}
