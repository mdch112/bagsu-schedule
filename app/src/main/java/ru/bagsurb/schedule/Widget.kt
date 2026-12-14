package ru.bagsurb.schedule

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import androidx.compose.ui.graphics.toArgb
import android.content.Intent
import android.util.TypedValue
import android.widget.RemoteViews

class Widget : AppWidgetProvider() {
    companion object {
        @JvmStatic
        fun refresh(c: Context) {
            try {
                val manager = AppWidgetManager.getInstance(c)
                val ids = manager.getAppWidgetIds(ComponentName(c, Widget::class.java))
                if (ids.isNotEmpty()) Widget().onUpdate(c, manager, ids)
            } catch (error: RuntimeException) {
                android.util.Log.w("BagsuWidget", "Widget refresh failed", error)
            }
        }
    }

    override fun onUpdate(c: Context, manager: AppWidgetManager, ids: IntArray) {
        val theme = UiPreferences.settings(c)
        val reference = ThemePreferences.referencePalette(c, theme)
        val background = reference?.bg?.toArgb() ?: theme.getInt("background", 0xff15171e.toInt())
        val surface = reference?.surface?.toArgb() ?: theme.getInt("surface", 0xff252833.toInt())
        val accent = reference?.accent?.toArgb() ?: theme.getInt("accent", 0xffb9c5ff.toInt())
        val ink = reference?.ink?.toArgb() ?: theme.getInt("ink", 0xffffffff.toInt())
        val font = theme.getInt("font", 100)
        for (id in ids) {
            val views = RemoteViews(c.packageName, R.layout.widget)
            views.setTextViewText(R.id.title, "ОГБ-21-3 · " + Data.date(Data.today()))
            views.setTextViewText(R.id.body, Data.day(c, Data.today()).trim())
            views.setInt(R.id.widgetRoot, "setBackgroundColor", background)
            views.setInt(R.id.widgetCard, "setBackgroundColor", surface)
            views.setTextColor(R.id.title, UiPreferences.readable(accent, background, 4.5))
            views.setTextColor(R.id.body, ink)
            views.setTextViewTextSize(R.id.title, TypedValue.COMPLEX_UNIT_SP, maxOf(12f, 16 * font / 100f))
            views.setTextViewTextSize(R.id.body, TypedValue.COMPLEX_UNIT_SP, maxOf(11f, 14 * font / 100f))
            val open = Intent(c, MainActivity::class.java)
            val pending = PendingIntent.getActivity(c, 0, open, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
            views.setOnClickPendingIntent(R.id.widgetRoot, pending)
            manager.updateAppWidget(id, views)
        }
    }
}
