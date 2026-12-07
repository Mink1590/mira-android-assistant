package com.mink1590.mira

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.assertThrows
import java.io.ByteArrayInputStream
import java.io.IOException
import org.junit.Test

class CommandParserTest {
    @Test
    fun parsesEnglishOpenCommand() {
        assertEquals("Groww", CommandParser.appToOpen("Mira, open Groww"))
    }

    @Test
    fun parsesPoliteCommandAndPunctuation() {
        assertEquals("YouTube", CommandParser.appToOpen("Could you please launch YouTube?"))
    }

    @Test
    fun parsesNaturalPoliteOpenCommandVariations() {
        assertEquals("WhatsApp", CommandParser.appToOpen("Open WhatsApp please"))
        assertEquals("Gmail", CommandParser.appToOpen("Would you open Gmail?"))
        assertEquals("Chrome", CommandParser.appToOpen("Mira, would you please launch Chrome"))
        assertEquals("WhatsApp", CommandParser.appToOpen("Could you please open WhatsApp for me?"))
        assertEquals("Groww", CommandParser.appToOpen("Please open Groww for me"))
        assertEquals("WhatsApp", CommandParser.appToOpen("Mera please open my WhatsApp"))
        assertEquals("WhatsApp", CommandParser.appToOpen("Mira, open my WhatsApp"))
    }

    @Test
    fun parsesHindiOpenCommand() {
        assertEquals("WhatsApp", CommandParser.appToOpen("WhatsApp kholo"))
    }

    @Test
    fun parsesHindiScriptCommand() {
        assertEquals("WhatsApp", CommandParser.appToOpen("WhatsApp खोलो"))
    }

    @Test
    fun recognizesStopListeningCommand() {
        assertEquals(true, CommandParser.isStopListening("Stop listening"))
        assertEquals(true, CommandParser.isStopListening("सुनना बंद करो"))
        assertEquals(false, CommandParser.isStopListening("open WhatsApp"))
    }

    @Test
    fun recognizesRepeatResponseCommand() {
        assertEquals(true, CommandParser.isRepeatLastResponse("Repeat that"))
        assertEquals(true, CommandParser.isRepeatLastResponse("फिर से बोलो"))
        assertEquals(false, CommandParser.isRepeatLastResponse("open Groww"))
    }

    @Test
    fun resolvesCommonAppAliases() {
        assertEquals("youtube", CommandParser.canonicalAppName("YT"))
        assertEquals("whatsapp", CommandParser.canonicalAppName("WA"))
        assertEquals("gmail", CommandParser.canonicalAppName("Mail"))
        assertEquals("chrome", CommandParser.canonicalAppName("Google Chrome"))
        assertEquals("groww", CommandParser.canonicalAppName("Groww"))
    }

    @Test
    fun recognizesReadScreenCommands() {
        assertEquals(true, CommandParser.isReadScreenCommand("Read my screen"))
        assertEquals(true, CommandParser.isReadScreenCommand("स्क्रीन पर क्या है"))
        assertEquals(false, CommandParser.isReadScreenCommand("open Groww"))
    }

    @Test
    fun recognizesClearScreenCommand() {
        assertEquals(true, CommandParser.isClearScreenCommand("clear screen text"))
        assertEquals(true, CommandParser.isClearScreenCommand("स्क्रीन टेक्स्ट साफ करो"))
        assertEquals(false, CommandParser.isClearScreenCommand("read my screen"))
    }

    @Test
    fun matchesAppAliasesWithoutRiskyPartialMatches() {
        assertTrue(CommandParser.appLabelMatches("YT", "YouTube"))
        assertTrue(CommandParser.appLabelMatches("Google Chrome", "Chrome"))
        assertFalse(CommandParser.appLabelMatches("WhatsApp", "WhatsApp Business"))
    }

