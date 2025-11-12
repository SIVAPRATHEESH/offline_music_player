package com.example.offlinemusicplayer.ui.screens

import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.offlinemusicplayer.viewmodel.MainViewModel

@Composable
fun PlaylistDetailScreen(
    vm: MainViewModel,
    playlistId: Long,
    playlistName: String,
    onPlayAll: () -> Unit,
    context: Context
) {
    val songIds by vm.songIdsForPlaylist(playlistId).collectAsState(initial = emptyList())
    val songs by vm.songs.collectAsState()
    val inPlaylist = songs.filter { songIds.contains(it.id) }

    var addDialog by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(playlistName, style = MaterialTheme.typography.titleLarge)
            Row {
                Button(onClick = { onPlayAll() }) { Text("Play All") }
                Spacer(Modifier.width(8.dp))
                Button(onClick = { addDialog = true }) { Text("Add Songs") }
            }
        }
        if (inPlaylist.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) { Text("No songs in this playlist yet.") }
        } else {
            LazyColumn(Modifier.fillMaxSize()) {
                items(inPlaylist) { song ->
                    ListItem(
                        headlineContent = { Text(song.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        supportingContent = { Text(song.artist, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        trailingContent = { TextButton(onClick = { vm.removeSongFromPlaylist(playlistId, song.id) }) { Text("Remove") } },
                        modifier = Modifier.clickable {
                            val uris = inPlaylist.map { it.contentUri }
                            val titles = inPlaylist.map { it.title }
                            val index = inPlaylist.indexOf(song)
                            vm.playUris(context, uris, titles, index)
                        }.padding(horizontal = 8.dp)
                    )
                    Divider()
                }
            }
        }
    }

    if (addDialog) {
        val remaining = songs.filterNot { songIds.contains(it.id) }
        var selection by remember { mutableStateOf(setOf<Long>()) }
        AlertDialog(
            onDismissRequest = { addDialog = false },
            confirmButton = {
                TextButton(onClick = {
                    selection.forEach { id -> vm.addSongToPlaylist(playlistId, id) }
                    addDialog = false
                }) { Text("Add") }
            },
            dismissButton = { TextButton(onClick = { addDialog = false }) { Text("Cancel") } },
            title = { Text("Add songs") },
            text = {
                LazyColumn(Modifier.height(300.dp)) {
                    items(remaining) { song ->
                        val checked = selection.contains(song.id)
                        ListItem(
                            headlineContent = { Text(song.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            supportingContent = { Text(song.artist, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            trailingContent = {
                                Checkbox(checked = checked, onCheckedChange = {
                                    selection = if (checked) selection - song.id else selection + song.id
                                })
                            },
                            modifier = Modifier.clickable {
                                selection = if (checked) selection - song.id else selection + song.id
                            }.padding(vertical = 4.dp)
                        )
                    }
                }
            }
        )
    }
}