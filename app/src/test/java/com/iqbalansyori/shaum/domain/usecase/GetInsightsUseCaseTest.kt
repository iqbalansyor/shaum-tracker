package com.iqbalansyori.shaum.domain.usecase

import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.hasSize
import assertk.assertions.isEqualTo
import com.iqbalansyori.shaum.domain.model.FastEntry
import com.iqbalansyori.shaum.domain.model.FastType
import com.iqbalansyori.shaum.fake.FakeFastRepository
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import org.junit.jupiter.api.Test

class GetInsightsUseCaseTest {
    private val today = LocalDate(2026, 3, 14)
    private fun entry(y: Int, m: Int, d: Int, t: FastType, done: Boolean = true) =
        FastEntry(LocalDate(y, m, d), t, done)

    @Test fun counts_completed_days_and_completion_percent() = runTest {
        val repo = FakeFastRepository().apply {
            seed(entry(2026,3,10,FastType.WAJIB), entry(2026,3,11,FastType.SUNNAH),
                 entry(2026,3,12,FastType.WAJIB, done = false)) // 2 of 3 completed
        }
        GetInsightsUseCase(repo)(today = today).test {
            val i = awaitItem()
            assertThat(i.totalCompletedDays).isEqualTo(2)
            assertThat(i.completionPercent).isEqualTo(67) // round(2/3*100)
            assertThat(i.wajibDays).isEqualTo(1)
            assertThat(i.sunnahDays).isEqualTo(1)
            cancelAndConsumeRemainingEvents()
        }
    }
    @Test fun empty_repo_yields_zeros_not_divide_by_zero() = runTest {
        GetInsightsUseCase(FakeFastRepository())(today = today).test {
            val i = awaitItem()
            assertThat(i.totalCompletedDays).isEqualTo(0)
            assertThat(i.completionPercent).isEqualTo(0)
            cancelAndConsumeRemainingEvents()
        }
    }
    @Test fun monthly_frequency_has_requested_window_size() = runTest {
        GetInsightsUseCase(FakeFastRepository())(monthsBack = 6, today = today).test {
            assertThat(awaitItem().monthlyFrequency).hasSize(6)
            cancelAndConsumeRemainingEvents()
        }
    }
}
