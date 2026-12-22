package de.voicecalc.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class SciKeysTest {

    @Test
    fun `erstbelegung hat zwei Reihen mit je fuenf Tasten`() {
        val rows = sciFunctionRows(second = false)
        assertEquals(2, rows.size)
        assertEquals(5, rows[0].size)
        assertEquals(5, rows[1].size)

        assertEquals(listOf("sin(", "cos(", "tan(", "√(", "^"), rows[0].map { it.label })
        assertEquals(listOf("sin(", "cos(", "tan(", "√(", "^"), rows[0].map { it.input })
        assertEquals(listOf("log(", "ln(", "π", "(", ")"), rows[1].map { it.label })
        assertEquals(listOf("log(", "ln(", "π", "(", ")"), rows[1].map { it.input })
    }

    @Test
    fun `zweitbelegung hat zwei Reihen mit je fuenf Tasten`() {
        val rows = sciFunctionRows(second = true)
        assertEquals(2, rows.size)
        assertEquals(5, rows[0].size)
        assertEquals(5, rows[1].size)

        assertEquals(listOf("asin(", "acos(", "atan(", "ⁿ√(", "x!"), rows[0].map { it.label })
        assertEquals(listOf("asin(", "acos(", "atan(", "ⁿ√(", "!"), rows[0].map { it.input })
        assertEquals(listOf("10^(", "e^(", "e", "(", ")"), rows[1].map { it.label })
        assertEquals(listOf("10^(", "e^(", "e", "(", ")"), rows[1].map { it.input })
    }

    @Test
    fun `fakultaet-Taste zeigt x! und gibt Ausrufezeichen ein`() {
        val factorialKey = sciFunctionRows(second = true)[0].last()
        assertEquals("x!", factorialKey.label)
        assertEquals("!", factorialKey.input)
    }

    @Test
    fun powerOfTenAfterNumberMultiplies() {
        org.junit.Assert.assertEquals("2×10^(", appendKey("2", "10^("))
        org.junit.Assert.assertEquals("2×10^(", appendKey("2×", "10^("))
        org.junit.Assert.assertEquals("10^(", appendKey("", "10^("))
        org.junit.Assert.assertEquals("23", appendKey("2", "3"))
    }
}
