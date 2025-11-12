package com.example.offlinemusicplayer.media

import android.content.ContentResolver
import android.content.ContentUris
import android.provider.MediaStore
import com.example.offlinemusicplayer.data.Audio

object MediaUtils {
    fun queryDeviceAudio(resolver: ContentResolver): List<Audio> {
        val collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.ALBUM_ID
        )
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"
        val sortOrder = "${MediaStore.Audio.Media.TITLE} ASC"
        val result = mutableListOf<Audio>()
        resolver.query(collection, projection, selection, null, sortOrder)?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val durationCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val albumIdCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
            while (cursor.moveToNext()) {
                val id = cursor.getLong(idCol)
                val title = cursor.getString(titleCol) ?: "Unknown"
                val artist = cursor.getString(artistCol) ?: "Unknown"
                val duration = cursor.getLong(durationCol)
                val albumId = if (!cursor.isNull(albumIdCol)) cursor.getLong(albumIdCol) else null
                val contentUri = ContentUris.withAppendedId(collection, id)
                result += Audio(id, title, artist, duration, contentUri, albumId)
            }
        }
        return result
    }
}