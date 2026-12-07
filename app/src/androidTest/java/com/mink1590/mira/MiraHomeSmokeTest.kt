package com.mink1590.mira

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.fail
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class MiraHomeSmokeTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun homeScreenShowsCoreAssistantSections() {
        composeRule.onNodeWithText("Mira AI").assertIsDisplayed()
        composeRule.onNodeWithText("Talk to Mira").assertIsDisplayed()
        composeRule.onNodeWithText("Screen understanding").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("AI backend").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Start talking").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Stop").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun languageSelectorCanSwitchToHindi() {
        composeRule.activity.getSharedPreferences("mira_settings", android.content.Context.MODE_PRIVATE)
            .edit().putString("speech_language", "en-US").commit()
        composeRule.activityRule.scenario.recreate()

        composeRule.onNodeWithText("हिन्दी").performClick()
        composeRule.onNodeWithText("✓ हिन्दी").assertIsDisplayed()
    }

    @Test
    fun screenAccessIsPresentedAsOptional() {
        composeRule.onNodeWithText("Optional: enable Accessibility access to let Mira read visible screen text. You control this permission in Android Settings.")
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithText("Enable screen access").performScrollTo().assertIsDisplayed()
    }
    @Test
    fun screenAccessRequiresDisclosureAndAffirmativeChoice() {
        composeRule.onNodeWithText("Enable screen access")
            .performScrollTo()
            .performClick()

        composeRule.onNodeWithText("Screen access disclosure").assertIsDisplayed()
        composeRule.onNodeWithText("visible text and content descriptions", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("temporary in-memory snapshot", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("I understand — continue").assertIsDisplayed()
        composeRule.onNodeWithText("Not now").performClick()
        composeRule.onNodeWithText("Enable screen access").assertIsDisplayed()
    }


    @Test
    fun notificationSettingsShortcutAppearsWhenNotificationsAreBlocked() {
        val instrumentation = androidx.test.platform.app.InstrumentationRegistry.getInstrumentation()

        fun setNotificationAppOp(mode: String) {
            val descriptor = instrumentation.uiAutomation.executeShellCommand(
                "appops set com.mink1590.mira POST_NOTIFICATION $mode"
            )
            android.os.ParcelFileDescriptor.AutoCloseInputStream(descriptor).use {
                it.readBytes()
            }
        }

        try {
            setNotificationAppOp("ignore")
            composeRule.activityRule.scenario.recreate()
            composeRule.waitForIdle()
            composeRule.onNodeWithText("Open notification settings")
                .performScrollTo()
                .assertIsDisplayed()
        } finally {
            setNotificationAppOp("default")
        }
    }


    @Test
    fun secureBackendTokenCanBeSavedReadAndCleared() {
        val context = composeRule.activity
        SecureTokenStore.clear(context)
        try {
            SecureTokenStore.save(context, "instrumentation-test-token")
            assertEquals("instrumentation-test-token", SecureTokenStore.read(context))

            SecureTokenStore.clear(context)
            assertNull(SecureTokenStore.read(context))
        } finally {
            SecureTokenStore.clear(context)
        }
    }

    @Test
    fun reminderStorePersistsUpdatesAndRemovals() {
        val context = composeRule.activity
        ReminderStore.clear(context)
        try {
            val first = ReminderRecord(
                id = 4101,
                message = "First reminder",
                triggerAtMillis = 1_900_000_000_000L,
                createdAtMillis = 100L
            )
            val updatedFirst = first.copy(
                message = "Updated first reminder",
                createdAtMillis = 150L
            )
            val second = ReminderRecord(
                id = 4102,
                message = "Second reminder",
                triggerAtMillis = 1_900_000_100_000L,
                createdAtMillis = 200L
            )

            ReminderStore.save(context, first)
            ReminderStore.save(context, updatedFirst)
            ReminderStore.save(context, second)

            assertEquals(listOf(updatedFirst, second), ReminderStore.pending(context))
            assertEquals(second, ReminderStore.latest(context))

            ReminderStore.remove(context, first.id)
            assertEquals(listOf(second), ReminderStore.pending(context))

            ReminderStore.clear(context)
            assertEquals(emptyList<ReminderRecord>(), ReminderStore.pending(context))
        } finally {
            ReminderStore.clear(context)
        }
    }


    @Test
    fun reminderStoreRecoversFromMalformedPersistedJson() {
        val context = composeRule.activity
        val preferences = context.getSharedPreferences(
            "mira_reminders",
            android.content.Context.MODE_PRIVATE
        )
        ReminderStore.clear(context)
        try {
            preferences.edit().putString("pending_reminders", "{invalid-json").commit()
            assertEquals(emptyList<ReminderRecord>(), ReminderStore.pending(context))

            val recovered = ReminderRecord(
                id = 4103,
                message = "Recovered reminder",
                triggerAtMillis = 1_900_000_200_000L,
                createdAtMillis = 300L
            )
            ReminderStore.save(context, recovered)
            assertEquals(listOf(recovered), ReminderStore.pending(context))
        } finally {
            ReminderStore.clear(context)
        }
    }


    @Test
    fun malformedShortBackendTokenIsClearedOnRead() {
        val context = composeRule.activity
        SecureTokenStore.clear(context)
        val preferences = context.getSharedPreferences(
            "mira_secure_settings",
            android.content.Context.MODE_PRIVATE
        )
        try {
            preferences.edit()
                .putString(
                    "backend_token",
                    android.util.Base64.encodeToString(
                        ByteArray(12),
                        android.util.Base64.NO_WRAP
                    )
                )
                .commit()

            assertNull(SecureTokenStore.read(context))
            assertNull(preferences.getString("backend_token", null))
        } finally {
            SecureTokenStore.clear(context)
        }
    }

    @Test
    fun malformedBackendTokenWithTruncatedAuthenticationTagIsClearedOnRead() {
        val context = composeRule.activity
        SecureTokenStore.clear(context)
        val preferences = context.getSharedPreferences(
            "mira_secure_settings",
            android.content.Context.MODE_PRIVATE
        )
        try {
            // A 12-byte GCM IV plus an incomplete authentication tag must fail closed.
            preferences.edit()
                .putString(
                    "backend_token",
                    android.util.Base64.encodeToString(
                        ByteArray(13),
                        android.util.Base64.NO_WRAP
                    )
                )
                .commit()

            assertNull(SecureTokenStore.read(context))
            assertNull(preferences.getString("backend_token", null))
        } finally {
            SecureTokenStore.clear(context)
        }
    }

    @Test
    fun savingBlankBackendTokenClearsExistingSecret() {
        val context = composeRule.activity
        SecureTokenStore.clear(context)
        try {
            SecureTokenStore.save(context, "token-before-clear")
            assertEquals("token-before-clear", SecureTokenStore.read(context))

            SecureTokenStore.save(context, "   ")
            assertNull(SecureTokenStore.read(context))

            val storedCiphertext = context.getSharedPreferences(
                "mira_secure_settings",
                android.content.Context.MODE_PRIVATE
            ).getString("backend_token", null)
            assertNull(storedCiphertext)
        } finally {
            SecureTokenStore.clear(context)
        }
    }


    @Test
    fun reminderIsConsumedOnlyAfterNotificationDeliverySucceeds() {
        val events = mutableListOf<String>()
        deliverReminderThenConsume(
            deliverNotification = { events += "delivered" },
            consumeReminder = { events += "consumed" }
        )
        assertEquals(listOf("delivered", "consumed"), events)

        var consumedAfterFailure = false
        try {
            deliverReminderThenConsume(
                deliverNotification = { throw IllegalStateException("notification rejected") },
                consumeReminder = { consumedAfterFailure = true }
            )
            fail("Expected notification delivery to fail")
        } catch (_: IllegalStateException) {
            // Expected: a failed notification must leave the reminder stored.
        }
        assertFalse(consumedAfterFailure)
    }


    @Test
    fun microphonePermissionDenialShowsRetryGuidance() {
        val instrumentation = androidx.test.platform.app.InstrumentationRegistry.getInstrumentation()
        val context = composeRule.activity
        val descriptor = instrumentation.uiAutomation.executeShellCommand(
            "pm revoke ${context.packageName} android.permission.RECORD_AUDIO"
        )
        android.os.ParcelFileDescriptor.AutoCloseInputStream(descriptor).use { it.readBytes() }

        context.getSharedPreferences("mira_settings", android.content.Context.MODE_PRIVATE)
            .edit()
            .remove("microphone_permission_requested")
            .remove("microphone_permission_requested_before_current_attempt")
            .commit()

        try {
            composeRule.onNodeWithText("Start talking").performScrollTo().performClick()
            val device = androidx.test.uiautomator.UiDevice.getInstance(instrumentation)
            val denyButton = device.wait(
                androidx.test.uiautomator.Until.findObject(
                    androidx.test.uiautomator.By.text("Don't allow")
                ),
                5_000
            )
            assertTrue("Android microphone permission dialog did not appear", denyButton != null)
            denyButton!!.click()

            composeRule.waitUntil(5_000) {
                composeRule.onAllNodesWithText(
                    "Microphone permission denied. Tap Start talking to request it again."
                ).fetchSemanticsNodes().isNotEmpty()
            }
        } finally {
            val grant = instrumentation.uiAutomation.executeShellCommand(
                "pm grant ${context.packageName} android.permission.RECORD_AUDIO"
            )
            android.os.ParcelFileDescriptor.AutoCloseInputStream(grant).use { it.readBytes() }
            context.getSharedPreferences("mira_settings", android.content.Context.MODE_PRIVATE)
                .edit()
                .remove("microphone_permission_requested")
                .remove("microphone_permission_requested_before_current_attempt")
                .commit()
        }
    }

}
