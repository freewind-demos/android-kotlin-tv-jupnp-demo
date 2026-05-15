package com.freewind.jupnpdemo.infra.system.player

interface PlayerEventListener {
    fun onPlaybackChanged(isPlaying: Boolean)
    fun onBuffering()
    fun onReady(durationMs: Long)
    fun onProgress(positionMs: Long, durationMs: Long)
    fun onEnded()
    fun onError(message: String)
}
