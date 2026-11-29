package com.brutal.accountability.service

import android.Manifest
import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

internal fun canDeliverNotification(context: Context, channelId: String): Boolean {
    val registry = context.getSystemService(NotificationManager::class.java)
    val channel = registry?.getNotificationChannel(channelId)
    return notificationAllowed(
        appEnabled = NotificationManagerCompat.from(context).areNotificationsEnabled(),
        channelEnabled = channel != null && channel.importance != NotificationManager.IMPORTANCE_NONE,
        runtimePermissionRequired = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU,
        runtimePermissionGranted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    )
}

@SuppressLint("MissingPermission") // canDeliverNotification checks the runtime grant on API 33+.
internal fun deliverNotification(context: Context, id: Int, notification: Notification): Boolean {
    if (!canDeliverNotification(context, notification.channelId)) return false

    return try {
        NotificationManagerCompat.from(context).notify(id, notification)
        true
    } catch (_: SecurityException) {
        // The permission can change between the check and the post.
        false
    }
}
