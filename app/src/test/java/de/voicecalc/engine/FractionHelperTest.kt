package de.voicecalc.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FractionHelperTest {

    @Test
    fun `wandelt Dezimalzahlen in gekuerzte Brueche um`() {
        assertEquals("3/4", FractionHelper.toFractionString(0.75))
        assertEquals("7/8", FractionHelper.toFractionString(0.875))
        assertEquals("5/4", FractionHelper.toFractionString(1.25))
        assertEquals("-1/2", FractionHelper.toFractionString(-0.5))
    }

    @Test
    fun `behandelt Ganzzahlen Null und Sonderfaelle`() {
        assertEquals("0/1", FractionHelper.toFractionString(0.0))
        assertEquals("4/1", FractionHelper.toFractionString(4.0))
        assertNull(FractionHelper.toFractionString(Double.NaN))
        assertNull(FractionHelper.toFractionString(Double.POSITIVE_INFINITY))
    }
}
