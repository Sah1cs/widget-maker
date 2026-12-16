package com.example.widgetmaker.data

import android.content.Context
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object WidgetStore {
    private const val PREFS_NAME = "widget_maker"
    private const val KEY_CONFIGS = "configs"
    private const val KEY_DRAFT = "draft"
    private const val KEY_DATA_PREFIX = "data_"
    private const val KEY_TIME_PREFIX = "time_"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun readConfigs(context: Context): JSONObject =
        JSONObject(prefs(context).getString(KEY_CONFIGS, "{}") ?: "{}")

    private fun writeConfigs(context: Context, configs: JSONObject) {
        prefs(context).edit().putString(KEY_CONFIGS, configs.toString()).apply()
    }

    fun allConfigs(context: Context): Map<Int, WidgetConfig> {
        val json = readConfigs(context)
        val result = mutableMapOf<Int, WidgetConfig>()
        json.keys().forEach { key ->
            val id = key.toIntOrNull() ?: return@forEach
            runCatching { configFromJson(json.getJSONObject(key)) }
                .getOrNull()
                ?.let { result[id] = it }
        }
        return result
    }

    fun hasConfig(context: Context, appWidgetId: Int): Boolean =
        readConfigs(context).has(appWidgetId.toString())

    fun configOrDefault(context: Context, appWidgetId: Int): WidgetConfig =
        readConfigs(context)
            .optJSONObject(appWidgetId.toString())
            ?.let { runCatching { configFromJson(it) }.getOrNull() }
            ?: WidgetConfig()

    fun save(context: Context, appWidgetId: Int, config: WidgetConfig) {
        val json = readConfigs(context)
        json.put(appWidgetId.toString(), config.toJson())
        writeConfigs(context, json)
    }

    fun delete(context: Context, appWidgetId: Int) {
        val json = readConfigs(context)
        json.remove(appWidgetId.toString())
        writeConfigs(context, json)
        prefs(context).edit()
            .remove(KEY_DATA_PREFIX + appWidgetId)
            .remove(KEY_TIME_PREFIX + appWidgetId)
            .apply()
    }

    fun draft(context: Context): WidgetConfig? =
        prefs(context).getString(KEY_DRAFT, null)?.let { stored ->
            runCatching { configFromJson(JSONObject(stored)) }.getOrNull()
        }

    fun saveDraft(context: Context, config: WidgetConfig) {
        prefs(context).edit().putString(KEY_DRAFT, config.toJson().toString()).apply()
    }

    fun adoptDraft(context: Context, appWidgetId: Int) {
        val draft = draft(context) ?: return
        save(context, appWidgetId, draft)
        prefs(context).edit().remove(KEY_DRAFT).apply()
    }

    fun cachedData(context: Context, appWidgetId: Int): String? =
        prefs(context).getString(KEY_DATA_PREFIX + appWidgetId, null)

    fun saveData(context: Context, appWidgetId: Int, text: String) {
        val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        prefs(context).edit()
            .putString(KEY_DATA_PREFIX + appWidgetId, text)
            .putString(KEY_TIME_PREFIX + appWidgetId, time)
            .apply()
    }

    fun updatedAt(context: Context, appWidgetId: Int): String? =
        prefs(context).getString(KEY_TIME_PREFIX + appWidgetId, null)
}
