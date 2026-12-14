package ru.bagsurb.schedule

import android.content.Context
import android.content.SharedPreferences
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import com.tom_roush.pdfbox.text.TextPosition
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.OutputStream
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.ArrayDeque
import java.util.ArrayList
import java.util.Arrays
import java.util.Collections
import java.util.Comparator
import java.util.HashMap
import java.util.HashSet
import java.util.LinkedHashMap
import java.util.LinkedHashSet
import java.util.Locale
import java.util.regex.Matcher
import java.util.regex.Pattern
import org.json.JSONArray
import org.json.JSONObject
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element

object Sync {
    private const val SCHEDULE_INDEX = "https://bagsurb.ru/index.php/education/raspisanie-zanatij"
    private const val DEFAULT_FORM_BODY = "f=1&u=1&o=1"

    private data class Response(val data: ByteArray, val lastModified: Long)

    private class Glyph(position: TextPosition) {
        val x: Float = position.x
        val y: Float = position.y
        val width: Float = position.widthDirAdj
        val text: String? = position.unicode
    }

    private class Extract : PDFTextStripper() {
        val glyphs = ArrayList<Glyph>()

        override fun processTextPosition(position: TextPosition) {
            if (position.dir == 0f) {
                val glyph = Glyph(position)
                var duplicate = false
                for (i in glyphs.size - 1 downTo 0) {
                    val old = glyphs[i]
                    if (kotlin.math.abs(old.x - glyph.x) < 0.8f &&
                        kotlin.math.abs(old.y - glyph.y) < 0.8f &&
                        old.text == glyph.text
                    ) {
                        duplicate = true
                        break
                    }
                }
                if (!duplicate) glyphs.add(glyph)
            }
            super.processTextPosition(position)
        }
    }

    private fun line(glyphs: List<Glyph>, left: Float, right: Float, y: Float): String {
        val result = StringBuilder()
        var end = -100f
        val selected = glyphs.filter { it.x >= left && it.x < right && kotlin.math.abs(it.y - y) < 2f }
            .sortedBy { it.x }
        for (glyph in selected) {
            val text = glyph.text ?: continue
            if (text.trim().isEmpty()) {
                if (result.isNotEmpty() && result.last() != ' ') result.append(' ')
            } else {
                if (glyph.x - end > 2f && result.isNotEmpty() && result.last() != ' ') result.append(' ')
                result.append(text)
            }
            end = glyph.x + glyph.width
        }
        return result.toString().trim()
    }

    private fun ys(glyphs: List<Glyph>): List<Float> {
        val values = ArrayList<Float>()
        for (glyph in glyphs) {
            if (values.none { kotlin.math.abs(it - glyph.y) < 2f }) values.add(glyph.y)
        }
        values.sort()
        return values
    }

    private fun academy(url: URL): Boolean =
        url.host.equals("bagsurb.ru", ignoreCase = true) &&
            url.userInfo == null &&
            (url.port == -1 || url.port == 80 || url.port == 443)

    private fun decodePercentOnly(value: String?): String? {
        if (value == null || '%' !in value) return value
        val output = ByteArrayOutputStream(value.length)
        var index = 0
        while (index < value.length) {
            val char = value[index]
            if (char == '%' && index + 2 < value.length) {
                val high = Character.digit(value[index + 1], 16)
                val low = Character.digit(value[index + 2], 16)
                if (high >= 0 && low >= 0) {
                    output.write((high shl 4) or low)
                    index += 3
                    continue
                }
            }
            val bytes = char.toString().toByteArray(StandardCharsets.UTF_8)
            output.write(bytes)
            index++
        }
        return String(output.toByteArray(), StandardCharsets.UTF_8)
    }

    private fun normalizeUrl(raw: String?): String {
        if (raw.isNullOrEmpty()) return ""
        return try {
            val url = URL(raw)
            val path = decodePercentOnly(url.path)
            val query = decodePercentOnly(url.query)
            URI(
                url.protocol,
                url.userInfo,
                url.host,
                url.port,
                path,
                query,
                null
            ).toASCIIString()
        } catch (_: Exception) {
            raw
        }
    }

    @Throws(IOException::class)
    private fun fetch(address: String, limit: Int, postBody: String? = null): Response {
        var url = URL(normalizeUrl(address))
        if (!academy(url)) throw IOException("Unexpected schedule host")
        if (url.protocol == "http") url = URL("https", url.host, url.file)
        return try {
            read(url, limit, 0, postBody)
        } catch (_: javax.net.ssl.SSLHandshakeException) {
            read(URL("http", url.host, url.file), limit, 0, postBody)
        }
    }

