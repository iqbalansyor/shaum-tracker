package com.iqbalansyori.shaum.domain.repository

import com.iqbalansyori.shaum.domain.model.FastEntry
import com.iqbalansyori.shaum.domain.util.DataError
import com.iqbalansyori.shaum.domain.util.EmptyResult
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

interface FastRepository {
    fun observeAll(): Flow<List<FastEntry>>
    fun observeMonth(year: Int, month: Int): Flow<List<FastEntry>>
    fun observeEntry(date: LocalDate): Flow<FastEntry?>
    suspend fun logFast(entry: FastEntry): EmptyResult<DataError>
    suspend fun deleteFast(date: LocalDate): EmptyResult<DataError>
}
