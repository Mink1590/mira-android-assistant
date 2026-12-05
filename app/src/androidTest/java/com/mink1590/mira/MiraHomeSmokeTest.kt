package com.mink1590.mira

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

class MiraHomeSmokeTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun homeScreenShowsCoreAssistantSections() {
        composeRule.onNodeWithText("Mira AI").assertIsDisplayed()
        composeRule.onNodeWithText("Talk to Mira").assertIsDisplayed()
        composeRule.onNodeWithText("Screen understanding").assertIsDisplayed()
        composeRule.onNodeWithText("AI backend").assertIsDisplayed()
        composeRule.onNodeWithText("Start talking").assertIsDisplayed()
        composeRule.onNodeWithText("Stop").assertIsDisplayed()
    }

    @Test
    fun languageSelectorCanSwitchToHindi() {
        composeRule.onNodeWithText("हिन्दी").performClick()
        composeRule.onNodeWithText("✓ हिन्दी").assertIsDisplayed()
    }

    @Test
    fun screenAccessIsPresentedAsOptional() {
        composeRule.onNodeWithText("Optional: enable Accessibility access to let Mira read visible screen text. You control this permission in Android Settings.")
            .assertIsDisplayed()
        composeRule.onNodeWithText("Enable screen access").assertIsDisplayed()
    }
}
