package de.voicecalc.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import de.voicecalc.ui.model.AngleMode
import de.voicecalc.ui.model.AppLanguage
import de.voicecalc.ui.model.HistoryEntry
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject

private val Context.dataStore by preferencesDataStore(name = "voicecalc_storage")

class CalcStorage(context: Context) {

    private val appContext = context.applicationContext

    private companion object {
        val KEY_HISTORY = stringPreferencesKey("history_json")
        val KEY_VARIABLES = stringPreferencesKey("variables_json")
        val KEY_LANGUAGE = stringPreferencesKey("language")
        val KEY_ANGLE_MODE = stringPreferencesKey("angle_mode")
    }

    suspend fun saveHistory(history: List<HistoryEntry>) {
        val jsonArray = JSONArray()
        history.forEach { entry ->
            jsonArray.put(
                JSONObject().apply {
                    put("id", entry.id)
                    put("expression", entry.expression)
                    put("result", entry.result)
                    val num = entry.numericValue
                    if (num != null && !num.isNaN() && !num.isInfinite()) {
                        put("numericValue", num)
                    }
                }
            )
        }
        appContext.dataStore.edit { prefs ->
            prefs[KEY_HISTORY] = jsonArray.toString()
        }
    }

    suspend fun loadHistory(): List<HistoryEntry> {
        val raw = appContext.dataStore.data.first()[KEY_HISTORY] ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            List(array.length()) { i ->
                val obj = array.getJSONObject(i)
                val numeric = if (obj.has("numericValue") && !obj.isNull("numericValue")) {
                    obj.optDouble("numericValue").takeIf { !it.isNaN() }
                } else {
                    null
                }
                HistoryEntry(
                    id = obj.getLong("id"),
                    expression = obj.getString("expression"),
                    result = obj.getString("result"),
                    numericValue = numeric
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun saveVariables(variables: Map<String, Double>) {
        val jsonObject = JSONObject()
        variables.forEach { (key, value) ->
            if (!value.isNaN() && !value.isInfinite()) {
                jsonObject.put(key, value)
            }
        }
        appContext.dataStore.edit { prefs ->
            prefs[KEY_VARIABLES] = jsonObject.toString()
        }
    }

    suspend fun loadVariables(): Map<String, Double> {
        val raw = appContext.dataStore.data.first()[KEY_VARIABLES] ?: return emptyMap()
        return try {
            val obj = JSONObject(raw)
            val result = mutableMapOf<String, Double>()
            obj.keys().forEach { key ->
                result[key] = obj.getDouble(key)
            }
            result
        } catch (_: Exception) {
            emptyMap()
        }
    }

    suspend fun saveLanguage(language: AppLanguage) {
        appContext.dataStore.edit { prefs ->
            prefs[KEY_LANGUAGE] = language.name
        }
    }

    suspend fun loadLanguage(): AppLanguage {
        val raw = appContext.dataStore.data.first()[KEY_LANGUAGE]
        return AppLanguage.fromStored(raw)
    }

    suspend fun saveAngleMode(angleMode: AngleMode) {
        appContext.dataStore.edit { prefs ->
            prefs[KEY_ANGLE_MODE] = angleMode.name
        }
    }

    suspend fun loadAngleMode(): AngleMode {
        val raw = appContext.dataStore.data.first()[KEY_ANGLE_MODE]
        return AngleMode.fromStored(raw)
    }
}
