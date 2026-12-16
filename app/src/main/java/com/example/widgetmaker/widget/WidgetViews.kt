package com.example.widgetmaker.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import com.example.widgetmaker.MainActivity
import com.example.widgetmaker.R
import com.example.widgetmaker.data.WidgetConfig
import com.example.widgetmaker.data.WidgetMode
import com.example.widgetmaker.data.WidgetStore

object WidgetViews {

    fun remoteViews(context: Context, appWidgetId: Int): RemoteViews {
        val config = WidgetStore.configOrDefault(context, appWidgetId)
        val views = RemoteViews(context.packageName, R.layout.widget_layout)

        views.setInt(R.id.widget_root, "setBackgroundColor", config.backgroundColor)

        val titleVisible = config.showTitle && config.title.isNotBlank()
        views.setViewVisibility(R.id.widget_title, if (titleVisible) View.VISIBLE else View.GONE)
        if (titleVisible) {
            views.setTextViewText(R.id.widget_title, config.title)
            views.setTextColor(R.id.widget_title, config.textColor)
            views.setTextViewTextSize(
                R.id.widget_title,
                TypedValue.COMPLEX_UNIT_SP,
                config.fontSizeSp * 0.85f
            )
        }

        views.setTextViewText(R.id.widget_content, contentText(context, appWidgetId, config))
        views.setTextColor(R.id.widget_content, config.textColor)
        views.setTextViewTextSize(
            R.id.widget_content,
            TypedValue.COMPLEX_UNIT_SP,
            config.fontSizeSp.toFloat()
        )

        val updated = WidgetStore.updatedAt(context, appWidgetId)
        val showFooter = config.mode != WidgetMode.TEXT && updated != null
        views.setViewVisibility(R.id.widget_footer, if (showFooter) View.VISIBLE else View.GONE)
        if (showFooter) {
            views.setTextViewText(R.id.widget_footer, "обновлено $updated")
            views.setTextColor(R.id.widget_footer, mutedColor(config.textColor))
        }

        val openApp = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_root, openApp)

        val refresh = PendingIntent.getBroadcast(
            context,
            appWidgetId,
            Intent(context, RefreshReceiver::class.java)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_refresh, refresh)

        return views
    }

    private fun contentText(context: Context, appWidgetId: Int, config: WidgetConfig): String =
        when (config.mode) {
            WidgetMode.TEXT -> config.text.ifBlank { context.getString(R.string.empty_widget_hint) }
            else -> WidgetStore.cachedData(context, appWidgetId)
                ?: context.getString(R.string.updating_hint)
        }

    private fun mutedColor(color: Int): Int = (color and 0xFFFFFF) or 0x99000000.toInt()
}
