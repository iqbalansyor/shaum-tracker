@file:OptIn(ExperimentalCoroutinesApi::class)

package com.iqbalansyori.shaum.presentation.more

import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isInstanceOf
import assertk.assertions.isTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class MoreViewModelTest {

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun tapping_coming_soon_row_emits_event() = runTest {
        val vm = MoreViewModel()
        vm.events.test {
            vm.onAction(MoreAction.Tap(SettingId.NOTIFICATIONS))
            assertThat(awaitItem()).isInstanceOf(MoreEvent.ShowComingSoon::class)
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun state_has_hardcoded_name_and_four_settings() = runTest {
        val vm = MoreViewModel()
        vm.state.test {
            val state = awaitItem()
            assertThat(state.name).isEqualTo("Iqbal Ansyori")
            assertThat(state.settings.map { it.id }).isEqualTo(
                listOf(SettingId.NOTIFICATIONS, SettingId.THEME, SettingId.ABOUT, SettingId.SIGN_OUT)
            )
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun notifications_theme_and_sign_out_are_coming_soon_about_is_not() = runTest {
        val vm = MoreViewModel()
        vm.state.test {
            val settings = awaitItem().settings.associateBy { it.id }
            assertThat(settings.getValue(SettingId.NOTIFICATIONS).comingSoon).isTrue()
            assertThat(settings.getValue(SettingId.THEME).comingSoon).isTrue()
            assertThat(settings.getValue(SettingId.SIGN_OUT).comingSoon).isTrue()
            assertThat(settings.getValue(SettingId.ABOUT).comingSoon).isFalse()
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun tapping_about_does_not_emit_coming_soon() = runTest {
        val vm = MoreViewModel()
        vm.events.test {
            vm.onAction(MoreAction.Tap(SettingId.ABOUT))
            expectNoEvents()
        }
    }
}
