package ru.bagsurb.schedule;

import android.content.*;
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader;
import com.tom_roush.pdfbox.pdmodel.PDDocument;
import com.tom_roush.pdfbox.text.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.*;
import java.util.regex.*;
import org.json.*;
import org.jsoup.*;
import org.jsoup.nodes.*;

final class LegacySync {
    private static final String SCHEDULE_INDEX = "https://bagsurb.ru/index.php/education/raspisanie-zanatij";
    private static final String DEFAULT_FORM_BODY = "f=1&u=1&o=1";

    static final class Response {
        final byte[] data;
        final long lastModified;

        Response(byte[] data, long lastModified) {
            this.data = data;
            this.lastModified = lastModified;
        }
    }

    static class Glyph {
        float x, y, w;
        String t;

        Glyph(TextPosition p) {
            x = p.getX();
            y = p.getY();
            w = p.getWidthDirAdj();
            t = p.getUnicode();
        }
    }

    static class Extract extends PDFTextStripper {
        List<Glyph> g = new ArrayList<>();

        Extract() throws IOException {}

        @Override
        protected void processTextPosition(TextPosition p) {
            if (p.getDir() == 0) {
                Glyph q = new Glyph(p);
                boolean duplicate = false;
                for (int i = g.size() - 1; i >= 0; i--) {
                    Glyph old = g.get(i);
                    if (Math.abs(old.x - q.x) < 0.8f && Math.abs(old.y - q.y) < 0.8f && Objects.equals(old.t, q.t)) {
                        duplicate = true;
                        break;
                    }
                }
                if (!duplicate) g.add(q);
            }
            super.processTextPosition(p);
        }
    }

    static String line(List<Glyph> g, float left, float right, float y) {
        StringBuilder s = new StringBuilder();
        float end = -100;
        List<Glyph> a = new ArrayList<>();
        for (Glyph q : g) {
            if (q.x >= left && q.x < right && Math.abs(q.y - y) < 2) a.add(q);
        }
        a.sort(Comparator.comparingDouble(q -> q.x));
        for (Glyph q : a) {
            if (q.t == null) continue;
            if (q.t.trim().isEmpty()) {
                if (s.length() > 0 && s.charAt(s.length() - 1) != ' ') s.append(' ');
            } else {
                if (q.x - end > 2 && s.length() > 0 && s.charAt(s.length() - 1) != ' ') s.append(' ');
                s.append(q.t);
            }
            end = q.x + q.w;
        }
        return s.toString().trim();
    }

    static List<Float> ys(List<Glyph> g) {
        List<Float> a = new ArrayList<>();
        for (Glyph q : g) {
            if (a.stream().noneMatch(y -> Math.abs(y - q.y) < 2)) a.add(q.y);
        }
        Collections.sort(a);
        return a;
    }

    static boolean academy(URL u) {
        return "bagsurb.ru".equalsIgnoreCase(u.getHost())
                && u.getUserInfo() == null
                && (u.getPort() == -1 || u.getPort() == 80 || u.getPort() == 443);
    }

