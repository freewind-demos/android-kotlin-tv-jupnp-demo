package com.freewind.jupnpdemo.infra.system.upnp

import com.freewind.jupnpdemo.domain.handler.RendererHandler
import com.freewind.jupnpdemo.domain.store.RendererStore
import com.freewind.jupnpdemo.infra.system.player.PlayerSystemApi

object UpnpRuntime {
    lateinit var store: RendererStore
        private set

    lateinit var handler: RendererHandler
        private set

    lateinit var playerSystemApi: PlayerSystemApi
        private set

    fun init(playerSystemApi: PlayerSystemApi) {
        if (::store.isInitialized) return
        this.playerSystemApi = playerSystemApi
        store = RendererStore()
        handler = RendererHandler(store, playerSystemApi)
    }
}