    @Test
    fun parsesPhoneNumberForConfirmedDialerFlow() {
        assertEquals("+919876543210", CommandParser.phoneNumberToDial("Mira, call +91 98765-43210"))
        assertEquals("9876543210", CommandParser.phoneNumberToDial("dial 98765 43210"))
        assertNull(CommandParser.phoneNumberToDial("call mom"))
        assertNull(CommandParser.phoneNumberToDial("call 123"))
    }

    @Test
    fun parsesContactNamesAndNormalizesSelectedPhoneNumbers() {
        assertEquals("Mum", CommandParser.contactNameToPick("call Mum"))
        assertEquals("माँ", CommandParser.contactNameToPick("कॉल करो माँ"))
        assertNull(CommandParser.contactNameToPick("call +91 9876543210"))
        assertEquals("+919876543210", CommandParser.normalizePhoneNumber("+91 98765-43210"))
        assertNull(CommandParser.normalizePhoneNumber("123"))
    }

    @Test
    fun recognizesHelpCommands() {
        assertTrue(CommandParser.isHelpCommand("help"))
        assertTrue(CommandParser.isHelpCommand("मदद"))
        assertFalse(CommandParser.isHelpCommand("open Groww"))
    }

    @Test
    fun parsesEnglishAndHindiReminderRequests() {
        assertEquals(
            ReminderRequest(10, "drink water"),
            CommandParser.parseReminderCommand("Remind me in 10 minutes to drink water")
        )
        assertEquals(
            ReminderRequest(5, "पानी पीना"),
            CommandParser.parseReminderCommand("मुझे 5 मिनट बाद पानी पीना याद दिलाना")
        )
        assertEquals(
            ReminderRequest(120, "take a break"),
            CommandParser.parseReminderCommand("Remind me in 2 hours to take a break")
        )
        assertEquals(
            ReminderRequest(60, "आराम करना"),
            CommandParser.parseReminderCommand("मुझे 1 घंटे बाद आराम करना याद दिलाना")
        )
        assertNull(CommandParser.parseReminderCommand("remind me in 0 minutes to stretch"))
        assertNull(CommandParser.parseReminderCommand("remind me tomorrow"))
    }

    @Test
    fun recognizesCancelReminderCommand() {
        assertTrue(CommandParser.isCancelReminderCommand("cancel reminder"))
        assertTrue(CommandParser.isCancelReminderCommand("रिमाइंडर रद्द करो"))
        assertFalse(CommandParser.isCancelReminderCommand("remind me in 5 minutes to stretch"))
    }

    @Test
    fun parsesWhatsAppDraftWithoutSendingIt() {
        assertEquals(
            MessageDraftRequest("919876543210", "Hello there"),
            CommandParser.parseWhatsAppDraft("WhatsApp 98765-43210 saying Hello there")
        )
        assertEquals(
            MessageDraftRequest("447700900123", "Hi"),
            CommandParser.parseWhatsAppDraft("Send WhatsApp to +44 7700 900123 saying Hi")
        )
        assertNull(CommandParser.parseWhatsAppDraft("WhatsApp Mum saying hello"))
    }

    @Test
    fun recognizesClearConversationCommand() {
        assertTrue(CommandParser.isClearConversationCommand("clear conversation"))
        assertTrue(CommandParser.isClearConversationCommand("नई बातचीत शुरू करो"))
        assertFalse(CommandParser.isClearConversationCommand("clear screen text"))
    }

    @Test
    fun recognizesScreenSummaryCommands() {
        assertTrue(CommandParser.isSummarizeScreenCommand("summarize my screen"))
        assertTrue(CommandParser.isSummarizeScreenCommand("मेरी स्क्रीन का सारांश बताओ"))
        assertFalse(CommandParser.isSummarizeScreenCommand("read my screen"))
    }


    @Test
    fun validatesSecureBackendBaseUrls() {
        assertTrue(BackendUrlValidator.isValid("https://api.example.com"))
        assertTrue(BackendUrlValidator.isValid("https://api.example.com/mira/"))
        assertFalse(BackendUrlValidator.isValid("http://api.example.com"))
        assertFalse(BackendUrlValidator.isValid("https:///missing-host"))
        assertFalse(BackendUrlValidator.isValid("https://user:secret@api.example.com"))
        assertFalse(BackendUrlValidator.isValid("https://api.example.com?token=secret"))
        assertFalse(BackendUrlValidator.isValid("https://api.example.com#fragment"))
        assertFalse(BackendUrlValidator.isValid("https://api.example.com:70000"))
    }

