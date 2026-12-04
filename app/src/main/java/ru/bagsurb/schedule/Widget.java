package ru.bagsurb.schedule;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.RemoteViews;

public class Widget extends AppWidgetProvider {
    static void refresh(Context c) {
        AppWidgetManager manager = AppWidgetManager.getInstance(c);
        new Widget().onUpdate(c, manager, manager.getAppWidgetIds(new ComponentName(c, Widget.class)));
    }

    @Override public void onUpdate(Context c, AppWidgetManager manager, int[] ids) {
        SharedPreferences theme = c.getSharedPreferences(MainActivity.class.getSimpleName() + "_preferences", Context.MODE_PRIVATE);
        int background = theme.getInt("background", 0xff15171e);
        int surface = theme.getInt("surface", 0xff252833);
        int accent = theme.getInt("accent", 0xffb9c5ff);
        int ink = theme.getInt("ink", 0xffffffff);
        int font = theme.getInt("font", 100);
        for (int id : ids) {
            RemoteViews views = new RemoteViews(c.getPackageName(), R.layout.widget);
            views.setTextViewText(R.id.title, "ОГБ-21-3 · " + Data.date(Data.today()));
            views.setTextViewText(R.id.body, Data.day(c, Data.today()).trim());
            views.setInt(R.id.widgetRoot, "setBackgroundColor", background);
            views.setInt(R.id.widgetCard, "setBackgroundColor", surface);
            views.setTextColor(R.id.title, accent);
            views.setTextColor(R.id.body, ink);
            views.setTextViewTextSize(R.id.title, android.util.TypedValue.COMPLEX_UNIT_SP, Math.max(12, 16 * font / 100f));
            views.setTextViewTextSize(R.id.body, android.util.TypedValue.COMPLEX_UNIT_SP, Math.max(11, 14 * font / 100f));
            Intent open = new Intent(c, MainActivity.class);
            PendingIntent pending = PendingIntent.getActivity(c, 0, open,
                    PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.widgetRoot, pending);
            manager.updateAppWidget(id, views);
        }
    }
}
