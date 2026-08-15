package com.iqbalansyori.shaum.presentation.navigation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.iqbalansyori.shaum.presentation.theme.ShaumTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NavigationTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun tapping_calendar_in_navbar_shows_calendar_destination() {
        rule.setContent {
            ShaumTheme {
                val nav = rememberNavController()
                ShaumNavHost(nav)
            }
        }

        // Splash auto-advances to Home after ~1.2s; wait it out.
        rule.waitUntil(timeoutMillis = 3_000) {
            rule.onAllNodesWithContentDescription("Calendar").fetchSemanticsNodes().isNotEmpty()
        }

        rule.onNodeWithContentDescription("Calendar").performClick()
        rule.onNodeWithText("Calendar", substring = true).assertIsDisplayed()
    }
}