    @Test
    fun backendResponseReaderEnforcesSizeLimit() {
        val accepted = readBoundedResponse(ByteArrayInputStream("Mira".toByteArray()), 4)
        assertEquals("Mira", accepted)

        assertThrows(IOException::class.java) {
            readBoundedResponse(ByteArrayInputStream("Mira!".toByteArray()), 4)
        }
    }

    @Test
    fun rejectsUnsupportedCommand() {
        assertNull(CommandParser.appToOpen("What is the weather today?"))
    }

    @Test
    fun screenCaptureRequiresInteractiveUnlockedDevice() {
        assertTrue(shouldCaptureVisibleScreen(isInteractive = true, isKeyguardLocked = false))
        assertFalse(shouldCaptureVisibleScreen(isInteractive = false, isKeyguardLocked = false))
        assertFalse(shouldCaptureVisibleScreen(isInteractive = true, isKeyguardLocked = true))
        assertFalse(shouldCaptureVisibleScreen(isInteractive = false, isKeyguardLocked = true))
    }

    @Test
    fun rejectsEmptyAppName() {
        assertNull(CommandParser.appToOpen("Open"))
    }
    @Test
    fun reminderIsConsumedOnlyAfterNotificationDeliverySucceeds() {
        val events = mutableListOf<String>()

        deliverReminderThenConsume(
            deliverNotification = { events.add("delivered") },
            consumeReminder = { events.add("consumed") }
        )

        assertEquals(listOf("delivered", "consumed"), events)
    }

    @Test
    fun failedReminderDeliveryDoesNotConsumeStoredReminder() {
        var consumed = false

        assertThrows(IllegalStateException::class.java) {
            deliverReminderThenConsume(
                deliverNotification = { throw IllegalStateException("notification failed") },
                consumeReminder = { consumed = true }
            )
        }

        assertFalse(consumed)
    }

    @Test
    fun settingsLaunchUsesPrimaryDestinationWhenAvailable() {
        var fallbackCalled = false
        val result = launchWithFallback(
            primary = { },
            fallback = { fallbackCalled = true }
        )
        assertEquals(LaunchFallbackResult.PRIMARY, result)
        assertFalse(fallbackCalled)
    }

    @Test
    fun settingsLaunchUsesFallbackWhenPrimaryFails() {
        var fallbackCalled = false
        val result = launchWithFallback(
            primary = { throw IllegalStateException("settings activity unavailable") },
            fallback = { fallbackCalled = true }
        )
        assertEquals(LaunchFallbackResult.FALLBACK, result)
        assertTrue(fallbackCalled)
    }

    @Test
    fun settingsLaunchReportsFailureWhenBothDestinationsFail() {
        val result = launchWithFallback(
            primary = { throw IllegalStateException("primary unavailable") },
            fallback = { throw IllegalStateException("fallback unavailable") }
        )
        assertEquals(LaunchFallbackResult.FAILED, result)
    }

    @Test
    fun backgroundTransitionCancelsOnlyAnActiveSpeechSession() {
        var cancelCount = 0
        val stopped = stopSpeechRecognitionForBackground(isRecognitionInProgress = true) {
            cancelCount++
        }
        assertTrue(stopped)
        assertEquals(1, cancelCount)
    }

    @Test
    fun backgroundTransitionLeavesIdleSpeechRecognizerUntouched() {
        var cancelCount = 0
        val stopped = stopSpeechRecognitionForBackground(isRecognitionInProgress = false) {
            cancelCount++
        }
        assertFalse(stopped)
        assertEquals(0, cancelCount)
    }

