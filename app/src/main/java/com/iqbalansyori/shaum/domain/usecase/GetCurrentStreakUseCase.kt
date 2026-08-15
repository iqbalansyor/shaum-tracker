package com.iqbalansyori.shaum.domain.usecase

import com.iqbalansyori.shaum.domain.repository.FastRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus

class GetCurrentStreakUseCase(private val repo: FastRepository) {

    operator fun invoke(today: LocalDate): Flow<Int> =
        repo.observeAll().map { entries ->
            val completedDays = entries.filter { it.completed }.map { it.date }.toSet()

            val anchor = if (today in completedDays) today else today.minus(1, DateTimeUnit.DAY)

            var streak = 0
            var current = anchor
            while (current in completedDays) {
                streak++
                current = current.minus(1, DateTimeUnit.DAY)
            }
            streak
        }
}
