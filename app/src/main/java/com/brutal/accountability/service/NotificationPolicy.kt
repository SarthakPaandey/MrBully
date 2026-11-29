package com.brutal.accountability.service

internal fun notificationAllowed(
    appEnabled: Boolean,
    channelEnabled: Boolean,
    runtimePermissionRequired: Boolean,
    runtimePermissionGranted: Boolean
): Boolean = appEnabled && channelEnabled && (!runtimePermissionRequired || runtimePermissionGranted)
