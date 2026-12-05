package com.mink1590.mira

/**
 * Android 13+ requires notification permission. Earlier versions do not.
 * A fired reminder is still consumed by the receiver even when posting is blocked.
 */
internal object ReminderNotificationPolicy {
    fun shouldPostNotification(sdkInt: Int, notificationPermissionGranted: Boolean): Boolean =
        sdkInt < 33 || notificationPermissionGranted
}
