package com.example.offlinemusicplayer.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.offlinemusicplayer.data.*
import com.example.offlinemusicplayer.media.MediaUtils
import com.example.offlinemusicplayer.media.PlayerService
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainViewModel(app: Application): AndroidViewModel(app) {
    private val db = Room.databaseBuilder(app, AppDatabase::class.java, "app.db").build()
    private val ctx get() = getApplication<Application>().applicationContext
    val playlistDao = db.playlistDao()

    private val _songs = MutableStateFlow(emptyList<Audio>())
    val songs = _songs.asStateFlow()

    val playlists: Flow<List<Playlist>> = playlistDao.getPlaylists()

    private val _currentQueue = MutableStateFlow<List<Uri>>(emptyList())
    val currentQueue = _currentQueue.asStateFlow()

    private val _nowPlayingTitle = MutableStateFlow<String?>(null)
    val nowPlayingTitle = _nowPlayingTitle.asStateFlow()

    init { viewModelScope.launch { loadSongs() } }

    fun loadSongs() = viewModelScope.launch {
        _songs.value = MediaUtils.queryDeviceAudio(getApplication<Application>().contentResolver)
    }

    fun playAll(context: Context, startIndex: Int) {
        val uris = _songs.value.map { it.contentUri }
        _currentQueue.value = uris
        _nowPlayingTitle.value = _songs.value.getOrNull(startIndex)?.title
        val intent = Intent(context, PlayerService::class.java).apply {
            action = PlayerService.ACTION_SET_QUEUE
            putParcelableArrayListExtra(PlayerService.EXTRA_URIS, ArrayList(uris))
            putExtra(PlayerService.EXTRA_INDEX, startIndex)
        }
        context.startService(intent)
    }

    fun playUris(context: Context, uris: List<Uri>, titles: List<String>, startIndex: Int = 0) {
        _currentQueue.value = uris
        _nowPlayingTitle.value = titles.getOrNull(startIndex)
        val intent = Intent(context, PlayerService::class.java).apply {
            action = PlayerService.ACTION_SET_QUEUE
            putParcelableArrayListExtra(PlayerService.EXTRA_URIS, ArrayList(uris))
            putExtra(PlayerService.EXTRA_INDEX, startIndex)
        }
        context.startService(intent)
    }

    fun togglePlay(context: Context) { context.startService(Intent(context, PlayerService::class.java).apply { action = PlayerService.ACTION_TOGGLE }) }
    fun next(context: Context) { context.startService(Intent(context, PlayerService::class.java).apply { action = PlayerService.ACTION_NEXT }) }
    fun prev(context: Context) { context.startService(Intent(context, PlayerService::class.java).apply { action = PlayerService.ACTION_PREV }) }

    fun createPlaylist(name: String) = viewModelScope.launch { playlistDao.insertPlaylist(Playlist(name = name)) }
    fun renamePlaylist(p: Playlist, newName: String) = viewModelScope.launch { playlistDao.updatePlaylist(p.copy(name = newName)) }
    fun deletePlaylist(p: Playlist) = viewModelScope.launch { playlistDao.deletePlaylist(p) }
    fun addSongToPlaylist(playlistId: Long, songId: Long) = viewModelScope.launch { playlistDao.addSongToPlaylist(PlaylistSongCrossRef(playlistId, songId)) }
    fun removeSongFromPlaylist(playlistId: Long, songId: Long) = viewModelScope.launch { playlistDao.removeSongFromPlaylist(playlistId, songId) }
    fun songIdsForPlaylist(playlistId: Long): Flow<List<Long>> = playlistDao.getSongIdsForPlaylist(playlistId)
}