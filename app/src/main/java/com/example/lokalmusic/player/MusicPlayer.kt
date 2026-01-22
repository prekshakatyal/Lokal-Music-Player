package com.example.lokalmusic.player

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer

object MusicPlayer {

    private var exoPlayer: ExoPlayer? = null
    private var onSongComplete: (() -> Unit)? = null

    fun init(context: Context, onComplete: () -> Unit) {
        onSongComplete = onComplete

        if (exoPlayer == null) {
            exoPlayer = ExoPlayer.Builder(context).build()

            exoPlayer!!.addListener(object : Player.Listener {
                override fun onPlaybackStateChanged(state: Int) {
                    if (state == Player.STATE_ENDED) {
                        onSongComplete?.invoke()
                    }
                }
            })
        }
    }

    fun play(url: String) {
        val mediaItem = MediaItem.fromUri(url)
        exoPlayer?.setMediaItem(mediaItem)
        exoPlayer?.prepare()
        exoPlayer?.play()
    }

    fun pause() {
        exoPlayer?.pause()
    }

    fun resume() {
        exoPlayer?.play()
    }

    fun stop() {
        exoPlayer?.stop()
    }

    fun getPosition(): Long = exoPlayer?.currentPosition ?: 0L
    fun getDuration(): Long = exoPlayer?.duration ?: 0L

    fun seekTo(pos: Long) {
        exoPlayer?.seekTo(pos)
    }
}