    @Test
    fun microphonePermissionDenialExplainsRetryWhenRationaleIsAvailable() {
        assertEquals(
            "Microphone permission denied. Tap Start talking to request it again.",
            microphonePermissionDenialMessage(wasRequestedBefore = true, shouldShowRationale = true)
        )
    }

    @Test
    fun microphonePermissionDenialExplainsSettingsAfterRepeatedDenial() {
        assertEquals(
            "Microphone permission is blocked. Enable it in Android Settings > Apps > Mira AI > Permissions.",
            microphonePermissionDenialMessage(wasRequestedBefore = true, shouldShowRationale = false)
        )
    }

    @Test
    fun firstMicrophonePermissionDenialAllowsAnotherRequest() {
        assertEquals(
            "Microphone permission denied. Tap Start talking to request it again.",
            microphonePermissionDenialMessage(wasRequestedBefore = false, shouldShowRationale = false)
        )
    }

    @Test
    fun speechRecognizerIsRecreatedOnlyWhenMissing() {
        val existing = Any()
        var recreateCalls = 0
        val retained = recoverMissingSpeechRecognizer(existing) {
            recreateCalls++
            Any()
        }
        assertTrue(existing === retained)
        assertEquals(0, recreateCalls)

        val restored = recoverMissingSpeechRecognizer<Any>(null) {
            recreateCalls++
            existing
        }
        assertTrue(existing === restored)
        assertEquals(1, recreateCalls)
    }

    @Test
    fun speechRecognizerCancellationHandlesUnavailableEngineSafely() {
        var called = false
        assertTrue(cancelSpeechRecognizerSafely { called = true })
        assertTrue(called)
        assertFalse(cancelSpeechRecognizerSafely {
            throw IllegalStateException("recognizer already disconnected")
        })
    }

    @Test
    fun speechCleanupContainsEngineExceptionsAndAllowsLaterCleanup() {
        var laterCleanupRan = false
        assertFalse(runSpeechCleanupSafely {
            throw IllegalStateException("speech engine already shut down")
        })
        assertTrue(runSpeechCleanupSafely { laterCleanupRan = true })
        assertTrue(laterCleanupRan)
    }

    @Test
    fun speechRecognizerRecoveryHandlesServiceDisconnectAndBusyStates() {
        assertTrue(
            shouldRecreateSpeechRecognizer(
                errorCode = 11,
                clientErrorCode = 5,
                busyErrorCode = 8,
                serverDisconnectedErrorCode = 11
            )
        )
        assertTrue(
            shouldRecreateSpeechRecognizer(
                errorCode = 8,
                clientErrorCode = 5,
                busyErrorCode = 8,
                serverDisconnectedErrorCode = 11
            )
        )
        assertFalse(
            shouldRecreateSpeechRecognizer(
                errorCode = 7,
                clientErrorCode = 5,
                busyErrorCode = 8,
                serverDisconnectedErrorCode = 11
            )
        )
    }

    @Test
    fun speechOutputDoesNotQueueWhenTextToSpeechIsNotReady() {
        var queued = false
        val result = queueSpeechIfReady(isReady = false) {
            queued = true
            0
        }
        assertEquals(SpeechQueueResult.NOT_READY, result)
        assertFalse(queued)
    }

    @Test
    fun speechOutputQueuesWhenTextToSpeechIsReady() {
        var queued = false
        val result = queueSpeechIfReady(isReady = true) {
            queued = true
            0
        }
        assertEquals(SpeechQueueResult.QUEUED, result)
        assertTrue(queued)
    }

    @Test
    fun speechOutputReportsEngineFailureWithoutCrashingCaller() {
        val result = queueSpeechIfReady(isReady = true) {
            throw IllegalStateException("TTS engine unavailable")
        }
        assertEquals(SpeechQueueResult.FAILED, result)
    }

    @Test
    fun speechOutputReportsNonSuccessEngineResultAsFailure() {
        var queued = false
        val result = queueSpeechIfReady(isReady = true, successCode = 0) {
            queued = true
            -1
        }
        assertEquals(SpeechQueueResult.FAILED, result)
        assertTrue(queued)
    }

}
