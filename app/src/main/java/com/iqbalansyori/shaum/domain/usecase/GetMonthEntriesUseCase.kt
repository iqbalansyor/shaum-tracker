package com.iqbalansyori.shaum.domain.usecase

import com.iqbalansyori.shaum.domain.model.FastEntry
import com.iqbalansyori.shaum.domain.repository.FastRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate

class GetMonthEntriesUseCase(private val repo: FastRepository) {

    operator fun invoke(year: Int, month: Int): Flow<Map<LocalDate, FastEntry>> =
        repo.observeMonth(year, month).map { it.associateBy(FastEntry::date) }
}
