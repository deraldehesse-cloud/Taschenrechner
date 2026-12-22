package de.voicecalc.ui.model

import org.junit.Assert.assertEquals
import org.junit.Test

class AppLanguageTest {

    @Test
    fun `fromStored liest gueltige Werte und faellt sonst auf DE zurueck`() {
        assertEquals(AppLanguage.DE, AppLanguage.fromStored("DE"))
        assertEquals(AppLanguage.EN, AppLanguage.fromStored("EN"))
        assertEquals(AppLanguage.DE, AppLanguage.fromStored(null))
        assertEquals(AppLanguage.DE, AppLanguage.fromStored(""))
        assertEquals(AppLanguage.DE, AppLanguage.fromStored("FR"))
        assertEquals(AppLanguage.DE, AppLanguage.fromStored("en"))
    }

    @Test
    fun `toggled wechselt zwischen DE und EN`() {
        assertEquals(AppLanguage.EN, AppLanguage.DE.toggled())
        assertEquals(AppLanguage.DE, AppLanguage.EN.toggled())
        assertEquals(AppLanguage.DE, AppLanguage.DE.toggled().toggled())
    }
}
