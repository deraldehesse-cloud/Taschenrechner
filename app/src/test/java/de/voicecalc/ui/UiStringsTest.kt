package de.voicecalc.ui

import de.voicecalc.ui.model.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.lang.reflect.Modifier

class UiStringsTest {

    private fun stringFields(strings: UiStrings): Map<String, String> =
        UiStrings::class.java.declaredFields
            .filter { it.type == String::class.java && !Modifier.isStatic(it.modifiers) }
            .associate { field ->
                field.isAccessible = true
                field.name to (field.get(strings) as String)
            }

    @Test
    fun `kein Feld in DE oder EN ist leer`() {
        val deFields = stringFields(UiStrings.DE)
        val enFields = stringFields(UiStrings.EN)
        assertTrue("Erwartet mindestens 32 Textfelder", deFields.size >= 32)
        assertEquals(deFields.size, enFields.size)

        deFields.forEach { (name, value) ->
            assertTrue("DE.$name darf nicht leer sein", value.isNotBlank())
        }
        enFields.forEach { (name, value) ->
            assertTrue("EN.$name darf nicht leer sein", value.isNotBlank())
        }
    }

    @Test
    fun `of liefert passende Sprachvariante`() {
        assertEquals(UiStrings.DE, UiStrings.of(AppLanguage.DE))
        assertEquals(UiStrings.EN, UiStrings.of(AppLanguage.EN))
    }

    @Test
    fun `EN enthaelt Kerntexte`() {
        val en = UiStrings.EN
        assertEquals("SPEAK", en.speak)
        assertEquals("LISTENING…", en.listening)
        assertEquals("Hold to speak", en.holdToSpeak)
        assertEquals("Recording", en.recordingActive)
        assertEquals("Not understood", en.notUnderstood)
        assertEquals("Heard:", en.heardPrefix)
        assertEquals("History cleared", en.historyCleared)
        assertEquals("Cleared", en.cleared)
        assertEquals("Hands-free stopped", en.handsFreeStopped)
        assertEquals("FRAC:", en.fractionPrefix)
        assertEquals("DEC:", en.decimalPrefix)
        assertEquals("Stored:", en.storedPrefix)
        assertEquals("Type e.g. x = 15 or STO", en.varHint)
        assertEquals("Microphone permission denied", en.micPermissionDenied)
        assertEquals("Microphone permission missing", en.micPermissionMissing)
        assertEquals("Microphone ready – hold the key to speak", en.micReadyHoldToSpeak)
        assertEquals("No speech service available", en.noSpeechService)
        assertEquals("Speech service busy", en.speechServiceBusy)
        assertEquals("Speech error (code 7)", en.speechError(7))
        assertEquals("Hands-free paused: ", en.handsFreePausedPrefix)
        assertEquals("Could not start speech recognition", en.speechStartFailed)
        assertEquals("UPDATE AVAILABLE", en.updateAvailable)
        assertEquals("Downloading … 42%", en.downloading(42))
        assertEquals("Please allow “Install unknown apps” and return", en.installUnknownAppsHint)
        assertEquals("Retry", en.retry)
        assertEquals("Install", en.install)
        assertEquals("Later", en.later)
        assertEquals("Download failed", en.downloadFailed)
        assertEquals("Back", en.backLabel)
        assertEquals("Delete last character", en.deleteLastChar)
        assertEquals("Clear history", en.clearHistory)
        assertEquals("Switch language", en.switchLanguage)
    }

    @Test
    fun `DE formatiert Platzhalter wortgleich`() {
        assertEquals("Sprachfehler (Code 7)", UiStrings.DE.speechError(7))
        assertEquals("Lade … 42 %", UiStrings.DE.downloading(42))
    }

    @Test
    fun `EN enthaelt keine deutschen Umlaute`() {
        val umlautRegex = Regex("[äöüÄÖÜß]")
        stringFields(UiStrings.EN).forEach { (name, value) ->
            assertFalse("EN.$name enthaelt Umlaut: $value", umlautRegex.containsMatchIn(value))
        }
    }
}
