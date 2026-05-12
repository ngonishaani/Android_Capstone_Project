package com.example.capstone

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TriviaUiTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun happyPath_homeScreenLoadsAndItemNavigatesToDetails() {
        composeTestRule.onNodeWithText("Quiz App").assertIsDisplayed()

        composeTestRule.waitUntil(timeoutMillis = 5000) {
            composeTestRule
                .onAllNodes(androidx.compose.ui.test.hasClickAction())
                .fetchSemanticsNodes().isNotEmpty()
        }

        composeTestRule
            .onAllNodes(androidx.compose.ui.test.hasClickAction())
            .get(0)
            .performClick()

        composeTestRule.onNodeWithText("Question Details").assertIsDisplayed()
    }

    @Test
    fun homeScreen_displaysQuizAppTitle() {
        composeTestRule.onNodeWithText("Quiz App").assertIsDisplayed()
        composeTestRule.onNodeWithText("Click Question For More Details").assertIsDisplayed()
    }
}
