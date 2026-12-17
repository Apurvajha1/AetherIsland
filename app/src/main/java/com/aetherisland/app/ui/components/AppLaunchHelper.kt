package com.aetherisland.app.ui.components

import android.app.ActivityOptions
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build

/**
 * Reliable app launcher for Dynamic Island cards.
 * Tries the notification/media PendingIntent first, then falls back cleanly
 * to the app's launcher Intent so tapping "Open" works across Spotify,
 * YouTube Music, Metrolist, WhatsApp, Maps, Clock, and more.
 */
object AppLaunchHelper {
    fun open(context: Context, pendingIntent: PendingIntent?, packageName: String) {
        if (pendingIntent != null) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    val options = ActivityOptions.makeBasic().apply {
                        setPendingIntentBackgroundActivityStartMode(
                            ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED
                        )
                    }
                    pendingIntent.send(context, 0, null, null, null, null, options.toBundle())
                } else {
                    pendingIntent.send()
                }
                return
            } catch (_: Exception) {
                // Fall through to launcher intent fallback
            }
        }

        if (packageName.isBlank()) return
        try {
            val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)
            if (launchIntent != null) {
                launchIntent.addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
                )
                context.startActivity(launchIntent)
            }
        } catch (_: Exception) {
        }
    }
}
