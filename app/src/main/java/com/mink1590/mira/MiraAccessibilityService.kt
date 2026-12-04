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
}

class MiraAccessibilityService : AccessibilityService() {
    override fun onServiceConnected() {
        super.onServiceConnected()
        ScreenContextStore.visibleText.value = "Screen access enabled. Waiting for visible content."
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || event.packageName?.toString() == packageName) return
        val root = rootInActiveWindow ?: return
        val lines = mutableListOf<String>()
        collectVisibleText(root, lines, 0)
        ScreenContextStore.visibleText.value = lines.distinct()
            .take(60)
            .joinToString("\n")
            .take(900)
            .ifBlank { "No readable screen text found." }
    }

    private fun collectVisibleText(
        node: AccessibilityNodeInfo,
        output: MutableList<String>,
        depth: Int
    ) {
        if (depth > 20 || output.size >= 60) return

        if (node.isVisibleToUser && !node.isPassword && !node.isEditable) {
            node.text?.toString()?.trim()?.takeIf { it.isNotEmpty() }?.let(output::add)
            node.contentDescription?.toString()?.trim()
                ?.takeIf { it.isNotEmpty() }?.let(output::add)
        }

        for (index in 0 until node.childCount) {
            if (output.size >= 60) break
            node.getChild(index)?.let { child ->
                collectVisibleText(child, output, depth + 1)
            }
        }
    }

    override fun onDestroy() {
        ScreenContextStore.clear()
        super.onDestroy()
    }

    override fun onInterrupt() {
        ScreenContextStore.visibleText.value = "Screen reading interrupted."
    }
}
