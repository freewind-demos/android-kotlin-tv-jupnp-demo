package com.freewind.jupnpdemo.domain.store

import com.freewind.jupnpdemo.domain.model.PlaybackStatus
import com.freewind.jupnpdemo.domain.model.RendererState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class RendererStore {
    private val mutableState = MutableStateFlow(RendererState())
    val state: StateFlow<RendererState> = mutableState.asStateFlow()

    fun setIncomingMedia(uri: String, metaData: String?) {
        mutableState.update {
            it.copy(
                currentUri = uri,
                currentMetaData = metaData,
                lastEvent = "SetAVTransportURI",
                playbackStatus = PlaybackStatus.BUFFERING,
                lastError = null,
            )
        }
    }

    fun setPlaybackStatus(status: PlaybackStatus) {
        mutableState.update { it.copy(playbackStatus = status) }
    }

    fun setLastEvent(event: String) {
        mutableState.update { it.copy(lastEvent = event) }
    }

    fun setPosition(positionMs: Long, durationMs: Long) {
        mutableState.update { it.copy(positionMs = positionMs, durationMs = durationMs) }
    }

    fun setVolume(volumePercent: Int) {
        mutableState.update { it.copy(volumePercent = volumePercent.coerceIn(0, 100)) }
    }

    fun setMuted(isMuted: Boolean) {
        mutableState.update { it.copy(isMuted = isMuted) }
    }

    fun setError(message: String) {
        mutableState.update {
            it.copy(
                playbackStatus = PlaybackStatus.ERROR,
                lastError = message,
                lastEvent = "PlayerError",
            )
        }
    }
}
