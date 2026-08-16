@file:OptIn(ExperimentalCoroutinesApi::class)

package com.iqbalansyori.shaum.presentation.home

import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isTrue
import com.iqbalansyori.shaum.data.prayer.MockPrayerTimeProvider
import com.iqbalansyori.shaum.domain.model.FastEntry
import com.iqbalansyori.shaum.domain.model.FastType
import com.iqbalansyori.shaum.domain.usecase.GetCurrentStreakUseCase
import com.iqbalansyori.shaum.fake.FakeFastRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class HomeViewModelTest {

    private val today = LocalDate(2026, 3, 14)

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun vm(repo: FakeFastRepository = FakeFastRepository()) = HomeViewModel(
        GetCurrentStreakUseCase(repo), repo, MockPrayerTimeProvider(), today = { today }
    )

    @Test
    fun initial_streak_reflects_repository() = runTest {
        // Note: with UnconfinedTestDispatcher as Main, the combine()+stateIn() upstream
        // resolves eagerly before Turbine's collector attaches, so the constructor-time
        // default is never observably distinct from the computed value via .test{} (only
        // .value read directly before any collector would show it). We assert the emitted
        // state directly reflects the repository, which is the behavior under test.
        val repo = FakeFastRepository().apply { seed(FastEntry(LocalDate(2026, 3, 13), FastType.WAJIB, true)) }
        vm(repo).state.test {
            assertThat(awaitItem().streak).isEqualTo(1)
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun logging_today_marks_todayLogged_and_bumps_streak() = runTest {
        val repo = FakeFastRepository().apply { seed(FastEntry(LocalDate(2026, 3, 13), FastType.WAJIB, true)) }
        val vm = vm(repo)
        vm.onAction(HomeAction.LogFastToday)
        vm.state.test {
            val s = awaitItem()
            assertThat(s.todayLogged).isTrue()
            assertThat(s.streak).isEqualTo(2)
            cancelAndConsumeRemainingEvents()
        }
    }
}
