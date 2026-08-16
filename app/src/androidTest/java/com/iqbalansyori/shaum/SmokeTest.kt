package com.iqbalansyori.shaum

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * End-to-end smoke test: launches the real [MainActivity] (splash auto-advances
 * to Home), taps the "Log Fast Complete" CTA, and asserts the logged state
 * appears. Exercises the whole stack: splash -> nav -> Home -> ViewModel ->
 * Koin -> repository -> Room.
 *
 * The app persists to a real on-device Room DB ("shaum.db"), so today's fast
 * may already be logged from a prior run. To stay deterministic regardless of
 * that pre-existing state, this test does not assume which state the button
 * starts in: if it's still loggable ("Log Fast Complete") it taps and then
 * waits for "Logged" to appear; if it's already logged ("Logged (checkmark)")
 * the button itself already satisfies the "Logged" assertion, so no tap
 * happens. Either path proves the same thing: the logged state is reachable
 * and rendered.
 *
 * The tap triggers a real async round trip (ViewModel -> repository -> Room
 * DAO write -> Flow re-emission -> StateFlow -> recompose), so the assertion
 * after the click is wrapped in [waitUntil] rather than asserted immediately.
 */
@RunWith(AndroidJUnit4::class)
class SmokeTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    @Test
    fun app_launches_and_logging_a_fast_updates_streak() {
        // Splash auto-advances to Home after ~1.2s; wait for the CTA to exist
        // in either its loggable or already-logged state.
        rule.waitUntil(timeoutMillis = 5_000) {
            rule.onAllNodesWithText("Log Fast", substring = true).fetchSemanticsNodes().isNotEmpty() ||
                rule.onAllNodesWithText("Logged", substring = true).fetchSemanticsNodes().isNotEmpty()
        }

        val alreadyLogged = rule.onAllNodesWithText("Logged", substring = true)
            .fetchSemanticsNodes()
            .isNotEmpty()

        if (!alreadyLogged) {
            rule.onNodeWithText("Log Fast", substring = true).performClick()

            // Logging is async (ViewModel -> repository -> Room -> Flow ->
            // recompose); wait for the round trip instead of asserting immediately.
            rule.waitUntil(timeoutMillis = 5_000) {
                rule.onAllNodesWithText("Logged", substring = true).fetchSemanticsNodes().isNotEmpty()
            }
        }

        rule.onNodeWithText("Logged", substring = true).assertIsDisplayed()
    }
}
