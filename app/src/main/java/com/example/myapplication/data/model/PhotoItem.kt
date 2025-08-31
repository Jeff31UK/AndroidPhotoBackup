package com.example.myapplication.data.model

import android.net.Uri

data class PhotoItem(
    val uri: Uri,
    val name: String,
    val path: String,
    val size: Long,
    val dateAdded: Long,
    val dateModified: Long,
    val mimeType: String
)