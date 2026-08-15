package com.iqbalansyori.shaum.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface FastEntryDao {
    @Upsert
    suspend fun upsert(e: FastEntryEntity)

    @Query("SELECT * FROM fast_entries")
    fun observeAll(): Flow<List<FastEntryEntity>>

    @Query("SELECT * FROM fast_entries WHERE epochDay BETWEEN :startDay AND :endDay")
    fun observeMonth(startDay: Long, endDay: Long): Flow<List<FastEntryEntity>>

    @Query("SELECT * FROM fast_entries WHERE epochDay = :epochDay")
    fun observeByDay(epochDay: Long): Flow<FastEntryEntity?>

    @Query("DELETE FROM fast_entries WHERE epochDay = :epochDay")
    suspend fun deleteByDay(epochDay: Long)
}
