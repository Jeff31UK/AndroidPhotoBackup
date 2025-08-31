package com.example.myapplication.data.database

import androidx.room.*
import com.example.myapplication.data.model.BackupDestination
import kotlinx.coroutines.flow.Flow

@Dao
interface BackupDestinationDao {
    @Query("SELECT * FROM backup_destinations ORDER BY isDefault DESC, name ASC")
    fun getAllDestinations(): Flow<List<BackupDestination>>
    
    @Query("SELECT * FROM backup_destinations WHERE id = :id")
    suspend fun getDestinationById(id: String): BackupDestination?
    
    @Query("SELECT * FROM backup_destinations WHERE isDefault = 1 LIMIT 1")
    suspend fun getDefaultDestination(): BackupDestination?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDestination(destination: BackupDestination)
    
    @Update
    suspend fun updateDestination(destination: BackupDestination)
    
    @Delete
    suspend fun deleteDestination(destination: BackupDestination)
    
    @Query("UPDATE backup_destinations SET isDefault = 0 WHERE id != :id")
    suspend fun clearDefaultExcept(id: String)
    
    @Query("UPDATE backup_destinations SET lastBackupTime = :timestamp WHERE id = :id")
    suspend fun updateLastBackupTime(id: String, timestamp: Long)
    
    @Transaction
    suspend fun setAsDefault(destination: BackupDestination) {
        clearDefaultExcept(destination.id)
        updateDestination(destination.copy(isDefault = true))
    }
}