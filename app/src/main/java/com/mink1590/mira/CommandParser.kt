package com.mink1590.mira

import java.util.Locale

/**
 * Parses only explicitly supported, low-risk commands.
 * Side-effectful commands must be handled by a separate confirmation flow.
 */
object CommandParser {
    fun appToOpen(spokenText: String): String? {
        val cleaned = spokenText.trim()
            .replace(Regex("(?i)^mira[, ]*"), "")
            .replace(Regex("(?i)^(please\\s+|can you\\s+|could you\\s+)+"), "")
            .replace(Regex("[?.!,]+$"), "")
            .trim()

        val english = Regex("(?i)^(open|launch|start)\\s+(.+)$").matchEntire(cleaned)
        val hindi = Regex("(?i)^(.+?)\\s+(?:खोलो|खोल दो|ओपन करो|kholo|khol do|open karo)$").matchEntire(cleaned)

        return (english?.groupValues?.get(2) ?: hindi?.groupValues?.get(1))
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
    }
}
