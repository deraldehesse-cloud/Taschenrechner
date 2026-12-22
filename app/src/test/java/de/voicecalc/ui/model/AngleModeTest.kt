package de.voicecalc.ui.model

import org.junit.Assert.assertEquals
import org.junit.Test

class AngleModeTest {

    @Test
    fun `fromStored faellt auf DEG zurueck`() {
        assertEquals(AngleMode.DEG, AngleMode.fromStored(null))
        assertEquals(AngleMode.DEG, AngleMode.fromStored("xyz"))
        assertEquals(AngleMode.DEG, AngleMode.fromStored("DEG"))
        assertEquals(AngleMode.RAD, AngleMode.fromStored("RAD"))
    }

    @Test
    fun `toggled wechselt hin und zurueck`() {
        assertEquals(AngleMode.RAD, AngleMode.DEG.toggled())
        assertEquals(AngleMode.DEG, AngleMode.RAD.toggled())
    }
}
