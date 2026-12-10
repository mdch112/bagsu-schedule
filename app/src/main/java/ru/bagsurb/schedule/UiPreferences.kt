package ru.bagsurb.schedule

import android.content.Context
import android.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.core.graphics.ColorUtils
import java.time.ZoneId
import java.time.ZonedDateTime

@Composable
internal fun rememberPressFeedback(activity: MainActivity? = null): () -> Unit {
    val context = LocalContext.current
    val owner = activity ?: context as? MainActivity
    val feedback = LocalHapticFeedback.current
    return {
        if (owner?.getPreferences(0)?.getBoolean("haptics", false) == true) {
            feedback.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }
}

internal object UiPreferences {
    private val zone = ZoneId.of("Asia/Yekaterinburg")
    fun density(a: MainActivity): Float = when(a.getPreferences(0).getInt("cardDensity",1)) { 0 -> .85f; 2 -> 1.15f; else -> 1f }
    fun motion(a: MainActivity): Int = when(a.getPreferences(0).getInt("motionLevel",0)) { 1 -> 130; 2 -> 0; else -> 260 }
    fun quiet(c: Context): Boolean {
        val prefs=c.getSharedPreferences(MainActivity::class.java.simpleName+"_preferences",Context.MODE_PRIVATE)
        val hour=ZonedDateTime.now(zone).hour
        return prefs.getBoolean("quietHours",false) && (hour>=22 || hour<7)
    }
    const val DEFAULT_LIVE_COLOR = 0xff65d88d.toInt()

    fun liveColor(a: MainActivity): Int =
        a.getPreferences(0).getInt("liveIndicatorColor", DEFAULT_LIVE_COLOR)

    fun cardOpacity(a: MainActivity, draft: Pair<String, Int>? = null): Float {
        val transparency = if (draft?.first == "cardTransparency") draft.second
            else a.getPreferences(0).getInt("cardTransparency", 15)
        return 1f - .75f * (transparency.coerceIn(0, 100) / 100f)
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
