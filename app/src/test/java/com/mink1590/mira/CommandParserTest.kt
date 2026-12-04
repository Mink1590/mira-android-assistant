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
    fun recognizesStopListeningCommand() {
        assertEquals(true, CommandParser.isStopListening("Stop listening"))
        assertEquals(true, CommandParser.isStopListening("सुनना बंद करो"))
        assertEquals(false, CommandParser.isStopListening("open WhatsApp"))
    }

    @Test
    fun recognizesRepeatResponseCommand() {
        assertEquals(true, CommandParser.isRepeatLastResponse("Repeat that"))
        assertEquals(true, CommandParser.isRepeatLastResponse("फिर से बोलो"))
        assertEquals(false, CommandParser.isRepeatLastResponse("open Groww"))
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
