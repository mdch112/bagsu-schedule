package ru.bagsurb.schedule;
import android.content.*;import java.time.*;import java.time.format.*;import java.util.*;import org.json.*;
final class Data{
static final String SITE="https://bagsurb.ru/index.php?option=com_content&view=article&id=43";
static final String[] TIMES={"08:30–10:00","10:10–11:40","12:30–14:00","14:10–15:40"};
static LocalDate today(){return LocalDate.now(ZoneId.of("Asia/Yekaterinburg"));}
static String date(LocalDate d){return d.format(DateTimeFormatter.ofPattern("EEEE, d MMMM",new Locale("ru")));}
static SharedPreferences prefs(Context c){return c.getSharedPreferences("schedule",0);}
static JSONArray rows(Context c,LocalDate d){try{return new JSONObject(prefs(c).getString("data","{}")).optJSONArray(d.toString());}catch(Exception e){return null;}}

static String teacherName(String value){
 String text=value==null?"":value.trim().replaceAll("\\s+"," ");
 if(text.isEmpty())return "";
 java.util.regex.Matcher m=java.util.regex.Pattern.compile("(?iu)[А-ЯЁ][а-яё]+(?:[-][А-ЯЁ][а-яё]+)?\\s+[А-ЯЁ]\\.\\s*[А-ЯЁ]\\.?").matcher(text);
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
   if(credit&&t.contains("дифференцирован"))return "Дифференцированный зачёт";
   if(credit)return "Зачёт";
   if(t.contains("экзамен"))return "Экзамен";
   return "";
 }
 String normalized=value.toUpperCase(java.util.Locale.ROOT).replaceAll("[.\\s]","");
 switch(normalized){
  case "ЛК":case "ЛЕК":case "ЛЕКЦИЯ":return "Лекция";
  case "ПЗ":case "ПРАКТИКА":case "ПРАКТИЧЕСКОЕЗАНЯТИЕ":return "Практическое занятие";
  case "СЕМ":case "СЕМИНАР":return "Семинар";
  case "ЛАБ":case "ЛАБОРАТОРНАЯ":return "Лабораторная работа";
  case "СРС":return "Самостоятельная работа";
  case "ЗАЧ":case "ЗАЧЕТ":case "ЗАЧЁТ":return "Зачёт";
  case "ДИФЗАЧЕТ":case "ДИФЗАЧЁТ":return "Дифференцированный зачёт";
  case "ЭКЗ":case "ЭКЗАМЕН":return "Экзамен";
  case "КОНС":case "КОНСУЛЬТАЦИЯ":return "Консультация";
  default:return value;
 }
}

static String day(Context c,LocalDate d){JSONArray a=rows(c,d);if(a==null)return "Нет подтверждённых данных";if(a.length()==0)return "Нет занятий";StringBuilder s=new StringBuilder();for(int i=0;i<a.length();i++){JSONObject o=a.optJSONObject(i);s.append(TIMES[o.optInt("pair")-1]).append(" · ").append(o.optString("title")).append(" · ").append(o.optString("room")).append("\n").append(lessonType(o.optString("type"),o.optString("title"))).append("\n").append(teacherLabel(o.optString("teacher"))).append("\n");}return s.toString();}
}
