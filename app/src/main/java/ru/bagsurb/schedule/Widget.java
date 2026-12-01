package ru.bagsurb.schedule;
import android.app.*;import android.appwidget.*;import android.content.*;import android.widget.*;
public class Widget extends AppWidgetProvider{
static void refresh(Context c){AppWidgetManager m=AppWidgetManager.getInstance(c);new Widget().onUpdate(c,m,m.getAppWidgetIds(new ComponentName(c,Widget.class)));}
public void onUpdate(Context c,AppWidgetManager m,int[] ids){for(int id:ids){RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.widget);v.setTextViewText(R.id.title,"ОГБ-21-3 · "+Data.date(Data.today()));v.setTextViewText(R.id.body,Data.day(c,Data.today()));PendingIntent p=PendingIntent.getActivity(c,0,new Intent(c,MainActivity.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);v.setOnClickPendingIntent(R.id.body,p);v.setOnClickPendingIntent(R.id.title,p);m.updateAppWidget(id,v);}}
}
