@file:OptIn(ExperimentalCoroutinesApi::class)

package com.iqbalansyori.shaum.presentation.insights

import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.contains
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import com.iqbalansyori.shaum.domain.model.FastEntry
import com.iqbalansyori.shaum.domain.model.FastType
import com.iqbalansyori.shaum.domain.usecase.GetInsightsUseCase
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

class InsightsViewModelTest {

    private val today = LocalDate(2026, 3, 14)

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun state_exposes_completion_percent_from_use_case() = runTest {
        val repo = FakeFastRepository().apply {
            seed(
                FastEntry(LocalDate(2026, 3, 12), FastType.WAJIB, true),
                FastEntry(LocalDate(2026, 3, 13), FastType.WAJIB, true)
            )
        }
        val vm = InsightsViewModel(GetInsightsUseCase(repo), today = { today })
        vm.state.test {
            assertThat(awaitItem().insights.totalCompletedDays).isEqualTo(2)
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun share_emits_launch_share_event_with_total_in_summary() = runTest {
        val repo = FakeFastRepository().apply {
            seed(
                FastEntry(LocalDate(2026, 3, 12), FastType.WAJIB, true),
                FastEntry(LocalDate(2026, 3, 13), FastType.WAJIB, true)
            )
        }
        val vm = InsightsViewModel(GetInsightsUseCase(repo), today = { today })
        vm.state.test { awaitItem(); cancelAndConsumeRemainingEvents() } // warm up state.value before Share reads it
        vm.events.test {
            vm.onAction(InsightsAction.Share)
            val event = awaitItem()
            assertThat(event).isInstanceOf(InsightsEvent.LaunchShare::class)
            assertThat((event as InsightsEvent.LaunchShare).summary).contains("2")
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun monthly_frequency_is_chronological_ending_at_current_month() = runTest {
        val vm = InsightsViewModel(GetInsightsUseCase(FakeFastRepository()), today = { today })
        vm.state.test {
            val months = awaitItem().insights.monthlyFrequency.map { it.year to it.month }
            assertThat(months).isEqualTo(
                listOf(
                    2025 to 10,
                    2025 to 11,
                    2025 to 12,
                    2026 to 1,
                    2026 to 2,
                    2026 to 3
                )
            )
            cancelAndConsumeRemainingEvents()
        }
    }
}
