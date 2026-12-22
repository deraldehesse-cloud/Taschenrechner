package de.voicecalc.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class KeypadLayoutTest {

    @Test
    fun largeDisplayReturnsNominal() {
        val nominalStd = 324f
        val nominalSci = 364f

        assertEquals(nominalStd, keypadHeightDp(availableDp = 700f, nominalDp = nominalStd), 0.001f)
        assertEquals(nominalSci, keypadHeightDp(availableDp = 700f, nominalDp = nominalSci), 0.001f)
    }

    @Test
    fun tightDisplayScalesBelowNominalAndNeverExceedsAvailable() {
        val nominal = 324f

        // available - minLcd (290) > available * 0.55 (220)
        val medium = keypadHeightDp(availableDp = 400f, nominalDp = nominal)
        assertEquals(290f, medium, 0.001f)
        assertTrue(medium < nominal)
        assertTrue(medium <= 400f)

        // available * 0.55 (110) > available - minLcd (90)
        val compact = keypadHeightDp(availableDp = 200f, nominalDp = nominal)
        assertEquals(110f, compact, 0.001f)
        assertTrue(compact < nominal)
        assertTrue(compact <= 200f)

        // sehr knapp: available - minLcd negativ, 55 %-Floor greift
        val tiny = keypadHeightDp(availableDp = 80f, nominalDp = nominal)
        assertEquals(44f, tiny, 0.001f)
        assertTrue(tiny > 0f)
        assertTrue(tiny < nominal)
        assertTrue(tiny <= 80f)
    }

    @Test
    fun zeroOrNegativeAvailableReturnsZero() {
        assertEquals(0f, keypadHeightDp(availableDp = 0f, nominalDp = 324f), 0.001f)
        assertEquals(0f, keypadHeightDp(availableDp = -50f, nominalDp = 324f), 0.001f)
        assertEquals(0f, keypadHeightDp(availableDp = 400f, nominalDp = 0f), 0.001f)
    }
}
