package com.example.myapplication.service

import android.content.Context
import android.net.Uri
import com.example.myapplication.data.model.BackupDestination
import com.example.myapplication.data.model.PhotoItem
import dagger.hilt.android.qualifiers.ApplicationContext
import jcifs.CIFSContext
import jcifs.config.PropertyConfiguration
import jcifs.context.BaseContext
import jcifs.smb.NtlmPasswordAuthenticator
import jcifs.smb.SmbFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.InputStream
import java.io.OutputStream
import java.util.Properties
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SmbService @Inject constructor(
    @ApplicationContext private val context: Context
) {
    
    suspend fun testConnection(destination: BackupDestination): Result<String> = 
        withContext(Dispatchers.IO) {
            try {
                val smbFile = getSmbFile(destination)
                if (smbFile.exists()) {
                    Result.success("Connection successful! Folder accessible.")
                } else {
                    // Try to create the folder if it doesn't exist
                    smbFile.mkdirs()
                    Result.success("Connection successful! Folder created.")
                }
            } catch (e: Exception) {
                Result.failure(Exception("Connection failed: ${e.message}"))
            }
        }
    
    suspend fun uploadPhoto(
        destination: BackupDestination,
        photo: PhotoItem,
        onProgress: (Float) -> Unit = {}
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            // First ensure the directory exists
            val dirFile = getSmbFile(destination, null)
            if (!dirFile.exists()) {
                try {
                    dirFile.mkdirs()
                } catch (e: Exception) {
                    android.util.Log.e("SmbService", "Failed to create directory: ${e.message}")
                }
            }
            
            val smbFile = getSmbFile(destination, photo.name)
            
            // Check if file already exists with same size
            if (smbFile.exists() && smbFile.length() == photo.size) {
                android.util.Log.d("SmbService", "File ${photo.name} already exists with same size, skipping")
                return@withContext Result.success(Unit)
            }
            
            // Upload the file
            context.contentResolver.openInputStream(photo.uri)?.use { inputStream ->
                android.util.Log.d("SmbService", "Uploading ${photo.name} to ${smbFile.path}")
                smbFile.outputStream.use { outputStream ->
                    copyStreamWithProgress(inputStream, outputStream, photo.size, onProgress)
                }
                android.util.Log.d("SmbService", "Successfully uploaded ${photo.name}")
            } ?: return@withContext Result.failure(Exception("Failed to open photo: ${photo.name}"))
            
            Result.success(Unit)
        } catch (e: Exception) {
            android.util.Log.e("SmbService", "Upload failed for ${photo.name}: ${e.message}", e)
            Result.failure(Exception("Upload failed: ${e.message}"))
        }
    }
    
    suspend fun uploadPhotos(
        destination: BackupDestination,
        photos: List<PhotoItem>,
        onProgress: (Int, Int) -> Unit = { _, _ -> },
        onFileProgress: (String, Float) -> Unit = { _, _ -> }
    ): Result<Int> = withContext(Dispatchers.IO) {
        var successCount = 0
        
        photos.forEachIndexed { index, photo ->
            onProgress(index, photos.size)
            
            val result = uploadPhoto(destination, photo) { progress ->
                onFileProgress(photo.name, progress)
            }
            
            if (result.isSuccess) {
                successCount++
            }
        }
        
        onProgress(photos.size, photos.size)
        Result.success(successCount)
    }
    
    private fun getSmbFile(destination: BackupDestination, fileName: String? = null): SmbFile {
        val context = createContext(destination)
        
        val path = buildString {
            append("smb://")
            append(destination.serverAddress)
            append("/")
            append(destination.shareName)
            if (destination.folderPath.isNotEmpty()) {
                append("/")
                append(destination.folderPath.replace("\\", "/"))
            }
            append("/")
            fileName?.let { append(it) }
        }
        
        return SmbFile(path, context)
    }
    
    private fun createContext(destination: BackupDestination): CIFSContext {
        val props = Properties().apply {
            setProperty("jcifs.smb.client.minVersion", "SMB202")
            setProperty("jcifs.smb.client.maxVersion", "SMB311")
            setProperty("jcifs.smb.client.responseTimeout", "30000")
            setProperty("jcifs.smb.client.soTimeout", "35000")
            setProperty("jcifs.smb.client.guestAccess", "true")
        }
        
        val baseContext = BaseContext(PropertyConfiguration(props))
        
        // Use guest access if no username provided
        return if (destination.username.isNotEmpty()) {
            val auth = NtlmPasswordAuthenticator(
                destination.domain.ifEmpty { null },
                destination.username,
                destination.password
            )
            baseContext.withCredentials(auth)
        } else {
            // Guest access - use empty credentials
            val auth = NtlmPasswordAuthenticator(null, "", "")
            baseContext.withCredentials(auth)
        }
    }
    
    private fun copyStreamWithProgress(
        input: InputStream,
        output: OutputStream,
        totalSize: Long,
        onProgress: (Float) -> Unit
    ) {
        val buffer = ByteArray(8192)
        var bytesRead: Int
        var totalBytesRead = 0L
        
        while (input.read(buffer).also { bytesRead = it } != -1) {
            output.write(buffer, 0, bytesRead)
            totalBytesRead += bytesRead
            
            val progress = if (totalSize > 0) {
                (totalBytesRead.toFloat() / totalSize).coerceIn(0f, 1f)
            } else {
                0f
            }
            onProgress(progress)
        }
        
        output.flush()
    }
}