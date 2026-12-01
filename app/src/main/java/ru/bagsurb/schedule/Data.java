package ru.bagsurb.schedule;
import android.content.*;import java.time.*;import java.time.format.*;import java.util.*;import org.json.*;
final class Data{
static final String SITE="https://bagsurb.ru/index.php?option=com_content&view=article&id=43";
static final String[] TIMES={"08:30–10:00","10:10–11:40","12:30–14:00","14:10–15:40"};
static LocalDate today(){return LocalDate.now(ZoneId.of("Asia/Yekaterinburg"));}
static String date(LocalDate d){return d.format(DateTimeFormatter.ofPattern("EEEE, d MMMM",new Locale("ru")));}
static SharedPreferences prefs(Context c){return c.getSharedPreferences("schedule",0);}
static JSONArray rows(Context c,LocalDate d){try{return new JSONObject(prefs(c).getString("data","{}")).optJSONArray(d.toString());}catch(Exception e){return null;}}
static String day(Context c,LocalDate d){JSONArray a=rows(c,d);if(a==null)return "Нет подтверждённых данных";if(a.length()==0)return "Нет занятий";StringBuilder s=new StringBuilder();for(int i=0;i<a.length();i++){JSONObject o=a.optJSONObject(i);s.append(TIMES[o.optInt("pair")-1]).append(" · ").append(o.optString("title")).append(" · ").append(o.optString("room")).append("\n").append(o.optString("teacher")).append("\n");}return s.toString();}
}
