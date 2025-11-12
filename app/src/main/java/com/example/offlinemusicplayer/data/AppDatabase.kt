package com.example.offlinemusicplayer.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [Playlist::class, PlaylistSongCrossRef::class], version = 1)
abstract class AppDatabase : RoomDatabase() { abstract fun playlistDao(): PlaylistDao }