package com.example.myapplication.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "backup_destinations")
data class BackupDestination(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val serverAddress: String,
    val shareName: String,
    val folderPath: String,
    val username: String,
    val password: String,
    val domain: String = "",
    val isDefault: Boolean = false,
    val isEnabled: Boolean = true,
    val lastBackupTime: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val fullPath: String
        get() = "smb://$serverAddress/$shareName${if (folderPath.isNotEmpty()) "/$folderPath" else ""}"
}