    static String decodePercentOnly(String s) {
        if (s == null || s.indexOf('%') < 0) return s;
        ByteArrayOutputStream out = new ByteArrayOutputStream(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '%' && i + 2 < s.length()) {
                int hi = Character.digit(s.charAt(i + 1), 16);
                int lo = Character.digit(s.charAt(i + 2), 16);
                if (hi >= 0 && lo >= 0) {
                    out.write((hi << 4) | lo);
                    i += 2;
                    continue;
                }
            }
            byte[] utf8 = String.valueOf(c).getBytes(StandardCharsets.UTF_8);
            out.write(utf8, 0, utf8.length);
        }
        return new String(out.toByteArray(), StandardCharsets.UTF_8);
    }

    static String normalizeUrl(String raw) {
        if (raw == null || raw.isEmpty()) return "";
        try {
            URL u = new URL(raw);
            String path = decodePercentOnly(u.getPath());
            String query = decodePercentOnly(u.getQuery());
            return new URI(u.getProtocol(), u.getUserInfo(), u.getHost(), u.getPort(), path, query, null).toASCIIString();
        } catch (Exception e) {
            return raw;
        }
    }

    static Response fetch(String address, int limit) throws IOException {
        return fetch(address, limit, null);
    }

    static Response fetch(String address, int limit, String postBody) throws IOException {
        URL u = new URL(normalizeUrl(address));
        if (!academy(u)) throw new IOException("Unexpected schedule host");
        if ("http".equals(u.getProtocol())) u = new URL("https", u.getHost(), u.getFile());
        try {
            return read(u, limit, 0, postBody);
        } catch (javax.net.ssl.SSLHandshakeException e) {
            return read(new URL("http", u.getHost(), u.getFile()), limit, 0, postBody);
        }
    }

    static Response read(URL u, int limit, int hops, String postBody) throws IOException {
        if (!academy(u) || hops > 4 || (!"http".equals(u.getProtocol()) && !"https".equals(u.getProtocol()))) {
            throw new IOException("Invalid schedule URL");
        }
        HttpURLConnection con = (HttpURLConnection) u.openConnection();
        con.setInstanceFollowRedirects(false);
        con.setUseCaches(false);
        con.setConnectTimeout(12000);
        con.setReadTimeout(20000);
        con.setRequestProperty("User-Agent", "Mozilla/5.0");
        if (postBody != null) {
            byte[] payload = postBody.getBytes(StandardCharsets.UTF_8);
            con.setRequestMethod("POST");
            con.setDoOutput(true);
            con.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");
            con.setFixedLengthStreamingMode(payload.length);
            try (OutputStream os = con.getOutputStream()) {
                os.write(payload);
            }
        }
        try {
            int status = con.getResponseCode();
            if (status >= 300 && status < 400) {
                String loc = con.getHeaderField("Location");
                if (loc == null) throw new IOException("Missing redirect");
                URL next = new URL(normalizeUrl(new URL(u, loc).toString()));
                if (!academy(next)) throw new IOException("Unexpected redirect host");
                if ("https".equals(u.getProtocol()) && "http".equals(next.getProtocol())) {
                    next = new URL("https", next.getHost(), next.getPort() == 80 ? -1 : next.getPort(), next.getFile());
                }
                String nextBody = (status == 307 || status == 308) ? postBody : null;
                return read(next, limit, hops + 1, nextBody);
            }
            if (status != 200) throw new IOException("HTTP " + status);
            long lastModified = con.getLastModified();
            try (InputStream in = con.getInputStream(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                byte[] b = new byte[16384];
                int n;
                while ((n = in.read(b)) != -1) {
                    if (out.size() + n > limit) throw new IOException("Schedule file too large");
                    out.write(b, 0, n);
                }
                return new Response(out.toByteArray(), lastModified);
            }
        } finally {
            con.disconnect();
        }
    }

    static Document page(String url) throws IOException {
        Response r = fetch(url, 4 * 1024 * 1024, null);
        return Jsoup.parse(new ByteArrayInputStream(r.data), "UTF-8", url);
    }

    static Document postPage(String url, String postBody) throws IOException {
        Response r = fetch(url, 4 * 1024 * 1024, postBody);
        return Jsoup.parse(new ByteArrayInputStream(r.data), "UTF-8", url);
    }

    static void collectPdfLinks(Document doc, List<String> primary, List<String> secondary) {
        for (Element a : doc.select("a[href]")) {
            String raw = a.absUrl("href");
            if (raw.isEmpty()) continue;
            String u = normalizeUrl(raw);
            String decoded;
            try {
                decoded = (URLDecoder.decode(u, StandardCharsets.UTF_8.name()) + " " + a.text()).toLowerCase(Locale.ROOT);
            } catch (Exception e) {
                decoded = (u + " " + a.text()).toLowerCase(Locale.ROOT);
            }
            if (!decoded.contains(".pdf")) continue;
            boolean gmu = decoded.contains("gmu") || decoded.contains("гму");
            boolean ochn = decoded.contains("ocka") || decoded.contains("oska") || decoded.contains("ochka")
                    || decoded.contains("очк") || decoded.contains("очная");
            if (gmu && ochn) {
                if (!primary.contains(u)) primary.add(u);
            } else if (!decoded.contains("1kurs") && !decoded.contains("1 курс")) {
                if (!secondary.contains(u)) secondary.add(u);
            }
        }
    }

    static void discoverFromForms(Document indexDoc, List<String> primary, List<String> secondary) {
        for (Element form : indexDoc.select("form")) {
            String action = form.absUrl("action");
            if (action.isEmpty()) action = Data.SITE;
            String label = form.text().toLowerCase(Locale.ROOT);
            Element tr = form.closest("tr");
            Element table = form.closest("table");
            String contextText = (table != null ? table.text() : "") + " " + (tr != null ? tr.text() : "") + " " + label;
            String ctx = contextText.toLowerCase(Locale.ROOT);
            Map<String, String> inputs = new LinkedHashMap<>();
            for (Element input : form.select("input[name]")) {
                inputs.put(input.attr("name"), input.attr("value"));
            }
            boolean exactIds = "1".equals(inputs.get("f")) && "1".equals(inputs.get("u")) && "1".equals(inputs.get("o"));
            boolean matchesText = label.contains("очная") && !label.contains("заоч") && ctx.contains("бакалавр") && ctx.contains("государствен");
            if (!exactIds && !matchesText) continue;
            try {
                StringBuilder body = new StringBuilder();
                for (Map.Entry<String, String> entry : inputs.entrySet()) {
                    if (body.length() > 0) body.append('&');
                    body.append(URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8.name()))
                            .append('=')
                            .append(URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8.name()));
                }
                Document res = postPage(action, body.toString());
                collectPdfLinks(res, primary, secondary);
            } catch (Exception ignored) {
            }
        }
    }

    static synchronized void run(Context c) throws Exception {
        PDFBoxResourceLoader.init(c);
        List<String> links = new ArrayList<>();
        List<String> secondary = new ArrayList<>();

        try {
            Document postDoc = postPage(Data.SITE, DEFAULT_FORM_BODY);
            collectPdfLinks(postDoc, links, secondary);
        } catch (Exception ignored) {
        }

        if (links.isEmpty()) {
            try {
                Document indexDoc = page(SCHEDULE_INDEX);
                collectPdfLinks(indexDoc, links, secondary);
                discoverFromForms(indexDoc, links, secondary);
            } catch (Exception ignored) {
            }
        }

        if (links.isEmpty()) {
            try {
                Document doc = page(Data.SITE);
                collectPdfLinks(doc, links, secondary);
                for (Element frame : doc.select("iframe[src]")) {
                    try {
                        collectPdfLinks(page(frame.absUrl("src")), links, secondary);
                    } catch (Exception ignored) {
                    }
                }
                Set<String> visited = new HashSet<>();
                ArrayDeque<String> queue = new ArrayDeque<>();
                visited.add(Data.SITE);
                for (Element a : doc.select("a[href]")) {
                    String label = a.text().toLowerCase(Locale.ROOT);
                    String u = normalizeUrl(a.absUrl("href"));
                    if ((u.startsWith("https://bagsurb.ru/") || u.startsWith("http://bagsurb.ru/"))
                            && (label.contains("факультет государственного") || label.contains("бакалавриат")
                            || label.contains("очная форма") || label.equals("очная"))) {
                        queue.add(u);
                    }
                }
                while (!queue.isEmpty() && visited.size() < 16) {
                    String nextPage = queue.remove();
                    if (!visited.add(nextPage)) continue;
                    try {
                        Document sub = page(nextPage);
                        collectPdfLinks(sub, links, secondary);
                        for (Element a : sub.select("a[href]")) {
                            String u = normalizeUrl(a.absUrl("href"));
                            String label = a.text().toLowerCase(Locale.ROOT);
                            if (!u.startsWith("https://bagsurb.ru/") && !u.startsWith("http://bagsurb.ru/")) continue;
                            if ((label.contains("факультет государственного") || label.contains("бакалавриат")
                                    || label.contains("очная форма") || label.equals("очная")) && !visited.contains(u)) {
                                queue.add(u);
                            }
                        }
                    } catch (Exception ignored) {
                    }
                }
            } catch (Exception ignored) {
            }
        }

        if (links.isEmpty() && !secondary.isEmpty()) {
            links.addAll(secondary);
        }
        if (links.isEmpty()) {
            String fallback = new URI("https", "bagsurb.ru",
                    "/rasp/files/Факультет государственного и муниципального управления и экономики/Уровень бакалавриата/Очная форма обучения/Raspisanie GMU OCKA 30.11-2dekabra.pdf",
                    "v=1796106184", null).toASCIIString();
            links.add(fallback);
        }

        links = new ArrayList<>(new LinkedHashSet<>(links));
        Data.prefs(c).edit().putString("pdf", links.get(0)).apply();

        String diagnostic = "";
        JSONObject all = new JSONObject();
        Map<String, Long> dateModTimes = new HashMap<>();
        for (String url : links.subList(0, Math.min(links.size(), 24))) {
            try {
                Response resp = fetch(url, 24 * 1024 * 1024);
                byte[] bytes = resp.data;
                if (bytes.length < 5 || !new String(bytes, 0, 5, StandardCharsets.US_ASCII).equals("%PDF-")) {
                    throw new IOException("Not a PDF");
                }
                String hash = Arrays.toString(java.security.MessageDigest.getInstance("SHA-256").digest(bytes));
                String key = "parsed_v2_" + hash;
                JSONObject extracted;
                String saved = Data.prefs(c).getString(key, null);
                if (saved != null) {
                    extracted = new JSONObject(saved);
                } else {
                    try (PDDocument pdf = PDDocument.load(new ByteArrayInputStream(bytes))) {
                        extracted = new JSONObject();
                        parse(pdf, extracted);
                    }
                    if (extracted.length() > 0) {
                        Data.prefs(c).edit().putString(key, extracted.toString()).apply();
                    }
                }
                if (extracted.length() > 0) {
                    Iterator<String> keys = extracted.keys();
                    while (keys.hasNext()) {
                        String k = keys.next();
                        Long prevMod = dateModTimes.get(k);
                        if (!all.has(k) || (prevMod != null && resp.lastModified >= prevMod)) {
                            all.put(k, extracted.get(k));
                            dateModTimes.put(k, resp.lastModified);
                        }
                    }
                    if (extracted.has(Data.today().toString()) || Data.prefs(c).getString("pdf", "").isEmpty()) {
                        Data.prefs(c).edit().putString("pdf", url).apply();
                    }
                }
            } catch (Exception ex) {
                diagnostic = ex.getClass().getSimpleName() + ": " + ex.getMessage();
            }
        }

        if (all.length() == 0) {
            throw new IOException("PDF: " + links.size() + " ссылок. " + (diagnostic.isEmpty() ? "Таблица ОГБ-21-3 не распознана" : diagnostic));
        }

        SharedPreferences prefs = Data.prefs(c);
        JSONObject cache = new JSONObject(prefs.getString("data", "{}"));
        JSONArray history = new JSONArray(prefs.getString("history", "[]"));
        boolean hadSchedule = cache.length() > 0;
        if (!prefs.getBoolean("historyV2", false)) {
            history = new JSONArray();
            prefs.edit().putInt("unread", 0).putBoolean("historyV2", true).apply();
        }
        int changed = 0;
        String nowStr = LocalDateTime.now(ZoneId.of("Asia/Yekaterinburg"))
                .format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));
        Iterator<String> it = all.keys();
        while (it.hasNext()) {
            String k = it.next();
            JSONArray before = cache.optJSONArray(k), after = all.optJSONArray(k);
            if (before != null || hadSchedule) {
                for (int pair = 1; pair <= 4; pair++) {
                    String old = lesson(before, pair), now = lesson(after, pair);
                    if (!old.equals(now)) {
                        history.put(new JSONObject()
                                .put("date", k)
                                .put("pair", pair)
                                .put("before", old)
                                .put("after", now)
                                .put("time", nowStr));
                        changed++;
                    }
                }
            }
            cache.put(k, all.get(k));
        }
        while (history.length() > 200) history.remove(0);

        SharedPreferences.Editor editor = prefs.edit();
        for (String k : prefs.getAll().keySet()) {
            if (k.startsWith("parsed_") && !k.startsWith("parsed_v2_")) {
                editor.remove(k);
            }
        }
        editor.putString("history", history.toString())
                .putInt("lastChanges", changed)
                .putInt("unread", prefs.getInt("unread", 0) + changed)
                .putLong("lastCheck", System.currentTimeMillis())
                .putString("data", cache.toString())
                .putString("status", "Обновлено: " + nowStr)
                .apply();

        if (changed > 0 || (!hadSchedule && all.length() > 0)) {
            Worker.notifyScheduleChanged(c, changed, !hadSchedule && all.length() > 0);
        }
    }

    static String lesson(JSONArray a, int pair) {
        if (a == null) return "";
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < a.length(); i++) {
            JSONObject o = a.optJSONObject(i);
            if (o != null && o.optInt("pair") == pair) {
                if (b.length() > 0) b.append("\n");
                b.append(o.optString("title"))
                        .append(" · ").append(o.optString("teacher"))
                        .append(" · ").append(o.optString("room"))
                        .append(" · ").append(o.optString("type"));
            }
        }
        return b.toString();
    }

    static void parse(PDDocument pdf, JSONObject all) throws Exception {
        Pattern typeExact = Pattern.compile("(?iu)^((?:ДИФ(?:Ф|\\.|ФЕРЕНЦИРОВАННЫЙ)?\\s*)?ЗАЧ(?:[ЕЁ]Т)?(?:\\s+С\\s+ОЦЕНКОЙ)?|ПЗ|ЛК|ЛЕК|ЛЕКЦИЯ|СРС|ЛАБ|СЕМ|СЕМИНАР|ЭКЗ|ЭКЗАМЕН|КОНС|КОНСУЛЬТАЦИЯ|ПРАКТИКА)$");
        Pattern typeTrail = Pattern.compile("(?iu)^(.+?)\\s+((?:ДИФ(?:Ф|\\.|ФЕРЕНЦИРОВАННЫЙ)?\\s*)?ЗАЧ(?:[ЕЁ]Т)?(?:\\s+С\\s+ОЦЕНКОЙ)?|ПЗ|ЛК|ЛЕК|ЛЕКЦИЯ|СРС|ЛАБ|СЕМ|СЕМИНАР|ЭКЗ|ЭКЗАМЕН|КОНС|КОНСУЛЬТАЦИЯ)$");
        Pattern groupPattern = Pattern.compile("[А-ЯЁ]{2,5}-\\d{2}-\\d");

        for (int page = 1; page <= pdf.getNumberOfPages(); page++) {
            Extract e = new Extract();
            e.setStartPage(page);
            e.setEndPage(page);
            e.getText(pdf);
            List<Glyph> g = e.g;
            List<Float> y = ys(g);
            float width = pdf.getPage(page - 1).getMediaBox().getWidth();
            float header = -1, center = -1, next = -1, prev = -1;
            for (float v : y) {
                String l = line(g, 0, width, v);
                if (l.replace(" ", "").contains("ОГБ-21-3")) {
                    header = v;
                    List<Glyph> row = new ArrayList<>();
                    for (Glyph q : g) {
                        if (Math.abs(q.y - v) < 2) row.add(q);
                    }
                    row.sort(Comparator.comparingDouble(q -> q.x));
                    StringBuilder text = new StringBuilder();
                    List<Float> xs = new ArrayList<>();
                    for (Glyph q : row) {
                        for (char ch : q.t.toCharArray()) {
                            if (ch != ' ') {
                                text.append(ch);
                                xs.add(q.x);
                            }
                        }
                    }
                    int p = text.indexOf("ОГБ-21-3");
                    if (p >= 0 && p + 7 < xs.size()) {
                        center = (xs.get(p) + xs.get(p + 7)) / 2;
                        Matcher gm = groupPattern.matcher(text.toString());
                        while (gm.find()) {
                            int start = gm.start();
                            int end = gm.end() - 1;
                            if (end < xs.size()) {
                                float gCenter = (xs.get(start) + xs.get(end)) / 2;
                                if (start < p) {
                                    prev = gCenter;
                                } else if (start >= p + 8 && next < 0) {
                                    next = gCenter;
                                }
                            }
                        }
                    }
                    break;
                }
            }
            if (center < 0) continue;
            float half;
            if (next >= 0) {
                half = (next - center) / 2;
            } else if (prev >= 0) {
                half = (center - prev) / 2;
            } else {
                half = width - center;
            }
            float left = center - half, right = center + half;

            List<Float> pairs = new ArrayList<>();
            List<Integer> numbers = new ArrayList<>();
            for (float v : y) {
                if (v > header) {
                    Matcher m = Pattern.compile("([1-4])\\s*[-–]?[яа]*\\s*пара", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE)
                            .matcher(line(g, 0, left, v));
                    if (m.find()) {
                        String g1 = m.group(1);
                        if (g1 != null) {
                            pairs.add(v);
                            numbers.add(Integer.parseInt(g1));
                        }
                    }
                }
            }
            if (pairs.isEmpty()) continue;

            List<Integer> dayIndex = new ArrayList<>();
            int dayIdx = -1;
            for (int i = 0; i < numbers.size(); i++) {
                if (i == 0 || numbers.get(i) <= numbers.get(i - 1)) dayIdx++;
                dayIndex.add(dayIdx);
            }
            int dayCount = dayIdx + 1;

            String raw = e.getText(pdf);
            raw = raw.replaceAll("(?<=\\d)\\s+(?=[\\d.])", "").replaceAll("(?<=\\.)\\s+(?=\\d)", "");
            Matcher dm = Pattern.compile("(\\d{2})\\.(\\d{2})\\.(20\\d{2})").matcher(raw);
            List<LocalDate> dates = new ArrayList<>();
            while (dm.find()) {
                try {
                    String d1 = dm.group(1), d2 = dm.group(2), d3 = dm.group(3);
                    if (d1 != null && d2 != null && d3 != null) {
                        LocalDate d = LocalDate.of(Integer.parseInt(d3), Integer.parseInt(d2), Integer.parseInt(d1));
                        if (!dates.contains(d)) dates.add(d);
                    }
                } catch (Exception ignored) {
                }
            }
            if (dates.size() != dayCount) {
                throw new IOException("Строк пар: " + pairs.size() + ", дней: " + dayCount + ", дат: " + dates.size());
            }
            Collections.sort(dates);

            JSONObject temp = new JSONObject();
            boolean valid = true;
            for (int i = 0; i < pairs.size(); i++) {
                int pairNum = numbers.get(i);
                if (pairNum < 1 || pairNum > 4) {
                    valid = false;
                    break;
                }
                String key = dates.get(dayIndex.get(i)).toString();
                JSONArray a = temp.optJSONArray(key);
                if (a == null) {
                    a = new JSONArray();
                    temp.put(key, a);
                }
                float top = i == 0 ? header : (pairs.get(i - 1) + pairs.get(i)) / 2;
                float step = i > 0 ? (pairs.get(i) - pairs.get(i - 1)) / 2 : 12f;
                float bottom = i + 1 == pairs.size() ? pairs.get(i) + step : (pairs.get(i) + pairs.get(i + 1)) / 2;

                List<String> lines = new ArrayList<>();
                String room = "";
                for (float v : y) {
                    if (v > top && v < bottom) {
                        String t = line(g, left, right - (right - left) * 0.14f, v);
                        String roomText = line(g, right - (right - left) * 0.14f, right, v).replaceAll("\\s+", "");
                        if (roomText.matches("\\d{2,4}[Цц]?\\.?")) room = roomText;
                        if (!t.isEmpty()) {
                            Matcher rm = Pattern.compile("\\s+(\\d{2,4}[Цц]?)\\.?$").matcher(t);
                            if (rm.find()) {
                                String rg = rm.group(1);
                                if (rg != null) room = rg;
                                t = t.substring(0, rm.start()).trim();
                            }
                            if (!t.isEmpty()) lines.add(t);
                        }
                    }
                }
                if (lines.isEmpty()) continue;

                StringBuilder title = new StringBuilder(), teacher = new StringBuilder();
                String type = "";
                boolean after = false;
                for (String t : lines) {
                    if (typeExact.matcher(t).matches()) {
                        type = t;
                        after = true;
                    } else if (!after) {
                        Matcher tm = typeTrail.matcher(t);
                        if (tm.matches()) {
                            String g1 = tm.group(1);
                            String g2 = tm.group(2);
                            if (g1 != null) title.append(g1.trim()).append(" ");
                            if (g2 != null) type = g2.trim();
                            after = true;
                        } else if (t.matches("(?iu)^(канд|д-р|доктор|преподаватель|старший\\s+преподаватель|доцент|профессор).*")) {
                            after = true;
                            teacher.append(t).append(" ");
                        } else {
                            title.append(t).append(" ");
                        }
                    } else {
                        teacher.append(t).append(" ");
                    }
                }
                if (title.length() > 0) {
                    a.put(new JSONObject()
                            .put("pair", pairNum)
                            .put("title", title.toString().trim())
                            .put("teacher", teacher.toString().trim())
                            .put("room", room)
                            .put("type", type));
                }
            }
            if (valid && temp.length() > 0) {
                Iterator<String> k = temp.keys();
                while (k.hasNext()) {
                    String key = k.next();
                    all.put(key, temp.get(key));
                }
            }
        }
    }
}
