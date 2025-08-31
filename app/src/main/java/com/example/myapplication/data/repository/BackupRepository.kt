package com.example.myapplication.data.repository

import com.example.myapplication.data.database.BackupDestinationDao
import com.example.myapplication.data.model.BackupDestination
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BackupRepository @Inject constructor(
    private val backupDestinationDao: BackupDestinationDao
) {
    fun getAllDestinations(): Flow<List<BackupDestination>> = 
        backupDestinationDao.getAllDestinations()
    
    suspend fun getDestinationById(id: String): BackupDestination? =
        backupDestinationDao.getDestinationById(id)
    
    suspend fun getDefaultDestination(): BackupDestination? =
        backupDestinationDao.getDefaultDestination()
    
    suspend fun insertDestination(destination: BackupDestination) =
        backupDestinationDao.insertDestination(destination)
    
    suspend fun updateDestination(destination: BackupDestination) =
        backupDestinationDao.updateDestination(destination)
    
    suspend fun deleteDestination(destination: BackupDestination) =
        backupDestinationDao.deleteDestination(destination)
    
    suspend fun setAsDefault(destination: BackupDestination) =
        backupDestinationDao.setAsDefault(destination)
    
    suspend fun updateLastBackupTime(id: String, timestamp: Long) =
        backupDestinationDao.updateLastBackupTime(id, timestamp)
}