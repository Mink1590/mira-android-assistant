package com.mink1590.mira

/**
 * Restores only a reminder that the user already confirmed and is awaiting
 * the Android notification-permission result. Unconfirmed actions stay transient.
 */
internal object ReminderPermissionHandoff {
    fun restore(delayMinutes: Int?, message: String?): ReminderRequest? {
        if (delayMinutes == null || delayMinutes !in 1..10080) return null
        val safeMessage = message?.trim()?.takeIf { it.length in 2..120 } ?: return null
        return ReminderRequest(delayMinutes, safeMessage)
    }
}
