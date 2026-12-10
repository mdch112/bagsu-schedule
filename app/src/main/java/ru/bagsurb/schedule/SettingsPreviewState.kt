package ru.bagsurb.schedule

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

internal class SettingsPreviewState {
    var trigger by mutableIntStateOf(0)
        private set
    var draft by mutableStateOf<Pair<String,Int>?>(null)
        private set
    fun changed() { trigger++ }
    fun update(key:String,value:Int) { draft=key to value; changed() }
    fun finish() { draft=null; changed() }
}
internal val LocalSettingsPreview = staticCompositionLocalOf<SettingsPreviewState?> { null }

internal fun scheduleBackgroundColors(
    a: MainActivity, draft: Pair<String, Int>? = null, applySaturation: Boolean = true
): IntArray {
    val p = a.getPreferences(0)
    val style = a.getBgStyle(p)
    val dark = a.isDarkTheme(p)
    val neutral = if (dark) 0xff101113.toInt() else 0xfffafafb.toInt()
    val key = draft?.first
    val isCustom = key == "background" || a.getPaletteMode(p) == MainActivity.PALETTE_CUSTOM
    val first = if (key == "background") draft.second else p.getInt("source_background", a.bg)
    val second = p.getInt("source_background2", a.bg2)
    val customStops = if (style == MainActivity.BG_GRADIENT) a.loadGradientStops(p) else null
    val colors = when {
        style == MainActivity.BG_PURE -> IntArray(2) { if (isCustom) first else neutral }
        customStops != null -> customStops.clone().also { if (key == "background") it[0] = first }
        style == MainActivity.BG_GRADIENT && isCustom ->
            intArrayOf(first, if (second != first) second else a.tone(first, a.secondaryAccent, .22f))
        isCustom && style == MainActivity.BG_SOFT ->
            intArrayOf(a.tone(neutral, first, .32f), a.tone(neutral, first, .12f))
        isCustom -> intArrayOf(first, first)
        else -> intArrayOf(first, second)
    }
    if (draft != null && key?.startsWith("gradientStop:") == true) {
        key.substringAfter(':').toIntOrNull()?.takeIf { it in colors.indices }?.let { colors[it] = draft.second }
    }
    if (!applySaturation || style == MainActivity.BG_PURE) return colors
    val rawAmount = if (key == "backgroundSaturation") draft.second
        else p.getInt("backgroundSaturation", 100)
    val amount = rawAmount.coerceIn(0, 100) / 100f
    return IntArray(colors.size) { a.tone(neutral, colors[it], amount) }
}

internal fun previewGradientColors(a: MainActivity, draft: Pair<String, Int>? = null): IntArray =
    if (draft == null) a.bgGradientColors.clone() else scheduleBackgroundColors(a, draft)

internal fun Modifier.scheduleGradient(a:MainActivity, colors:IntArray=previewGradientColors(a), angle:Int=a.getGradientDegrees(a.getPreferences(0))):Modifier {
    val palette=colors.map{Color(it)}
    val radians=Math.toRadians(angle.toDouble())
    return drawWithCache {
        val dx=sin(radians).toFloat()
        val dy=-cos(radians).toFloat()
        val radius=(abs(dx)*size.width+abs(dy)*size.height)/2f
        val center=Offset(size.width/2f,size.height/2f)
        val vector=Offset(dx*radius,dy*radius)
        val brush=Brush.linearGradient(palette.ifEmpty{listOf(Color(a.bg),Color(a.bg2))}.let{if(it.size==1)it+it else it},center-vector,center+vector)
        onDrawBehind { drawRect(brush) }
    }
}
internal fun pullRefreshSpace(fraction:Float,busy:Boolean) = if(!busy && fraction>.02f) (30f+18f*fraction.coerceIn(0f,1.2f)).dp else 0.dp
@Composable internal fun PullRefreshPill(fraction:Float,busy:Boolean,background:Color,ink:Color,modifier:Modifier=Modifier) {
    if(!busy && fraction>.02f) {
        Surface(modifier=modifier.padding(top=2.dp),color=background.copy(alpha=1f),shape=RoundedCornerShape(18.dp),
            border=BorderStroke(1.dp,ink.copy(alpha=.18f))) {
            Text(if(fraction>=1f)"Отпустите для обновления" else "Потяните для обновления",fontSize=11.sp,fontWeight=FontWeight.Medium,
                color=ink,modifier=Modifier.padding(horizontal=12.dp,vertical=5.dp))
        }
    }
}
