package com.aetherisland.app.receiver

import android.Manifest
import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.media.AudioManager
import android.os.BatteryManager
import android.os.Build
import android.os.PowerManager
import androidx.core.content.ContextCompat
import com.aetherisland.app.data.datastore.SettingsDataStore
import com.aetherisland.app.domain.model.LiveActivity
import com.aetherisland.app.domain.model.SystemEventType
import com.aetherisland.app.domain.repository.IslandRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.math.abs

class SystemEventReceiver : BroadcastReceiver() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val pendingResult = goAsync()

        scope.launch {
            try {
                val config = SettingsDataStore(context).configFlow.first()
                IslandRepository.updateConfig(config)

                when (action) {
                    Intent.ACTION_BOOT_COMPLETED,
                    Intent.ACTION_LOCKED_BOOT_COMPLETED -> {
                        syncPowerSaveState(context)
                    }

                    Intent.ACTION_SCREEN_OFF -> {
                        IslandRepository.setAnimationsFrozen(true)
                        IslandRepository.setExpanded(false)
                    }

                    Intent.ACTION_SCREEN_ON -> {
                        syncPowerSaveState(context)
                    }

                    PowerManager.ACTION_POWER_SAVE_MODE_CHANGED -> {
                        syncPowerSaveState(context)
                    }

                    Intent.ACTION_POWER_CONNECTED -> {
                        if (config.enableHardwareEvents) {
                            emitChargerPopup(context, connected = true)
                        }
                    }

                    Intent.ACTION_POWER_DISCONNECTED -> {
                        if (config.enableHardwareEvents) {
                            emitChargerPopup(context, connected = false)
                        }
                    }

                    AudioManager.RINGER_MODE_CHANGED_ACTION -> {
                        if (config.enableHardwareEvents) {
                            val mode = intent.getIntExtra(
                                AudioManager.EXTRA_RINGER_MODE,
                                AudioManager.RINGER_MODE_NORMAL
                            )
                            emitRingerPopup(mode)
                        }
                    }

                    BluetoothDevice.ACTION_ACL_CONNECTED -> {
                        if (config.enableHardwareEvents) {
                            val device = extractBluetoothDevice(intent)
                            val deviceName = safeBluetoothName(context, device) ?: "Bluetooth Audio"
                            IslandRepository.upsertActivity(
                                LiveActivity.HardwarePopup(
                                    id = "hw_bt_${System.currentTimeMillis()}",
                                    eventType = SystemEventType.BLUETOOTH_CONNECTED,
                                    title = deviceName,
                                    subtitle = "Connected",
                                    accentColor = 0xFF38BDF8.toInt()
                                )
                            )
                        }
                    }

                    BluetoothDevice.ACTION_ACL_DISCONNECTED -> {
                        if (config.enableHardwareEvents) {
                            val device = extractBluetoothDevice(intent)
                            val deviceName = safeBluetoothName(context, device) ?: "Bluetooth Device"
                            IslandRepository.upsertActivity(
                                LiveActivity.HardwarePopup(
                                    id = "hw_bt_${System.currentTimeMillis()}",
                                    eventType = SystemEventType.BLUETOOTH_DISCONNECTED,
                                    title = deviceName,
                                    subtitle = "Disconnected",
                                    accentColor = 0xFF94A3B8.toInt()
                                )
                            )
                        }
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun syncPowerSaveState(context: Context) {
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val isPowerSave = powerManager?.isPowerSaveMode == true
        val isInteractive = powerManager?.isInteractive != false
        IslandRepository.setAnimationsFrozen(isPowerSave || !isInteractive)
    }

    private fun emitChargerPopup(context: Context, connected: Boolean) {
        val batteryIntent = context.registerReceiver(
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val percent = if (level >= 0 && scale > 0) (level * 100) / scale else null

        val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        val voltageMv = batteryIntent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0) ?: 0
        val currentUa = batteryManager?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW) ?: 0
        val watts = if (voltageMv > 0 && currentUa != 0 && currentUa != Int.MIN_VALUE) {
            val rawWatts = abs((voltageMv / 1000f) * (currentUa / 1_000_000f))
            if (rawWatts in 0.5f..250f) rawWatts else null
        } else {
            null
        }

        val subtitle = buildString {
            if (connected) {
                append(percent?.let { "$it% Charged" } ?: "Charging")
                if (watts != null) {
                    append(" · ${"%.1f".format(watts)}W")
                }
            } else {
                append(percent?.let { "$it% Remaining" } ?: "Unplugged")
            }
        }

        IslandRepository.upsertActivity(
            LiveActivity.HardwarePopup(
                id = "hw_charger",
                eventType = if (connected) {
                    SystemEventType.CHARGING_CONNECTED
                } else {
                    SystemEventType.CHARGING_DISCONNECTED
                },
                title = if (connected) "Charging" else "Charger Removed",
                subtitle = subtitle,
                batteryPercent = percent,
                wattageWatts = watts,
                accentColor = if (connected) 0xFF22C55E.toInt() else 0xFFF59E0B.toInt()
            )
        )
    }

    private fun emitRingerPopup(ringerMode: Int) {
        val (type, title, color) = when (ringerMode) {
            AudioManager.RINGER_MODE_SILENT -> Triple(
                SystemEventType.RINGER_SILENT,
                "Silent",
                0xFFEF4444.toInt()
            )
            AudioManager.RINGER_MODE_VIBRATE -> Triple(
                SystemEventType.RINGER_VIBRATE,
                "Vibrate",
                0xFFF59E0B.toInt()
            )
            else -> Triple(
                SystemEventType.RINGER_NORMAL,
                "Ring",
                0xFF22C55E.toInt()
            )
        }
        IslandRepository.upsertActivity(
            LiveActivity.HardwarePopup(
                id = "hw_ringer",
                eventType = type,
                title = title,
                subtitle = "Ringer Mode",
                accentColor = color
            )
        )
    }

    @Suppress("DEPRECATION")
    private fun extractBluetoothDevice(intent: Intent): BluetoothDevice? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
        } else {
            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
        }
    }

    private fun safeBluetoothName(context: Context, device: BluetoothDevice?): String? {
        if (device == null) return null
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH_CONNECT
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return null
        }
        return try {
            device.name
        } catch (_: SecurityException) {
            null
        }
    }

    companion object {
        fun registerDynamic(context: Context): SystemEventReceiver {
            val receiver = SystemEventReceiver()
            val filter = IntentFilter().apply {
                addAction(Intent.ACTION_SCREEN_OFF)
                addAction(Intent.ACTION_SCREEN_ON)
                addAction(Intent.ACTION_POWER_CONNECTED)
                addAction(Intent.ACTION_POWER_DISCONNECTED)
                addAction(AudioManager.RINGER_MODE_CHANGED_ACTION)
                addAction(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED)
                addAction(BluetoothDevice.ACTION_ACL_CONNECTED)
                addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED)
            } else {
                @Suppress("UnspecifiedRegisterReceiverFlag")
                context.registerReceiver(receiver, filter)
            }
            return receiver
        }
    }
}
