package com.iqbalansyori.shaum.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "fast_entries", indices = [Index(value = ["epochDay"], unique = true)])
data class FastEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val epochDay: Long,
    val type: String,
    val completed: Boolean,
    val note: String?,
    val createdAt: Long
)
