package com.iqbalansyori.shaum.domain.usecase

import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.isEqualTo
import com.iqbalansyori.shaum.domain.model.FastEntry
import com.iqbalansyori.shaum.domain.model.FastType
import com.iqbalansyori.shaum.fake.FakeFastRepository
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import org.junit.jupiter.api.Test

class GetCurrentStreakUseCaseTest {
    private val today = LocalDate(2026, 3, 14)
    private fun day(d: Int) = LocalDate(2026, 3, d)
    private fun completed(d: Int, t: FastType = FastType.WAJIB) = FastEntry(day(d), t, completed = true)

    @Test fun empty_repo_yields_zero() = runTest {
        val useCase = GetCurrentStreakUseCase(FakeFastRepository())
        useCase(today).test { assertThat(awaitItem()).isEqualTo(0); cancelAndConsumeRemainingEvents() }
    }
    @Test fun three_consecutive_completed_days_ending_today_yields_three() = runTest {
        val repo = FakeFastRepository().apply { seed(completed(12), completed(13), completed(14)) }
        GetCurrentStreakUseCase(repo)(today).test { assertThat(awaitItem()).isEqualTo(3); cancelAndConsumeRemainingEvents() }
    }
    @Test fun gap_breaks_the_streak() = runTest {
        val repo = FakeFastRepository().apply { seed(completed(10), completed(12), completed(13), completed(14)) }
        GetCurrentStreakUseCase(repo)(today).test { assertThat(awaitItem()).isEqualTo(3); cancelAndConsumeRemainingEvents() }
    }
    @Test fun unlogged_today_counts_streak_up_to_yesterday() = runTest {
        val repo = FakeFastRepository().apply { seed(completed(12), completed(13)) } // 14 not logged
        GetCurrentStreakUseCase(repo)(today).test { assertThat(awaitItem()).isEqualTo(2); cancelAndConsumeRemainingEvents() }
    }
    @Test fun not_completed_entry_does_not_count() = runTest {
        val repo = FakeFastRepository().apply { seed(FastEntry(day(14), FastType.WAJIB, completed = false), completed(13)) }
        GetCurrentStreakUseCase(repo)(today).test { assertThat(awaitItem()).isEqualTo(1); cancelAndConsumeRemainingEvents() }
    }
}
