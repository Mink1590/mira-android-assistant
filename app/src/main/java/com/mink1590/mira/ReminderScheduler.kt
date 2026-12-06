package com.mink1590.mira

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.atomic.AtomicInteger

data class ReminderRecord(
    val id: Int,
    val message: String,
    val triggerAtMillis: Long,
    val createdAtMillis: Long = System.currentTimeMillis()
)

object ReminderStore {
    private const val PREFS = "mira_reminders"
    private const val KEY_PENDING = "pending_reminders"

    fun pending(context: Context): List<ReminderRecord> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_PENDING, "[]") ?: "[]"
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { index ->
                val item = array.optJSONObject(index) ?: return@mapNotNull null
                val id = item.optInt("id", -1)
                val message = item.optString("message", "")
                val trigger = item.optLong("triggerAtMillis", -1L)
                val created = item.optLong("createdAtMillis", trigger)
                if (id < 0 || message.isBlank() || trigger < 0L) null
                else ReminderRecord(id, message, trigger, created)
            }
        }.getOrDefault(emptyList())
    }

    fun latest(context: Context): ReminderRecord? =
        pending(context).maxWithOrNull(compareBy<ReminderRecord> { it.createdAtMillis }.thenBy { it.id })

    fun save(context: Context, record: ReminderRecord) {
        val records = pending(context).filterNot { it.id == record.id } + record
        persist(context, records)
    }

    fun remove(context: Context, id: Int) {
        persist(context, pending(context).filterNot { it.id == id })
    }

    fun clear(context: Context) {
        persist(context, emptyList())
    }

    private fun persist(context: Context, records: List<ReminderRecord>) {
        val array = JSONArray()
        records.forEach { record ->
            array.put(JSONObject()
                .put("id", record.id)
                .put("message", record.message)
                .put("triggerAtMillis", record.triggerAtMillis)
                .put("createdAtMillis", record.createdAtMillis))
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_PENDING, array.toString())
            .apply()
    }
}

object ReminderScheduler {
    private val ids = AtomicInteger((System.currentTimeMillis() and 0x7fffffff).toInt())

    fun newReminderId(): Int = ids.incrementAndGet().let { if (it < 0) ids.set(1); ids.get() }

    fun saveAndSchedule(context: Context, record: ReminderRecord) {
        ReminderStore.save(context, record)
        try {
            schedule(context, record)
        } catch (exception: Exception) {
            // Do not leave a reminder in storage when Android rejected its alarm.
            ReminderStore.remove(context, record.id)
            throw exception
        }
    }

    fun schedule(context: Context, record: ReminderRecord) {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(ReminderReceiver.EXTRA_MESSAGE, record.message)
            putExtra(ReminderReceiver.EXTRA_NOTIFICATION_ID, record.id)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context, record.id, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val triggerAt = maxOf(record.triggerAtMillis, System.currentTimeMillis() + 1_000L)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
    }

    fun cancel(context: Context, record: ReminderRecord) {
        val intent = Intent(context, ReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context, record.id, intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(pendingIntent)
            pendingIntent.cancel()
        }
        ReminderStore.remove(context, record.id)
    }

    fun cancelLegacyLast(context: Context): Boolean {
        val preferences = context.getSharedPreferences("mira_reminders", Context.MODE_PRIVATE)
        val requestCode = preferences.getInt("last_reminder_id", -1)
        if (requestCode == -1) return false
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            Intent(context, ReminderReceiver::class.java),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(pendingIntent)
            pendingIntent.cancel()
        }
        preferences.edit().remove("last_reminder_id").apply()
        return pendingIntent != null
    }

    fun removeLegacyId(context: Context, id: Int) {
        val preferences = context.getSharedPreferences("mira_reminders", Context.MODE_PRIVATE)
        if (preferences.getInt("last_reminder_id", -1) == id) {
            preferences.edit().remove("last_reminder_id").apply()
        }
    }

    fun restore(context: Context) {
        val notificationsAllowed = Build.VERSION.SDK_INT < 33 ||
            context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) ==
                android.content.pm.PackageManager.PERMISSION_GRANTED
        ReminderStore.pending(context).forEach { record ->
            // A due reminder cannot be delivered without notification permission.
            // Keep it stored for the app to surface as overdue instead of repeatedly firing an alarm.
            if (!notificationsAllowed && record.triggerAtMillis <= System.currentTimeMillis()) return@forEach
            // Keep persisted records if a transient platform error prevents restoration.
            // The next app launch or boot broadcast can retry scheduling.
            runCatching { schedule(context, record) }
        }
    }
}

class ReminderRestoreReceiver : android.content.BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED ||
            intent.action == Intent.ACTION_MY_PACKAGE_REPLACED
        ) {
            ReminderScheduler.restore(context)
        }
    }
}
