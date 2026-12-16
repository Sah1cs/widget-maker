package com.example.widgetmaker.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import androidx.work.WorkManager
import com.example.widgetmaker.data.WidgetStore

class WidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        appWidgetIds.forEach { id ->
            if (!WidgetStore.hasConfig(context, id)) {
                WidgetStore.adoptDraft(context, id)
            }
            WidgetUpdater.renderWidget(context, id)
        }
        WidgetUpdater.ensureScheduled(context)
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        appWidgetIds.forEach { WidgetStore.delete(context, it) }
    }

    override fun onEnabled(context: Context) {
        WidgetUpdater.ensureScheduled(context)
    }

    override fun onDisabled(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(WidgetUpdater.WORK_NAME)
    }
}
