package ru.bagsurb.schedule

import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

/** Field-based history, including compatibility with older joined-string records. */
internal object LessonChanges {
    private val keys = listOf("title", "teacher", "room", "type")
    private val labels = listOf("Дисциплина", "Преподаватель", "Аудитория", "Тип занятия")
    private val typeTail = Regex("(?iu)\\s+(ПЗ|ЛК|ЛЕК|СРС|ЛАБ|СЕМ|ЭКЗ|КОНС|ЗАЧ[ЕЁ]Т|ЛЕКЦИЯ|ПРАКТИКА|ПРАКТИЧЕСКОЕ ЗАНЯТИЕ|ДИФФЕРЕНЦИРОВАННЫЙ ЗАЧ[ЕЁ]Т)$")
    private fun clean(s: String) = s.replace(Regex("[\\s\\u00a0]+"), " ").trim()
    private fun canonical(s: String) = clean(s).lowercase(Locale.ROOT).replace('ё','е')
        .replace(Regex("\\s*\\.\\s*"), ".").trimEnd('.')
    private fun cleanRoom(s: String): String {
        if (s.trim().matches(Regex("(?iu)спорт\\s*з(?:ал)?\\.?"))) return "Спортзал"
        return s.replace(Regex("[\\s\\u00a0.]"), "").uppercase(Locale.ROOT)
            .replace('C','Ц').replace('С','Ц').replace('A','А').replace('B','В')
    }

    fun normalize(input: JSONObject): JSONObject {
        var title = clean(input.optString("title"))
        var room = cleanRoom(input.optString("room"))
        var type = clean(input.optString("type"))
        // Recover a room appended to a lesson type by earlier PDF parser versions.
        if (room.isEmpty() || type.isEmpty()) {
            val parsed = RoomParser.extract(title, "")
            val tail = typeTail.find(parsed.text)
            if (parsed.room == "Спортзал" && room.isEmpty() && tail == null) {
                room = parsed.room
                title = parsed.text
            } else if (parsed.room != null && tail != null) {
                if (room.isEmpty()) room = parsed.room
                if (type.isEmpty()) type = tail.groupValues[1]
                title = parsed.text.substring(0,tail.range.first).trim()
            } else if (type.isEmpty()) {
                val match = typeTail.find(title)
                if (match != null) {
                    type = match.groupValues[1]
                    title = title.substring(0,match.range.first).trim()
                }
            }
        }
        val teacher = Data.teacherName(input.optString("teacher"))
            .replace(Regex("(?iu)([А-ЯЁ])\\.\\s*([А-ЯЁ])\\.?$"), "$1. $2.")
        return JSONObject(input.toString()).put("title",title).put("teacher",teacher)
            .put("room",room).put("type",Data.lessonType(type,title))
    }

    private fun sortKey(o: JSONObject) = keys.joinToString("\u0001") { canonical(o.optString(it)) }
    private fun normalized(array: JSONArray?): List<JSONObject> =
        if (array == null) emptyList() else (0 until array.length()).mapNotNull { array.optJSONObject(it) }
            .map(::normalize).sortedBy(::sortKey)
    fun pair(array: JSONArray?, number: Int): JSONArray {
        val result = JSONArray()
        if (array != null) for (i in 0 until array.length()) {
            val row = array.optJSONObject(i) ?: continue
            if (row.optInt("pair") == number) result.put(normalize(row))
        }
        return result
    }
    fun normalizedRows(array: JSONArray?): JSONArray? {
        if(array == null) return null
        val out = JSONArray()
        for(i in 0 until array.length()) array.optJSONObject(i)?.let { out.put(normalize(it)) }
        return out
    }

    private fun legacy(text: String): JSONArray {
        val out = JSONArray()
        for (line in text.lines().filter { it.isNotBlank() }) {
            val fields = line.split(" · ", limit=4)
            val row = JSONObject()
            keys.forEachIndexed { index, key -> row.put(key, fields.getOrElse(index){""}) }
            out.put(normalize(row))
        }
        return out
    }
    fun before(o: JSONObject): JSONArray = o.optJSONArray("beforeLessons") ?: legacy(o.optString("before"))
    fun after(o: JSONObject): JSONArray = o.optJSONArray("afterLessons") ?: legacy(o.optString("after"))
    data class Field(val label: String, val before: String, val after: String)
    data class Detail(val kind: String, val title: String, val fields: List<Field>, val oldSummary: String, val newSummary: String)
    private fun summary(row: JSONObject): String = listOf(
        "Предмет: " + row.optString("title").ifBlank { "не указан" },
        "Преподаватель: " + row.optString("teacher").ifBlank { "не указан" },
        "Аудитория: " + row.optString("room").ifBlank { "не указана" },
        "Тип занятия: " + row.optString("type").ifBlank { "не указан" }
    ).joinToString("\n")
    private fun summary(rows: List<JSONObject>): String = rows.joinToString("\n\n") { summary(it) }
    fun heading(detail: Detail): String = if(detail.kind != "Изменено") detail.kind else
        "Изменено: " + detail.fields.joinToString(", ") { it.label.lowercase(Locale.ROOT) }

