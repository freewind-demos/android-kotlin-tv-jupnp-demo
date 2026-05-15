package com.freewind.jupnpdemo.infra.system.player

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class PlayerSystemApi(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            listener?.onPlaybackChanged(isPlaying)
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            when (playbackState) {
                Player.STATE_BUFFERING -> listener?.onBuffering()
                Player.STATE_READY -> listener?.onReady(player.duration.coerceAtLeast(0L))
                Player.STATE_ENDED -> listener?.onEnded()
            }
        }

        override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
            listener?.onError(error.message ?: "unknown player error")
        }
    }

    val player: ExoPlayer = ExoPlayer.Builder(appContext).build().also {
        it.addListener(playerListener)
    }

    private var progressJob: Job? = null
    private var listener: PlayerEventListener? = null

    fun bindListener(listener: PlayerEventListener) {
        this.listener = listener
        startProgressLoop()
    }

    fun playUri(uri: String) {
        player.setMediaItem(MediaItem.fromUri(uri))
        player.prepare()
        player.playWhenReady = true
    }

    fun play() {
        player.playWhenReady = true
        player.play()
    }

    fun pause() {
        player.pause()
    }

    fun stop() {
        player.stop()
    }

    fun seekTo(positionMs: Long) {
        player.seekTo(positionMs.coerceAtLeast(0L))
    }

    fun getPositionMs(): Long = player.currentPosition.coerceAtLeast(0L)

    fun getDurationMs(): Long = player.duration.takeIf { it > 0 } ?: 0L

    fun setVolume(percent: Int) {
        player.volume = percent.coerceIn(0, 100) / 100f
    }

    fun setMuted(isMuted: Boolean) {
        player.volume = if (isMuted) 0f else player.volume.takeIf { it > 0f } ?: 0.5f
    }

    fun release() {
        progressJob?.cancel()
        player.removeListener(playerListener)
        player.release()
        scope.cancel()
    }

    private fun startProgressLoop() {
        if (progressJob != null) return
        progressJob = scope.launch {
            while (isActive) {
                listener?.onProgress(getPositionMs(), getDurationMs())
                delay(1000)
            }
        }
    }
}
