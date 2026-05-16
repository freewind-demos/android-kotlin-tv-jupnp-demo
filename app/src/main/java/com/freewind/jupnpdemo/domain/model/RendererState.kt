package com.freewind.jupnpdemo.domain.model

data class RendererState(
    val deviceName: String = "Freewind jUPnP Renderer",
    val currentUri: String? = null,
    val currentMetaData: String? = null,
    val lastEvent: String = "idle",
    val playbackStatus: PlaybackStatus = PlaybackStatus.IDLE,
    val durationMs: Long = 0L,
    val positionMs: Long = 0L,
    val volumePercent: Int = 50,
    val isMuted: Boolean = false,
    val lastError: String? = null,
)
