package com.aetherisland.app.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.aetherisland.app.data.datastore.SettingsDataStore
import com.aetherisland.app.domain.repository.IslandRepository
import com.aetherisland.app.receiver.SystemEventReceiver
import com.aetherisland.app.ui.overlay.OverlayWindowManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class IslandAccessibilityService : AccessibilityService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var lifecycleOwner: ServiceLifecycleOwner
    private var overlayManager: OverlayWindowManager? = null
    private var dynamicReceiver: SystemEventReceiver? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this

        lifecycleOwner = ServiceLifecycleOwner().apply {
            onCreate()
            onStart()
        }

        overlayManager = OverlayWindowManager(this, lifecycleOwner).also {
            it.attach()
        }

        dynamicReceiver = SystemEventReceiver.registerDynamic(this)

        serviceScope.launch {
            SettingsDataStore(applicationContext).configFlow.collect { config ->
                IslandRepository.updateConfig(config)
            }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
    }

    override fun onInterrupt() {
    }

    override fun onUnbind(intent: Intent?): Boolean {
        teardown()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        teardown()
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun teardown() {
        overlayManager?.detach()
        overlayManager = null
        dynamicReceiver?.let {
            try {
                unregisterReceiver(it)
            } catch (_: Exception) {
            }
        }
        dynamicReceiver = null
        if (::lifecycleOwner.isInitialized) {
            lifecycleOwner.onStop()
            lifecycleOwner.onDestroy()
        }
        if (instance === this) {
            instance = null
        }
    }

    companion object {
        @Volatile
        private var instance: IslandAccessibilityService? = null

        fun isRunning(): Boolean = instance != null
    }
}
