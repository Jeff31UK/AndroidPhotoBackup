package com.example.myapplication.data.model

data class BackupStatus(
    val destinationId: String,
    val totalFiles: Int,
    val backedUpFiles: Int,
    val failedFiles: Int,
    val currentFile: String? = null,
    val isRunning: Boolean = false,
    val error: String? = null
) {
    val progress: Float
        get() = if (totalFiles > 0) backedUpFiles.toFloat() / totalFiles else 0f
}