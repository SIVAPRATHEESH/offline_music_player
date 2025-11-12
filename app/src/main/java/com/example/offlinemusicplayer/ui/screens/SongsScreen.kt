package com.example.offlinemusicplayer.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.offlinemusicplayer.viewmodel.MainViewModel

@Composable
fun SongsScreen(vm: MainViewModel, onPlay: (Int) -> Unit, onShare: (android.net.Uri) -> Unit, onAddToPlaylist: (Long) -> Unit) {
    val songs by vm.songs.collectAsState()
    Column(Modifier.fillMaxSize()) {
        if (songs.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) { Text("No local songs found") }
        } else {
            LazyColumn(Modifier.fillMaxSize()) {
                itemsIndexed(songs) { index, song ->
                    ListItem(
                        headlineContent = { Text(song.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        supportingContent = { Text(song.artist, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        trailingContent = {
                            Row {
                                TextButton(onClick = { onShare(song.contentUri) }) { Text("Share") }
                                TextButton(onClick = { onAddToPlaylist(song.id) }) { Text("Add") }
                                TextButton(onClick = { onPlay(index) }) { Text("Play") }
                            }
                        },
                        modifier = Modifier.clickable { onPlay(index) }.padding(horizontal = 8.dp)
                    )
                    Divider()
                }
            }
        }
    }
}