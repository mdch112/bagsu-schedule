package ru.bagsurb.schedule

import android.app.AlertDialog
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.view.Gravity
import android.content.ContentUris
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.content.pm.Signature
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.core.content.FileProvider
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Arrays
import java.util.Date
import java.util.Locale
import java.util.Objects

object AppUpdate {
    const val API = "https://api.github.com/repos/mdch112/bagsu-schedule/releases?per_page=30"

    private var checking = false
    private var downloading = false

    @JvmStatic
    fun prefs(activity: MainActivity) = activity.getSharedPreferences("app_update", 0)

    @JvmStatic
    @Throws(Exception::class)
    fun installed(activity: MainActivity): Long {
        val info = activity.packageManager.getPackageInfo(activity.packageName, 0)
        return if (Build.VERSION.SDK_INT >= 28) info.longVersionCode else info.versionCode.toLong()
    }

    @JvmStatic
    fun available(activity: MainActivity): Boolean {
        if (local(activity)) return false
        return try {
            prefs(activity).getLong("available", 0) > installed(activity)
        } catch (_: Exception) {
            false
        }
    }

    @JvmStatic
    fun local(activity: MainActivity): Boolean = activity.packageName.endsWith(".local")

    @JvmStatic
    @Throws(Exception::class)
    fun installedName(activity: MainActivity): String =
        activity.packageManager.getPackageInfo(activity.packageName, 0).versionName ?: ""

    @JvmStatic
    fun name(version: Long): String = when {
        version >= 1000 -> "Сборка ${version - 1000}"
        version >= 161 -> "Альфа 1.${version - 161}"
        else -> "Сборка ${version - 100}"
    }

    @JvmStatic
    fun releaseName(release: JSONObject, version: Long): String {
        val title = release.optString("name")
        val end = title.indexOf(" · build ")
        return if (title.startsWith("BAGSU ") && end > 6) title.substring(6, end) else name(version)
    }

    @JvmStatic
    @Throws(Exception::class)
    fun installedDisplay(activity: MainActivity): String {
        val version = installed(activity)
        return installedName(activity) + if (local(activity)) "" else if (version >= 1000) {
            " · сборка ${version - 1000}"
        } else {
            " · код $version"
        }
    }

    @JvmStatic
    fun cached(activity: MainActivity, version: Long): File =
        File(File(activity.cacheDir, "updates"), "BAGSU-$version.apk")

    @JvmStatic
    fun filename(version: Long): String {
        val versionLabel = when {
            version >= 1000 -> "Build-${version - 1000}"
            version >= 161 -> "Alpha-1.${version - 161}"
            else -> "Build-${version - 100}"
        }
        return "BAGSU-Juice-$versionLabel.apk"
    }

