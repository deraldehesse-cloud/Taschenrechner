package de.voicecalc.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateCheckerTest {

    @Test
    fun `isNewer erkennt hoehere Patch- und Minor-Versionen`() {
        assertTrue(UpdateChecker.isNewer("1.0.1", "1.0"))
        assertTrue(UpdateChecker.isNewer("1.10", "1.9"))
        assertFalse(UpdateChecker.isNewer("1.1", "1.1.0"))
        assertFalse(UpdateChecker.isNewer("1.1.0", "1.1"))
        assertTrue(UpdateChecker.isNewer("v1.2", "1.1"))
        assertFalse(UpdateChecker.isNewer("1.0", "1.0.1"))
        assertTrue(UpdateChecker.isNewer("1.2-beta", "1.1"))
    }

    @Test
    fun `parseLatestRelease liest gueltiges Release mit APK`() {
        val json = """
            {
              "tag_name": "v1.2.0",
              "html_url": "https://github.com/deraldehesse-cloud/Taschenrechner/releases/tag/v1.2.0",
              "body": "Fixes",
              "draft": false,
              "prerelease": false,
              "assets": [
                {
                  "name": "app-release.apk",
                  "browser_download_url": "https://example.com/app-release.apk",
                  "size": 12345
                }
              ]
            }
        """.trimIndent()
        val info = UpdateChecker.parseLatestRelease(json)
        assertNotNull(info)
        assertEquals("v1.2.0", info!!.tag)
        assertEquals("1.2.0", info.versionName)
        assertEquals("https://example.com/app-release.apk", info.apkUrl)
        assertEquals(12345L, info.apkSize)
        assertEquals(
            "https://github.com/deraldehesse-cloud/Taschenrechner/releases/tag/v1.2.0",
            info.htmlUrl
        )
        assertEquals("Fixes", info.notes)
    }

    @Test
    fun `parseLatestRelease ohne APK-Asset liefert null`() {
        val json = """
            {
              "tag_name": "v1.0",
              "html_url": "https://example.com/r",
              "body": "",
              "draft": false,
              "prerelease": false,
              "assets": [
                { "name": "notes.txt", "browser_download_url": "https://example.com/n", "size": 1 }
              ]
            }
        """.trimIndent()
        assertNull(UpdateChecker.parseLatestRelease(json))
    }

    @Test
    fun `parseLatestRelease bei prerelease liefert null`() {
        val json = """
            {
              "tag_name": "v1.1",
              "html_url": "https://example.com/r",
              "body": null,
              "draft": false,
              "prerelease": true,
              "assets": [
                {
                  "name": "app.apk",
                  "browser_download_url": "https://example.com/app.apk",
                  "size": 10
                }
              ]
            }
        """.trimIndent()
        assertNull(UpdateChecker.parseLatestRelease(json))
    }

    @Test
    fun `parseLatestRelease bei kaputtem JSON liefert null`() {
        assertNull(UpdateChecker.parseLatestRelease("{nicht-json"))
    }
}
