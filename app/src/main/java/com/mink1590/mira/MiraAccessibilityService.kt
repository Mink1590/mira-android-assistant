package com.mink1590.mira

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.compose.runtime.mutableStateOf

object ScreenContextStore {
    val visibleText = mutableStateOf("No screen text captured yet.")

    fun clear() {
        visibleText.value = "Screen text cleared."
    }

    fun readableSnapshot(): String? {
        val snapshot = visibleText.value.trim()
        if (snapshot.isBlank()) return null
        if (snapshot == "Screen text cleared." ||
            snapshot == "Screen reading interrupted." ||
            snapshot.startsWith("No screen text") ||
            snapshot.startsWith("No readable screen text") ||
            snapshot.startsWith("Screen access enabled")
        ) return null
        return snapshot
    }
}

class MiraAccessibilityService : AccessibilityService() {
    override fun onServiceConnected() {
        super.onServiceConnected()
        ScreenContextStore.visibleText.value = "Screen access enabled. Waiting for visible content."
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return

        // Never retain another app's text while Mira itself is in the foreground.
        if (event.packageName?.toString() == packageName) {
            ScreenContextStore.clear()
            return
        }

        val root = rootInActiveWindow
        if (root == null) {
            // Avoid exposing stale content from the previously active window.
            ScreenContextStore.clear()
            return
        }

        try {
            // A window transition can briefly expose a root belonging to Mira
            // even when the event originated from another package.
            if (root.packageName?.toString() == packageName) {
                ScreenContextStore.clear()
                return
            }

            val lines = mutableListOf<String>()
            collectVisibleText(root, lines, 0)
            ScreenContextStore.visibleText.value = lines.distinct()
                .take(MAX_LINES)
                .joinToString("\\n")
                .take(MAX_CHARS)
                .ifBlank { "No readable screen text found." }
        } finally {
            // AccessibilityNodeInfo instances obtained from the active window
            // must be released after traversal.
            root.recycle()
        }
    }

    private fun collectVisibleText(
        node: AccessibilityNodeInfo,
        output: MutableList<String>,
        depth: Int
    ) {
        if (depth > MAX_DEPTH || output.size >= MAX_LINES) return

        // Do not traverse descendants of editable or password nodes: custom
        // input controls can expose their contents through child nodes.
        if (!node.isVisibleToUser || node.isPassword || node.isEditable) return

        node.text?.toString()?.trim()?.takeIf { it.isNotEmpty() }?.let(output::add)
        node.contentDescription?.toString()?.trim()
            ?.takeIf { it.isNotEmpty() }?.let(output::add)

        for (index in 0 until node.childCount) {
            if (output.size >= MAX_LINES) break
            val child = node.getChild(index) ?: continue
            try {
                collectVisibleText(child, output, depth + 1)
            } finally {
                child.recycle()
            }
        }
    }

    override fun onUnbind(intent: android.content.Intent?): Boolean {
        ScreenContextStore.clear()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        ScreenContextStore.clear()
        super.onDestroy()
    }

    override fun onInterrupt() {
        ScreenContextStore.visibleText.value = "Screen reading interrupted."
    }

    private companion object {
        const val MAX_DEPTH = 20
        const val MAX_LINES = 60
        const val MAX_CHARS = 900
    }
}
