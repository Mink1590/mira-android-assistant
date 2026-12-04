package com.mink1590.mira

/**
 * Prevents screen snapshots from being retained for Mira's own foreground window.
 */
internal object ScreenWindowPolicy {
    fun shouldCapture(
        eventPackage: String?,
        rootPackage: String?,
        ownPackage: String
    ): Boolean = eventPackage != ownPackage && rootPackage != ownPackage
}
