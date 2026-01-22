package com.example.lokalmusic.data

import com.google.gson.annotations.SerializedName

data class Song(
    val id: String,
    val name: String,
    val duration: Int,
    val image: List<Image>?,
    val downloadUrl: List<DownloadUrl>?,
    val artists: Artists?  // Changed from primaryArtists
)

data class Artists(
    val primary: List<Artist>?  // This matches the API structure
)

data class Artist(
    val id: String,
    val name: String,
    val role: String,
    val image: List<Image>?
)

data class Image(
    val quality: String,
    val url: String
)

data class DownloadUrl(
    val quality: String,
    val url: String
)