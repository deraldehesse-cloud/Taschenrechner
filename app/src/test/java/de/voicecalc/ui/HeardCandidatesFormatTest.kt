package de.voicecalc.ui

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
}
