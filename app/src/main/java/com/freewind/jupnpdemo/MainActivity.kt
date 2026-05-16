package com.freewind.jupnpdemo

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.net.Uri
import android.os.Bundle
import android.os.IBinder
import androidx.activity.ComponentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.core.content.IntentCompat
import com.freewind.jupnpdemo.databinding.ActivityMainBinding
import com.freewind.jupnpdemo.domain.model.PlaybackStatus
import com.freewind.jupnpdemo.domain.model.RendererState
import com.freewind.jupnpdemo.infra.system.player.PlayerSystemApi
import com.freewind.jupnpdemo.infra.system.upnp.DemoUpnpService
import com.freewind.jupnpdemo.infra.system.upnp.UpnpRuntime
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var playerSystemApi: PlayerSystemApi
    private var isBound = false

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) = Unit
        override fun onServiceDisconnected(name: ComponentName?) = Unit
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        playerSystemApi = PlayerSystemApi(this)
        UpnpRuntime.init(playerSystemApi)
        binding.playerView.player = playerSystemApi.player

        startAndBindUpnpService()
        collectState()
        handleIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    override fun onDestroy() {
        if (isBound) {
            unbindService(serviceConnection)
            isBound = false
        }
        playerSystemApi.release()
        super.onDestroy()
    }

    private fun startAndBindUpnpService() {
        val intent = Intent(this, DemoUpnpService::class.java)
        startService(intent)
        bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
        isBound = true
    }

    private fun collectState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                UpnpRuntime.store.state.collect(::render)
            }
        }
    }

    private fun render(state: RendererState) {
        binding.deviceNameText.text = "Device: ${state.deviceName}"
        binding.statusText.text = buildString {
            append("Status: ")
            append(state.playbackStatus.name)
            append("  Pos: ")
            append(formatMs(state.positionMs))
            append(" / ")
            append(formatMs(state.durationMs))
            append("  Vol: ")
            append(state.volumePercent)
            append("%")
            if (state.isMuted) append(" muted")
            state.lastError?.let {
                append("  Err: ")
                append(it)
            }
        }
        binding.eventText.text = "Event: ${state.lastEvent}"
        binding.uriText.text = "URI: ${state.currentUri ?: "-"}"
        binding.metaText.text = "Meta: ${state.currentMetaData ?: "-"}"
    }

    private fun handleIntent(intent: Intent?) {
        val dataUri = when (intent?.action) {
            Intent.ACTION_VIEW -> intent.dataString
            Intent.ACTION_SEND -> intent.getStringExtra(Intent.EXTRA_TEXT)
                ?: IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri::class.java)?.toString()
            else -> null
        }
        dataUri?.takeIf { it.isNotBlank() }?.let {
            UpnpRuntime.handler.onIncomingMedia(it, "shared-from-intent")
        }
    }

    private fun formatMs(ms: Long): String {
        val totalSeconds = ms / 1000
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        return "%02d:%02d:%02d".format(hours, minutes, seconds)
    }
}
