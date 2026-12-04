package com.mink1590.mira

/** Permission revocation must stop an active microphone session on the next resume. */
internal object MicrophonePermissionPolicy {
    fun shouldStopActiveSession(permissionGranted: Boolean, recognitionInProgress: Boolean): Boolean =
        !permissionGranted && recognitionInProgress
}
