package com.freewind.jupnpdemo.domain.handler

import com.freewind.jupnpdemo.domain.model.PlaybackStatus
import com.freewind.jupnpdemo.domain.store.RendererStore
import com.freewind.jupnpdemo.infra.system.player.PlayerEventListener
import com.freewind.jupnpdemo.infra.system.player.PlayerSystemApi

class RendererHandler(
    private val store: RendererStore,
    private val playerSystemApi: PlayerSystemApi,
) : PlayerEventListener {

    init {
        playerSystemApi.bindListener(this)
    }

    fun onIncomingMedia(uri: String, metaData: String?) {
        store.setIncomingMedia(uri, metaData)
        playerSystemApi.playUri(uri)
    }

    fun onPlay() {
        store.setLastEvent("Play")
        store.setPlaybackStatus(PlaybackStatus.PLAYING)
        playerSystemApi.play()
    }

    fun onPause() {
        store.setLastEvent("Pause")
        store.setPlaybackStatus(PlaybackStatus.PAUSED)
        playerSystemApi.pause()
    }

    fun onStop() {
        store.setLastEvent("Stop")
        store.setPlaybackStatus(PlaybackStatus.STOPPED)
        playerSystemApi.stop()
    }

    fun onSeek(positionMs: Long) {
        store.setLastEvent("Seek:$positionMs")
        playerSystemApi.seekTo(positionMs)
    }

    fun onSetVolume(percent: Int) {
        store.setLastEvent("SetVolume:$percent")
        store.setVolume(percent)
        playerSystemApi.setVolume(percent)
    }

    fun onSetMuted(isMuted: Boolean) {
        store.setLastEvent("SetMute:$isMuted")
        store.setMuted(isMuted)
        playerSystemApi.setMuted(isMuted)
    }

    override fun onPlaybackChanged(isPlaying: Boolean) {
        store.setPlaybackStatus(if (isPlaying) PlaybackStatus.PLAYING else PlaybackStatus.PAUSED)
    }

    override fun onBuffering() {
        store.setLastEvent("PlayerBuffering")
        store.setPlaybackStatus(PlaybackStatus.BUFFERING)
    }

    override fun onReady(durationMs: Long) {
        store.setLastEvent("PlayerReady")
        store.setPosition(playerSystemApi.getPositionMs(), durationMs)
    }

    override fun onProgress(positionMs: Long, durationMs: Long) {
        store.setPosition(positionMs, durationMs)
    }

    override fun onEnded() {
        store.setLastEvent("PlayerEnded")
        store.setPlaybackStatus(PlaybackStatus.STOPPED)
    }

    override fun onError(message: String) {
        store.setError(message)
    }
}
