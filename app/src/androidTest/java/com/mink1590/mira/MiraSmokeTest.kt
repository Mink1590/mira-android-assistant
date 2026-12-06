package com.mink1590.mira

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MiraSmokeTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun mainAssistantSectionsRender() {
        composeRule.onNodeWithText("Mira AI").assertIsDisplayed()
        composeRule.onNodeWithText("Talk to Mira").assertIsDisplayed()

        // The backend card is intentionally below the first viewport.
        composeRule.onNodeWithText("AI backend").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Capabilities").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Voice").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun languageSelectionPersistsAfterActivityRecreation() {
        composeRule.activity.getSharedPreferences("mira_settings", android.content.Context.MODE_PRIVATE)
            .edit().putString("speech_language", "en-US").commit()
        composeRule.activityRule.scenario.recreate()

        composeRule.onNodeWithText("हिन्दी").performClick()
        composeRule.onNodeWithText("✓ हिन्दी").assertIsDisplayed()

        composeRule.activityRule.scenario.recreate()
        composeRule.onNodeWithText("✓ हिन्दी").assertIsDisplayed()

        composeRule.onNodeWithText("English").performClick()
        composeRule.onNodeWithText("✓ English").assertIsDisplayed()
    }

    @Test
    fun backendRejectsAnInsecureHttpUrl() {
        composeRule.onNodeWithText("HTTPS backend URL").performScrollTo().performTextInput("http://api.example.com")
        composeRule.onNodeWithText("Save backend").performScrollTo().performClick()
        composeRule.onNodeWithText(
            "Enter a valid HTTPS backend URL without credentials or query parameters"
        ).assertIsDisplayed()
    }

    @Test
    fun stopControlUpdatesAssistantStatus() {
        composeRule.onNodeWithText("Stop").performClick()
        composeRule.onNodeWithText("Stopped listening").assertIsDisplayed()
    }

    @Test
    fun reminderRestoreReceiverIsNotExportedToOtherApps() {
        val context = composeRule.activity
        @Suppress("DEPRECATION")
        val receiverInfo = context.packageManager.getReceiverInfo(
            android.content.ComponentName(context, ReminderRestoreReceiver::class.java),
            android.content.pm.PackageManager.GET_META_DATA
        )

        assertFalse(receiverInfo.exported)
    }

    @Test
    fun reminderStoreTracksMultipleRemindersIndependently() {
        val context = composeRule.activity
        val first = ReminderRecord(41001, "first", System.currentTimeMillis() + 60_000L, 1L)
        val second = ReminderRecord(41002, "second", System.currentTimeMillis() + 120_000L, 2L)
        ReminderStore.clear(context)
        ReminderStore.save(context, first)
        ReminderStore.save(context, second)

        assertEquals(setOf(41001, 41002), ReminderStore.pending(context).map { it.id }.toSet())
        ReminderStore.remove(context, 41001)
        assertEquals(listOf(41002), ReminderStore.pending(context).map { it.id })

        ReminderStore.clear(context)
    }

    @Test
    fun latestReminderUsesIdAsDeterministicTieBreaker() {
        val context = composeRule.activity
        val createdAt = 123456L
        ReminderStore.clear(context)
        ReminderStore.save(context, ReminderRecord(41011, "older id", 900_000L, createdAt))
        ReminderStore.save(context, ReminderRecord(41012, "newer id", 900_000L, createdAt))

        assertEquals(41012, ReminderStore.latest(context)?.id)
        ReminderStore.clear(context)
    }

    @Test
    fun reminderSchedulingRestoreAndCancellationManagePendingIntent() {
        val context = composeRule.activity
        val id = 41003
        val record = ReminderRecord(
            id,
            "scheduler test",
            System.currentTimeMillis() + 10 * 60_000L
        )
        val intent = android.content.Intent(context, ReminderReceiver::class.java)
        val noCreateFlags = android.app.PendingIntent.FLAG_NO_CREATE or
            android.app.PendingIntent.FLAG_IMMUTABLE

        ReminderStore.clear(context)
        ReminderScheduler.saveAndSchedule(context, record)
        assertNotNull(android.app.PendingIntent.getBroadcast(context, id, intent, noCreateFlags))

        // Rebuilding alarms from persisted records must be safe and idempotent.
        ReminderScheduler.restore(context)
        assertNotNull(android.app.PendingIntent.getBroadcast(context, id, intent, noCreateFlags))

        ReminderScheduler.cancel(context, record)
        assertNull(android.app.PendingIntent.getBroadcast(context, id, intent, noCreateFlags))
        assertFalse(ReminderStore.pending(context).any { it.id == id })
    }

    @Test
    fun bootReceiverRestoresPersistedReminderAlarm() {
        val context = composeRule.activity
        val id = 41004
        val record = ReminderRecord(
            id,
            "boot restore test",
            System.currentTimeMillis() + 10 * 60_000L
        )
        val intent = android.content.Intent(context, ReminderReceiver::class.java)
        val noCreateFlags = android.app.PendingIntent.FLAG_NO_CREATE or
            android.app.PendingIntent.FLAG_IMMUTABLE

        ReminderStore.clear(context)
        ReminderStore.save(context, record)
        ReminderRestoreReceiver().onReceive(
            context,
            android.content.Intent(android.content.Intent.ACTION_BOOT_COMPLETED)
        )

        assertNotNull(android.app.PendingIntent.getBroadcast(context, id, intent, noCreateFlags))
        ReminderScheduler.cancel(context, record)
    }

    @Test
    fun activityLaunchRestoresPersistedReminderAlarm() {
        val context = composeRule.activity
        val id = 41005
        val record = ReminderRecord(
            id,
            "launch restore test",
            System.currentTimeMillis() + 10 * 60_000L
        )
        val intent = android.content.Intent(context, ReminderReceiver::class.java)
        val noCreateFlags = android.app.PendingIntent.FLAG_NO_CREATE or
            android.app.PendingIntent.FLAG_IMMUTABLE

        ReminderStore.clear(context)
        ReminderStore.save(context, record)
        val existing = android.app.PendingIntent.getBroadcast(context, id, intent, noCreateFlags)
        existing?.cancel()

        composeRule.activityRule.scenario.recreate()

        assertNotNull(android.app.PendingIntent.getBroadcast(
            composeRule.activity, id, intent, noCreateFlags
        ))
        ReminderScheduler.cancel(composeRule.activity, record)
    }

    @Test
    fun reminderReceiverConsumesReminderAfterItFires() {
        val context = composeRule.activity
        val id = 41888
        ReminderStore.clear(context)
        ReminderStore.save(
            context,
            ReminderRecord(id, "permission test", System.currentTimeMillis() + 60_000L)
        )
        val intent = android.content.Intent(context, ReminderReceiver::class.java).apply {
            putExtra(ReminderReceiver.EXTRA_MESSAGE, "permission test")
            putExtra(ReminderReceiver.EXTRA_NOTIFICATION_ID, id)
        }

        val notificationsAllowed = android.os.Build.VERSION.SDK_INT < 33 ||
            context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) ==
                android.content.pm.PackageManager.PERMISSION_GRANTED

        ReminderReceiver().onReceive(context, intent)

        // With permission denied, retain the reminder so Mira can surface it as overdue.
        assertEquals(!notificationsAllowed, ReminderStore.pending(context).any { it.id == id })
        ReminderStore.clear(context)
    }

    @Test
    fun legacyReminderIdCanBeCancelledAfterUpgrade() {
        val context = composeRule.activity
        val id = 41999
        val intent = android.content.Intent(context, ReminderReceiver::class.java)
        val pending = android.app.PendingIntent.getBroadcast(
            context, id, intent,
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
        )
        context.getSharedPreferences("mira_reminders", android.content.Context.MODE_PRIVATE)
            .edit().putInt("last_reminder_id", id).commit()

        assertEquals(true, ReminderScheduler.cancelLegacyLast(context))
        assertEquals(-1, context.getSharedPreferences("mira_reminders", android.content.Context.MODE_PRIVATE)
            .getInt("last_reminder_id", -1))
        assertEquals(null, android.app.PendingIntent.getBroadcast(
            context, id, intent,
            android.app.PendingIntent.FLAG_NO_CREATE or android.app.PendingIntent.FLAG_IMMUTABLE
        ))
        pending.cancel()
    }

    @Test
    fun backendTokenIsEncryptedAndCanBeCleared() {
        val context = composeRule.activity
        val secret = "mira-instrumentation-test-token"

        SecureTokenStore.clear(context)
        SecureTokenStore.save(context, secret)
        assertEquals(secret, SecureTokenStore.read(context))

        val storedCiphertext = context.getSharedPreferences(
            "mira_secure_settings",
            android.content.Context.MODE_PRIVATE
        ).getString("backend_token", null)
        assertNotNull(storedCiphertext)
        assertFalse(storedCiphertext!!.contains(secret))

        SecureTokenStore.clear(context)
        assertNull(SecureTokenStore.read(context))
    }
    @Test
    fun reminderNotificationAccessDetectsBlockedChannel() {
        val context = composeRule.activity
        val manager = context.getSystemService(android.app.NotificationManager::class.java)
        manager.createNotificationChannel(
            android.app.NotificationChannel(
                ReminderReceiver.CHANNEL_ID,
                "Mira reminders test",
                android.app.NotificationManager.IMPORTANCE_NONE
            )
        )

        assertFalse(ReminderNotificationAccess.isAllowed(context))
        manager.deleteNotificationChannel(ReminderReceiver.CHANNEL_ID)
    }

}
