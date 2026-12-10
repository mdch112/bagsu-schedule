package ru.bagsurb.schedule

import android.app.AlertDialog
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.text.Editable
import android.text.TextWatcher
import android.view.MotionEvent
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import java.util.Locale
import java.util.function.IntConsumer

internal object ColorPicker {
    @JvmStatic fun open(a: MainActivity, title: String, initial: Int, onColor: IntConsumer, onDone: Runnable?, onNeutralReset: Runnable?) {
        val hsv = FloatArray(3)
        Color.colorToHSV(initial, hsv)
        val panel = LinearLayout(a).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(a.dp(20), a.dp(12), a.dp(20), a.dp(12))
        }
        val swatch = View(a)
        panel.addView(swatch, LinearLayout.LayoutParams(-1, a.dp(44)))
        val hex = EditText(a)
        hex.setSingleLine(true)
        panel.addView(hex)
        var updating = false
        val saveColor = Runnable {
            val color = Color.HSVToColor(hsv)
            onColor.accept(color)
            swatch.setBackgroundColor(color)
            updating = true
            hex.setText(String.format(Locale.ROOT, "#%06X", color and 0xffffff))
            updating = false
            a.refreshPreview()
        }
        val palette = object : View(a) {
            private val paint = Paint(3)
            private val hueHsv = floatArrayOf(0f, 1f, 1f)
            private var satShader: LinearGradient? = null
            private var valShader: LinearGradient? = null
            private var lastHue = -1f
            private var lastW = -1
            private var lastH = -1

            override fun onDraw(canvas: Canvas) {
                val iw = width
                val ih = height
                if (iw <= 0 || ih <= 0) return
                val w = iw.toFloat()
                val h = ih.toFloat()
                if (satShader == null || iw != lastW || hsv[0] != lastHue) {
                    hueHsv[0] = hsv[0]
                    satShader = LinearGradient(0f, 0f, w, 0f, -1, Color.HSVToColor(hueHsv), Shader.TileMode.CLAMP)
                    lastHue = hsv[0]
                }
                if (valShader == null || ih != lastH) {
                    valShader = LinearGradient(0f, 0f, 0f, h, 0x00000000, 0xff000000.toInt(), Shader.TileMode.CLAMP)
                }
                lastW = iw
                lastH = ih
                paint.shader = satShader
                canvas.drawRect(0f, 0f, w, h, paint)
                paint.shader = valShader
                canvas.drawRect(0f, 0f, w, h, paint)
                paint.shader = null
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = a.dp(2).toFloat()
                paint.color = -1
                canvas.drawCircle(hsv[1] * w, (1 - hsv[2]) * h, a.dp(7).toFloat(), paint)
                paint.color = 0xff000000.toInt()
                canvas.drawCircle(hsv[1] * w, (1 - hsv[2]) * h, a.dp(9).toFloat(), paint)
                paint.style = Paint.Style.FILL
            }
            override fun performClick(): Boolean = super.performClick()
            override fun onTouchEvent(e: MotionEvent): Boolean {
                if (e.action == MotionEvent.ACTION_UP) performClick()
                hsv[1] = (e.x / width).coerceIn(0f, 1f)
                hsv[2] = 1 - (e.y / height).coerceIn(0f, 1f)
                saveColor.run()
                invalidate()
                return true
            }
        }
        panel.addView(palette, LinearLayout.LayoutParams(-1, a.dp(180)))
        val hue = object : View(a) {
            private val paint = Paint(3)
            private val colors = intArrayOf(0xffff0000.toInt(), 0xffffff00.toInt(), 0xff00ff00.toInt(), 0xff00ffff.toInt(), 0xff0000ff.toInt(), 0xffff00ff.toInt(), 0xffff0000.toInt())
            private var shader: LinearGradient? = null
            private var lastW = -1
            override fun onDraw(c: Canvas) {
                val iw = width
                val ih = height
                if (iw <= 0 || ih <= 0) return
                if (shader == null || iw != lastW) {
                    shader = LinearGradient(0f, 0f, iw.toFloat(), 0f, colors, null, Shader.TileMode.CLAMP)
                    lastW = iw
                }
                paint.shader = shader
                c.drawRect(0f, 0f, iw.toFloat(), ih.toFloat(), paint)
                paint.shader = null
                paint.color = -1
                paint.strokeWidth = a.dp(3).toFloat()
                val hx = hsv[0] / 360 * iw
                c.drawLine(hx, 0f, hx, ih.toFloat(), paint)
            }
            override fun performClick(): Boolean = super.performClick()
            override fun onTouchEvent(e: MotionEvent): Boolean {
                if (e.action == MotionEvent.ACTION_UP) performClick()
                hsv[0] = (e.x / width * 360).coerceIn(0f, 359.99f)
                saveColor.run()
                palette.invalidate()
                invalidate()
                return true
            }
        }
        val hp = LinearLayout.LayoutParams(-1, a.dp(32))
        hp.topMargin = a.dp(12)
        panel.addView(hue, hp)
        hex.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
                if (!updating && s.toString().matches(Regex("#[0-9a-fA-F]{6}"))) {
                    val color = Color.parseColor(s.toString())
                    Color.colorToHSV(color, hsv)
                    onColor.accept(color)
                    swatch.setBackgroundColor(color)
                    palette.invalidate()
                    hue.invalidate()
                    a.refreshPreview()
                }
            }
            override fun afterTextChanged(e: Editable) {}
        })
        saveColor.run()
        val builder = AlertDialog.Builder(a).setTitle(title).setView(panel)
            .setPositiveButton("Готово") { _, _ -> onDone?.run() }
            .setOnCancelListener { onDone?.run() }
        if (onNeutralReset != null) builder.setNeutralButton("Убрать / Сброс") { _, _ -> onNeutralReset.run() }
        builder.show()
    }
}
