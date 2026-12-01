package ru.bagsurb.schedule;
import java.time.*; import java.time.format.*; import java.util.*;
final class Data {
 static LocalDate today(){return LocalDate.now(ZoneId.of("Asia/Yekaterinburg"));}
 static String date(LocalDate d){return d.format(DateTimeFormatter.ofPattern("EEEE, d MMMM",new Locale("ru")));}
 static String day(LocalDate d){
 if(d.isBefore(LocalDate.of(2026,11,30))||d.isAfter(LocalDate.of(2026,12,5)))return "Нет подтверждённых данных на эту дату. Откройте официальный PDF.";
 return switch(d.getDayOfWeek()){
 case MONDAY -> "08:30–10:00  История · 401Ц\n10:10–11:40  История · 401Ц";
 case TUESDAY -> "10:10–11:40  Управленческие решения · 315\n12:30–14:00  Основы социального управления · 315";
 case WEDNESDAY -> "10:10–11:40  История · 102Ц\n12:30–14:00  Самоменеджмент · 205";
 case THURSDAY -> "10:10–11:40  Государственное регулирование экономики и социальной сферы · 404\n12:30–14:00  Статистика · 407\n14:10–15:40  Управленческие решения · 102Ц";
 case FRIDAY -> "10:10–11:40  Система государственного управления · 310Ц\n12:30–14:00  Система государственного управления · 310Ц\n14:10–15:40  Кураторский час";
 default -> "Нет данных о занятиях";};}
}