    @JvmStatic
    fun publicFile(activity: MainActivity, version: Long): Uri? {
        if (Build.VERSION.SDK_INT < 29) return null
        val base = android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI
        return try {
            activity.contentResolver.query(
                base,
                arrayOf("_id"),
                "_display_name=? AND relative_path=? AND is_pending=0",
                arrayOf(filename(version), "Download/BAGSU/"),
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) ContentUris.withAppendedId(base, cursor.getLong(0)) else null
            }
        } catch (_: Exception) {
            null
        }
    }

    @JvmStatic
    fun saved(activity: MainActivity, version: Long): Boolean =
        cached(activity, version).isFile || publicFile(activity, version) != null

    @JvmStatic
    @Throws(Exception::class)
    fun publish(activity: MainActivity, apk: File, version: Long) {
        if (Build.VERSION.SDK_INT < 29 || publicFile(activity, version) != null) return
        val values = ContentValues().apply {
            put("_display_name", filename(version))
            put("mime_type", "application/vnd.android.package-archive")
            put("relative_path", "Download/BAGSU/")
            put("is_pending", 1)
        }
        val uri = activity.contentResolver.insert(
            android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI,
            values
        ) ?: throw IOException("Cannot create Downloads file")
        try {
            FileInputStream(apk).use { input ->
                val output = activity.contentResolver.openOutputStream(uri)
                    ?: throw IOException("Cannot write Downloads file")
                output.use { input.copyTo(it, 65536) }
            }
            values.clear()
            values.put("is_pending", 0)
            activity.contentResolver.update(uri, values, null, null)
        } catch (error: Exception) {
            activity.contentResolver.delete(uri, null, null)
            throw error
        }
    }

    @JvmStatic
    fun label(activity: MainActivity): String {
        if (local(activity)) return "Открыть опубликованные версии"
        return if (available(activity)) {
            if (saved(activity, prefs(activity).getLong("available", 0))) {
                "Установить обновление"
            } else {
                "Доступно обновление · скачать"
            }
        } else {
            "Проверить обновления приложения"
        }
    }

    @JvmStatic
    @Throws(Exception::class)
    fun connect(url: String): HttpURLConnection {
        if (!url.startsWith("https://")) throw IOException("HTTPS required")
        return (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15000
            readTimeout = 30000
            setRequestProperty("User-Agent", "BAGSU-Android")
            setRequestProperty("Accept", "application/vnd.github+json")
        }
    }

    @JvmStatic
    fun info(activity: MainActivity): String = try {
        val checkedAt = prefs(activity).getLong("checked", 0)
        installedDisplay(activity) + if (local(activity)) {
            " · локальная сборка"
        } else {
            val formatted = if (checkedAt == 0L) {
                "ещё не проводилась"
            } else {
                SimpleDateFormat("dd.MM HH:mm", Locale.forLanguageTag("ru")).format(Date(checkedAt))
            }
            " · Последняя проверка: $formatted"
        }
    } catch (_: Exception) {
        "Версия неизвестна"
    }

    class UpdateProgress(private val dialog: AlertDialog, private val bar: ProgressBar, private val percent: TextView?) {
        fun setTitle(title: String) { dialog.setTitle(title) }
        var isIndeterminate: Boolean
            get() = bar.isIndeterminate
            set(value) { bar.isIndeterminate = value; percent?.text = if (value) "" else "${bar.progress}%" }
        var max: Int
            get() = bar.max
            set(value) { bar.max = value }
        var progress: Int
            get() = bar.progress
            set(value) { bar.progress = value; percent?.text = "${value}%" }
        fun dismiss() { if (dialog.isShowing) dialog.dismiss() }
    }

    @JvmStatic
    fun progress(activity: MainActivity, title: String, horizontal: Boolean): UpdateProgress {
        val theme = if (activity.contrast(activity.bg) == -1)
            android.R.style.Theme_Material_Dialog_Alert else android.R.style.Theme_Material_Light_Dialog_Alert
        val builder = AlertDialog.Builder(activity, theme)
        val context = builder.context
        val dp = context.resources.displayMetrics.density
        val content = LinearLayout(context).apply {
            orientation = if (horizontal) LinearLayout.VERTICAL else LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding((24*dp).toInt(), (16*dp).toInt(), (24*dp).toInt(), (20*dp).toInt())
        }
        val bar = ProgressBar(context, null, if (horizontal) android.R.attr.progressBarStyleHorizontal else android.R.attr.progressBarStyle).apply {
            isIndeterminate = true
            max = 100
        }
        val label = TextView(context).apply {
            text = if (horizontal) "" else "Пожалуйста, подождите…"
            setPadding(if (horizontal) 0 else (16*dp).toInt(), 0, 0, 0)
        }
        content.addView(bar, if (horizontal) LinearLayout.LayoutParams(-1, -2) else LinearLayout.LayoutParams((36*dp).toInt(), (36*dp).toInt()))
        content.addView(label, LinearLayout.LayoutParams(-1, -2))
        val dialog = builder.setTitle(title).setView(content).setCancelable(false).create()
        dialog.show()
        return UpdateProgress(dialog, bar, if (horizontal) label else null)
    }

    @JvmStatic
    fun close(activity: MainActivity, dialog: UpdateProgress?) {
        if (!activity.isDestroyed) runCatching { dialog?.dismiss() }
    }

    @JvmStatic
    fun check(activity: MainActivity, manual: Boolean) {
        if (local(activity)) return
        if (!manual && System.currentTimeMillis() - prefs(activity).getLong("checked", 0) < 86400000L) return
        if (checking) {
            if (manual) Toast.makeText(activity, "Проверка уже выполняется", Toast.LENGTH_SHORT).show()
            return
        }
        checking = true
        val dialog = if (manual) progress(activity, "Проверяем обновления…", false) else null

        Thread {
            try {
                val current = installed(activity)
                var best = 0L
                var link: String? = null
                var bestName: String? = null
                val currentName = installedDisplay(activity)
                val connection = connect("$API&_=${System.currentTimeMillis()}")
                connection.useCaches = false
                connection.setRequestProperty("Cache-Control", "no-cache")
                if (connection.responseCode != 200) {
                    val status = connection.responseCode
                    connection.disconnect()
                    throw IOException("GitHub HTTP $status")
                }
                try {
                    connection.inputStream.use { input ->
                        val output = ByteArrayOutputStream()
                        input.copyTo(output, 8192)
                        val releases = JSONArray(output.toString(StandardCharsets.UTF_8.name()))
                        for (i in 0 until releases.length()) {
                            val release = releases.getJSONObject(i)
                            val tag = release.optString("tag_name")
                            if (release.optBoolean("draft") || !tag.matches(Regex("juice-[0-9]+"))) continue
                            val version = 1000 + tag.substring(6).toLong()
                            val assets = release.optJSONArray("assets") ?: continue
                            for (j in 0 until assets.length()) {
                                val asset = assets.getJSONObject(j)
                                val assetUrl = asset.optString("browser_download_url")
                                if (
                                    version > best &&
                                    asset.optString("name") == "BAGSU-Juice.apk" &&
                                    assetUrl.startsWith("https://github.com/mdch112/bagsu-schedule/releases/download/")
                                ) {
                                    best = version
                                    link = assetUrl
                                    bestName = releaseName(release, version)
                                }
                            }
                        }
                    }
                } finally {
                    connection.disconnect()
                }

                if (best == 0L) throw IOException("No published APK found")
                val latestName = bestName ?: name(best)
                val downloadUrl = link
                prefs(activity).edit()
                    .putLong("checked", System.currentTimeMillis())
                    .putLong("available", best)
                    .putString("link", downloadUrl)
                    .putString("available_name", latestName)
                    .apply()
                val updateUrl = if (best > current) downloadUrl else null
                val version = best

                activity.runOnUiThread {
                    checking = false
                    close(activity, dialog)
                    if (activity.isFinishing || activity.isDestroyed) return@runOnUiThread
                    if (manual && activity.editing) activity.appearance()
                    if (manual) {
                        if (updateUrl == null) {
                            AlertDialog.Builder(activity)
                                .setTitle("Проверка обновлений")
                                .setMessage(
                                    "Установленная версия: $currentName\nПоследняя на GitHub: $latestName\n" +
                                        if (current == version) "Установлена актуальная версия" else "Установленная версия новее опубликованной"
                                )
                                .setPositiveButton("OK", null)
                                .show()
                        } else {
                            AlertDialog.Builder(activity)
                                .setTitle("Доступно обновление")
                                .setMessage(
                                    "Установленная версия: $currentName\nДоступная сборка: $latestName\n" +
                                        "Скачать и установить? На Android 10 и новее APK сохраняется в Загрузки/BAGSU."
                                )
                                .setNegativeButton("Позже", null)
                                .setPositiveButton(if (saved(activity, version)) "Установить" else "Скачать") { _, _ ->
                                    download(activity, updateUrl, version)
                                }
                                .show()
                        }
                    } else if (updateUrl != null && !activity.editing && !activity.changesPage) {
                        activity.show()
                    }
                }
            } catch (error: Exception) {
                activity.runOnUiThread {
                    checking = false
                    close(activity, dialog)
                    if (activity.isFinishing || activity.isDestroyed) return@runOnUiThread
                    if (manual) {
                        AlertDialog.Builder(activity)
                            .setTitle("Не удалось проверить обновления")
                            .setMessage(UpdateStatus.message(activity,error,false))
                            .setPositiveButton("Повторить") { _, _ -> check(activity, true) }
                            .setNeutralButton("GitHub") { _, _ ->
                                activity.startActivity(
                                    Intent(
                                        Intent.ACTION_VIEW,
                                        Uri.parse("https://github.com/mdch112/bagsu-schedule/releases")
                                    )
                                )
                            }
                            .setNegativeButton("Закрыть", null)
                            .show()
                    }
                }
            }
        }.start()
    }

    @JvmStatic
    fun action(activity: MainActivity) {
        if (local(activity)) {
            activity.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/mdch112/bagsu-schedule/releases"))
            )
            return
        }
        val version = prefs(activity).getLong("available", 0)
        if (available(activity) && saved(activity, version)) {
            val url = prefs(activity).getString(
                "link",
                "https://github.com/mdch112/bagsu-schedule/releases/download/juice-${version - 1000}/BAGSU-Juice.apk"
            ) ?: ""
            download(activity, url, version)
        } else {
            check(activity, true)
        }
    }

    @JvmStatic
    fun download(activity: MainActivity, url: String, version: Long) {
        if (downloading) return
        downloading = true
        val dialog = progress(activity, "Подготовка обновления", true)

        Thread {
            try {
                val apk = cached(activity, version)
                val parent = apk.parentFile
                if (parent != null && !parent.exists() && !parent.mkdirs()) {
                    throw IOException("Cannot create update directory")
                }

                val existing = publicFile(activity, version)
                if (!apk.isFile && existing != null) {
                    try {
                        val input = activity.contentResolver.openInputStream(existing)
                            ?: throw IOException("Cannot read Downloads file")
                        val output = FileOutputStream(apk)
                        input.use { source -> output.use { source.copyTo(it, 65536) } }
                    } catch (_: Exception) {
                        if (apk.exists() && !apk.delete()) apk.deleteOnExit()
                    }
                }

                if (apk.isFile) {
                    try {
                        validate(activity, apk, version)
                        publish(activity, apk, version)
                        activity.runOnUiThread {
                            downloading = false
                            close(activity, dialog)
                            if (!activity.isFinishing && !activity.isDestroyed) install(activity, apk)
                        }
                        return@Thread
                    } catch (_: Exception) {
                        if (apk.exists() && !apk.delete()) apk.deleteOnExit()
                    }
                }

                if (parent != null && !parent.exists() && !parent.mkdirs()) {
                    throw IOException("Cannot create update directory")
                }
                val temporary = File(apk.path + ".part.apk")
                val connection = connect(url)
                val length: Long
                try {
                    length = connection.contentLengthLong
                    connection.inputStream.use { input ->
                        FileOutputStream(temporary).use { output ->
                            activity.runOnUiThread {
                                dialog.setTitle("Скачиваем обновление")
                                dialog.isIndeterminate = length <= 0
                                dialog.max = 100
                            }
                            val buffer = ByteArray(65536)
                            var total = 0L
                            var last = -1
                            while (true) {
                                val count = input.read(buffer)
                                if (count < 0) break
                                total += count
                                if (total > 150L * 1024 * 1024) throw IOException("APK too large")
                                output.write(buffer, 0, count)
                                if (length > 0) {
                                    val percent = minOf(100L, total * 100 / length).toInt()
                                    if (percent != last) {
                                        last = percent
                                        activity.runOnUiThread { dialog.progress = percent }
                                    }
                                }
                            }
                        }
                    }
                } finally {
                    connection.disconnect()
                }

                activity.runOnUiThread {
                    dialog.setTitle("Проверяем подпись APK")
                    dialog.isIndeterminate = true
                }
                validate(activity, temporary, version)
                if (!temporary.renameTo(apk)) throw IOException("Cannot save APK")
                publish(activity, apk, version)

                activity.runOnUiThread {
                    downloading = false
                    close(activity, dialog)
                    if (!activity.isFinishing && !activity.isDestroyed) {
                        if (activity.editing) activity.appearance()
                        install(activity, apk)
                    }
                }
            } catch (error: Exception) {
                activity.runOnUiThread {
                    downloading = false
                    close(activity, dialog)
                    if (activity.isFinishing || activity.isDestroyed) return@runOnUiThread
                    Toast.makeText(
                        activity,
                        UpdateStatus.message(activity,error,true),
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }.start()
    }

    @JvmStatic
    @Suppress("DEPRECATION")
    @Throws(Exception::class)
    fun validate(activity: MainActivity, apk: File, version: Long) {
        val manager = activity.packageManager
        val flags = if (Build.VERSION.SDK_INT >= 28) {
            PackageManager.GET_SIGNING_CERTIFICATES
        } else {
            PackageManager.GET_SIGNATURES
        }
        val old = manager.getPackageInfo(activity.packageName, flags)
        val next = manager.getPackageArchiveInfo(apk.absolutePath, flags)
        val nextVersion = if (Build.VERSION.SDK_INT >= 28) next?.longVersionCode else next?.versionCode?.toLong()
        if (next == null || !Objects.equals(activity.packageName, next.packageName) || nextVersion != version) {
            throw IOException("Wrong APK")
        }

        val oldSignatures: Array<Signature>
        val nextSignatures: Array<Signature>
        if (Build.VERSION.SDK_INT >= 28) {
            val oldSigning = old.signingInfo ?: throw IOException("Missing signature")
            val nextSigning = next.signingInfo ?: throw IOException("Missing signature")
            oldSignatures = oldSigning.apkContentsSigners
            nextSignatures = nextSigning.apkContentsSigners
        } else {
            oldSignatures = old.signatures ?: emptyArray()
            nextSignatures = next.signatures ?: emptyArray()
        }
        if (!Arrays.equals(oldSignatures, nextSignatures)) throw IOException("Signature mismatch")
    }

    @JvmStatic
    fun install(activity: MainActivity, apk: File) {
        if (!activity.packageManager.canRequestPackageInstalls()) {
            AlertDialog.Builder(activity)
                .setTitle("Разрешение на установку")
                .setMessage(
                    "Android требует разрешить установку из Багсу. После этого вернитесь и нажмите «Установить обновление». Повторная загрузка не нужна."
                )
                .setNegativeButton("Позже", null)
                .setPositiveButton("Настройки") { _, _ ->
                    activity.startActivity(
                        Intent(
                            android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                            Uri.parse("package:${activity.packageName}")
                        )
                    )
                }
                .show()
            return
        }
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(
                FileProvider.getUriForFile(activity, activity.packageName + ".updates", apk),
                "application/vnd.android.package-archive"
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        activity.startActivity(intent)
    }
}
