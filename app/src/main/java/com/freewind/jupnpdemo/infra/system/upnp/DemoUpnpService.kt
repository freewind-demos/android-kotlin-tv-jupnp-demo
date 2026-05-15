package com.freewind.jupnpdemo.infra.system.upnp

import android.content.Context
import android.provider.Settings
import java.util.UUID
import org.jupnp.UpnpServiceConfiguration
import org.jupnp.android.AndroidUpnpServiceImpl
import org.jupnp.android.AndroidRouter
import org.jupnp.binding.annotations.AnnotationLocalServiceBinder
import org.jupnp.model.DefaultServiceManager
import org.jupnp.model.ValidationException
import org.jupnp.model.meta.DeviceDetails
import org.jupnp.model.meta.DeviceIdentity
import org.jupnp.model.meta.LocalDevice
import org.jupnp.model.meta.LocalService
import org.jupnp.model.meta.ManufacturerDetails
import org.jupnp.model.meta.ModelDetails
import org.jupnp.model.types.DLNACaps
import org.jupnp.model.types.DLNADoc
import org.jupnp.model.types.UDADeviceType
import org.jupnp.model.types.UDN
import org.jupnp.protocol.ProtocolFactory
import org.jupnp.registry.Registry
import org.jupnp.support.avtransport.lastchange.AVTransportLastChangeParser
import org.jupnp.support.connectionmanager.ConnectionManagerService
import org.jupnp.support.lastchange.LastChangeAwareServiceManager
import org.jupnp.support.renderingcontrol.lastchange.RenderingControlLastChangeParser

class DemoUpnpService : AndroidUpnpServiceImpl() {
    override fun onCreate() {
        super.onCreate()
        upnpService.startup()
        try {
            upnpService.registry.addDevice(createDevice())
        } catch (e: ValidationException) {
            throw IllegalStateException("failed to create local renderer", e)
        }
    }

    override fun onDestroy() {
        kotlin.runCatching { upnpService.registry.removeAllLocalDevices() }
        super.onDestroy()
    }

    override fun createRouter(
        configuration: UpnpServiceConfiguration,
        protocolFactory: ProtocolFactory,
        context: Context,
    ): AndroidRouter = super.createRouter(configuration, protocolFactory, context)

    @Throws(ValidationException::class)
    private fun createDevice(): LocalDevice {
        val binder = AnnotationLocalServiceBinder()
        @Suppress("UNCHECKED_CAST")
        val avTransportService = binder.read(DemoAvTransportService::class.java) as LocalService<DemoAvTransportService>
        avTransportService.manager = object : LastChangeAwareServiceManager<DemoAvTransportService>(
            avTransportService,
            DemoAvTransportService::class.java,
            AVTransportLastChangeParser(),
        ) {}

        @Suppress("UNCHECKED_CAST")
        val renderingControlService =
            binder.read(DemoRenderingControlService::class.java) as LocalService<DemoRenderingControlService>
        renderingControlService.manager = object : LastChangeAwareServiceManager<DemoRenderingControlService>(
            renderingControlService,
            DemoRenderingControlService::class.java,
            RenderingControlLastChangeParser(),
        ) {}

        @Suppress("UNCHECKED_CAST")
        val connectionManagerService =
            binder.read(ConnectionManagerService::class.java) as LocalService<ConnectionManagerService>
        connectionManagerService.manager = DefaultServiceManager(connectionManagerService, ConnectionManagerService::class.java)

        return LocalDevice(
            DeviceIdentity(UDN(deviceUuid())),
            UDADeviceType("MediaRenderer", 1),
            DeviceDetails(
                "Freewind jUPnP Renderer",
                ManufacturerDetails("freewind"),
                ModelDetails("Android Kotlin TV Demo", "Media renderer demo backed by Media3"),
                arrayOf(DLNADoc("DMR", DLNADoc.Version.V1_5)),
                DLNACaps(emptyArray()),
            ),
            arrayOf(avTransportService, renderingControlService, connectionManagerService),
        )
    }

    private fun deviceUuid(): UUID {
        val androidId =
            Settings.Secure.getString(contentResolver, Settings.Secure.ANDROID_ID).orEmpty()
        return UUID.nameUUIDFromBytes("freewind-jupnp-renderer:$androidId".toByteArray())
    }
}
