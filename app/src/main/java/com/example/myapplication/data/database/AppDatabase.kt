package com.example.myapplication.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.myapplication.data.model.BackupDestination

@Database(
    entities = [BackupDestination::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun backupDestinationDao(): BackupDestinationDao
}