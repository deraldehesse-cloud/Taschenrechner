package de.voicecalc.ui

import de.voicecalc.ui.model.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Test

class HeardCandidatesFormatTest {

    @Test
    fun `zwei kandidaten`() {
        assertEquals("Gehört: \"8 2\" | \"82\"", formatHeard(listOf("8 2", "82")))
    }

    @Test
    fun `leere liste`() {
        assertEquals("", formatHeard(emptyList()))
    }

    @Test
    fun `zwei kandidaten englisch`() {
        assertEquals("Heard: \"8 2\" | \"82\"", formatHeard(listOf("8 2", "82"), AppLanguage.EN))
    }

    @Test
    fun `leere liste englisch`() {
        assertEquals("", formatHeard(emptyList(), AppLanguage.EN))
    }
}
