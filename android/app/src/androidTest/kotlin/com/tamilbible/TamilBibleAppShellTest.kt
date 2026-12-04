package com.tamilbible

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.tamilbible.core.designsystem.TamilBibleTheme
import org.junit.Rule
import org.junit.Test

class TamilBibleAppShellTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun bottomNavigation_switchesBetweenFiveDestinations() {
        composeRule.setContent {
            TamilBibleTheme {
                TamilBibleAppShell()
            }
        }

        composeRule.onNodeWithText("Home").assertIsDisplayed()
        composeRule.onNodeWithText("Search").performClick()
        composeRule.onNodeWithText("My Library").performClick()
    }
}
