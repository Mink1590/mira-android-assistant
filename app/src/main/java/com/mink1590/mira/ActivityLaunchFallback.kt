package com.mink1590.mira

internal enum class LaunchFallbackResult {
    PRIMARY,
    FALLBACK,
    FAILED
}

/**
 * Tries a preferred Android settings destination, then a safe fallback.
 * A failed fallback is reported rather than allowed to crash the caller.
 */
internal fun launchWithFallback(
    primary: () -> Unit,
    fallback: () -> Unit
): LaunchFallbackResult {
    try {
        primary()
        return LaunchFallbackResult.PRIMARY
    } catch (_: Exception) {
        // Continue to the fallback destination.
    }

    return try {
        fallback()
        LaunchFallbackResult.FALLBACK
    } catch (_: Exception) {
        LaunchFallbackResult.FAILED
    }
}
