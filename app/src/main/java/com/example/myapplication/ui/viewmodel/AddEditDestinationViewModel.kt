package com.example.myapplication.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.BackupDestination
import com.example.myapplication.data.repository.BackupRepository
import com.example.myapplication.service.SmbService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddEditDestinationViewModel @Inject constructor(
    private val repository: BackupRepository,
    private val smbService: SmbService,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    
    private val destinationId: String? = savedStateHandle.get<String>("destinationId")
    
    private val _uiState = MutableStateFlow(AddEditDestinationUiState())
    val uiState: StateFlow<AddEditDestinationUiState> = _uiState.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _isSaved = MutableStateFlow(false)
    val isSaved: StateFlow<Boolean> = _isSaved.asStateFlow()
    
    init {
        if (destinationId != null) {
            loadDestination(destinationId)
        }
    }
    
    private fun loadDestination(id: String) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.getDestinationById(id)?.let { destination ->
                _uiState.value = AddEditDestinationUiState(
                    name = destination.name,
                    serverAddress = destination.serverAddress,
                    shareName = destination.shareName,
                    folderPath = destination.folderPath,
                    username = destination.username,
                    password = destination.password,
                    domain = destination.domain,
                    isDefault = destination.isDefault
                )
            }
            _isLoading.value = false
        }
    }
    
    fun updateName(name: String) {
        _uiState.value = _uiState.value.copy(name = name)
    }
    
    fun updateServerAddress(address: String) {
        _uiState.value = _uiState.value.copy(serverAddress = address)
    }
    
    fun updateShareName(shareName: String) {
        _uiState.value = _uiState.value.copy(shareName = shareName)
    }
    
    fun updateFolderPath(path: String) {
        _uiState.value = _uiState.value.copy(folderPath = path)
    }
    
    fun updateUsername(username: String) {
        _uiState.value = _uiState.value.copy(username = username)
    }
    
    fun updatePassword(password: String) {
        _uiState.value = _uiState.value.copy(password = password)
    }
    
    fun updateDomain(domain: String) {
        _uiState.value = _uiState.value.copy(domain = domain)
    }
    
    fun updateIsDefault(isDefault: Boolean) {
        _uiState.value = _uiState.value.copy(isDefault = isDefault)
    }
    
    fun testConnection() {
        viewModelScope.launch {
            val state = _uiState.value
            if (!state.isValid()) return@launch
            
            _uiState.value = state.copy(
                isTestingConnection = true,
                testConnectionResult = null
            )
            
            val testDestination = BackupDestination(
                name = state.name,
                serverAddress = state.serverAddress,
                shareName = state.shareName,
                folderPath = state.folderPath,
                username = state.username,
                password = state.password,
                domain = state.domain
            )
            
            val result = smbService.testConnection(testDestination)
            
            _uiState.value = _uiState.value.copy(
                isTestingConnection = false,
                testConnectionResult = if (result.isSuccess) {
                    result.getOrNull() ?: "Connection successful!"
                } else {
                    result.exceptionOrNull()?.message ?: "Connection failed"
                }
            )
        }
    }
    
    fun saveDestination() {
        viewModelScope.launch {
            val state = _uiState.value
            if (state.isValid()) {
                _isLoading.value = true
                
                val destination = if (destinationId != null) {
                    repository.getDestinationById(destinationId)?.copy(
                        name = state.name,
                        serverAddress = state.serverAddress,
                        shareName = state.shareName,
                        folderPath = state.folderPath,
                        username = state.username,
                        password = state.password,
                        domain = state.domain,
                        isDefault = state.isDefault,
                        updatedAt = System.currentTimeMillis()
                    )
                } else {
                    BackupDestination(
                        name = state.name,
                        serverAddress = state.serverAddress,
                        shareName = state.shareName,
                        folderPath = state.folderPath,
                        username = state.username,
                        password = state.password,
                        domain = state.domain,
                        isDefault = state.isDefault
                    )
                }
                
                destination?.let {
                    if (it.isDefault) {
                        repository.setAsDefault(it)
                    } else {
                        repository.insertDestination(it)
                    }
                    _isSaved.value = true
                }
                
                _isLoading.value = false
            }
        }
    }
}

data class AddEditDestinationUiState(
    val name: String = "",
    val serverAddress: String = "",
    val shareName: String = "",
    val folderPath: String = "",
    val username: String = "",
    val password: String = "",
    val domain: String = "",
    val isDefault: Boolean = false,
    val isTestingConnection: Boolean = false,
    val testConnectionResult: String? = null
) {
    fun isValid(): Boolean {
        return name.isNotBlank() &&
                serverAddress.isNotBlank() &&
                shareName.isNotBlank()
    }
}