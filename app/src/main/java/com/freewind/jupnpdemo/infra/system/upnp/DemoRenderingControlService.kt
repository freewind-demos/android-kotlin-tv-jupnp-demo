package com.freewind.jupnpdemo.infra.system.upnp

import org.jupnp.model.types.UnsignedIntegerFourBytes
import org.jupnp.model.types.UnsignedIntegerTwoBytes
import org.jupnp.support.renderingcontrol.AbstractAudioRenderingControl
import org.jupnp.support.model.Channel

class DemoRenderingControlService : AbstractAudioRenderingControl() {
    private var volume = UnsignedIntegerTwoBytes(50)
    private var muted = false

    override fun getMute(
        instanceId: UnsignedIntegerFourBytes,
        channelName: String,
    ): Boolean = muted

    override fun setMute(
        instanceId: UnsignedIntegerFourBytes,
        channelName: String,
        desiredMute: Boolean,
    ) {
        muted = desiredMute
        UpnpRuntime.handler.onSetMuted(desiredMute)
    }

    override fun getVolume(
        instanceId: UnsignedIntegerFourBytes,
        channelName: String,
    ): UnsignedIntegerTwoBytes = volume

    override fun setVolume(
        instanceId: UnsignedIntegerFourBytes,
        channelName: String,
        desiredVolume: UnsignedIntegerTwoBytes,
    ) {
        volume = desiredVolume
        UpnpRuntime.handler.onSetVolume(desiredVolume.value.toInt())
    }

    override fun getCurrentInstanceIds(): Array<UnsignedIntegerFourBytes> =
        arrayOf(UnsignedIntegerFourBytes(0))

    override fun getCurrentChannels(): Array<Channel> = arrayOf(Channel.Master)
}
