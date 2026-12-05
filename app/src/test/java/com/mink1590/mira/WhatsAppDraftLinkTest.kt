package com.mink1590.mira

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class WhatsAppDraftLinkTest {
    @Test
    fun createsComposeLinkWithEncodedMessage() {
        val link = WhatsAppDraftLink.create(
            MessageDraftRequest("919876543210", "Hello Mira & team!")
        )

        assertEquals(
            "https://wa.me/919876543210?text=Hello%20Mira%20%26%20team%21",
            link
        )
    }

    @Test
    fun linkTargetsOnlyWhatsAppComposeEndpointAndContainsNoSendAction() {
        val link = WhatsAppDraftLink.create(
            MessageDraftRequest("919876543210", "Please call me")
        )

        assertEquals("https://wa.me/919876543210", link.substringBefore("?"))
        assertFalse(link.contains("send="))
        assertFalse(link.contains("action=send"))
    }

    @Test
    fun encodesUnicodeMessageAsUtf8() {
        val link = WhatsAppDraftLink.create(
            MessageDraftRequest("919876543210", "नमस्ते")
        )

        assertEquals(
            "https://wa.me/919876543210?text=%E0%A4%A8%E0%A4%AE%E0%A4%B8%E0%A5%8D%E0%A4%A4%E0%A5%87",
            link
        )
    }
}
