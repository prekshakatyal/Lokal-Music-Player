package com.example.lokalmusic.ui.player

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import com.example.lokalmusic.viewmodel.MusicViewModel
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import coil.compose.AsyncImage




@Composable
fun MiniPlayer(
    viewModel: MusicViewModel,
    onExpand: () -> Unit
) {
    val song by viewModel.currentSong.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()

    if (song == null) return

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onExpand() }
            .background(MaterialTheme.colorScheme.surface)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    )
    {
        AsyncImage(
            model = song!!.image?.lastOrNull()?.url,
            contentDescription = null,
            modifier = Modifier
                .size(48.dp)
                .clip(MaterialTheme.shapes.medium)
        )

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = song!!.name,
                maxLines = 1,
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = song!!.artists?.primary?.joinToString(", ") { it.name } ?: "",
                maxLines = 1,
                style = MaterialTheme.typography.bodySmall
            )
        }

        IconButton(onClick = { viewModel.playPrevious() }) {
            Icon(Icons.Default.SkipPrevious, null)
        }
        IconButton(onClick = {
            if (isPlaying) viewModel.pause()
            else viewModel.resume()
        }) {
            Icon(
                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        }
        IconButton(onClick = { viewModel.playNext() }) {
            Icon(Icons.Default.SkipNext, null)
        }
    }
}