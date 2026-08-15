package com.iqbalansyori.shaum.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "fast_entries")
data class FastEntryEntity(
    @PrimaryKey val epochDay: Long,
    val type: String,
    val completed: Boolean,
    val note: String?,
    val createdAt: Long
)
