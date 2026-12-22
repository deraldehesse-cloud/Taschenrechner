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

    @Test
    fun compactSamsungHeightsLeaveRoomForLcdAndKeypad() {
        val heights = listOf(420f, 500f, 560f)
        val nominals = listOf(324f, 364f)

        heights.forEach { available ->
            nominals.forEach { nominal ->
                val keypad = keypadHeightDp(
                    availableDp = available,
                    nominalDp = nominal,
                    minLcdDp = 140f
                )
                val lcdRemaining = available - keypad
                assertTrue("Keypad muss > 0 sein ($available/$nominal)", keypad > 0f)
                assertTrue("Keypad darf available nicht überschreiten ($available/$nominal)", keypad <= available)
                assertTrue("Rest fürs LCD muss > 0 sein ($available/$nominal)", lcdRemaining > 0f)
                assertTrue("Rest fürs LCD mindestens 140 dp ($available/$nominal)", lcdRemaining >= 140f)
            }
        }
    }

    @Test
    fun cappedFontScaleLimitsLargeSystemScales() {
        assertEquals(0.85f, cappedFontScale(systemScale = 0.85f, max = 1.1f), 0.001f)
        assertEquals(1.0f, cappedFontScale(systemScale = 1.0f, max = 1.3f), 0.001f)
        assertEquals(1.1f, cappedFontScale(systemScale = 1.5f, max = 1.1f), 0.001f)
        assertEquals(1.3f, cappedFontScale(systemScale = 2.0f, max = 1.3f), 0.001f)
        assertEquals(1.0f, cappedFontScale(systemScale = 0f, max = 1.1f), 0.001f)
        assertEquals(1.0f, cappedFontScale(systemScale = Float.NaN, max = 1.1f), 0.001f)
    }

    @Test
    fun fittedFontSpKeepsBaseWhenLabelFitsAndShrinksWhenTight() {
        // "+19%" (4 Zeichen) bei 320 dp Bildschirmbreite (~50 dp Tasten-Innenbreite)
        assertEquals(
            12f,
            fittedFontSp(labelLength = 4, widthDp = 50f, baseSp = 12f, fontScale = 1.1f),
            0.001f
        )
        // "GB→MB" (5 Zeichen) bei ~50 dp Tasten-Innenbreite
        assertEquals(
            11f,
            fittedFontSp(labelLength = 5, widthDp = 50f, baseSp = 11f, fontScale = 1.1f),
            0.001f
        )

        // Engere Taste verkleinert die Schrift, aber nicht unter minSp
        val shrunk = fittedFontSp(labelLength = 5, widthDp = 38f, baseSp = 14f, fontScale = 1.0f)
        assertTrue("Erwartet verkleinerte Schrift < 14f, war $shrunk", shrunk < 14f)
        assertTrue("Erwartet mindestens 8f, war $shrunk", shrunk >= 8f)

        // Extrem eng klemmt auf minSp (8f)
        assertEquals(
            8f,
            fittedFontSp(labelLength = 10, widthDp = 20f, baseSp = 14f, fontScale = 1.1f),
            0.001f
        )

        // baseSp unter minSp wird nicht vergrößert
        assertEquals(
            7f,
            fittedFontSp(labelLength = 10, widthDp = 20f, baseSp = 7f, fontScale = 1.1f),
            0.001f
        )
    }
}
