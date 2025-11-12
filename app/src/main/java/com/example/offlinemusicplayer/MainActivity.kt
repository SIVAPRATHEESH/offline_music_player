package com.example.offlinemusicplayer
import androidx.compose.material3.ExperimentalMaterial3Api

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistPlay
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.offlinemusicplayer.ui.components.MiniPlayer
import com.example.offlinemusicplayer.ui.screens.PlaylistDetailScreen
import com.example.offlinemusicplayer.ui.screens.PlaylistsScreen
import com.example.offlinemusicplayer.ui.screens.SongsScreen
import com.example.offlinemusicplayer.ui.theme.AppTheme
import com.example.offlinemusicplayer.viewmodel.MainViewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.PermissionStatus
import com.google.accompanist.permissions.rememberPermissionState

@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {
    private val vm: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            AppTheme {
                val ctx = LocalContext.current
                val perm =
                    if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_AUDIO
                    else Manifest.permission.READ_EXTERNAL_STORAGE
                val permissionState = rememberPermissionState(perm)

                LaunchedEffect(permissionState.status) {
                    if (permissionState.status !is PermissionStatus.Granted) {
                        permissionState.launchPermissionRequest()
                    }
                }

                val nav = rememberNavController()
                val backStackEntry by nav.currentBackStackEntryAsState()
                val route = backStackEntry?.destination?.route ?: "songs"

                Scaffold(
                    topBar = { TopAppBar(title = { Text("Offline Music Player") }) },
                    bottomBar = {
                        NavigationBar {
                            NavigationBarItem(
                                selected = route.startsWith("songs"),
                                onClick = {
                                    nav.navigate("songs") {
                                        launchSingleTop = true
                                        popUpTo("songs") { inclusive = false }
                                    }
                                },
                                label = { Text("Songs") },
                                icon = { Icon(Icons.Filled.LibraryMusic, contentDescription = null) }
                            )
                            NavigationBarItem(
                                selected = route.startsWith("playlists") || route.startsWith("playlist/"),
                                onClick = {
                                    nav.navigate("playlists") {
                                        launchSingleTop = true
                                        popUpTo("songs") { inclusive = false }
                                    }
                                },
                                label = { Text("Playlists") },
                                icon = { Icon(Icons.AutoMirrored.Filled.PlaylistPlay, contentDescription = null) }
                            )
                        }
                    }
                ) { padding ->
                    Column(Modifier.padding(padding)) {
                        NavHost(
                            navController = nav,
                            startDestination = "songs",
                            modifier = Modifier.weight(1f, fill = true)
                        ) {
                            composable("songs") {
                                SongsScreen(
                                    vm = vm,
                                    onPlay = { index -> vm.playAll(ctx, index) },
                                    onShare = { uri -> shareSong(uri) },
                                    onAddToPlaylist = { songId ->
                                        nav.navigate("playlists?addSongId=$songId")
                                    }
                                )
                            }
                            composable(
                                route = "playlists?addSongId={addSongId}",
                                arguments = listOf(
                                    navArgument("addSongId") {
                                        type = NavType.LongType
                                        defaultValue = -1L
                                    }
                                )
                            ) { entry ->
                                val addSongId = entry.arguments?.getLong("addSongId") ?: -1L
                                PlaylistsScreen(vm = vm, onOpen = { p ->
                                    if (addSongId != -1L) {
                                        vm.addSongToPlaylist(p.playlistId, addSongId)
                                        nav.navigate("playlists") {
                                            launchSingleTop = true
                                            popUpTo("playlists") { inclusive = true }
                                        }
                                    } else {
                                        nav.navigate("playlist/${p.playlistId}/${p.name}")
                                    }
                                })
                            }
                            composable(
                                "playlist/{id}/{name}",
                                arguments = listOf(
                                    navArgument("id") { type = NavType.LongType },
                                    navArgument("name") { type = NavType.StringType }
                                )
                            ) { entry ->
                                val id = entry.arguments?.getLong("id") ?: 0L
                                val name = entry.arguments?.getString("name") ?: ""
                                PlaylistDetailScreen(
                                    vm = vm,
                                    playlistId = id,
                                    playlistName = name,
                                    onPlayAll = { /* tap item to play */ },
                                    context = ctx
                                )
                            }
                        }
                        MiniPlayer(vm = vm, context = ctx, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }

    private fun shareSong(uri: Uri) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "audio/*"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(intent, "Share audio"))
    }
}
