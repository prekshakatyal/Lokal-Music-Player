package com.example.lokalmusic

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lokalmusic.ui.artists.ArtistDetailsScreen
import com.example.lokalmusic.ui.artists.ArtistsScreen
import com.example.lokalmusic.ui.home.HomeScreen
import com.example.lokalmusic.ui.navigation.BottomNavBar
import com.example.lokalmusic.ui.player.MiniPlayer
import com.example.lokalmusic.ui.player.PlayerScreen
import com.example.lokalmusic.ui.theme.LokalMusicTheme
import com.example.lokalmusic.viewmodel.MusicViewModel


class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            LokalMusicTheme {
                val musicViewModel: MusicViewModel = viewModel()

                var currentTab by remember { mutableStateOf("home") }
                var selectedArtist by remember { mutableStateOf<String?>(null) }
                var showPlayer by remember { mutableStateOf(false) }

                val currentSong by musicViewModel.currentSong.collectAsState()

                Column(modifier = Modifier.fillMaxSize()) {

                    // MAIN CONTENT
                    Box(modifier = Modifier.weight(1f)) {

                        if (showPlayer && currentSong != null) {
                            // Full screen player
                            PlayerScreen(
                                viewModel = musicViewModel,
                                onBack = { showPlayer = false }
                            )
                        } else {
                            when (currentTab) {
                                "home" -> HomeScreen(
                                    viewModel = musicViewModel,
                                    onSongClick = {
                                        musicViewModel.playSong(it)
                                        // IMPORTANT: do NOT open full player here
                                    }
                                )

                                "artists" -> {
                                    if (selectedArtist == null) {
                                        ArtistsScreen(
                                            viewModel = musicViewModel,
                                            onArtistClick = { selectedArtist = it }
                                        )
                                    } else {
                                        ArtistDetailsScreen(
                                            viewModel = musicViewModel,
                                            artist = selectedArtist!!,
                                            onBack = { selectedArtist = null }
                                        )
                                    }
                                }

                                "albums" -> Text("Albums coming soon")
                                "settings" -> Text("Settings coming soon")
                            }
                        }
                    }

                    // MINI PLAYER
                    if (!showPlayer && currentSong != null) {
                        MiniPlayer(
                            viewModel = musicViewModel,
                            onExpand = { showPlayer = true }
                        )
                    }

                    BottomNavBar(
                        currentTab = currentTab,
                        onTabSelected = { currentTab = it }
                    )
                }
            }
        }
    }
}
