package com.example.offlinemusicplayer.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaylistDao {
    @Query("SELECT * FROM playlists ORDER BY name ASC")
    fun getPlaylists(): Flow<List<Playlist>>

    @Insert suspend fun insertPlaylist(playlist: Playlist): Long
    @Update suspend fun updatePlaylist(playlist: Playlist)
    @Delete suspend fun deletePlaylist(playlist: Playlist)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addSongToPlaylist(cross: PlaylistSongCrossRef)

    @Query("DELETE FROM playlist_songs WHERE playlistId = :playlistId AND songId = :songId")
    suspend fun removeSongFromPlaylist(playlistId: Long, songId: Long)

    @Query("SELECT s.songId FROM playlist_songs s WHERE s.playlistId = :playlistId")
    fun getSongIdsForPlaylist(playlistId: Long): Flow<List<Long>>
}