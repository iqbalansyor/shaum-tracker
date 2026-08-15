package com.iqbalansyori.shaum.fake

import com.iqbalansyori.shaum.domain.model.FastEntry
import com.iqbalansyori.shaum.domain.repository.FastRepository
import com.iqbalansyori.shaum.domain.util.DataError
import com.iqbalansyori.shaum.domain.util.EmptyResult
import com.iqbalansyori.shaum.domain.util.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate

class FakeFastRepository : FastRepository {

    private val entries = MutableStateFlow<List<FastEntry>>(emptyList())

    fun seed(vararg e: FastEntry) {
        entries.value = entries.value + e
    }

    override fun observeAll(): Flow<List<FastEntry>> = entries

    override fun observeMonth(year: Int, month: Int): Flow<List<FastEntry>> =
        entries.map { list -> list.filter { it.date.year == year && it.date.monthNumber == month } }

    override fun observeEntry(date: LocalDate): Flow<FastEntry?> =
        entries.map { list -> list.find { it.date == date } }

    override suspend fun logFast(entry: FastEntry): EmptyResult<DataError> {
        entries.value = entries.value.filterNot { it.date == entry.date } + entry
        return Result.Success(Unit)
    }

    override suspend fun deleteFast(date: LocalDate): EmptyResult<DataError> {
        entries.value = entries.value.filterNot { it.date == date }
        return Result.Success(Unit)
    }
}
