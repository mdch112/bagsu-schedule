package ru.bagsurb.schedule

import android.content.Context
import android.content.SharedPreferences
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import org.json.JSONArray
import org.json.JSONObject

object Data {
    const val SITE = "https://bagsurb.ru/index.php?option=com_content&view=article&id=43"
    @JvmField val TIMES = arrayOf("08:30–10:00", "10:10–11:40", "12:30–14:00", "14:10–15:40")

    @JvmStatic fun today(): LocalDate = LocalDate.now(ZoneId.of("Asia/Yekaterinburg"))
    @JvmStatic fun date(d: LocalDate): String =
        d.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.forLanguageTag("ru")))
    @JvmStatic fun prefs(c: Context): SharedPreferences = c.getSharedPreferences("schedule", 0)
    private var cachedSource: String? = null
    private var cachedData: JSONObject? = null
    @JvmStatic @Synchronized fun rows(c: Context, d: LocalDate): JSONArray? = try {
        val source = prefs(c).getString("data", "{}") ?: "{}"
        if (cachedSource != source || cachedData == null) {
            cachedData = JSONObject(source)
            cachedSource = source
        }
        LessonChanges.normalizedRows(cachedData?.optJSONArray(d.toString()))
    } catch (e: Exception) { null }

    @JvmStatic fun teacherName(value: String?): String {
        val text = (value ?: "").trim().replace(Regex("\\s+"), " ")
        if (text.isEmpty()) return ""
        val pattern = Regex("(?iu)[А-ЯЁ][а-яё]+(?:-[А-ЯЁ][а-яё]+)?\\s+[А-ЯЁ]\\.\\s*[А-ЯЁ]\\.?")
        val names = pattern.findAll(text).map { it.value.trim() }.toList()
        if (names.isNotEmpty()) return names.joinToString(", ")
        return text.replaceFirst(Regex("(?iu)^(?:(?:канд(?:идат)?\\.?|доктор|д-р|доцент|доц\\.?|профессор|проф\\.?|преподаватель|старший преподаватель)\\s*(?:(?:экон|юрид|истор|пед|филос|соц|полит|техн|филол)\\.?\\s*(?:наук|н\\.?)\\.?|наук)?\\s*)+"), "").trim()
    }

    @JvmStatic fun teacherLabel(value: String?): String {
        val name = teacherName(value)
        return if (name.isEmpty()) "" else "Преподаватель: $name"
    }

    @JvmStatic fun lessonType(type: String?, title: String?): String {
        val value = type?.trim() ?: ""
        if (value.isEmpty()) {
            val t = title?.lowercase(Locale.ROOT) ?: ""
            val credit = t.contains("зачет") || t.contains("зачёт")
            if (credit && (t.contains("дифференцирован") || t.contains("диф.") || t.contains("дифф"))) return "Дифференцированный зачёт"
            if (credit) return "Зачёт"
            if (t.contains("экзамен")) return "Экзамен"
            return ""
        }
        val normalized = value.uppercase(Locale.ROOT).replace(Regex("[.\\s]"), "")
        return when (normalized) {
            "ЛК", "ЛЕК", "ЛЕКЦИЯ" -> "Лекция"
            "ПЗ", "ПРАКТИКА", "ПРАКТИЧЕСКОЕЗАНЯТИЕ" -> "Практическое занятие"
            "СЕМ", "СЕМИНАР" -> "Семинар"
            "ЛАБ", "ЛАБОРАТОРНАЯ" -> "Лабораторная работа"
            "СРС" -> "Самостоятельная работа"
            "ЗАЧ", "ЗАЧЕТ", "ЗАЧЁТ", "ЗАЧЕТСОЦЕНКОЙ", "ЗАЧЁТСОЦЕНКОЙ" -> "Зачёт"
            "ДИФЗАЧЕТ", "ДИФЗАЧЁТ", "ДИФФЗАЧЕТ", "ДИФФЗАЧЁТ", "ДИФФЕРЕНЦИРОВАННЫЙЗАЧЕТ", "ДИФФЕРЕНЦИРОВАННЫЙЗАЧЁТ" -> "Дифференцированный зачёт"
            "ЭКЗ", "ЭКЗАМЕН" -> "Экзамен"
            "КОНС", "КОНСУЛЬТАЦИЯ" -> "Консультация"
            else -> if (normalized.contains("ЗАЧЕТ") || normalized.contains("ЗАЧЁТ")) {
                if (normalized.contains("ДИФ")) "Дифференцированный зачёт" else "Зачёт"
            } else value
        }
    }

    @JvmStatic fun day(c: Context, d: LocalDate): String {
        val a = rows(c, d) ?: return "Нет подтверждённых данных"
        if (a.length() == 0) return "Нет занятий"
        val result = StringBuilder()
        for (i in 0 until a.length()) {
            val o = a.optJSONObject(i) ?: continue
            val pair = o.optInt("pair")
            val time = if (pair in 1..TIMES.size) TIMES[pair - 1] else ""
            val room = o.optString("room")
            val type = lessonType(o.optString("type"), o.optString("title"))
            val teacher = teacherLabel(o.optString("teacher"))
            result.append(time).append(" · ").append(o.optString("title"))
            if (room.isNotEmpty()) result.append(" · ").append(room)
            if (type.isNotEmpty()) result.append("\n").append(type)
            if (teacher.isNotEmpty()) result.append("\n").append(teacher)
            result.append("\n")
        }
        return result.toString()
    }
}
