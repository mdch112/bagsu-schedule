package ru.bagsurb.schedule;
import android.content.*;import java.time.*;import java.time.format.*;import java.util.*;import org.json.*;
final class LegacyData{
static final String SITE="https://bagsurb.ru/index.php?option=com_content&view=article&id=43";
static final String[] TIMES={"08:30–10:00","10:10–11:40","12:30–14:00","14:10–15:40"};
static LocalDate today(){return LocalDate.now(ZoneId.of("Asia/Yekaterinburg"));}
static String date(LocalDate d){return d.format(DateTimeFormatter.ofPattern("EEEE, d MMMM",Locale.forLanguageTag("ru")));}
static SharedPreferences prefs(Context c){return c.getSharedPreferences("schedule",0);}
static JSONArray rows(Context c,LocalDate d){try{return new JSONObject(prefs(c).getString("data","{}")).optJSONArray(d.toString());}catch(Exception e){return null;}}

static String teacherName(String value){
 String text=value==null?"":value.trim().replaceAll("\\s+"," ");
 if(text.isEmpty())return "";
 java.util.regex.Matcher m=java.util.regex.Pattern.compile("(?iu)[А-ЯЁ][а-яё]+(?:-[А-ЯЁ][а-яё]+)?\\s+[А-ЯЁ]\\.\\s*[А-ЯЁ]\\.?").matcher(text);
 java.util.List<String> names=new java.util.ArrayList<>();
 while(m.find())names.add(m.group().trim());
 if(!names.isEmpty())return android.text.TextUtils.join(", ",names);
 return text.replaceFirst("(?iu)^(?:(?:канд(?:идат)?\\.?|доктор|д-р|доцент|доц\\.?|профессор|проф\\.?|преподаватель|старший преподаватель)\\s*(?:(?:экон|юрид|истор|пед|филос|соц|полит|техн|филол)\\.?\\s*(?:наук|н\\.?)\\.?|наук)?\\s*)+","").trim();
}
static String teacherLabel(String value){String name=teacherName(value);return name.isEmpty()?"":"Преподаватель: "+name;}
static String lessonType(String type,String title){
 String value=type==null?"":type.trim();
 if(value.isEmpty()){
   String t=title==null?"":title.toLowerCase(java.util.Locale.ROOT);
   boolean credit=t.contains("зачет")||t.contains("зачёт");
   if(credit&&(t.contains("дифференцирован")||t.contains("диф.")||t.contains("дифф")))return "Дифференцированный зачёт";
   if(credit)return "Зачёт";
   if(t.contains("экзамен"))return "Экзамен";
   return "";
 }
 String normalized=value.toUpperCase(java.util.Locale.ROOT).replaceAll("[.\\s]","");
 return switch(normalized){
  case "ЛК","ЛЕК","ЛЕКЦИЯ"->"Лекция";
  case "ПЗ","ПРАКТИКА","ПРАКТИЧЕСКОЕЗАНЯТИЕ"->"Практическое занятие";
  case "СЕМ","СЕМИНАР"->"Семинар";
  case "ЛАБ","ЛАБОРАТОРНАЯ"->"Лабораторная работа";
  case "СРС"->"Самостоятельная работа";
  case "ЗАЧ","ЗАЧЕТ","ЗАЧЁТ","ЗАЧЕТСОЦЕНКОЙ","ЗАЧЁТСОЦЕНКОЙ"->"Зачёт";
  case "ДИФЗАЧЕТ","ДИФЗАЧЁТ","ДИФФЗАЧЕТ","ДИФФЗАЧЁТ","ДИФФЕРЕНЦИРОВАННЫЙЗАЧЕТ","ДИФФЕРЕНЦИРОВАННЫЙЗАЧЁТ"->"Дифференцированный зачёт";
  case "ЭКЗ","ЭКЗАМЕН"->"Экзамен";
  case "КОНС","КОНСУЛЬТАЦИЯ"->"Консультация";
  default->{
   if(normalized.contains("ЗАЧЕТ")||normalized.contains("ЗАЧЁТ"))
    yield normalized.contains("ДИФ")?"Дифференцированный зачёт":"Зачёт";
   yield value;
  }
 };
}

static String day(Context c,LocalDate d){JSONArray a=rows(c,d);if(a==null)return "Нет подтверждённых данных";if(a.length()==0)return "Нет занятий";StringBuilder s=new StringBuilder();for(int i=0;i<a.length();i++){JSONObject o=a.optJSONObject(i);if(o==null)continue;int pair=o.optInt("pair");String time=(pair>=1&&pair<=TIMES.length)?TIMES[pair-1]:"";String room=o.optString("room");String type=lessonType(o.optString("type"),o.optString("title"));String teacher=teacherLabel(o.optString("teacher"));s.append(time).append(" · ").append(o.optString("title"));if(!room.isEmpty())s.append(" · ").append(room);if(!type.isEmpty())s.append("\n").append(type);if(!teacher.isEmpty())s.append("\n").append(teacher);s.append("\n");}return s.toString();}
}
