package com.example.offlinemusicplayer.ui.components

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.offlinemusicplayer.viewmodel.MainViewModel

@Composable
fun MiniPlayer(vm: MainViewModel, context: Context, modifier: Modifier = Modifier) {
    val title by vm.nowPlayingTitle.collectAsState()
    if (title != null) {
        Surface(tonalElevation = 3.dp, modifier = modifier.fillMaxWidth()) {
            Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(title!!, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                Row {
                    TextButton(onClick = { vm.prev(context) }) { Text("Prev") }
                    TextButton(onClick = { vm.togglePlay(context) }) { Text("Play/Pause") }
                    TextButton(onClick = { vm.next(context) }) { Text("Next") }
                }
            }
        }
    }
}