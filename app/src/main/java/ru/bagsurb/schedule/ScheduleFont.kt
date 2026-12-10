package ru.bagsurb.schedule

import android.graphics.Typeface
import android.net.Uri
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardCopyOption

internal object ScheduleFont {
    const val CUSTOM = 4
    private const val KEY = "scheduleFont"
    private const val FILE_NAME = "custom_font.ttf"
    private const val MAX_BYTES = 16 * 1024 * 1024

    val names = listOf("Системный (по умолчанию)", "Классический (Serif)",
        "Моноширинный (Mono)", "Плотный (жирный акцент)", "Свой шрифт (.ttf / .otf)")

    fun selection(a: MainActivity): Int {
        val prefs = a.getPreferences(0)
        return prefs.getInt(KEY, if (prefs.getBoolean("fontClear", false)) 3 else 0).coerceIn(names.indices)
    }

    fun select(a: MainActivity, index: Int) {
        a.getPreferences(0).edit().putInt(KEY, index).apply()
    }

    fun hasCustom(a: MainActivity): Boolean = file(a).isFile

    fun reset(a: MainActivity) {
        file(a).delete()
        val prefs = a.getPreferences(0)
        prefs.edit().remove("customFontStamp").putInt(KEY, 0).apply()
    }

    private fun file(a: MainActivity) = File(a.filesDir, FILE_NAME)

    suspend fun import(a: MainActivity, uri: Uri) = withContext(Dispatchers.IO) {
        val temp = File.createTempFile("schedule-font-", ".tmp", a.filesDir)
        try {
            val stream = a.contentResolver.openInputStream(uri) ?: throw IOException("Файл недоступен")
            stream.use { input ->
                temp.outputStream().use { output ->
                    val buffer = ByteArray(8192)
                    var size = 0
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        size += count
                        if (size > MAX_BYTES) throw IOException("Файл больше 16 МБ")
                        output.write(buffer, 0, count)
                    }
                }
            }
            if (Typeface.Builder(temp).build() == null) throw IOException("Файл не является шрифтом TTF или OTF")
            Files.move(temp.toPath(), file(a).toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
            a.getPreferences(0).edit().putInt(KEY, CUSTOM).putLong("customFontStamp", System.nanoTime()).apply()
        } finally {
            temp.delete()
        }
    }

    @Composable
    fun Content(a: MainActivity, compact: Boolean = false, content: @Composable () -> Unit) {
        val mode = selection(a)
        val stamp = a.getPreferences(0).getLong("customFontStamp", 0)
        val family = remember(a, mode, stamp) {
            when (mode) {
                1 -> FontFamily.Serif
                2 -> FontFamily.Monospace
                CUSTOM -> runCatching { Typeface.Builder(file(a)).build()?.let { FontFamily(it) } }
                    .getOrNull() ?: FontFamily.SansSerif
                else -> FontFamily.SansSerif
            }
        }
        val base = LocalTextStyle.current
        val style = base.copy(
            fontFamily = family,
            fontWeight = if (mode == 3) FontWeight.Bold else FontWeight.Normal,
            lineHeight = if (compact) TextUnit.Unspecified else base.lineHeight,
            platformStyle = if (compact) PlatformTextStyle(includeFontPadding = false) else base.platformStyle
        )
        CompositionLocalProvider(LocalTextStyle provides style, content = content)
    }
}
