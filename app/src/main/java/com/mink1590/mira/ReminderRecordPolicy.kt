package com.mink1590.mira

/** Validation and bounded retention for persisted reminder records. */
internal object ReminderRecordPolicy {
    const val MAX_PENDING_REMINDERS = 50

    fun isValid(record: ReminderRecord): Boolean =
        record.id > 0 &&
            record.message.length in 2..120 &&
            record.message.trim().length in 2..120 &&
            record.triggerAtMillis >= 0L &&
            record.createdAtMillis >= 0L

    fun retainRecent(records: List<ReminderRecord>): List<ReminderRecord> =
        records.asSequence()
            .filter(::isValid)
            .groupBy { it.id }
            .values
            .mapNotNull { duplicates ->
                duplicates.maxWithOrNull(compareBy<ReminderRecord> { it.createdAtMillis })
            }
            .sortedWith(compareBy<ReminderRecord> { it.createdAtMillis }.thenBy { it.id })
            .takeLast(MAX_PENDING_REMINDERS)
}
