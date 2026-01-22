package com.example.lokalmusic.ui.artists

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import androidx.compose.ui.Alignment
import com.example.lokalmusic.viewmodel.MusicViewModel
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip


@Composable
fun ArtistDetailsScreen(
    viewModel: MusicViewModel,
    artist: String,
    onBack: () -> Unit
) {
    val songs by viewModel.songs.collectAsState()

    val artistSongs = songs.filter {
        it.artists?.primary?.any { a -> a.name == artist } == true
    }

    // Extract artist image from first song
    val artistImage = artistSongs
        .firstOrNull()
        ?.artists
        ?.primary
        ?.firstOrNull()
        ?.image
        ?.lastOrNull()
        ?.url

    Column(modifier = Modifier.fillMaxSize()) {

        // Back
        Text(
            text = "← Back",
            modifier = Modifier
                .clickable { onBack() }
                .padding(16.dp)
        )

        // Artist Image
        if (artistImage != null) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = artistImage,
                    contentDescription = null,
                    modifier = Modifier
                        .size(160.dp)
                        .clip(RoundedCornerShape(20.dp))
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        // Artist name
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = artist,
                style = MaterialTheme.typography.headlineMedium
            )
        }

        Spacer(Modifier.height(16.dp))

        // SONG LIST
        LazyColumn {
            items(artistSongs) { song ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.playSong(song) }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    AsyncImage(
                        model = song.image?.lastOrNull()?.url,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp)
                    )

                    Spacer(Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(song.name)
                        Text(
                            song.artists?.primary?.joinToString(", ") { it.name } ?: "",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                }
            }
        }
    }

}
