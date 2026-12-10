package ru.bagsurb.schedule

/** Extract only plausible room tokens; keep the rest of the lesson line intact. */
internal object RoomParser {
    data class Result(val text: String, val room: String?)
    private const val TOKEN = "[0-9](?:[\\s\\u00a0]*[0-9]){1,3}(?:[\\s\\u00a0]*[ЦцCcСсАаБбВвAaBb])?"
    private val whole = Regex("^($TOKEN)\\.?$")
    private val labeled = Regex("(?iu)(?:^|\\s)(?:ауд(?:итория)?\\.?|каб(?:инет)?\\.?)\\s*[:№]?\\s*($TOKEN)\\.?$")
    private val trailing = Regex("(?iu)\\s+($TOKEN)\\.?$")
    private val strongTrailing = Regex("(?iu)\\s+([0-9](?:[\\s\\u00a0]*[0-9]){1,3}[\\s\\u00a0]*[ЦцCcСсАаБбВвAaBb])\\.?$")
    private val teacher = Regex("(?iu)[А-ЯЁ][а-яё]+(?:-[А-ЯЁ][а-яё]+)?\\s+[А-ЯЁ]\\.\\s*[А-ЯЁ]\\.?")
    private val lessonType = Regex("(?iu)(?:^|\\s)(?:ПЗ|ЛК|ЛЕК|СРС|ЛАБ|СЕМ|ЭКЗ|КОНС|ЗАЧ[ЕЁ]Т|ЛЕКЦИЯ|ПРАКТИКА)$")
    private fun normalized(s: String) = s.replace(Regex("[\\s\\u00a0]+"), "").uppercase(java.util.Locale.ROOT)
        .replace('C','Ц').replace('С','Ц').replace('A','А').replace('B','В')
    private fun valid(s: String): Boolean {
        val n = s.takeWhile { it.isDigit() }.toIntOrNull() ?: return false
        return n > 0 && n !in 1900..2099 // avoid mistaking a year for an auditorium
    }
    fun extract(full: String, right: String, allowBareTrailing: Boolean = false): Result {
        val text = full.trim().replace(Regex("\\s+\\.$"), ".")
        val gym = Regex("(?iu)(?:^|\\s)(?:(?:ауд(?:итория)?\\.?|каб(?:инет)?\\.?)\\s*[:№]?\\s*)?спорт\\s*з(?:ал)?\\.?$").find(text)
        if (gym != null) return Result(text.substring(0, gym.range.first).trim(), "Спортзал")
        val explicit = labeled.find(text)
        if (explicit != null) {
            val value = normalized(explicit.groupValues[1])
            if (valid(value)) return Result(text.substring(0,explicit.range.first).trim(),value)
        }
        val isolated = whole.matchEntire(text)
        if (isolated != null) {
            val value = normalized(isolated.groupValues[1])
            if (valid(value)) return Result("",value)
        }
        val tail = trailing.find(text)
        if (tail != null) {
            val value = normalized(tail.groupValues[1])
            val before = text.substring(0,tail.range.first).trim()
            val rightMatch = whole.matchEntire(right.trim())
            val rightValue = rightMatch?.groupValues?.get(1)?.let(::normalized)
            val recognized = rightValue == value || strongTrailing.find(text) != null ||
                allowBareTrailing || teacher.containsMatchIn(before) || lessonType.containsMatchIn(before)
            if (recognized && valid(value)) return Result(before,value)
        }
        // Some PDFs insert whitespace between glyphs of a right-aligned room.
        val compactRight = normalized(right.trim().trimEnd('.'))
        if (whole.matches(compactRight) && valid(compactRight)) {
            val suffix = compactRight.map { Regex.escape(it.toString()) }.joinToString("[\\s\\u00a0]*")
            val match = Regex("(?iu)(?:^|\\s)$suffix\\.?$").find(text)
            if (match != null) return Result(text.substring(0,match.range.first).trim(),compactRight)
        }
        return Result(text,null)
    }
}
