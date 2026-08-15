package com.iqbalansyori.shaum.domain.usecase

import com.iqbalansyori.shaum.domain.model.FastType
import com.iqbalansyori.shaum.domain.model.Insights
import com.iqbalansyori.shaum.domain.model.MonthCount
import com.iqbalansyori.shaum.domain.repository.FastRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus

class GetInsightsUseCase(private val repo: FastRepository) {

    operator fun invoke(monthsBack: Int = 6, today: LocalDate): Flow<Insights> =
        repo.observeAll().map { entries ->
            val completed = entries.filter { it.completed }

            val totalCompletedDays = completed.size
            val completionPercent = if (entries.isEmpty()) {
                0
            } else {
                Math.round(completed.size * 100f / entries.size)
            }

            val wajibDays = completed.count { it.type == FastType.WAJIB }
            val sunnahDays = completed.count { it.type == FastType.SUNNAH }
            val qadhaDays = completed.count { it.type == FastType.QADHA }

            val anchor = LocalDate(today.year, today.monthNumber, 1)
            val monthlyFrequency = (monthsBack - 1 downTo 0).map { offset ->
                val bucket = anchor.minus(offset, DateTimeUnit.MONTH)
                val count = completed.count {
                    it.date.year == bucket.year && it.date.monthNumber == bucket.monthNumber
                }
                MonthCount(year = bucket.year, month = bucket.monthNumber, completedDays = count)
            }

            Insights(
                totalCompletedDays = totalCompletedDays,
                completionPercent = completionPercent,
                monthlyFrequency = monthlyFrequency,
                wajibDays = wajibDays,
                sunnahDays = sunnahDays,
                qadhaDays = qadhaDays
            )
        }
}
