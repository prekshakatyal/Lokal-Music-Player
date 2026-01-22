package com.example.lokalmusic.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.lokalmusic.data.Song
import com.example.lokalmusic.network.RetrofitClient
import com.example.lokalmusic.player.MusicPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import android.content.Context


class MusicViewModel(application: Application) : AndroidViewModel(application) {

    // -------------------- SONGS --------------------

    private val _songs = MutableStateFlow<List<Song>>(emptyList())
    val songs = _songs.asStateFlow()

    // -------------------- PLAYER --------------------

    private val _currentSong = MutableStateFlow<Song?>(null)
    val currentSong = _currentSong.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying = _isPlaying.asStateFlow()

    private val _currentIndex = MutableStateFlow(-1)
    val currentIndex = _currentIndex.asStateFlow()

    private val _queue = MutableStateFlow<List<Song>>(emptyList())
    val queue = _queue.asStateFlow()

    private val _position = MutableStateFlow(0L)
    val position = _position.asStateFlow()

    private val _duration = MutableStateFlow(0L)
    val duration = _duration.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _playlist = MutableStateFlow<List<Song>>(emptyList())
    val playlist = _playlist.asStateFlow()


    fun onSearch(query: String) {
        _searchQuery.value = query

        if (query.isBlank()) {
            fetchSongs()
            return
        }

        viewModelScope.launch {
            try {
                val response = RetrofitClient.api.searchSongs(query)
                _songs.value = response.data.results
            } catch (e: Exception) {
                _songs.value = emptyList()
            }
        }
    }



    private val prefs = application.getSharedPreferences("player_prefs", Context.MODE_PRIVATE)


    // -------------------- ARTISTS (🔥 FIXED) --------------------

    val artists = songs
        .map { list ->
            list
                .flatMap { it.artists?.primary ?: emptyList() }  // Changed
                .map { it.name }
                .distinct()
                .sorted()
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )
    // -------------------- INIT --------------------

    init {
        MusicPlayer.init(application) {
            playNext()
        }

        fetchSongs()
        viewModelScope.launch {
            while (true) {
                _position.value = MusicPlayer.getPosition()
                _duration.value = MusicPlayer.getDuration()
                kotlinx.coroutines.delay(500)
            }
        }

    }

    private fun fetchSongs() {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.api.searchSongs("arijit")
                _songs.value = response.data.results
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }



    // -------------------- PLAYBACK --------------------

    fun playSong(song: Song, source: List<Song> = songs.value) {
        _playlist.value = source
        _currentIndex.value = source.indexOf(song)
        _currentSong.value = song
        _isPlaying.value = true

        val url = song.downloadUrl?.lastOrNull()?.url ?: return
        MusicPlayer.play(url)
    }



    fun pause() {
        _isPlaying.value = false
        MusicPlayer.pause()
    }

    fun resume() {
        _isPlaying.value = true
        MusicPlayer.resume()
    }
    fun playNext() {
        // If user queued something, play that first
        if (_queue.value.isNotEmpty()) {
            val next = _queue.value.first()
            _queue.value = _queue.value.drop(1)
            playSong(next, _playlist.value)
            return
        }

        // Otherwise continue playlist
        val nextIndex = _currentIndex.value + 1
        if (nextIndex >= _playlist.value.size) return
        playSong(_playlist.value[nextIndex], _playlist.value)
    }

    fun playNextInQueue(song: Song) {
        val current = _currentIndex.value

        // If nothing is playing yet, just start playing it
        if (current == -1) {
            playSong(song)
            return
        }

        val newQueue = _queue.value.toMutableList()

        // Prevent duplicates
        newQueue.removeAll { it.id == song.id }

        // Insert right after current song
        newQueue.add(current + 1, song)

        _queue.value = newQueue
        saveQueue()
    }

    fun playPrevious() {
        val prev = _currentIndex.value - 1
        if (prev < 0) return
        playSong(_playlist.value[prev], _playlist.value)
    }

    fun addToQueue(song: Song) {
        _queue.value = _queue.value.toMutableList().apply { add(song) }
    }

    private fun saveQueue() {
        val ids = _queue.value.joinToString(",") { it.id }
        prefs.edit().putString("queue_ids", ids).apply()
    }

    private fun restoreQueue() {
        val ids = prefs.getString("queue_ids", null) ?: return
        val list = ids.split(",")
        _queue.value = _songs.value.filter { it.id in list }
    }

    fun seekTo(pos: Long) {
        MusicPlayer.seekTo(pos)
    }

}
