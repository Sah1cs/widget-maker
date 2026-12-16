package com.example.widgetmaker.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.util.Locale

object CurrencyRepository {
    suspend fun rate(base: String, quote: String): String = withContext(Dispatchers.IO) {
        val from = base.trim().uppercase()
        val to = quote.trim().uppercase()
        require(from.length == 3 && to.length == 3) { "Коды валют: 3 буквы, например USD" }

        val response = httpGet("https://open.er-api.com/v6/latest/$from")
        val rates = JSONObject(response).getJSONObject("rates")
        val value = rates.optDouble(to, Double.NaN)
        require(!value.isNaN()) { "Неизвестная валюта: $to" }

        "$from → $to: ${String.format(Locale.getDefault(), "%.2f", value)}"
    }
}
