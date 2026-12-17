package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.math.AngleUnit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.calculatorDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "sigmacalc_prefs"
)

data class CalculationRecord(
    val id: Long,
    val expression: String,
    val result: String,
    val angleUnit: AngleUnit
)

data class StoredPreferences(
    val angleUnit: AngleUnit = AngleUnit.DEG,
    val darkTheme: Boolean = true,
    val scientificNotation: Boolean = false,
    val history: List<CalculationRecord> = emptyList()
)

class CalculatorPreferences(private val context: Context) {

    private object Keys {
        val ANGLE_UNIT = stringPreferencesKey("angle_unit")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val SCIENTIFIC_NOTATION = booleanPreferencesKey("scientific_notation")
        val HISTORY_JSON = stringPreferencesKey("history_json")
    }

    val preferencesFlow: Flow<StoredPreferences> = context.calculatorDataStore.data.map { prefs ->
        val angle = prefs[Keys.ANGLE_UNIT]?.let { name ->
            AngleUnit.entries.firstOrNull { it.name == name }
        } ?: AngleUnit.DEG
        val dark = prefs[Keys.DARK_THEME] ?: true
        val sci = prefs[Keys.SCIENTIFIC_NOTATION] ?: false
        val history = decodeHistory(prefs[Keys.HISTORY_JSON])
        StoredPreferences(
            angleUnit = angle,
            darkTheme = dark,
            scientificNotation = sci,
            history = history
        )
    }

    suspend fun saveAngleUnit(unit: AngleUnit) {
        context.calculatorDataStore.edit { it[Keys.ANGLE_UNIT] = unit.name }
    }

    suspend fun saveDarkTheme(dark: Boolean) {
        context.calculatorDataStore.edit { it[Keys.DARK_THEME] = dark }
    }

    suspend fun saveScientificNotation(enabled: Boolean) {
        context.calculatorDataStore.edit { it[Keys.SCIENTIFIC_NOTATION] = enabled }
    }

    suspend fun saveHistory(records: List<CalculationRecord>) {
        context.calculatorDataStore.edit { prefs ->
            prefs[Keys.HISTORY_JSON] = encodeHistory(records)
        }
    }

    private fun encodeHistory(records: List<CalculationRecord>): String {
        val arr = JSONArray()
        records.take(30).forEach { rec ->
            val obj = JSONObject()
            obj.put("id", rec.id)
            obj.put("expr", rec.expression)
            obj.put("res", rec.result)
            obj.put("angle", rec.angleUnit.name)
            arr.put(obj)
        }
        return arr.toString()
    }

    private fun decodeHistory(raw: String?): List<CalculationRecord> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val angle = AngleUnit.entries.firstOrNull {
                        it.name == obj.optString("angle")
                    } ?: AngleUnit.DEG
                    add(
                        CalculationRecord(
                            id = obj.optLong("id", i.toLong()),
                            expression = obj.optString("expr", ""),
                            result = obj.optString("res", ""),
                            angleUnit = angle
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
