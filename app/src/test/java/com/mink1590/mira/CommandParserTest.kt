package com.mink1590.mira

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CommandParserTest {
    @Test
    fun parsesEnglishOpenCommand() {
        assertEquals("Groww", CommandParser.appToOpen("Mira, open Groww"))
    }

    @Test
    fun parsesPoliteCommandAndPunctuation() {
        assertEquals("YouTube", CommandParser.appToOpen("Could you please launch YouTube?"))
    }

    @Test
    fun parsesHindiOpenCommand() {
        assertEquals("WhatsApp", CommandParser.appToOpen("WhatsApp kholo"))
    }

    @Test
    fun parsesHindiScriptCommand() {
        assertEquals("WhatsApp", CommandParser.appToOpen("WhatsApp खोलो"))
    }

    @Test
    fun rejectsUnsupportedCommand() {
        assertNull(CommandParser.appToOpen("What is the weather today?"))
    }

    @Test
    fun rejectsEmptyAppName() {
        assertNull(CommandParser.appToOpen("Open"))
    }
}
