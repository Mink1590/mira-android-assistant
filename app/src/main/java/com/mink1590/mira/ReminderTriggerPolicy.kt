package com.mink1590.mira

/**
 * Restored reminders whose deadlines passed while the device was unavailable are delivered
 * as catch-up reminders shortly after restore rather than silently discarded.
 */
internal object ReminderTriggerPolicy {
    const val MINIMUM_FUTURE_DELAY_MILLIS = 1_000L

    fun effectiveTriggerAtMillis(requestedTriggerAtMillis: Long, nowMillis: Long): Long =
        maxOf(requestedTriggerAtMillis, nowMillis + MINIMUM_FUTURE_DELAY_MILLIS)
}
