package ru.bagsurb.schedule

import androidx.compose.foundation.background
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

internal class SettingsPreviewState {
    var showCredit by mutableStateOf(false)
    var draft by mutableStateOf<Pair<String,Int>?>(null)
        private set
    fun update(key:String,value:Int) { draft=key to value }
    fun finish() { draft=null }
}
internal val LocalSettingsPreview = staticCompositionLocalOf<SettingsPreviewState?> { null }

internal fun Modifier.scheduleBackground(a: MainActivity): Modifier {
    val reference = ThemePreferences.referencePalette(a, a.getPreferences(0))
    return when {
        reference != null -> background(reference.bg)
        a.bgGradientColors.all { it == a.bg } -> background(Color(a.bg))
        else -> scheduleGradient(a)
    }
}

internal fun Modifier.scheduleGradient(a:MainActivity, colors:IntArray=a.bgGradientColors, angle:Int=a.getGradientDegrees(a.getPreferences(0))):Modifier {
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

internal fun Modifier.settingsBackground(a: MainActivity, preview: SettingsPreviewState): Modifier = composed {
    // Limit invalidation during a drag to the backdrop and the preview.
    val draft = preview.draft
    if (draft?.first == "bgBrightness" || draft?.first == "themeContrast") {
        scheduleGradient(a, ThemeLoader.resolve(a, a.getPreferences(0), draft).stops)
    } else {
        scheduleBackground(a)
    }
}
