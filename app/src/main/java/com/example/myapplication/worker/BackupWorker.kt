package com.example.myapplication.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.example.myapplication.R
import com.example.myapplication.data.repository.BackupRepository
import com.example.myapplication.service.MediaService
import com.example.myapplication.service.SmbService
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@HiltWorker
class BackupWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted workerParams: WorkerParameters,
    private val backupRepository: BackupRepository,
    private val mediaService: MediaService,
    private val smbService: SmbService
) : CoroutineWorker(context, workerParams) {
    
    companion object {
        const val DESTINATION_ID_KEY = "destination_id"
        const val CHANNEL_ID = "backup_channel"
        const val NOTIFICATION_ID = 1
        
        fun createWorkRequest(destinationId: String): OneTimeWorkRequest {
            val inputData = workDataOf(DESTINATION_ID_KEY to destinationId)
            
            return OneTimeWorkRequestBuilder<BackupWorker>()
                .setInputData(inputData)
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build()
                )
                .build()
        }
    }
    
    override suspend fun doWork(): Result {
        // Set as foreground service immediately
        setForeground(createForegroundInfo("Starting backup..."))
        
        return withContext(Dispatchers.IO) {
            doBackupWork()
        }
    }
    
    private suspend fun doBackupWork(): Result = withContext(Dispatchers.IO) {
        val destinationId = inputData.getString(DESTINATION_ID_KEY)
            ?: return@withContext Result.failure()
        
        val destination = backupRepository.getDestinationById(destinationId)
            ?: return@withContext Result.failure()
        
        // Acquire wake lock to prevent device from sleeping
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        val wakeLock = powerManager.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK or PowerManager.ACQUIRE_CAUSES_WAKEUP,
            "PhotoBackup::BackupWakeLock"
        )
        wakeLock.acquire(60 * 60 * 1000L) // 60 minutes timeout for large backups
        
        createNotificationChannel()
        
        try {
            // Update foreground info
            setForeground(createForegroundInfo("Checking for photos..."))
            
            // Get photos to backup
            val lastBackupTime = destination.lastBackupTime ?: 0
            val allPhotos = mediaService.getPhotos()
            
            android.util.Log.d("BackupWorker", "Found ${allPhotos.size} total photos")
            setForeground(createForegroundInfo("Found ${allPhotos.size} total photos"))
            
            val photos = if (lastBackupTime > 0) {
                allPhotos.filter { it.dateAdded > lastBackupTime / 1000 }
            } else {
                allPhotos
            }
            
            if (photos.isEmpty()) {
                showNotification("Backup Complete", "No new photos to backup (${allPhotos.size} already backed up)")
                return@withContext Result.success()
            }
            
            showNotification("Backup in Progress", "Starting backup of ${photos.size} photos...")
            
            // Test connection first
            val testResult = smbService.testConnection(destination)
            if (testResult.isFailure) {
                val error = testResult.exceptionOrNull()?.message ?: "Connection failed"
                showNotification("Backup Failed", "Cannot connect: $error")
                return@withContext Result.failure()
            }
            
            // Upload photos
            var successCount = 0
            var failedCount = 0
            val failedFiles = mutableListOf<String>()
            
            photos.forEachIndexed { index, photo ->
                updateProgress(index + 1, photos.size, photo.name)
                
                // Update WorkManager progress
                setProgressAsync(
                    workDataOf(
                        "current" to (index + 1),
                        "total" to photos.size,
                        "fileName" to photo.name,
                        "fileProgress" to 0f
                    )
                )
                
                val uploadResult = smbService.uploadPhoto(destination, photo) { progress ->
                    setProgressAsync(
                        workDataOf(
                            "current" to (index + 1),
                            "total" to photos.size,
                            "fileName" to photo.name,
                            "fileProgress" to progress
                        )
                    )
                }
                
                if (uploadResult.isSuccess) {
                    successCount++
                } else {
                    failedCount++
                    failedFiles.add(photo.name)
                    val error = uploadResult.exceptionOrNull()?.message ?: "Unknown error"
                    android.util.Log.e("BackupWorker", "Failed to upload ${photo.name}: $error")
                }
            }
            
            // Update last backup time
            backupRepository.updateLastBackupTime(destinationId, System.currentTimeMillis())
            
            // Show completion notification
            val message = buildString {
                if (successCount > 0) {
                    append("Successfully backed up $successCount photos")
                } else {
                    append("No photos were backed up")
                }
                if (failedCount > 0) {
                    append("\n$failedCount failed")
                    if (failedFiles.size <= 3) {
                        append(": ${failedFiles.joinToString(", ")}")
                    }
                }
            }
            showNotification("Backup Complete", message)
            
            // Return appropriate result
            if (successCount > 0 || photos.isEmpty()) {
                Result.success()
            } else {
                Result.failure()
            }
        } catch (e: Exception) {
            android.util.Log.e("BackupWorker", "Backup failed with exception", e)
            showNotification("Backup Failed", e.message ?: "Unknown error")
            Result.failure()
        } finally {
            // Release wake lock
            if (wakeLock.isHeld) {
                wakeLock.release()
            }
        }
    }
    
    private fun createForegroundInfo(message: String): ForegroundInfo {
        createNotificationChannel()
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_upload)
            .setContentTitle("Photo Backup")
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .build()
        
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ForegroundInfo(
                NOTIFICATION_ID, 
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            )
        } else {
            ForegroundInfo(NOTIFICATION_ID, notification)
        }
    }
    
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Photo Backup",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows backup progress"
            }
            
            val notificationManager = context.getSystemService(NotificationManager::class.java)
            notificationManager?.createNotificationChannel(channel)
        }
    }
    
    private fun showNotification(title: String, content: String) {
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_upload)
            .setContentTitle(title)
            .setContentText(content)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
        
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID, notification)
    }
    
    private fun updateProgress(current: Int, total: Int, fileName: String) {
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_upload)
            .setContentTitle("Backing up photos")
            .setContentText("$current / $total - $fileName")
            .setProgress(total, current, false)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
        
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID, notification)
    }
}