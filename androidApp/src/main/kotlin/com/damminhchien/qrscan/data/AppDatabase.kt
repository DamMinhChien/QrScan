package com.damminhchien.qrscan.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [ScanEntity::class, SavedCodeEntity::class], version = 1, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun scanDao(): ScanDao
    abstract fun savedCodeDao(): SavedCodeDao
}
