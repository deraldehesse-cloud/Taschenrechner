package de.voicecalc.update

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class ReleaseInfo(
    val tag: String,
    val versionName: String,
    val apkUrl: String,
    val apkSize: Long,
    val htmlUrl: String,
    val notes: String
)

object UpdateChecker {
    const val LATEST_URL =
        "https://api.github.com/repos/deraldehesse-cloud/Taschenrechner/releases/latest"

    fun parseLatestRelease(json: String): ReleaseInfo? {
        return try {
            val root = JSONObject(json)
            if (root.optBoolean("draft", false) || root.optBoolean("prerelease", false)) {
                return null
            }
            val tag = root.getString("tag_name")
            val htmlUrl = root.getString("html_url")
            val notes = if (root.isNull("body")) "" else root.optString("body", "")
            val assets = root.getJSONArray("assets")
            var apkUrl: String? = null
            var apkSize = 0L
            for (i in 0 until assets.length()) {
                val asset = assets.getJSONObject(i)
                val name = asset.optString("name", "")
                if (name.endsWith(".apk", ignoreCase = true)) {
                    apkUrl = asset.getString("browser_download_url")
                    apkSize = asset.optLong("size", 0L)
                    break
                }
            }
            // Nur HTTPS-Downloads annehmen
            if (apkUrl == null || !apkUrl.startsWith("https://")) return null
            val versionName =
                if (tag.startsWith("v", ignoreCase = true)) tag.substring(1) else tag
            ReleaseInfo(
                tag = tag,
                versionName = versionName,
                apkUrl = apkUrl,
                apkSize = apkSize,
                htmlUrl = htmlUrl,
                notes = notes
            )
        } catch (_: Exception) {
            null
        }
    }

    fun isNewer(remote: String, local: String): Boolean {
        val remoteParts = versionParts(remote)
        val localParts = versionParts(local)
        val len = maxOf(remoteParts.size, localParts.size)
        for (i in 0 until len) {
            val r = remoteParts.getOrElse(i) { 0 }
            val l = localParts.getOrElse(i) { 0 }
            if (r > l) return true
            if (r < l) return false
        }
        return false
    }

    suspend fun fetchLatest(): ReleaseInfo? = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            connection = (URL(LATEST_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "Taschenrechner-App")
                connectTimeout = 5000
                readTimeout = 5000
            }
            if (connection.responseCode != 200) return@withContext null
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            parseLatestRelease(body)
        } catch (_: Exception) {
            null
        } finally {
            connection?.disconnect()
        }
    }

    private fun versionParts(raw: String): List<Int> {
        var s = raw.trim()
        if (s.startsWith("v", ignoreCase = true)) s = s.substring(1)
        val dash = s.indexOf('-')
        if (dash >= 0) s = s.substring(0, dash)
        return s.split('.').map { part ->
            part.toIntOrNull() ?: 0
        }
    }
}
