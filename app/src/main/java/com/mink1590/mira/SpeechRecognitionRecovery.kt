package com.mink1590.mira

/**
 * Some recognizer failures leave the platform service unusable for another session.
 * Recreate the recognizer after client, busy, or server-disconnected errors.
 */
internal fun shouldRecreateSpeechRecognizer(
    errorCode: Int,
    clientErrorCode: Int,
    busyErrorCode: Int,
    serverDisconnectedErrorCode: Int
): Boolean = errorCode == clientErrorCode ||
    errorCode == busyErrorCode ||
    errorCode == serverDisconnectedErrorCode