    @Throws(IOException::class)
    private fun read(url: URL, limit: Int, hops: Int, postBody: String?): Response {
        if (!academy(url) || hops > 4 || (url.protocol != "http" && url.protocol != "https")) {
            throw IOException("Invalid schedule URL")
        }
        val connection = url.openConnection() as HttpURLConnection
        connection.instanceFollowRedirects = false
        connection.useCaches = false
        connection.connectTimeout = 12000
        connection.readTimeout = 20000
        connection.setRequestProperty("User-Agent", "Mozilla/5.0")
        if (postBody != null) {
            val payload = postBody.toByteArray(StandardCharsets.UTF_8)
            connection.requestMethod = "POST"
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")
            connection.setFixedLengthStreamingMode(payload.size)
            connection.outputStream.use { it.write(payload) }
        }
        try {
            val status = connection.responseCode
            if (status in 300..399) {
                val location = connection.getHeaderField("Location") ?: throw IOException("Missing redirect")
                var next = URL(normalizeUrl(URL(url, location).toString()))
                if (!academy(next)) throw IOException("Unexpected redirect host")
                if (url.protocol == "https" && next.protocol == "http") {
                    next = URL(
                        "https",
                        next.host,
                        if (next.port == 80) -1 else next.port,
                        next.file
                    )
                }
                val nextBody = if (status == 307 || status == 308) postBody else null
                return read(next, limit, hops + 1, nextBody)
            }
            if (status != 200) throw IOException("HTTP $status")
            val lastModified = connection.lastModified
            connection.inputStream.use { input ->
                val output = ByteArrayOutputStream()
                val buffer = ByteArray(16384)
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    if (output.size() + count > limit) throw IOException("Schedule file too large")
                    output.write(buffer, 0, count)
                }
                return Response(output.toByteArray(), lastModified)
            }
        } finally {
            connection.disconnect()
        }
    }

    @Throws(IOException::class)
    private fun page(url: String): Document {
        val response = fetch(url, 4 * 1024 * 1024)
        return Jsoup.parse(ByteArrayInputStream(response.data), "UTF-8", url)
    }

    @Throws(IOException::class)
    private fun postPage(url: String, postBody: String): Document {
        val response = fetch(url, 4 * 1024 * 1024, postBody)
        return Jsoup.parse(ByteArrayInputStream(response.data), "UTF-8", url)
    }

    private fun collectPdfLinks(doc: Document, primary: MutableList<String>, secondary: MutableList<String>) {
        for (anchor in doc.select("a[href]")) {
            val raw = anchor.absUrl("href")
            if (raw.isEmpty()) continue
            val url = normalizeUrl(raw)
            val decoded = try {
                (URLDecoder.decode(url, StandardCharsets.UTF_8.name()) + " " + anchor.text())
                    .lowercase(Locale.ROOT)
            } catch (_: Exception) {
                (url + " " + anchor.text()).lowercase(Locale.ROOT)
            }
            if (!decoded.contains(".pdf")) continue
            val isGmu = decoded.contains("gmu") || decoded.contains("гму")
            val isDaytime = decoded.contains("ocka") || decoded.contains("oska") ||
                decoded.contains("ochka") || decoded.contains("очк") || decoded.contains("очная")
            if (isGmu && isDaytime) {
                if (url !in primary) primary.add(url)
            } else if (!decoded.contains("1kurs") && !decoded.contains("1 курс")) {
                if (url !in secondary) secondary.add(url)
            }
        }
    }

    private fun discoverFromForms(indexDoc: Document, primary: MutableList<String>, secondary: MutableList<String>) {
        for (form in indexDoc.select("form")) {
            val action = form.absUrl("action").ifEmpty { Data.SITE }
            val label = form.text().lowercase(Locale.ROOT)
            val row = form.closest("tr")
            val table = form.closest("table")
            val contextText = (table?.text() ?: "") + " " + (row?.text() ?: "") + " " + label
            val context = contextText.lowercase(Locale.ROOT)
            val inputs = LinkedHashMap<String, String>()
            for (input in form.select("input[name]")) {
                inputs[input.attr("name")] = input.attr("value")
            }
            val exactIds = inputs["f"] == "1" && inputs["u"] == "1" && inputs["o"] == "1"
            val matchesText = label.contains("очная") && !label.contains("заоч") &&
                context.contains("бакалавр") && context.contains("государствен")
            if (!exactIds && !matchesText) continue
            try {
                val body = StringBuilder()
                for ((key, value) in inputs) {
                    if (body.isNotEmpty()) body.append('&')
                    body.append(URLEncoder.encode(key, StandardCharsets.UTF_8.name()))
                        .append('=')
                        .append(URLEncoder.encode(value, StandardCharsets.UTF_8.name()))
                }
                collectPdfLinks(postPage(action, body.toString()), primary, secondary)
            } catch (_: Exception) {
            }
        }
    }

    @JvmStatic
    @Synchronized
    @Throws(Exception::class)
    fun run(context: Context) {
        PDFBoxResourceLoader.init(context)
        val links = ArrayList<String>()
        val secondary = ArrayList<String>()

        try {
            collectPdfLinks(postPage(Data.SITE, DEFAULT_FORM_BODY), links, secondary)
        } catch (_: Exception) {
        }

        if (links.isEmpty()) {
            try {
                val indexDoc = page(SCHEDULE_INDEX)
                collectPdfLinks(indexDoc, links, secondary)
                discoverFromForms(indexDoc, links, secondary)
            } catch (_: Exception) {
            }
        }

        if (links.isEmpty()) {
            try {
                val doc = page(Data.SITE)
                collectPdfLinks(doc, links, secondary)
                for (frame in doc.select("iframe[src]")) {
                    try {
                        collectPdfLinks(page(frame.absUrl("src")), links, secondary)
                    } catch (_: Exception) {
                    }
                }

                val visited = HashSet<String>()
                val queue = ArrayDeque<String>()
                visited.add(Data.SITE)
                for (anchor in doc.select("a[href]")) {
                    val label = anchor.text().lowercase(Locale.ROOT)
                    val url = normalizeUrl(anchor.absUrl("href"))
                    if ((url.startsWith("https://bagsurb.ru/") || url.startsWith("http://bagsurb.ru/")) &&
                        (label.contains("факультет государственного") || label.contains("бакалавриат") ||
                            label.contains("очная форма") || label == "очная")
                    ) {
                        queue.add(url)
                    }
                }
                while (queue.isNotEmpty() && visited.size < 16) {
                    val nextPage = queue.remove()
                    if (!visited.add(nextPage)) continue
                    try {
                        val sub = page(nextPage)
                        collectPdfLinks(sub, links, secondary)
                        for (anchor in sub.select("a[href]")) {
                            val url = normalizeUrl(anchor.absUrl("href"))
                            val label = anchor.text().lowercase(Locale.ROOT)
                            if (!url.startsWith("https://bagsurb.ru/") && !url.startsWith("http://bagsurb.ru/")) continue
                            if ((label.contains("факультет государственного") || label.contains("бакалавриат") ||
                                    label.contains("очная форма") || label == "очная") && url !in visited
                            ) {
                                queue.add(url)
                            }
                        }
                    } catch (_: Exception) {
                    }
                }
            } catch (_: Exception) {
            }
        }

        if (links.isEmpty() && secondary.isNotEmpty()) links.addAll(secondary)
        if (links.isEmpty()) {
            links.add(
                URI(
                    "https",
                    "bagsurb.ru",
                    "/rasp/files/Факультет государственного и муниципального управления и экономики/Уровень бакалавриата/Очная форма обучения/Raspisanie GMU OCKA 30.11-2dekabra.pdf",
                    "v=1796106184",
                    null
                ).toASCIIString()
            )
        }

        val uniqueLinks = ArrayList(LinkedHashSet(links))
        var schedulePdf: String? = null

        var diagnostic = ""
        var lastFailure: Exception? = null
        val all = JSONObject()
        val dateModTimes = HashMap<String, Long>()
        val usedCacheKeys = LinkedHashSet<String>()
        for (url in uniqueLinks.take(24)) {
            try {
                val response = fetch(url, 24 * 1024 * 1024)
                val bytes = response.data
                if (bytes.size < 5 || String(bytes, 0, 5, StandardCharsets.US_ASCII) != "%PDF-") {
                    throw IOException("Not a PDF")
                }
                val hash = Arrays.toString(java.security.MessageDigest.getInstance("SHA-256").digest(bytes))
                val key = "parsed_v5_$hash"
                usedCacheKeys.add(key)
                val prefs = Data.prefs(context)
                val saved = prefs.getString(key, null)
                val cached = saved?.let { runCatching { JSONObject(it) }.getOrNull() }
                val extracted = cached?.takeIf { it.length() > 0 } ?: run {
                    PDDocument.load(ByteArrayInputStream(bytes)).use { pdf ->
                        JSONObject().also { parse(pdf, it) }
                    }.also { parsed ->
                        if (parsed.length() > 0) {
                            prefs.edit().putString(key, parsed.toString()).apply()
                        }
                    }
                }
                if (extracted.length() > 0) {
                    val keys = extracted.keys()
                    while (keys.hasNext()) {
                        val date = keys.next()
                        val previousModified = dateModTimes[date]
                        if (!all.has(date) || (previousModified != null && response.lastModified > 0L && previousModified > 0L && response.lastModified >= previousModified)) {
                            all.put(date, extracted.get(date))
                            dateModTimes[date] = response.lastModified
                            if (schedulePdf == null || date == Data.today().toString()) schedulePdf = url
                        }
                    }
                }
            } catch (error: Exception) {
                diagnostic = "${error.javaClass.simpleName}: ${error.message}"
                lastFailure = error
            }
        }

        if (all.length() == 0) {
            throw IOException(
                "PDF: ${uniqueLinks.size} ссылок. " +
                    (if (diagnostic.isEmpty()) "Таблица ОГБ-21-3 не распознана" else diagnostic),
                lastFailure
            )
        }

        val prefs = Data.prefs(context)
        // Only repair malformed local JSON after a new schedule was parsed successfully.
        val editor = prefs.edit()
        val savedData = prefs.getString("data", null)
        val cache = try {
            JSONObject(savedData ?: "{}")
        } catch (_: org.json.JSONException) {
            editor.putString("damagedData", savedData)
            JSONObject()
        }
        val savedHistory = prefs.getString("history", null)
        val rawHistory = try {
            JSONArray(savedHistory ?: "[]")
        } catch (_: org.json.JSONException) {
            editor.putString("damagedHistory", savedHistory)
            JSONArray()
        }
        var history = LessonChanges.cleanHistory(rawHistory)
        val removedFalse = rawHistory.length() - history.length()
        val hadSchedule = cache.length() > 0
        val migrateHistory = !prefs.getBoolean("historyV2", false)
        if (migrateHistory) {
            history = JSONArray()
            editor.putBoolean("historyV2", true)
        }

        var changed = 0
        val now = LocalDateTime.now(ZoneId.of("Asia/Yekaterinburg"))
            .format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))
        val keys = all.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val before = cache.optJSONArray(key)
            val after = all.optJSONArray(key)
            if (before != null || hadSchedule) {
                for (pair in 1..4) {
                    val oldLesson = LessonChanges.pair(before, pair)
                    val newLesson = LessonChanges.pair(after, pair)
                    val entry = LessonChanges.entry(key, pair, oldLesson, newLesson, now)
                    if (entry != null) {
                        history.put(entry)
                        changed++
                    }
                }
            }
            cache.put(key, all.get(key))
        }
        while (history.length() > 200) history.remove(0)

        val unread = if (migrateHistory) 0 else prefs.getInt("unread", 0)
        schedulePdf?.let { editor.putString("pdf", it) }
        val retainedCacheKeys = usedCacheKeys.take(24).toSet()
        for (key in prefs.all.keys) {
            if (key.startsWith("parsed_") && key !in retainedCacheKeys) editor.remove(key)
        }
        // Both callers run off the main thread. Persist before reporting success or notifying.
        val persisted = editor.putString("history", history.toString())
            .putInt("lastChanges", changed)
            .putInt("unread", (unread - removedFalse).coerceAtLeast(0) + changed)
            .putLong("lastCheck", System.currentTimeMillis())
            .putString("data", cache.toString())
            .putString("status", "Обновлено: $now")
            .remove("syncDiagnostic")
            .commit()
        if (!persisted) throw IOException("Не удалось сохранить расписание")

        if (changed > 0 || (!hadSchedule && all.length() > 0)) {
            Worker.notifyScheduleChanged(context, changed, !hadSchedule && all.length() > 0)
        }
    }

    @Throws(Exception::class)
    private fun parse(pdf: PDDocument, all: JSONObject) {
        val typeExact = Pattern.compile(
            "(?iu)^((?:ДИФ(?:Ф|\\.|ФЕРЕНЦИРОВАННЫЙ)?\\s*)?ЗАЧ(?:[ЕЁ]Т)?(?:\\s+С\\s+ОЦЕНКОЙ)?|ПЗ|ЛК|ЛЕК|ЛЕКЦИЯ|СРС|ЛАБ|СЕМ|СЕМИНАР|ЭКЗ|ЭКЗАМЕН|КОНС|КОНСУЛЬТАЦИЯ|ПРАКТИКА)$"
        )
        val typeTrail = Pattern.compile(
            "(?iu)^(.+?)\\s+((?:ДИФ(?:Ф|\\.|ФЕРЕНЦИРОВАННЫЙ)?\\s*)?ЗАЧ(?:[ЕЁ]Т)?(?:\\s+С\\s+ОЦЕНКОЙ)?|ПЗ|ЛК|ЛЕК|ЛЕКЦИЯ|СРС|ЛАБ|СЕМ|СЕМИНАР|ЭКЗ|ЭКЗАМЕН|КОНС|КОНСУЛЬТАЦИЯ)$"
        )
        val groupPattern = Pattern.compile("[А-ЯЁ]{2,5}-\\d{2}-\\d")

        for (pageNumber in 1..pdf.numberOfPages) {
            val extractor = Extract()
            extractor.startPage = pageNumber
            extractor.endPage = pageNumber
            extractor.getText(pdf)
            val glyphs = extractor.glyphs
            val yValues = ys(glyphs)
            val width = pdf.getPage(pageNumber - 1).mediaBox.width
            var header = -1f
            var center = -1f
            var next = -1f
            var previous = -1f

            for (y in yValues) {
                val textLine = line(glyphs, 0f, width, y)
                if (textLine.replace(" ", "").contains("ОГБ-21-3")) {
                    header = y
                    val row = glyphs.filter { kotlin.math.abs(it.y - y) < 2f }.sortedBy { it.x }
                    val text = StringBuilder()
                    val xs = ArrayList<Float>()
                    for (glyph in row) {
                        for (character in (glyph.text ?: "")) {
                            if (character != ' ') {
                                text.append(character)
                                xs.add(glyph.x)
                            }
                        }
                    }
                    val position = text.indexOf("ОГБ-21-3")
                    if (position >= 0 && position + 7 < xs.size) {
                        center = (xs[position] + xs[position + 7]) / 2f
                        val matcher = groupPattern.matcher(text.toString())
                        while (matcher.find()) {
                            val start = matcher.start()
                            val end = matcher.end() - 1
                            if (end < xs.size) {
                                val groupCenter = (xs[start] + xs[end]) / 2f
                                if (start < position) {
                                    previous = groupCenter
                                } else if (start >= position + 8 && next < 0) {
                                    next = groupCenter
                                }
                            }
                        }
                    }
                    break
                }
            }
            if (center < 0) continue
            val half = when {
                next >= 0 -> (next - center) / 2f
                previous >= 0 -> (center - previous) / 2f
                else -> width - center
            }
            val left = center - half
            val right = center + half

            val pairY = ArrayList<Float>()
            val numbers = ArrayList<Int>()
            for (y in yValues) {
                if (y > header) {
                    val matcher = Pattern.compile(
                        "([1-4])\\s*[-–]?[яа]*\\s*пара",
                        Pattern.CASE_INSENSITIVE or Pattern.UNICODE_CASE
                    ).matcher(line(glyphs, 0f, left, y))
                    if (matcher.find()) {
                        val number = matcher.group(1)
                        if (number != null) {
                            pairY.add(y)
                            numbers.add(number.toInt())
                        }
                    }
                }
            }
            if (pairY.isEmpty()) continue

            val dayIndexes = ArrayList<Int>()
            var dayIndex = -1
            for (index in numbers.indices) {
                if (index == 0 || numbers[index] <= numbers[index - 1]) dayIndex++
                dayIndexes.add(dayIndex)
            }
            val dayCount = dayIndex + 1

            var raw = extractor.getText(pdf)
            raw = raw.replace(Regex("(?<=\\d)\\s+(?=[\\d.])"), "")
                .replace(Regex("(?<=\\.)\\s+(?=\\d)"), "")
            val dateMatcher = Pattern.compile("(\\d{2})\\.(\\d{2})\\.(20\\d{2})").matcher(raw)
            val dates = ArrayList<LocalDate>()
            while (dateMatcher.find()) {
                try {
                    val day = dateMatcher.group(1) ?: continue
                    val month = dateMatcher.group(2) ?: continue
                    val year = dateMatcher.group(3) ?: continue
                    val date = LocalDate.of(year.toInt(), month.toInt(), day.toInt())
                    if (date !in dates) dates.add(date)
                } catch (_: Exception) {
                }
            }
            dates.sort()
            if (dates.size > dayCount) {
                // Prefer dates printed in the timetable's left columns, not approval dates in the header.
                val tableDates = LinkedHashSet<LocalDate>()
                val pattern = Regex("(\\d{2})\\.(\\d{2})\\.(20\\d{2})")
                for (y in yValues) {
                    if (y < header - 2f || y > pairY.last() + 40f) continue
                    val text = line(glyphs, 0f, left, y).replace(Regex("(?<=\\d)\\s+(?=[\\d.])|(?<=\\.)\\s+(?=\\d)"), "")
                    for (match in pattern.findAll(text)) {
                        runCatching { LocalDate.of(match.groupValues[3].toInt(), match.groupValues[2].toInt(), match.groupValues[1].toInt()) }
                            .getOrNull()?.let { tableDates.add(it) }
                    }
                }
                if (tableDates.size == dayCount) {
                    dates.clear()
                    dates.addAll(tableDates.sorted())
                }
            }
            if (dates.size != dayCount) {
                // Ambiguous PDFs must not overwrite previously confirmed lessons.
                throw IOException("Строк пар: ${pairY.size}, дней: $dayCount, дат: ${dates.size}")
            }

            val temp = JSONObject()
            var valid = true
            for (index in pairY.indices) {
                val pairNumber = numbers[index]
                if (pairNumber !in 1..4) {
                    valid = false
                    break
                }
                val key = dates[dayIndexes[index]].toString()
                var entries = temp.optJSONArray(key)
                if (entries == null) {
                    entries = JSONArray()
                    temp.put(key, entries)
                }
                val top = if (index == 0) header else (pairY[index - 1] + pairY[index]) / 2f
                val step = if (index > 0) (pairY[index] - pairY[index - 1]) / 2f else 12f
                val bottom = if (index + 1 == pairY.size) pairY[index] + step
                else (pairY[index] + pairY[index + 1]) / 2f

                val lines = ArrayList<String>()
                var room = ""
                var seenTypeOrTeacher = false
                for (y in yValues) {
                    if (y > top && y < bottom) {
                        val full = line(glyphs, left, right, y)
                        val rightText = line(glyphs, right - (right - left) * 0.18f, right, y)
                        val parsed = RoomParser.extract(full, rightText, seenTypeOrTeacher)
                        if (parsed.room != null) room = parsed.room
                        val text = parsed.text
                        if (text.isNotEmpty()) {
                            lines.add(text)
                            if (typeExact.matcher(text).matches() || typeTrail.matcher(text).matches() ||
                                text.matches(Regex("(?iu)^(канд|д-р|доктор|преподаватель|старший\\s+преподаватель|доцент|профессор).*"))) {
                                seenTypeOrTeacher = true
                            }
                        }
                    }
                }
                if (lines.isEmpty()) continue

                val title = StringBuilder()
                val teacher = StringBuilder()
                var type = ""
                var afterType = false
                for (text in lines) {
                    if (typeExact.matcher(text).matches()) {
                        type = text
                        afterType = true
                    } else if (!afterType) {
                        val matcher = typeTrail.matcher(text)
                        if (matcher.matches()) {
                            val titlePart = matcher.group(1)
                            val typePart = matcher.group(2)
                            if (titlePart != null) title.append(titlePart.trim()).append(' ')
                            if (typePart != null) type = typePart.trim()
                            afterType = true
                        } else if (
                            text.matches(
                                Regex("(?iu)^(канд|д-р|доктор|преподаватель|старший\\s+преподаватель|доцент|профессор).*")
                            )
                        ) {
                            afterType = true
                            teacher.append(text).append(' ')
                        } else {
                            title.append(text).append(' ')
                        }
                    } else {
                        teacher.append(text).append(' ')
                    }
                }
                if (title.isNotEmpty()) {
                    entries.put(
                        JSONObject()
                            .put("pair", pairNumber)
                            .put("title", title.toString().trim())
                            .put("teacher", teacher.toString().trim())
                            .put("room", room)
                            .put("type", type)
                    )
                }
            }
            if (valid && temp.length() > 0) {
                val keys = temp.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    all.put(key, temp.get(key))
                }
            }
        }
    }
}
