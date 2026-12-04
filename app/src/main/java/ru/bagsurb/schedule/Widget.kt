package ru.bagsurb.schedule

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.util.TypedValue
import android.widget.RemoteViews

class Widget : AppWidgetProvider() {
    companion object {
        @JvmStatic
        fun refresh(c: Context) {
            val manager = AppWidgetManager.getInstance(c)
            Widget().onUpdate(c, manager, manager.getAppWidgetIds(ComponentName(c, Widget::class.java)))
        }
    }

    override fun onUpdate(c: Context, manager: AppWidgetManager, ids: IntArray) {
        val theme = c.getSharedPreferences(MainActivity::class.java.simpleName + "_preferences", Context.MODE_PRIVATE)
        val background = theme.getInt("background", 0xff15171e.toInt())
        val surface = theme.getInt("surface", 0xff252833.toInt())
        val accent = theme.getInt("accent", 0xffb9c5ff.toInt())
        val ink = theme.getInt("ink", 0xffffffff.toInt())
        val font = theme.getInt("font", 100)
        for (id in ids) {
            val views = RemoteViews(c.packageName, R.layout.widget)
            views.setTextViewText(R.id.title, "ОГБ-21-3 · " + Data.date(Data.today()))
            views.setTextViewText(R.id.body, Data.day(c, Data.today()).trim())
            views.setInt(R.id.widgetRoot, "setBackgroundColor", background)
            views.setInt(R.id.widgetCard, "setBackgroundColor", surface)
            views.setTextColor(R.id.title, accent)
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
