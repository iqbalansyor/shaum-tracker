@file:OptIn(ExperimentalCoroutinesApi::class)

package com.iqbalansyori.shaum.presentation.calendar

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.contains
import assertk.assertions.isEqualTo
import com.iqbalansyori.shaum.data.prayer.MockPrayerTimeProvider
import com.iqbalansyori.shaum.domain.model.FastType
import com.iqbalansyori.shaum.domain.usecase.GetMonthEntriesUseCase
import com.iqbalansyori.shaum.fake.FakeFastRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class CalendarViewModelTest {

    private val today = LocalDate(2026, 3, 14)

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun vm(repo: FakeFastRepository = FakeFastRepository()) =
        CalendarViewModel(
            GetMonthEntriesUseCase(repo),
            repo,
            MockPrayerTimeProvider(),
            SavedStateHandle(),
            today = { today }
        )

    @Test
    fun stepping_back_across_january_rolls_to_previous_december() = runTest {
        val vm = vm() // starts at 2026-03
        repeat(3) { vm.onAction(CalendarAction.PrevMonth) } // Mar -> Feb -> Jan -> Dec 2025
        vm.state.test {
            val s = awaitItem()
            assertThat(s.month).isEqualTo(12)
            assertThat(s.year).isEqualTo(2025)
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun selecting_a_day_sets_selectedDate() = runTest {
        val vm = vm()
        val d = LocalDate(2026, 3, 14)
        vm.onAction(CalendarAction.SelectDay(d))
        vm.state.test {
            assertThat(awaitItem().selectedDate).isEqualTo(d)
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun logging_a_day_persists_via_repository() = runTest {
        val repo = FakeFastRepository()
        val vm = vm(repo)
        val d = LocalDate(2026, 3, 14)
        vm.onAction(CalendarAction.LogDay(d, FastType.SUNNAH, completed = true))
        assertThat(repo.observeAll().first().map { it.date }).contains(d)
    }
}
