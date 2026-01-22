package com.example.lokalmusic.network

import com.example.lokalmusic.data.Song

data class SearchResponse(
    val data: SearchData
)

data class SearchData(
    val results: List<Song>
)

data class SongResponse(
    val data: List<Song>
)
