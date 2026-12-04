package com.mink1590.mira

/**
 * Pure policy for collecting visible, non-sensitive accessibility text.
 * Keeping this separate makes privacy boundaries testable without a device UI.
 */
internal object ScreenTextPolicy {
    const val MAX_DEPTH = 20
    const val MAX_LINES = 60
    const val MAX_CHARS = 900

    fun shouldTraverseNode(
        isVisible: Boolean,
        isPassword: Boolean,
        isEditable: Boolean,
        depth: Int
    ): Boolean = isVisible && !isPassword && !isEditable && depth <= MAX_DEPTH

    fun appendText(value: CharSequence?, output: MutableList<String>) {
        if (output.size >= MAX_LINES) return
        value?.toString()?.trim()?.takeIf { it.isNotEmpty() }?.let(output::add)
    }

    fun format(lines: List<String>): String =
        lines.distinct().take(MAX_LINES).joinToString("\n").take(MAX_CHARS)
            .ifBlank { "No readable screen text found." }
}
