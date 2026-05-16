package com.freewind.jupnpdemo.infra.system.upnp

import org.jupnp.support.connectionmanager.ConnectionManagerService
import org.jupnp.support.model.ProtocolInfo
import org.jupnp.support.model.ProtocolInfos
import org.jupnp.util.MimeType

class DemoConnectionManagerService : ConnectionManagerService(
    ProtocolInfos(),
    ProtocolInfos(
        ProtocolInfo(MimeType("video", "*")),
        ProtocolInfo(MimeType("audio", "*")),
        ProtocolInfo(MimeType("image", "*")),
        ProtocolInfo("http-get:*:*:*"),
    ),
)
