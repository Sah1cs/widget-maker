package com.example.widgetmaker.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.CoroutineWorker
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.widgetmaker.data.CurrencyRepository
import com.example.widgetmaker.data.WeatherRepository
import com.example.widgetmaker.data.WidgetMode
import com.example.widgetmaker.data.WidgetStore
import java.util.concurrent.TimeUnit

object WidgetUpdater {
    const val WORK_NAME = "widget_refresh"
    private const val EXTRA_WIDGET_ID = "app_widget_id"

    fun ensureScheduled(context: Context) {
        val request = PeriodicWorkRequestBuilder<RefreshWorker>(30, TimeUnit.MINUTES).build()
        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.KEEP, request)
    }

    fun refreshNow(context: Context, appWidgetId: Int) {
        val request = OneTimeWorkRequestBuilder<RefreshWorker>()
            .setInputData(workDataOf(EXTRA_WIDGET_ID to appWidgetId))
            .build()
        WorkManager.getInstance(context).enqueue(request)
    }

    fun renderWidget(context: Context, appWidgetId: Int) {
        AppWidgetManager.getInstance(context)
            .updateAppWidget(appWidgetId, WidgetViews.remoteViews(context, appWidgetId))
    }
}

class RefreshWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val singleId = inputData.getInt(EXTRA_WIDGET_ID, -1).takeIf { it != -1 }
        val ids = singleId?.let(::listOf)
            ?: WidgetStore.allConfigs(applicationContext).keys.toList()

        ids.forEach { id ->
            runCatching { refreshWidget(applicationContext, id) }
        }
        return Result.success()
    }

    private suspend fun refreshWidget(context: Context, appWidgetId: Int) {
        val config = WidgetStore.configOrDefault(context, appWidgetId)
        val text = when (config.mode) {
            WidgetMode.TEXT -> config.text
            WidgetMode.WEATHER -> WeatherRepository.weather(config.city)
            WidgetMode.CURRENCY -> CurrencyRepository.rate(config.baseCurrency, config.quoteCurrency)
        }
        WidgetStore.saveData(context, appWidgetId, text)
        WidgetUpdater.renderWidget(context, appWidgetId)
    }
}
