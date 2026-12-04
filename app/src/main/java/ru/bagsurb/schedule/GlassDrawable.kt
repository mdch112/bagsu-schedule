package ru.bagsurb.schedule

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.Rect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.graphics.drawable.Drawable
import android.os.PowerManager
import android.view.View
import androidx.annotation.RequiresApi

@RequiresApi(33)
class GlassDrawable(
    private val context: Context,
    private val radius: Float,
    private val base: Int,
    private val end: Int,
    @Suppress("UNUSED_PARAMETER") accent: Int,
    private val tint: Int,
    private val prefs: SharedPreferences
) : Drawable() {
    // Optical bevel model adapted from Glisse, Copyright (c) 2026 Kelvin Zhang, MIT.
    companion object {
        private const val SOURCE =
            "uniform shader under; uniform float2 size; uniform float2 origin; uniform float radius; uniform float density; uniform float bend; uniform float dispersion; uniform float frost; uniform float shine; uniform float opacity; uniform float quality; uniform float3 tint;" +
                "half3 sampleAt(float2 p){return under.eval(p+origin).rgb;}" +
                "half4 main(float2 p){float2 q=p-size*0.5;float r=min(radius,min(size.x,size.y)*0.5);float2 d=abs(q)-size*0.5+r;float sd=length(max(d,0.0))+min(max(d.x,d.y),0.0)-r;float2 n=(d.x>0.0&&d.y>0.0)?sign(q)*normalize(d):(d.x>d.y?float2(sign(q.x),0.0):float2(0.0,sign(q.y)));float depth=min(min(size.x,size.y)*0.3,36.0*density);float x=clamp(-sd/max(depth,0.001),0.0,1.0);float pull=depth*bend*0.65*(1.0-sqrt((2.0-x)*x));float2 base=p-n*pull;float2 spread=n*pull*dispersion*0.035;half3 c=sampleAt(base);if(quality>0.5&&length(spread)>0.2){half3 a=sampleAt(base+spread);half3 b=sampleAt(base-spread);c=half3(a.r,c.g,b.b);if(quality>1.5){half3 e=sampleAt(base+spread*0.6667);half3 f=sampleAt(base-spread*0.6667);half3 g=sampleAt(base+spread*0.3333);half3 h=sampleAt(base-spread*0.3333);c=half3((a.r+e.r*0.6667+g.r*0.3333)*0.5,(e.g*0.3333+g.g*0.6667+c.g+h.g*0.6667+f.g*0.3333)/3.0,(b.b+f.b*0.6667+h.b*0.3333)*0.5);}}float blur=frost*density*5.0;if(quality>0.5&&blur>0.5){c=mix(c,(sampleAt(base+float2(blur,0))+sampleAt(base-float2(blur,0))+sampleAt(base+float2(0,blur))+sampleAt(base-float2(0,blur)))*0.25,half(frost*0.7));}c=mix(c,half3(tint),half(opacity*0.20+frost*0.12));float rim=exp(-abs(sd+1.0*density)/max(0.5,0.8*density));float facing=clamp(0.5-0.35*(n.x+n.y),0.0,1.0);c=mix(c,half3(1),half(rim*facing*shine*0.8));c*=half(1.0-0.28*rim*(1.0-facing));float mask=clamp(0.5-sd,0.0,1.0);return half4(c*half(mask),half(mask));}"
    }

    private var backdrop: Shader? = null
    private var lastX = Int.MIN_VALUE
    private var lastY = Int.MIN_VALUE
    private var lastW = 0
    private var lastH = 0
    private val loc = IntArray(2)
    private val rootLoc = IntArray(2)
    private var ox = 0f
    private var oy = 0f

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val fallback = Paint(Paint.ANTI_ALIAS_FLAG)
    private var shader: RuntimeShader? = null

    init {
        fallback.color = tint
    }

    fun setBackdrop(shader: Shader?, x: Float, y: Float) {
        backdrop = shader
        ox = x
        oy = y
        this.shader?.let {
            if (shader != null) it.setInputShader("under", shader)
            it.setFloatUniform("origin", x, y)
        }
    }

    private fun color(name: String, color: Int) {
        shader?.setFloatUniform(
            name,
            Color.red(color) / 255f,
            Color.green(color) / 255f,
            Color.blue(color) / 255f
        )
    }

    private fun setting(key: String, default: Int): Float =
        prefs.getInt(key, default).coerceIn(0, 100) / 100f

    override fun onBoundsChange(bounds: Rect) {
        super.onBoundsChange(bounds)
        if (bounds.isEmpty) return
        try {
            var current = shader
            if (current == null) {
                current = RuntimeShader(SOURCE)
                shader = current
                color("tint", tint)
                current.setFloatUniform("radius", radius)
                current.setFloatUniform("density", context.resources.displayMetrics.density)
                current.setFloatUniform("bend", setting("bend", 55))
                current.setFloatUniform("dispersion", setting("dispersion", 60))
                current.setFloatUniform("frost", setting("matte", 25))
                current.setFloatUniform("shine", setting("shine", 65))
                current.setFloatUniform("opacity", setting("opacity", 70))
                var quality = prefs.getInt("glassQuality", 1)
                val power = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
                if (prefs.getBoolean("glassAuto", true) && power?.isPowerSaveMode == true) quality = 0
                current.setFloatUniform("quality", quality.toFloat())
            }
            current.setFloatUniform("size", bounds.width().toFloat(), bounds.height().toFloat())
            current.setInputShader(
                "under",
                backdrop ?: LinearGradient(
                    0f,
                    0f,
                    maxOf(1, bounds.width()).toFloat(),
                    maxOf(1, bounds.height()).toFloat(),
                    intArrayOf(base, end),
                    null,
                    Shader.TileMode.CLAMP
                )
            )
            current.setFloatUniform("origin", ox, oy)
            paint.shader = current
        } catch (_: RuntimeException) {
            shader = null
            paint.shader = null
            paint.color = tint
        }
    }

    override fun draw(canvas: Canvas) {
        val bounds = bounds
        if (bounds.isEmpty) return
        val view = callback as? View
        val current = shader
        if (view != null && backdrop == null && current != null) {
            val root = view.rootView
            view.getLocationInWindow(loc)
            root.getLocationInWindow(rootLoc)
            val x = loc[0] - rootLoc[0] + bounds.left
            val y = loc[1] - rootLoc[1] + bounds.top
            val width = root.width
            val height = root.height
            if (width > 0 && height > 0 &&
                (x != lastX || y != lastY || width != lastW || height != lastH)
            ) {
                if (width != lastW || height != lastH) {
                    current.setInputShader(
                        "under",
                        LinearGradient(
                            0f,
                            0f,
                            width.toFloat(),
                            height.toFloat(),
                            intArrayOf(base, end),
                            null,
                            Shader.TileMode.CLAMP
                        )
                    )
                }
                current.setFloatUniform("origin", x.toFloat(), y.toFloat())
                lastX = x
                lastY = y
                lastW = width
                lastH = height
            }
        }

        canvas.save()
        canvas.translate(bounds.left.toFloat(), bounds.top.toFloat())
        if (current != null && canvas.isHardwareAccelerated) {
            canvas.drawRect(0f, 0f, bounds.width().toFloat(), bounds.height().toFloat(), paint)
        } else {
            fallback.color = tint
            canvas.drawRoundRect(
                0f,
                0f,
                bounds.width().toFloat(),
                bounds.height().toFloat(),
                radius,
                radius,
                fallback
            )
        }
        canvas.restore()
    }

    override fun setAlpha(alpha: Int) {
        paint.alpha = alpha
        fallback.alpha = alpha
    }

    override fun setColorFilter(colorFilter: ColorFilter?) {
        paint.colorFilter = colorFilter
        fallback.colorFilter = colorFilter
    }

    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}
