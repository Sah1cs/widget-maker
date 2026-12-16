package com.example.widgetmaker.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.widgetmaker.data.WidgetConfig
import com.example.widgetmaker.data.WidgetMode
import com.example.widgetmaker.data.WidgetStore
import com.example.widgetmaker.widget.WidgetUpdater

private val BACKGROUND_PRESETS = listOf(
    0xFF101014, 0xFF1E1E28, 0xFF2D2D3A, 0xFF0B3D91, 0xFF1B5E20,
    0xFFB71C1C, 0xFF4A148C, 0xFFE65100, 0xFF00695C, 0xFF880E4F,
    0xFFF5F5F5, 0xFFE0E0E0
).map { it.toInt() }

private val TEXT_PRESETS = listOf(
    0xFFFFFFFF, 0xFF000000, 0xFFFFD54F, 0xFF80CBC4, 0xFFEF9A9A, 0xFF90CAF9
).map { it.toInt() }

private fun alphaOf(color: Int): Int = (color ushr 24) and 0xFF
private fun rgbOf(color: Int): Int = color and 0xFFFFFF
private fun withAlpha(rgb: Int, alpha: Int): Int = (alpha shl 24) or (rgb and 0xFFFFFF)

@Composable
fun EditorScreen(widgetId: Int, onDone: () -> Unit) {
    val context = LocalContext.current
    val initial = remember(widgetId) {
        if (widgetId == NEW_WIDGET_ID) {
            WidgetStore.draft(context) ?: WidgetConfig()
        } else {
            WidgetStore.configOrDefault(context, widgetId)
        }
    }
    var config by remember(widgetId) { mutableStateOf(initial) }
    var backgroundAlpha by remember(widgetId) {
        mutableFloatStateOf(alphaOf(initial.backgroundColor) / 255f)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onDone) { Text("← Назад") }
            Spacer(modifier = Modifier.weight(1f))
            Button(onClick = {
                if (widgetId == NEW_WIDGET_ID) {
                    WidgetStore.saveDraft(context, config)
                } else {
                    WidgetStore.save(context, widgetId, config)
                    if (config.mode == WidgetMode.TEXT) {
                        WidgetUpdater.renderWidget(context, widgetId)
                    } else {
                        WidgetUpdater.refreshNow(context, widgetId)
                    }
                }
                onDone()
            }) {
                Text("Сохранить")
            }
        }

        WidgetPreview(config, modifier = Modifier.fillMaxWidth())

        OutlinedTextField(
            value = config.title,
            onValueChange = { config = config.copy(title = it) },
            label = { Text("Заголовок") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Text("Данные", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = config.mode == WidgetMode.TEXT,
                onClick = { config = config.copy(mode = WidgetMode.TEXT) },
                label = { Text("Текст") }
            )
            FilterChip(
                selected = config.mode == WidgetMode.WEATHER,
                onClick = { config = config.copy(mode = WidgetMode.WEATHER) },
                label = { Text("Погода") }
            )
            FilterChip(
                selected = config.mode == WidgetMode.CURRENCY,
                onClick = { config = config.copy(mode = WidgetMode.CURRENCY) },
                label = { Text("Курс") }
            )
        }
        when (config.mode) {
            WidgetMode.TEXT -> OutlinedTextField(
                value = config.text,
                onValueChange = { config = config.copy(text = it) },
                label = { Text("Текст на виджете") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
            WidgetMode.WEATHER -> OutlinedTextField(
                value = config.city,
                onValueChange = { config = config.copy(city = it) },
                label = { Text("Город, например Москва") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            WidgetMode.CURRENCY -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = config.baseCurrency,
                    onValueChange = { config = config.copy(baseCurrency = it.uppercase().take(3)) },
                    label = { Text("Из") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = config.quoteCurrency,
                    onValueChange = { config = config.copy(quoteCurrency = it.uppercase().take(3)) },
                    label = { Text("В") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Text("Цвет фона", style = MaterialTheme.typography.titleMedium)
        ColorRow(
            colors = BACKGROUND_PRESETS,
            selectedRgb = rgbOf(config.backgroundColor),
            onSelect = { rgb ->
                config = config.copy(
                    backgroundColor = withAlpha(rgb, (backgroundAlpha * 255).toInt().coerceIn(0, 255))
                )
            }
        )
        Text("Прозрачность фона: ${(backgroundAlpha * 100).toInt()}%")
        Slider(
            value = backgroundAlpha,
            onValueChange = {
                backgroundAlpha = it
                config = config.copy(
                    backgroundColor = withAlpha(
                        rgbOf(config.backgroundColor),
                        (it * 255).toInt().coerceIn(0, 255)
                    )
                )
            }
        )

        Text("Цвет текста", style = MaterialTheme.typography.titleMedium)
        ColorRow(
            colors = TEXT_PRESETS,
            selectedRgb = rgbOf(config.textColor),
            onSelect = { rgb -> config = config.copy(textColor = withAlpha(rgb, 255)) }
        )

        Text("Размер текста: ${config.fontSizeSp} sp")
        Slider(
            value = config.fontSizeSp.toFloat(),
            onValueChange = { config = config.copy(fontSizeSp = it.toInt().coerceIn(12, 32)) },
            valueRange = 12f..32f
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = config.showTitle,
                onCheckedChange = { config = config.copy(showTitle = it) }
            )
            Text("Показывать заголовок")
        }

        if (widgetId == NEW_WIDGET_ID) {
            OutlinedButton(
                onClick = { onDone() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Черновик можно будет добавить на экран из списка")
            }
        }
    }
}

@Composable
private fun WidgetPreview(config: WidgetConfig, modifier: Modifier = Modifier) {
    Column(
        modifier
            .background(Color(config.backgroundColor), MaterialTheme.shapes.medium)
            .padding(12.dp)
    ) {
        if (config.showTitle && config.title.isNotBlank()) {
            Text(
                config.title,
                color = Color(config.textColor),
                fontSize = (config.fontSizeSp * 0.85f).sp
            )
            Spacer(modifier = Modifier.height(4.dp))
        }
        Text(
            text = previewText(config),
            color = Color(config.textColor),
            fontSize = config.fontSizeSp.sp
        )
    }
}

private fun previewText(config: WidgetConfig): String = when (config.mode) {
    WidgetMode.TEXT -> config.text.ifBlank { "Ваш текст здесь" }
    WidgetMode.WEATHER -> "${config.city.ifBlank { "Москва" }}: +12°, ясно ☀️"
    WidgetMode.CURRENCY -> "${config.baseCurrency.ifBlank { "USD" }} → ${config.quoteCurrency.ifBlank { "RUB" }}: 92,34"
}

@Composable
private fun ColorRow(
    colors: List<Int>,
    selectedRgb: Int,
    onSelect: (Int) -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.horizontalScroll(rememberScrollState())
    ) {
        colors.forEach { color ->
            val selected = rgbOf(color) == selectedRgb
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(Color(color), CircleShape)
                    .border(
                        width = if (selected) 3.dp else 1.dp,
                        color = if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outline
                        },
                        shape = CircleShape
                    )
                    .clickable { onSelect(rgbOf(color)) }
            )
        }
    }
}
