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
        if (ScreenContextLifecyclePolicy.shouldClear(
                eventAvailable = event != null,
                rootAvailable = false,
                ownWindow = event?.packageName?.toString() == packageName,
                interrupted = false
            ) && event == null
        ) {
            ScreenContextStore.clear()
            return
        }
        if (event == null) return

        // Never retain another app's text while Mira itself is in the foreground.
        if (!ScreenWindowPolicy.shouldCapture(event.packageName?.toString(), null, packageName)) {
            if (ScreenContextLifecyclePolicy.shouldClear(true, false, true, false)) {
                ScreenContextStore.clear()
            }
            return
        }

        val root = rootInActiveWindow
        if (root == null) {
            // Avoid exposing stale content from the previously active window.
            if (ScreenContextLifecyclePolicy.shouldClear(true, false, false, false)) {
                ScreenContextStore.clear()
            }
            return
        }

        try {
            // A window transition can briefly expose a root belonging to Mira
            // even when the event originated from another package.
            if (!ScreenWindowPolicy.shouldCapture(
                    event.packageName?.toString(),
                    root.packageName?.toString(),
                    packageName
                )
            ) {
                if (ScreenContextLifecyclePolicy.shouldClear(true, true, true, false)) {
                    ScreenContextStore.clear()
                }
                return
            }

            val lines = mutableListOf<String>()
            collectVisibleText(root, lines, 0)
            ScreenContextStore.visibleText.value = ScreenTextPolicy.format(lines)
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
        if (output.size >= ScreenTextPolicy.MAX_LINES) return

        // Do not traverse descendants of editable or password nodes: custom
        // input controls can expose their contents through child nodes.
        if (!ScreenTextPolicy.shouldTraverseNode(
                node.isVisibleToUser,
                node.isPassword,
                node.isEditable,
                depth
            )
        ) return

        ScreenTextPolicy.appendText(node.text, output)
        ScreenTextPolicy.appendText(node.contentDescription, output)

        for (index in 0 until node.childCount) {
            if (output.size >= ScreenTextPolicy.MAX_LINES) break
            val child = node.getChild(index) ?: continue
            try {
                collectVisibleText(child, output, depth + 1)
            } finally {
                child.recycle()
            }
        }
    }

    override fun onUnbind(intent: android.content.Intent?): Boolean {
        if (ScreenContextLifecyclePolicy.shouldClear(true, true, false, false, serviceActive = false)) {
            ScreenContextStore.clear()
        }
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        if (ScreenContextLifecyclePolicy.shouldClear(true, true, false, false, serviceActive = false)) {
            ScreenContextStore.clear()
        }
        super.onDestroy()
    }

    override fun onInterrupt() {
        if (ScreenContextLifecyclePolicy.shouldClear(true, true, false, interrupted = true)) {
            ScreenContextStore.clear()
        }
    }

}