    fun detail(before: JSONArray, after: JSONArray): Detail? {
        val b = normalized(before)
        val a = normalized(after)
        if (b.map(::sortKey) == a.map(::sortKey)) return null
        if (b.size > 1 || a.size > 1) return Detail(
            if(b.isEmpty()) "Добавлено" else if(a.isEmpty()) "Отменено" else "Изменено",
            "",listOf(Field("Занятия",b.joinToString("\n",transform=::summary),a.joinToString("\n",transform=::summary))),summary(b),summary(a))
        val old = b.firstOrNull()
        val new = a.firstOrNull()
        val title = if(old == null || new == null || canonical(old.optString("title")) == canonical(new.optString("title")))
            (new ?: old)?.optString("title").orEmpty() else ""
        val fields = keys.mapIndexedNotNull { i,k ->
            val x=old?.optString(k).orEmpty(); val y=new?.optString(k).orEmpty()
            if(canonical(x)==canonical(y) || (k=="title" && title.isNotEmpty())) null else Field(labels[i],x,y)
        }
        return Detail(if(old==null) "Добавлено" else if(new==null) "Отменено" else "Изменено",title,fields,summary(b),summary(a))
    }
    fun detail(o: JSONObject): Detail? = detail(before(o),after(o))
    fun entry(date:String,pair:Int,before:JSONArray,after:JSONArray,time:String): JSONObject? {
        if(detail(before,after)==null) return null
        return JSONObject().put("date",date).put("pair",pair).put("beforeLessons",before)
            .put("afterLessons",after).put("time",time)
    }
    fun cleanHistory(source: JSONArray): JSONArray {
        val out=JSONArray()
        for(i in 0 until source.length()) {
            val o=source.optJSONObject(i) ?: continue
            if(detail(o)!=null) out.put(o)
        }
        return out
    }
    data class Group(val pairs: List<Int>, val detail: Detail)
    data class Batch(val time: String, val groups: List<Group>)
    data class Day(val date: String, val batches: List<Batch>)
    fun pairLabel(pairs: List<Int>): String =
        if (pairs.size == 1) "${pairs.first()} пара"
        else pairs.joinToString(", ") + " пары"

    /** One card per lesson date; preserve separate successive revisions within that day. */
    fun grouped(source: JSONArray): List<Day> {
        val dates = linkedMapOf<String, MutableList<JSONObject>>()
        for (i in source.length() - 1 downTo 0) {
            val item = source.optJSONObject(i) ?: continue
            if (detail(item) == null) continue
            dates.getOrPut(item.optString("date")) { mutableListOf() }.add(item)
        }
        return dates.map { (date, items) ->
            // Avoid merging two successive changes of the same pair within one minute.
            val batches = mutableListOf<MutableList<JSONObject>>()
            for (item in items) {
                val last = batches.lastOrNull()
                if (last == null || last.first().optString("time") != item.optString("time") ||
                    last.any { it.optInt("pair") == item.optInt("pair") }) {
                    batches.add(mutableListOf(item))
                } else last.add(item)
            }
            Day(date, batches.map { batch ->
                val byDetail = linkedMapOf<Detail, MutableList<Int>>()
                for (item in batch.sortedBy { it.optInt("pair") }) {
                    val d = detail(item) ?: continue
                    byDetail.getOrPut(d) { mutableListOf() }.add(item.optInt("pair"))
                }
                Batch(batch.first().optString("time"), byDetail.map { (d, pairs) -> Group(pairs.distinct(), d) })
            })
        }
    }

    fun lastCount(p: android.content.SharedPreferences, history: JSONArray): Int {
        val stored=p.getInt("lastChanges",0)
        if(stored==0) return 0
        val time=java.time.Instant.ofEpochMilli(p.getLong("lastCheck",0)).atZone(java.time.ZoneId.of("Asia/Yekaterinburg"))
            .format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))
        return (0 until history.length()).count { history.optJSONObject(it)?.optString("time")==time }.coerceAtMost(stored)
    }
}
