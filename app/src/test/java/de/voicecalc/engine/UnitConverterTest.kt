package de.voicecalc.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class UnitConverterTest {

    @Test
    fun `rechnet Laengen per Sprache Kuerzel und Umlauten um`() {
        val inchToMm = UnitConverter.tryConvert("3,5 Zoll in Millimeter")
        assertNotNull(inchToMm)
        assertEquals(88.9, inchToMm!!.numericValue!!, 0.001)

        val inchKomma = UnitConverter.tryConvert("3 komma 5 Zoll in Millimeter")
        assertNotNull(inchKomma)
        assertEquals(88.9, inchKomma!!.numericValue!!, 0.001)

        val shortcut = UnitConverter.tryConvert("3,5 in→mm")
        assertNotNull(shortcut)
        assertEquals(88.9, shortcut!!.numericValue!!, 0.001)

        val cmToM = UnitConverter.tryConvert("250 cm → m")
        assertNotNull(cmToM)
        assertEquals(2.5, cmToM!!.numericValue!!, 0.001)

        val feetToM = UnitConverter.tryConvert("10 Fuß in Meter")
        assertNotNull(feetToM)
        assertEquals(3.048, feetToM!!.numericValue!!, 0.001)
    }

    @Test
    fun `rechnet Temperaturen korrekt um`() {
        val cToF = UnitConverter.tryConvert("22 Grad Celsius in Fahrenheit")
        assertNotNull(cToF)
        assertEquals(71.6, cToF!!.numericValue!!, 0.001)

        val fToC = UnitConverter.tryConvert("32 °F in °C")
        assertNotNull(fToC)
        assertEquals(0.0, fToC!!.numericValue!!, 0.001)

        val cToK = UnitConverter.tryConvert("0 °C in Kelvin")
        assertNotNull(cToK)
        assertEquals(273.15, cToK!!.numericValue!!, 0.001)
    }

    @Test
    fun `rechnet Gewicht und Datenmengen um`() {
        val kgToG = UnitConverter.tryConvert("1,5 kg in g")
        assertEquals(1500.0, kgToG!!.numericValue!!, 0.001)

        val gbToMb = UnitConverter.tryConvert("2 gb in mb")
        assertEquals(2048.0, gbToMb!!.numericValue!!, 0.001)
    }

    @Test
    fun `gibt null bei ungueltigen Ausdruecken zurueck`() {
        assertNull(UnitConverter.tryConvert("25 + 10"))
        assertNull(UnitConverter.tryConvert("10 Meter in Kilogramm"))
    }
}
