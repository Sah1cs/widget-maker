package com.example.widgetmaker.data

import org.json.JSONObject

enum class WidgetMode { TEXT, WEATHER, CURRENCY }

data class WidgetConfig(
    val title: String = "",
    val mode: WidgetMode = WidgetMode.TEXT,
    val text: String = "",
    val city: String = "",
    val baseCurrency: String = "USD",
    val quoteCurrency: String = "RUB",
    val backgroundColor: Int = DEFAULT_BACKGROUND,
    val textColor: Int = DEFAULT_TEXT_COLOR,
    val fontSizeSp: Int = 16,
    val showTitle: Boolean = true,
) {
    companion object {
        val DEFAULT_BACKGROUND = 0xE6101014.toInt()
        val DEFAULT_TEXT_COLOR = 0xFFFFFFFF.toInt()
    }
}

fun WidgetConfig.toJson(): JSONObject = JSONObject().apply {
    put("title", title)
    put("mode", mode.name)
    put("text", text)
    put("city", city)
    put("base", baseCurrency)
    put("quote", quoteCurrency)
    put("background", backgroundColor)
    put("textColor", textColor)
    put("fontSize", fontSizeSp)
    put("showTitle", showTitle)
}

fun configFromJson(json: JSONObject): WidgetConfig = WidgetConfig(
    title = json.optString("title"),
    mode = runCatching { WidgetMode.valueOf(json.getString("mode")) }.getOrDefault(WidgetMode.TEXT),
    text = json.optString("text"),
    city = json.optString("city"),
    baseCurrency = json.optString("base", "USD").ifBlank { "USD" },
    quoteCurrency = json.optString("quote", "RUB").ifBlank { "RUB" },
    backgroundColor = json.optInt("background", WidgetConfig.DEFAULT_BACKGROUND),
    textColor = json.optInt("textColor", WidgetConfig.DEFAULT_TEXT_COLOR),
    fontSizeSp = json.optInt("fontSize", 16),
    showTitle = json.optBoolean("showTitle", true),
)
