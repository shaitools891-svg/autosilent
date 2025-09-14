package com.matherror.autosilent

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationCompat

class SilentModeReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.getStringExtra("action")
        val periodName = intent.getStringExtra("period_name") ?: "Prayer Period"

        when (action) {
            "START_SILENT" -> {
                showNotification(context, "$periodName starting - Phone will be silenced", withSound = false)
                setSilentMode(context, true)
            }
            "END_SILENT" -> {
                showNotification(context, "$periodName ended - Restoring normal sound mode", withSound = true)
                setSilentMode(context, false)
            }
        }
    }

    private fun setSilentMode(context: Context, silent: Boolean) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            // For Android 6.0+ (API 23+), use NotificationManager if permission is granted
            if (notificationManager.isNotificationPolicyAccessGranted) {
                try {
                    if (silent) {
                        notificationManager.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_NONE)
                    } else {
                        notificationManager.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_ALL)
                    }
                    return
                } catch (e: SecurityException) {
                    // Permission might have been revoked, fall back to AudioManager
                    android.util.Log.w("SilentModeReceiver", "Do Not Disturb permission revoked, falling back to AudioManager", e)
                }
            }
        }

        // Fallback to AudioManager for older versions or when Do Not Disturb permission is not granted
        try {
            if (silent) {
                audioManager.ringerMode = AudioManager.RINGER_MODE_SILENT
            } else {
                audioManager.ringerMode = AudioManager.RINGER_MODE_NORMAL
            }
        } catch (e: SecurityException) {
            android.util.Log.e("SilentModeReceiver", "Failed to set ringer mode", e)
            showNotification(context, "Failed to change silent mode - please grant audio permissions")
        }
    }

    private fun showNotification(context: Context, message: String, withSound: Boolean = true) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "silent_mode_channel",
                "Silent Mode Notifications",
                if (withSound) NotificationManager.IMPORTANCE_DEFAULT else NotificationManager.IMPORTANCE_LOW
            ).apply {
                if (!withSound) {
                    setSound(null, null)
                }
            }
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(context, "silent_mode_channel")
            .setSmallIcon(android.R.drawable.ic_lock_silent_mode)
            .setContentTitle("Auto Silent")
            .setContentText(message)
            .setPriority(if (withSound) NotificationCompat.PRIORITY_DEFAULT else NotificationCompat.PRIORITY_LOW)
            .setSilent(!withSound)
            .build()

        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }
}