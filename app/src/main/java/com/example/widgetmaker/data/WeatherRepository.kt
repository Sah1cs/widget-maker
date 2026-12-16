package com.example.widgetmaker.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.util.Locale

object WeatherRepository {
    suspend fun weather(city: String): String = withContext(Dispatchers.IO) {
        val trimmedCity = city.trim()
        require(trimmedCity.isNotEmpty()) { "Укажите город" }

        val geocoding = httpGet(
            "https://geocoding-api.open-meteo.com/v1/search" +
                "?name=${urlEncode(trimmedCity)}&count=1&language=ru&format=json"
        )
        val location = JSONObject(geocoding)
            .optJSONArray("results")
            ?.optJSONObject(0)
            ?: throw IOException("Город не найден: $trimmedCity")

        val latitude = location.getDouble("latitude")
        val longitude = location.getDouble("longitude")
        val name = location.optString("name", trimmedCity)

        val forecast = httpGet(
            "https://api.open-meteo.com/v1/forecast" +
                "?latitude=$latitude&longitude=$longitude&current=temperature_2m,weather_code"
        )
        val current = JSONObject(forecast).getJSONObject("current")
        val temperature = String.format(Locale.getDefault(), "%+.0f", current.getDouble("temperature_2m"))
        "${name}: $temperature°, ${describe(current.optInt("weather_code"))}"
    }

    private fun describe(code: Int): String = when (code) {
        0 -> "ясно ☀️"
        1, 2 -> "переменная облачность 🌤️"
        3 -> "пасмурно ☁️"
        45, 48 -> "туман 🌫️"
        in 51..57 -> "морось 🌦️"
        in 61..67 -> "дождь 🌧️"
        in 71..77 -> "снег ❄️"
        in 80..82 -> "ливень 🌧️"
        85, 86 -> "снегопад 🌨️"
        in 95..99 -> "гроза ⛈️"
        else -> "погода"
    }
}
