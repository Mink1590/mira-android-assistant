package com.mink1590.mira

import java.util.Locale

/**
 * Parses only explicitly supported, low-risk commands.
 * Side-effectful commands must be handled by a separate confirmation flow.
 */
data class ReminderRequest(val delayMinutes: Int, val message: String)
data class MessageDraftRequest(val phoneNumber: String, val message: String)

object CommandParser {
    fun parseWhatsAppDraft(spokenText: String): MessageDraftRequest? {
        val cleaned = spokenText.trim()
            .replace(Regex("(?i)^mira[, ]*"), "")
            .replace(Regex("[?.!,]+$"), "")
            .trim()
        val match = Regex("(?i)^(?:send\\s+)?(?:whatsapp|message|text)(?:\\s+to)?\\s+([+\\d][\\d\\s().-]{5,})\\s+(?:saying|message)\\s+(.+)$")
            .matchEntire(cleaned) ?: return null
        val normalized = normalizePhoneNumber(match.groupValues[1]) ?: return null
        val digits = normalized.removePrefix("+")
        val internationalNumber = when {
            digits.length == 10 -> "91$digits"
            digits.length in 11..15 -> digits
            else -> return null
        }
        val message = match.groupValues[2].trim()
        if (message.length !in 2..500) return null
        return MessageDraftRequest(internationalNumber, message)
    }

    fun isCancelReminderCommand(spokenText: String): Boolean {
        val command = spokenText.trim().lowercase(Locale.ROOT)
        return command in setOf("cancel reminder", "cancel my reminder", "रिमाइंडर रद्द करो")
    }

    fun parseReminderCommand(spokenText: String): ReminderRequest? {
        val text = spokenText.trim()
        val english = Regex("(?i)^remind me in (\\d{1,4}) (minutes?|mins?|hours?|hrs?) to (.+)$").matchEntire(text)
        val hindi = Regex("^मुझे\\s+(\\d{1,4})\\s+(मिनट|मिनटों|घंटा|घंटे|घंटों)\\s+बाद\\s+(.+?)\\s+याद दिलाना$").matchEntire(text)
        val match = english ?: hindi ?: return null
        val count = match.groupValues[1].toIntOrNull() ?: return null
        val unit = match.groupValues[2].lowercase(Locale.ROOT)
        val minutes = if (unit.startsWith("hour") || unit.startsWith("hr") || unit.startsWith("घंट")) {
            count * 60
        } else {
            count
        }
        val message = match.groupValues[3].trim()
        if (minutes !in 1..10080 || message.length !in 2..120) return null
        return ReminderRequest(minutes, message)
    }

    fun isClearConversationCommand(spokenText: String): Boolean {
        val command = spokenText.trim().lowercase(Locale.ROOT)
        return command in setOf("clear conversation", "clear chat", "नई बातचीत शुरू करो")
    }

    fun isHelpCommand(spokenText: String): Boolean {
        val command = spokenText.trim().lowercase(Locale.ROOT)
        return command in setOf("help", "commands", "what can you do", "मदद", "तुम क्या कर सकती हो")
    }

    fun isClearScreenCommand(spokenText: String): Boolean {
        val command = spokenText.trim().lowercase(Locale.ROOT)
        return command in setOf("clear screen text", "clear screen", "स्क्रीन टेक्स्ट साफ करो")
    }

    fun isSummarizeScreenCommand(spokenText: String): Boolean {
        val command = spokenText.trim().lowercase(Locale.ROOT)
        return command in setOf("summarize my screen", "summarize screen", "screen summary", "मेरी स्क्रीन का सारांश बताओ")
    }

    fun isReadScreenCommand(spokenText: String): Boolean {
        val command = spokenText.trim().lowercase(Locale.ROOT)
        return command in setOf(
            "read my screen", "read screen", "what's on my screen",
            "what is on my screen", "स्क्रीन पढ़ो", "स्क्रीन पर क्या है"
        )
    }

    fun canonicalAppName(requestedName: String): String {
        return when (requestedName.trim().lowercase(Locale.ROOT)) {
            "yt", "youtube" -> "youtube"
            "wa", "whatsapp" -> "whatsapp"
            "mail", "gmail" -> "gmail"
            "google chrome", "chrome" -> "chrome"
            "google maps", "maps" -> "maps"
            else -> requestedName.trim().lowercase(Locale.ROOT)
        }
    }

    fun isStopListening(spokenText: String): Boolean {
        val command = spokenText.trim().lowercase(Locale.ROOT)
        return command in setOf("stop listening", "cancel listening", "रुक जाओ", "सुनना बंद करो")
    }

    fun isRepeatLastResponse(spokenText: String): Boolean {
        val command = spokenText.trim().lowercase(Locale.ROOT)
        return command in setOf("repeat that", "say that again", "repeat", "फिर से बोलो", "दोबारा बोलो")
    }

    fun contactNameToPick(spokenText: String): String? {
        if (phoneNumberToDial(spokenText) != null) return null
        val cleaned = spokenText.trim()
            .replace(Regex("(?i)^mira[, ]*"), "")
            .replace(Regex("[?.!,]+$"), "")
            .trim()
        val match = Regex("(?i)^(?:call|dial|phone|कॉल करो)\\s+(.+)$")
            .matchEntire(cleaned) ?: return null
        val name = match.groupValues[1].trim()
        return name.takeIf { it.length in 2..40 && it.any(Char::isLetter) }
    }

    fun normalizePhoneNumber(rawNumber: String): String? {
        val trimmed = rawNumber.trim()
        val digits = trimmed.filter(Char::isDigit)
        if (digits.length !in 7..15) return null
        return (if (trimmed.startsWith("+")) "+" else "") + digits
    }

    fun phoneNumberToDial(spokenText: String): String? {
        val cleaned = spokenText.trim()
            .replace(Regex("(?i)^mira[, ]*"), "")
            .replace(Regex("[?.!,]+$"), "")
            .trim()
        val match = Regex("(?i)^(?:call|dial|phone|कॉल करो|नंबर मिलाओ)\\s+([+\\d][\\d\\s().-]{5,})$")
            .matchEntire(cleaned) ?: return null
        val rawNumber = match.groupValues[1].trim()
        val digits = rawNumber.filter(Char::isDigit)
        if (digits.length !in 7..15) return null
        return (if (rawNumber.startsWith("+")) "+" else "") + digits
    }

    fun appLabelMatches(requestedName: String, installedLabel: String): Boolean {
        return canonicalAppName(requestedName) == canonicalAppName(installedLabel)
    }

    fun appToOpen(spokenText: String): String? {
        val cleaned = spokenText.trim()
            .replace(Regex("(?i)^(?:mira|mera)[, ]*"), "")
            .replace(Regex("(?i)^(please\\s+|can you\\s+|could you\\s+|would you\\s+)+"), "")
            .replace(Regex("[?.!,]+$"), "")
            .replace(Regex("(?i)\\s+please$"), "")
            .replace(Regex("(?i)\\s+for me$"), "")
            .trim()

        val english = Regex("(?i)^(open|launch|start)\\s+(?:my\\s+)?(.+)$").matchEntire(cleaned)
        val hindi = Regex("(?i)^(.+?)\\s+(?:खोलो|खोल दो|ओपन करो|kholo|khol do|open karo)$").matchEntire(cleaned)

        return (english?.groupValues?.get(2) ?: hindi?.groupValues?.get(1))
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
    }
}
