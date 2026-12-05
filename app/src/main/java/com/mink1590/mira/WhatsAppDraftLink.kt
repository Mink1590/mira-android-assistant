package com.mink1590.mira

import java.net.URLEncoder
import java.nio.charset.StandardCharsets

/**
 * Builds a WhatsApp compose link only. Opening the link never sends a message;
 * the user must review the draft and press Send in WhatsApp.
 */
internal object WhatsAppDraftLink {
    fun create(draft: MessageDraftRequest): String {
        val encodedMessage = URLEncoder.encode(draft.message, StandardCharsets.UTF_8.name())
            .replace("+", "%20")
        return "https://wa.me/${draft.phoneNumber}?text=$encodedMessage"
    }
}
