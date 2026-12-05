package com.mink1590.mira

/**
 * Prevents screen snapshots from being retained for Mira's own foreground window.
 * Unknown package metadata is rejected so an ambiguous window is never captured.
 */
internal object ScreenWindowPolicy {
    fun shouldCapture(
        eventPackage: String?,
        rootPackage: String?,
        ownPackage: String
    ): Boolean = !eventPackage.isNullOrBlank() &&
        !rootPackage.isNullOrBlank() &&
        eventPackage != ownPackage &&
        rootPackage != ownPackage
}
