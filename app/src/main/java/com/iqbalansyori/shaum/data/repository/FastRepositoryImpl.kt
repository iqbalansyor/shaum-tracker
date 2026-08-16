package com.iqbalansyori.shaum.data.repository

import com.iqbalansyori.shaum.data.local.FastEntryDao
import com.iqbalansyori.shaum.data.local.FastEntryEntity
import com.iqbalansyori.shaum.data.mapper.toDomain
import com.iqbalansyori.shaum.data.mapper.toEntity
import com.iqbalansyori.shaum.domain.model.FastEntry
import com.iqbalansyori.shaum.domain.repository.FastRepository
import com.iqbalansyori.shaum.domain.util.DataError
import com.iqbalansyori.shaum.domain.util.EmptyResult
import com.iqbalansyori.shaum.domain.util.Result
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.plus

class FastRepositoryImpl(private val dao: FastEntryDao) : FastRepository {

    override fun observeAll(): Flow<List<FastEntry>> =
        dao.observeAll().map { it.map(FastEntryEntity::toDomain) }

    override fun observeMonth(year: Int, month: Int): Flow<List<FastEntry>> {
        val start = LocalDate(year, month, 1)
        val end = start.plus(1, DateTimeUnit.MONTH).minus(1, DateTimeUnit.DAY)
        return dao.observeMonth(start.toEpochDays().toLong(), end.toEpochDays().toLong())
            .map { it.map(FastEntryEntity::toDomain) }
    }

    override fun observeEntry(date: LocalDate): Flow<FastEntry?> =
        dao.observeByDay(date.toEpochDays().toLong()).map { it?.toDomain() }

    override suspend fun logFast(entry: FastEntry): EmptyResult<DataError> {
        return try {
            dao.upsert(entry.toEntity(createdAt = System.currentTimeMillis()))
            Result.Success(Unit)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Result.Error(DataError.Local.UNKNOWN)
        }
    }

    override suspend fun deleteFast(date: LocalDate): EmptyResult<DataError> {
        return try {
            dao.deleteByDay(date.toEpochDays().toLong())
            Result.Success(Unit)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Result.Error(DataError.Local.UNKNOWN)
        }
    }
}
