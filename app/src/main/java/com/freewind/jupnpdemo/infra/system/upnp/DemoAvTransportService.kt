package com.freewind.jupnpdemo.infra.system.upnp

import java.net.URI
import org.jupnp.model.types.UnsignedIntegerFourBytes
import org.jupnp.support.avtransport.impl.AVTransportService
import org.jupnp.support.avtransport.impl.AVTransportStateMachine
import org.jupnp.support.avtransport.impl.state.AbstractState
import org.jupnp.support.avtransport.impl.state.NoMediaPresent
import org.jupnp.support.avtransport.impl.state.PausedPlay
import org.jupnp.support.avtransport.impl.state.Playing
import org.jupnp.support.avtransport.impl.state.Stopped
import org.jupnp.support.lastchange.LastChange
import org.jupnp.support.model.AVTransport
import org.jupnp.support.model.MediaInfo
import org.jupnp.support.model.PositionInfo
import org.jupnp.support.model.SeekMode
import org.jupnp.support.model.StorageMedium
import org.jupnp.util.statemachine.States

class DemoAvTransportService : AVTransportService<DemoAvTransport>(
    DemoAvTransportStateMachine::class.java,
    DemoNoMediaPresent::class.java,
    DemoAvTransport::class.java,
)

class DemoAvTransport(
    instanceId: UnsignedIntegerFourBytes,
    lastChange: LastChange,
) : AVTransport(
    instanceId,
    lastChange,
    arrayOf(StorageMedium.NETWORK),
) {
    @Volatile
    var currentUri: URI? = null

    @Volatile
    var currentMetaData: String? = null
}

class DemoNoMediaPresent(transport: DemoAvTransport) : NoMediaPresent<DemoAvTransport>(transport) {
    override fun setTransportURI(uri: URI, metaData: String): Class<out AbstractState<*>> {
        updateTransport(uri, metaData)
        return DemoStopped::class.java
    }
}

class DemoStopped(transport: DemoAvTransport) : Stopped<DemoAvTransport>(transport) {
    override fun setTransportURI(uri: URI, metaData: String): Class<out AbstractState<*>> {
        updateTransport(uri, metaData)
        return DemoStopped::class.java
    }

    override fun stop(): Class<out AbstractState<*>> = DemoStopped::class.java

    override fun play(speed: String): Class<out AbstractState<*>> {
        UpnpRuntime.handler.onPlay()
        return DemoPlaying::class.java
    }

    override fun next(): Class<out AbstractState<*>> = DemoStopped::class.java

    override fun previous(): Class<out AbstractState<*>> = DemoStopped::class.java

    override fun seek(unit: SeekMode, target: String): Class<out AbstractState<*>> {
        if (unit == SeekMode.REL_TIME || unit == SeekMode.ABS_TIME) {
            UpnpRuntime.handler.onSeek(parseTimeToMs(target))
        }
        return DemoStopped::class.java
    }
}

class DemoPlaying(transport: DemoAvTransport) : Playing<DemoAvTransport>(transport) {
    override fun setTransportURI(uri: URI, metaData: String): Class<out AbstractState<*>> {
        updateTransport(uri, metaData)
        return DemoPlaying::class.java
    }

    override fun stop(): Class<out AbstractState<*>> {
        UpnpRuntime.handler.onStop()
        return DemoStopped::class.java
    }

    override fun play(speed: String): Class<out AbstractState<*>> = DemoPlaying::class.java

    override fun pause(): Class<out AbstractState<*>> {
        UpnpRuntime.handler.onPause()
        return DemoPaused::class.java
    }

    override fun next(): Class<out AbstractState<*>> = DemoPlaying::class.java

    override fun previous(): Class<out AbstractState<*>> = DemoPlaying::class.java

    override fun seek(unit: SeekMode, target: String): Class<out AbstractState<*>> {
        if (unit == SeekMode.REL_TIME || unit == SeekMode.ABS_TIME) {
            UpnpRuntime.handler.onSeek(parseTimeToMs(target))
        }
        return DemoPlaying::class.java
    }
}

class DemoPaused(transport: DemoAvTransport) : PausedPlay<DemoAvTransport>(transport) {
    override fun setTransportURI(uri: URI, metaData: String): Class<out AbstractState<*>> {
        updateTransport(uri, metaData)
        return DemoPaused::class.java
    }

    override fun stop(): Class<out AbstractState<*>> {
        UpnpRuntime.handler.onStop()
        return DemoStopped::class.java
    }

    override fun play(speed: String): Class<out AbstractState<*>> {
        UpnpRuntime.handler.onPlay()
        return DemoPlaying::class.java
    }
}

@States(
    value = [
        DemoNoMediaPresent::class,
        DemoStopped::class,
        DemoPlaying::class,
        DemoPaused::class,
    ],
)
interface DemoAvTransportStateMachine : AVTransportStateMachine

private fun AbstractState<*>.updateTransport(uri: URI, metaData: String) {
    val transport = getTransport() as DemoAvTransport
    transport.currentUri = uri
    transport.currentMetaData = metaData
    transport.setMediaInfo(MediaInfo(uri.toString(), metaData))
    transport.setPositionInfo(PositionInfo(1, metaData, uri.toString()))
    UpnpRuntime.handler.onIncomingMedia(uri.toString(), metaData)
}

private fun parseTimeToMs(value: String): Long {
    val parts = value.split(":")
    if (parts.size != 3) return 0L
    val hours = parts[0].toLongOrNull() ?: 0L
    val minutes = parts[1].toLongOrNull() ?: 0L
    val seconds = parts[2].substringBefore('.').toLongOrNull() ?: 0L
    return ((hours * 3600) + (minutes * 60) + seconds) * 1000L
}
