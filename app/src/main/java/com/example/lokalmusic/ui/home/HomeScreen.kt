package com.example.lokalmusic.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.lokalmusic.data.Song
import com.example.lokalmusic.viewmodel.MusicViewModel
import androidx.compose.material.icons.filled.MoreVert


@Composable
fun HomeScreen(
    viewModel: MusicViewModel,
    onSongClick: (Song) -> Unit
) {
    val songs by viewModel.songs.collectAsState()
    val query by viewModel.searchQuery.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {

        // Search bar (Figma-style)
        OutlinedTextField(
            value = query,
            onValueChange = { viewModel.onSearch(it) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            placeholder = { Text("Search songs, artists...") },
            singleLine = true
        )

        // Empty state
        if (songs.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("No results found")
            }
        } else {
            LazyColumn {
                items(songs) { song ->
                    SongRow(
                        song = song,
                        onClick = { onSongClick(song) },
                        onPlayNext = { viewModel.playNextInQueue(song) },
                        onAddToQueue = { viewModel.addToQueue(song) }
                    )

                }
            }
        }
    }
}

@Composable
fun SongRow(
    song: Song,
    onClick: () -> Unit,
    onPlayNext: () -> Unit,
    onAddToQueue: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        AsyncImage(
            model = song.image?.lastOrNull()?.url,
            contentDescription = null,
            modifier = Modifier.size(56.dp)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .clickable { onClick() }
        ) {
            Text(song.name, style = MaterialTheme.typography.bodyLarge)
            Text(
                song.artists?.primary?.joinToString(", ") { it.name } ?: "",
                style = MaterialTheme.typography.bodySmall
            )
        }

        var showMenu by remember { mutableStateOf(false) }

        IconButton(onClick = { showMenu = true }) {
            Icon(Icons.Default.MoreVert, contentDescription = "More")
        }

        DropdownMenu(
            expanded = showMenu,
            onDismissRequest = { showMenu = false }
        ) {

            DropdownMenuItem(
                text = { Text("Play Next") },
                onClick = {
                    onPlayNext()
                    showMenu = false
                }
            )
            DropdownMenuItem(
                text = { Text("Add to Queue") },
                onClick = {
                    onAddToQueue()
                    showMenu = false
                }
            )

            DropdownMenuItem(
                text = { Text("Go to Artist") },
                onClick = {
                    // we already navigate via Artists tab
                    showMenu = false
                }
            )

            DropdownMenuItem(
                text = { Text("Share") },
                onClick = {
                    showMenu = false
                }
            )
        }

    }
}
