package com.example.offlinemusicplayer.media

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.IBinder
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.ui.PlayerNotificationManager
import com.example.offlinemusicplayer.MainActivity

class PlayerService : Service() {
    companion object {
        const val ACTION_SET_QUEUE = "com.example.offlinemusicplayer.SET_QUEUE"
        const val ACTION_PLAY = "com.example.offlinemusicplayer.PLAY"
        const val ACTION_PAUSE = "com.example.offlinemusicplayer.PAUSE"
        const val ACTION_TOGGLE = "com.example.offlinemusicplayer.TOGGLE"
        const val ACTION_NEXT = "com.example.offlinemusicplayer.NEXT"
        const val ACTION_PREV = "com.example.offlinemusicplayer.PREV"
        const val EXTRA_URIS = "uris"
        const val EXTRA_INDEX = "index"
    }

    private lateinit var player: ExoPlayer
    private var mediaSession: MediaSession? = null
    private var notificationManager: PlayerNotificationManager? = null

    override fun onCreate() {
        super.onCreate()
        player = ExoPlayer.Builder(this).build()
        mediaSession = MediaSession.Builder(this, player).build()

        val channelId = "music_playback"
        val notificationId = 1001

        notificationManager = PlayerNotificationManager.Builder(this, notificationId, channelId)
            .setMediaDescriptionAdapter(object : PlayerNotificationManager.MediaDescriptionAdapter {
                override fun getCurrentContentTitle(player: Player): CharSequence {
                    return player.mediaMetadata.title ?: "Playing"
                }
                override fun createCurrentContentIntent(player: Player): PendingIntent? {
                    val intent = Intent(this@PlayerService, MainActivity::class.java)
                    return PendingIntent.getActivity(this@PlayerService, 0, intent, PendingIntent.FLAG_IMMUTABLE)
                }
                override fun getCurrentContentText(player: Player): CharSequence? = player.mediaMetadata.artist
                override fun getCurrentLargeIcon(player: Player, cb: PlayerNotificationManager.BitmapCallback) = null
            })
            .setNotificationListener(object : PlayerNotificationManager.NotificationListener {
                override fun onNotificationPosted(id: Int, n: Notification, ongoing: Boolean) { if (ongoing) startForeground(id, n) }
                override fun onNotificationCancelled(id: Int, dismissedByUser: Boolean) { stopForeground(STOP_FOREGROUND_REMOVE); stopSelf() }
            })
            .build().apply {
                setUseNextAction(true); setUsePreviousAction(true); setUsePlayPauseActions(true); setPlayer(player)
            }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_SET_QUEUE -> {
                val list = intent.getParcelableArrayListExtra<android.net.Uri>(EXTRA_URIS) ?: arrayListOf()
                val index = intent.getIntExtra(EXTRA_INDEX, 0)
                if (list.isNotEmpty()) {
                    val items = list.map { MediaItem.fromUri(it) }
                    player.setMediaItems(items, index, 0); player.prepare(); player.play()
                }
            }
            ACTION_PLAY -> player.play()
            ACTION_PAUSE -> player.pause()
            ACTION_TOGGLE -> if (player.isPlaying) player.pause() else player.play()
            ACTION_NEXT -> player.seekToNext()
            ACTION_PREV -> player.seekToPrevious()
        }
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null
    override fun onDestroy() { notificationManager?.setPlayer(null); mediaSession?.release(); player.release(); super.onDestroy() }
}