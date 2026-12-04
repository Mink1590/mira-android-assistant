# Mira AI — Android Personal Assistant

Mira AI is an Android-first personal voice assistant. The current milestone focuses on safe, user-controlled voice interaction and opt-in screen reading.

## Implemented

- Microphone permission flow and Android SpeechRecognizer.
- English and Hindi speech input selection, with the selected language saved between launches.
- Live transcript display and Android TextToSpeech responses.
- Voice commands to open installed apps, including common aliases such as YT, WA, Mail, and Google Chrome.
- Stop-listening, repeat-last-response, and spoken Help commands, plus an on-screen Stop control.
- Confirmed phone-number dialing: Mira opens the Android dialer only after an in-app confirmation and never places the call.
- Contact-based dialing uses Android's contact picker; the user selects a phone number, then confirms opening the dialer. No broad contacts permission is requested.
- Local reminder scheduling supports short English and Hindi requests, with confirmation, cancellation of the last pending reminder, and Android notifications. Reminders use inexact alarms and are not restored after a device reboot.
- Unit tests for English/Hindi app commands, aliases, and utility commands.
- Optional Android AccessibilityService for reading visible screen text after the user explicitly enables it in Android Settings.
- Voice command “read my screen” to speak captured text; “clear screen text” clears the in-memory snapshot.

## Screen access and privacy

Screen reading is off until the user enables Mira's AccessibilityService in Android Settings. The service collects visible text and content descriptions from other apps (not Mira's own window), skips password and editable fields, limits the in-memory snapshot, and does not upload or persist screen text. Open the target app, then return to Mira to review or speak the last captured external-app screen. The user can clear the snapshot in the app or by voice. Android accessibility access can be disabled at any time in Settings.

The service currently reads screen content only. It does not tap controls, type, send messages, make calls, or perform financial transactions.

## Planned work

1. Secure conversational AI backend (no API keys embedded in the APK).
2. User-confirmed accessibility actions for supported app workflows.
3. Read-only financial app screen interpretation before any future transaction-related capability.
4. Calling workflows using Android-supported dialer and Telecom APIs, with explicit confirmation.

## Technical stack

- Kotlin and Jetpack Compose
- Android SpeechRecognizer and TextToSpeech
- Android AccessibilityService with explicit user enablement
- JUnit unit tests
- GitHub Actions runs unit tests and assembles the debug APK

## Build

Open the repository in Android Studio using JDK 17 and the configured Android SDK. CI builds the debug APK and publishes it as a workflow artifact.

## Safety

Mira must request permissions, explain sensitive capabilities, and keep the user in control. It must never silently place calls, send messages, purchase goods, or execute financial transactions.

## Package

`com.mink1590.mira`