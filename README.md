# Mira AI — Android Personal Assistant

Mira AI is an Android-first personal voice agent designed to understand spoken requests and help the user operate their phone with clear, permission-based controls.

## Product direction

The initial milestone is a reliable voice-first shell, followed by carefully permissioned phone actions:

1. **Foundation implemented:** request microphone permission, capture speech, show recognized text, and respond aloud.
2. **Basic app-launch command implemented:** recognize “open”, “launch”, or “start” followed by an installed app name.
3. Interpret broader commands with an AI service and respond contextually.
4. Navigate supported app screens with explicit user enablement.
5. Read visible screen content using approved screen-capture/accessibility capabilities.
6. Support calling workflows through Android's supported dialer and telecom APIs.

## Current status

This repository is at the **foundation/scaffold** stage. The current Android app includes a starter UI, microphone permission flow, English/Hindi speech-language selection, Android speech recognition, live transcription, text-to-speech responses, and basic voice commands to open installed launcher apps (for example, “open WhatsApp”). Unit tests cover supported English and Hindi app-launch phrases. General AI command understanding, screen understanding, deeper app automation, and call control are not implemented yet.

The original `121212.pdf` repository file is intentionally preserved.

## Technical direction

- Kotlin + Jetpack Compose
- Android SpeechRecognizer and TextToSpeech (implemented starter capability)
- Android AccessibilityService only for user-enabled assistive automation (planned)
- MediaProjection / on-device OCR where appropriate and consented (planned)
- OpenAI API through a secure backend; never commit API keys in the Android app (planned)

## Build

Open this repository in Android Studio with a current stable Android toolchain. The project targets Android SDK 35 and requires JDK 17. GitHub Actions runs `testDebugUnitTest` and `assembleDebug` on pushes to `main`.

## Safety and platform constraints

Mira must request runtime permissions, clearly explain sensitive capabilities, and keep the user in control. Accessibility access is optional and must be enabled by the user in Android Settings. Call handling is constrained by Android's default-dialer and Telecom role requirements. The app must not silently place calls, send messages, or perform financial transactions.

## Package

`com.mink1590.mira`
