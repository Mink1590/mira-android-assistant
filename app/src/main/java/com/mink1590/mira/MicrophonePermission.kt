package com.mink1590.mira

/**
 * Distinguishes a retryable microphone denial from a permission that Android
 * no longer offers through the normal request dialog.
 */
internal fun microphonePermissionDenialMessage(
    wasRequestedBefore: Boolean,
    shouldShowRationale: Boolean
): String = if (wasRequestedBefore && !shouldShowRationale) {
    "Microphone permission is blocked. Enable it in Android Settings > Apps > Mira AI > Permissions."
} else {
    "Microphone permission denied. Tap Start talking to request it again."
}
