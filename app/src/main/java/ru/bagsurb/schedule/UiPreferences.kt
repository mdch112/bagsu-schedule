package ru.bagsurb.schedule

import android.content.Context
import android.graphics.Color
import androidx.core.graphics.ColorUtils
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

internal object UiPreferences {
    private val zone = ZoneId.of("Asia/Yekaterinburg")
    fun density(a: MainActivity): Float = when(a.getPreferences(0).getInt("cardDensity",1)) { 0 -> .85f; 2 -> 1.15f; else -> 1f }
    fun motion(a: MainActivity): Int = when(a.getPreferences(0).getInt("motionLevel",0)) { 1 -> 130; 2 -> 0; else -> 260 }
    fun quiet(c: Context): Boolean {
        val prefs=c.getSharedPreferences(MainActivity::class.java.simpleName+"_preferences",Context.MODE_PRIVATE)
        val hour=ZonedDateTime.now(zone).hour
        return prefs.getBoolean("quietHours",false) && (hour>=22 || hour<7)
    }
    fun readable(fg: Int,bg: Int,ratio: Double): Int {
        val background=bg or 0xff000000.toInt()
        val original=fg or 0xff000000.toInt()
        if(ColorUtils.calculateContrast(original,background)>=ratio) return original
        val target=if(ColorUtils.calculateContrast(Color.WHITE,background)>ColorUtils.calculateContrast(Color.BLACK,background)) Color.WHITE else Color.BLACK
        for(i in 1..20) {
            val value=ColorUtils.blendARGB(original,target,i/20f)
            if(ColorUtils.calculateContrast(value,background)>=ratio) return value
        }
        return target
    }
    fun timing(day: LocalDate,pair: Int,now: java.time.LocalDateTime = ZonedDateTime.now(zone).toLocalDateTime()): Pair<Boolean,String?> {
        if(day.isBefore(now.toLocalDate())) return true to null
        if(day!=now.toLocalDate()) return false to null
        val parts=Data.TIMES.getOrNull(pair-1)?.split("–") ?: return false to null
        if(parts.size!=2)return false to null
        val start=runCatching{LocalTime.parse(parts[0])}.getOrNull() ?: return false to null
        val end=runCatching{LocalTime.parse(parts[1])}.getOrNull() ?: return false to null
        val minute=now.hour*60+now.minute
        val s=start.hour*60+start.minute
        val e=end.hour*60+end.minute
        return when { minute>=e -> true to null; minute>=s -> false to "До конца: ${e-minute} мин"; else -> false to "До начала: ${s-minute} мин" }
    }
}
