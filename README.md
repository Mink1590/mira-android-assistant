# Mira AI — Android Personal Assistant

Mira AI is an Android-first personal voice assistant. The current milestone focuses on safe, user-controlled voice interaction and opt-in screen reading.

## Implemented

- Microphone permission flow and Android SpeechRecognizer.
- English and Hindi speech input selection, with the selected language saved between launches.
- Live transcript display and Android TextToSpeech responses.
- Natural-language questions can use the optional HTTPS backend with a bounded in-memory conversation history; screen text is not sent automatically.
- Voice commands to open installed apps, including common aliases such as YT, WA, Mail, and Google Chrome.
- Stop-listening, repeat-last-response, and spoken Help commands, plus an on-screen Stop control.
- Confirmed phone-number dialing: Mira opens the Android dialer only after an in-app confirmation and never places the call.
- Contact-based dialing uses Android's contact picker; the user selects a phone number, then confirms opening the dialer. No broad contacts permission is requested.
- WhatsApp drafts can be prepared for a phone number after in-app confirmation; Mira opens WhatsApp with the text prefilled, and the user must review and tap Send. Messages are never sent automatically.
- Local reminder scheduling supports short English and Hindi requests, with confirmation, cancellation of the most recently scheduled pending reminder, and Android notifications. Multiple reminders are stored independently and restored after device reboot or app replacement. Reminders use inexact alarms.
- Unit tests for English/Hindi app commands, aliases, and utility commands.
- Android emulator Compose smoke tests verify the home screen, core assistant sections, language selection, and optional screen-access messaging.
- Optional Android AccessibilityService for reading visible screen text after the user explicitly enables it in Android Settings.
- Voice command “read my screen” to speak captured text; “summarize my screen” sends captured text only after explicit confirmation; “clear screen text” clears the in-memory snapshot.

## Screen access and privacy

Screen reading is off until the user reviews Mira's separate in-app screen-access disclosure, affirmatively chooses to continue, and enables Mira's AccessibilityService in Android Settings. The disclosure explains that Android window/content-change events cause Mira to read visible text and content descriptions from other apps into a temporary in-memory snapshot (up to 900 characters), skipping password and editable fields; the snapshot may include private information and is used on-device for display or speech. It is not automatically saved or uploaded. A screen summary sends the snapshot to the configured Mira AI server and its AI provider only after the user requests a summary and taps Send. The service skips password and editable fields, limits the in-memory snapshot, and does not upload or persist screen text automatically. Open the target app to capture its visible text, then return to Mira to review or speak the latest external-app snapshot. Mira does not capture its own UI; the last external-app snapshot remains in memory for review until it is cleared or the accessibility service is disconnected. The user can clear the snapshot in the app or by voice. Android accessibility access can be disabled at any time in Settings.

The service currently reads screen content only. It does not tap controls, type, send messages, make calls, or perform financial transactions.

## AI backend setup

A FastAPI backend scaffold is included in the backend folder. It uses the OpenAI Responses API on the server, checks a separate Mira client bearer token, and never places the OpenAI API key in the Android app.

1. Copy backend/.env.example to backend/.env.
2. Set OPENAI_API_KEY and OPENAI_MODEL. Generate MIRA_CLIENT_TOKEN with `python -c "import secrets; print(secrets.token_urlsafe(48))"` and set it on the server.
3. Build and run with `docker build -t mira-backend backend` and `docker run --env-file backend/.env -p 8080:8080 mira-backend`, or install backend/requirements.txt and start Uvicorn. The Docker image runs as the unprivileged `appuser` (UID 10001), exposes `/health` for container health checks, and does not require root at runtime.
4. Verify the service health with `curl https://YOUR_BACKEND_HOST/health`; it should return `{"status":"ok"}`. Put the deployed HTTPS base URL and the same MIRA_CLIENT_TOKEN into Mira's AI backend settings, then tap Test.
5. The app encrypts the client token with Android Keystore. Only ordinary spoken text and up to 12 recent chat turns are sent to the backend by default. Captured screen text is sent only when the user asks for a summary and confirms the privacy dialog; the screen-summary request is excluded from subsequent chat history. Conversation history stays in app memory and can be cleared.

Do not commit backend/.env. Deploy the backend behind HTTPS and keep its client token private. The backend currently provides conversational text replies only; it cannot execute phone actions.

## On-device validation checklist

1. Install the latest debug APK from the Android build workflow artifact.
2. Grant microphone access, select English or Hindi, and test app-launch commands.
3. Enable Mira's AccessibilityService in Android Settings. Open another app, return to Mira, and try “read my screen”.
4. Try “summarize my screen” and verify the privacy confirmation appears before any screen text is sent.
5. Try a phone-number call command and confirm that only the dialer opens.
6. Try a WhatsApp draft and verify that Mira opens a prefilled draft but does not tap Send.
7. Set multiple one-minute reminders, test that “cancel reminder” cancels only the most recently scheduled one, and verify remaining reminders are restored after reboot and when Mira is next opened.
8. Configure the HTTPS backend URL and client token, tap Test, ask a question, and clear the conversation.

## Next engineering priorities

1. Validate voice recognition, Hindi/English switching, and TextToSpeech on the owner's physical Android device.
2. Validate reminder delivery, cancellation, reboot restoration, and notification-permission behavior on the physical device.
3. Validate the optional screen-reading disclosure, enable/disable flow, screen-off clearing, and explicit summary confirmation on the physical device.
4. Continue reliability work for speech-recognition lifecycle errors, backend failures, and Android-version differences; add regression tests for each verified issue.
5. Keep accessibility strictly read-only. Do not add automated tapping, typing, app navigation, message sending, calling, purchases, or financial transactions through AccessibilityService.

## Distribution scope

Mira is being developed for private personal use and sideloaded installation on the owner's Android device. The debug APK published by the private development workflow is for testing; public app-store submission and release marketing are out of scope.

## Technical stack

- Kotlin and Jetpack Compose
- Android SpeechRecognizer and TextToSpeech
- Android AccessibilityService with explicit user enablement
- JUnit unit tests and Compose Android instrumentation tests
- GitHub Actions runs unit tests, assembles the debug APK, runs Android API 35 emulator smoke tests, and uploads the APK and instrumentation results

## Build

Open the repository in Android Studio using JDK 17 and the configured Android SDK. CI builds the debug APK and publishes it as a workflow artifact.

## Safety

Mira must request permissions, explain sensitive capabilities, and keep the user in control. It must never silently place calls, send messages, purchase goods, or execute financial transactions.

## Package

`com.mink1590.mira`