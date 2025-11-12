package com.example.offlinemusicplayer.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.offlinemusicplayer.data.Playlist
import com.example.offlinemusicplayer.viewmodel.MainViewModel

@Composable
fun PlaylistsScreen(vm: MainViewModel, onOpen: (Playlist) -> Unit) {
    val playlists by vm.playlists.collectAsState(initial = emptyList())
    var showCreate by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Playlists", style = MaterialTheme.typography.titleLarge)
            Button(onClick = { showCreate = true }) { Text("New") }
        }
        if (playlists.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) { Text("No playlists. Create one!") }
        } else {
            LazyColumn(Modifier.fillMaxSize()) {
                items(playlists) { p ->
                    ListItem(
                        headlineContent = { Text(p.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        supportingContent = { Text("ID: ${p.playlistId}") },
                        trailingContent = {
                            Row {
                                TextButton(onClick = { onOpen(p) }) { Text("Open") }
                                TextButton(onClick = { vm.deletePlaylist(p) }) { Text("Delete") }
                            }
                        },
                        modifier = Modifier.clickable { onOpen(p) }.padding(horizontal = 8.dp)
                    )
                    Divider()
                }
            }
        }
    }

    if (showCreate) {
        AlertDialog(
            onDismissRequest = { showCreate = false },
            confirmButton = { TextButton(onClick = { if (newName.isNotBlank()) { vm.createPlaylist(newName); showCreate = false; newName = "" } }) { Text("Create") } },
            dismissButton = { TextButton(onClick = { showCreate = false }) { Text("Cancel") } },
            title = { Text("Create playlist") },
            text = { OutlinedTextField(value = newName, onValueChange = { newName = it }, singleLine = true, label = { Text("Name") }) }
        )
    }
}