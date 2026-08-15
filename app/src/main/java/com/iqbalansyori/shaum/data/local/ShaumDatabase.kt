package com.iqbalansyori.shaum.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [FastEntryEntity::class], version = 1, exportSchema = false)
abstract class ShaumDatabase : RoomDatabase() {
    abstract fun fastEntryDao(): FastEntryDao
}
