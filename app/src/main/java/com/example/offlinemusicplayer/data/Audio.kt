package com.example.offlinemusicplayer.data

import android.net.Uri

data class Audio(
    val id: Long,
    val title: String,
    val artist: String,
    val duration: Long,
    val contentUri: Uri,
    val albumId: Long?
)