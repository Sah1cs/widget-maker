package com.example.widgetmaker.ui

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.widgetmaker.data.WidgetConfig
import com.example.widgetmaker.data.WidgetMode
import com.example.widgetmaker.data.WidgetStore
import com.example.widgetmaker.widget.WidgetProvider

const val NEW_WIDGET_ID = -1

fun modeLabel(mode: WidgetMode): String = when (mode) {
    WidgetMode.TEXT -> "Текст"
    WidgetMode.WEATHER -> "Погода"
    WidgetMode.CURRENCY -> "Курс валют"
}

@Composable
fun WidgetListScreen(onOpenEditor: (Int) -> Unit) {
    val context = LocalContext.current
    var configs by remember { mutableStateOf<Map<Int, WidgetConfig>>(emptyMap()) }
    var draft by remember { mutableStateOf<WidgetConfig?>(null) }

    LaunchedEffect(Unit) {
        configs = WidgetStore.allConfigs(context)
        draft = WidgetStore.draft(context)
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                configs = WidgetStore.allConfigs(context)
                draft = WidgetStore.draft(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = { onOpenEditor(NEW_WIDGET_ID) }) {
                Text("＋ Создать виджет")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Widget Maker", style = MaterialTheme.typography.headlineMedium)

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        "Как добавить виджет на экран",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Создайте виджет кнопкой ниже, затем нажмите «На главный экран» " +
                            "и подтвердите в системном окне. Или добавьте виджет долгим нажатием " +
                            "на рабочем столе → Виджеты → Widget Maker.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            draft?.let { pending ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            pending.title.ifBlank { "Черновик виджета" },
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            "Ещё не добавлен на экран",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { onOpenEditor(NEW_WIDGET_ID) }) {
                                Text("Редактировать")
                            }
                            Button(onClick = { pinDraftToHomeScreen(context) }) {
                                Text("На главный экран")
                            }
                        }
                    }
                }
            }

            Text("Виджеты на экране", style = MaterialTheme.typography.titleMedium)
            if (configs.isEmpty()) {
                Text(
                    "Пока нет добавленных виджетов.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            configs.toSortedMap().forEach { (id, config) ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenEditor(id) }
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            config.title.ifBlank { "Виджет #$id" },
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            modeLabel(config.mode),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(72.dp))
        }
    }
}

private fun pinDraftToHomeScreen(context: Context) {
    if (WidgetStore.draft(context) == null) return
    val manager = AppWidgetManager.getInstance(context)
    if (!manager.isRequestPinAppWidgetSupported) {
        Toast.makeText(
            context,
            "Лаунчер не поддерживает добавление виджетов из приложения",
            Toast.LENGTH_LONG
        ).show()
        return
    }
    manager.requestPinAppWidget(ComponentName(context, WidgetProvider::class.java), null, null)
    Toast.makeText(
        context,
        "Подтвердите добавление виджета в открывшемся окне",
        Toast.LENGTH_LONG
    ).show()
}
