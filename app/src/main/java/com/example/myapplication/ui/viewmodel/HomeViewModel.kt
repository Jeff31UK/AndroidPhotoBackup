package com.example.myapplication.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.WorkManager
import com.example.myapplication.data.model.BackupDestination
import com.example.myapplication.data.model.BackupStatus
import com.example.myapplication.data.repository.BackupRepository
import com.example.myapplication.service.MediaService
import com.example.myapplication.worker.BackupWorker
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    application: Application,
    private val repository: BackupRepository,
    private val mediaService: MediaService
) : AndroidViewModel(application) {
    
    val destinations = repository.getAllDestinations()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    
    private val _backupStatus = MutableStateFlow<BackupStatus?>(null)
    val backupStatus: StateFlow<BackupStatus?> = _backupStatus.asStateFlow()
    
    private val _isBackupRunning = MutableStateFlow(false)
    val isBackupRunning: StateFlow<Boolean> = _isBackupRunning.asStateFlow()
    
    private val _photoCount = MutableStateFlow<String>("")
    val photoCount: StateFlow<String> = _photoCount.asStateFlow()
    
    fun deleteDestination(destination: BackupDestination) {
        viewModelScope.launch {
            repository.deleteDestination(destination)
        }
    }
    
    fun setAsDefault(destination: BackupDestination) {
        viewModelScope.launch {
            repository.setAsDefault(destination)
        }
    }
    
    fun startBackup(destination: BackupDestination) {
        viewModelScope.launch {
            _isBackupRunning.value = true
            
            // Start the backup worker
            val workRequest = BackupWorker.createWorkRequest(destination.id)
            val workManager = WorkManager.getInstance(getApplication())
            workManager.enqueue(workRequest)
            
            // Observe the work progress
            workManager.getWorkInfoByIdLiveData(workRequest.id).observeForever { workInfo ->
                if (workInfo != null) {
                    when (workInfo.state) {
                        androidx.work.WorkInfo.State.RUNNING -> {
                            val current = workInfo.progress.getInt("current", 0)
                            val total = workInfo.progress.getInt("total", 0)
                            val fileName = workInfo.progress.getString("fileName") ?: ""
                            
                            _backupStatus.value = BackupStatus(
                                destinationId = destination.id,
                                totalFiles = total,
                                backedUpFiles = current,
                                failedFiles = 0,
                                currentFile = fileName,
                                isRunning = true
                            )
                        }
                        androidx.work.WorkInfo.State.SUCCEEDED,
                        androidx.work.WorkInfo.State.FAILED,
                        androidx.work.WorkInfo.State.CANCELLED -> {
                            _isBackupRunning.value = false
                        }
                        else -> {}
                    }
                }
            }
        }
    }
    
    fun cancelBackup() {
        WorkManager.getInstance(getApplication()).cancelAllWork()
        _isBackupRunning.value = false
        _backupStatus.value = null
    }
    
    fun checkPhotoCount() {
        viewModelScope.launch {
            try {
                _photoCount.value = "Checking..."
                val photos = mediaService.getPhotos()
                _photoCount.value = "Found ${photos.size} photos in gallery"
                android.util.Log.d("HomeViewModel", "Found ${photos.size} photos")
                photos.take(5).forEach { photo ->
                    android.util.Log.d("HomeViewModel", "Photo: ${photo.name}, Size: ${photo.size}, URI: ${photo.uri}")
                }
            } catch (e: Exception) {
                _photoCount.value = "Error: ${e.message}"
                android.util.Log.e("HomeViewModel", "Error getting photos", e)
            }
        }
    }
}