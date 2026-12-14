package ru.bagsurb.schedule

import android.content.Context
import android.graphics.Color
import android.content.SharedPreferences
import androidx.core.graphics.ColorUtils
import java.time.ZoneId
import java.time.ZonedDateTime

internal object UiPreferences {
    private val zone = ZoneId.of("Asia/Yekaterinburg")
    fun density(a: MainActivity): Float = when(a.getPreferences(0).getInt("cardDensity",1)) { 0 -> .85f; 2 -> 1.15f; else -> 1f }
    fun motion(a: MainActivity): Int = when(a.getPreferences(0).getInt("motionLevel",0)) { 1 -> 150; 2 -> 0; else -> 320 }
    // Activity.getPreferences() uses its local class name. Build variants have an application ID suffix.
    fun settings(context: Context): SharedPreferences = context.getSharedPreferences(
        MainActivity::class.java.name.removePrefix(context.packageName + "."), Context.MODE_PRIVATE,
    )

    fun feedback(a: MainActivity) {
        if (a.getPreferences(0).getBoolean("haptics", false)) {
            a.window.decorView.performHapticFeedback(android.view.HapticFeedbackConstants.CLOCK_TICK)
        }
    }

    fun quiet(c: Context): Boolean {
        val prefs = settings(c)
        val hour=ZonedDateTime.now(zone).hour
        return prefs.getBoolean("quietHours", false) && hour !in 7..21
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
}
