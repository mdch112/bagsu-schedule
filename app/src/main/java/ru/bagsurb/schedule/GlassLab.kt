package ru.bagsurb.schedule

import android.content.Context
import android.graphics.*
import android.os.PowerManager
import android.util.AttributeSet
import android.view.View
import androidx.annotation.RequiresApi
import kotlin.math.max
import kotlin.math.roundToInt

@RequiresApi(33)
internal class GlassLab @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : View(context, attrs) {
    private val host = context as? MainActivity
    private val p = Paint(Paint.ANTI_ALIAS_FLAG or Paint.DITHER_FLAG)
    private val dst = Rect()
    private var texture: Bitmap? = null
    private var lens: GlassDrawable? = null
    private var leftInset = 0
    private var topInset = 0

    init { contentDescription = "Тест оптического преломления стекла" }

    override fun onSizeChanged(w: Int, h: Int, ow: Int, oh: Int) {
        val host = host ?: return
        if (w < 1 || h < 1 || isInEditMode) return
        val prefs = host.getPreferences(0)
        var quality = prefs.getInt("glassQuality", 1)
        val pm = host.getSystemService(Context.POWER_SERVICE) as? PowerManager
        if (prefs.getBoolean("glassAuto", true) && pm != null && pm.isPowerSaveMode) quality = 0
        val scale = if (quality == 2) 1f else if (quality == 1) .5f else .25f
        val bitmap = Bitmap.createBitmap(max(1, (w * scale).roundToInt()), max(1, (h * scale).roundToInt()), Bitmap.Config.ARGB_8888)
        texture = bitmap
        val c = Canvas(bitmap)
        c.scale(bitmap.width.toFloat() / w, bitmap.height.toFloat() / h)
        p.shader = LinearGradient(0f, 0f, w.toFloat(), h.toFloat(), intArrayOf(0xff173e78.toInt(), 0xff653e95.toInt(), 0xff178a91.toInt()), null, Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), p)
        p.shader = null
        p.color = 0xfff8a76a.toInt()
        c.drawCircle(w * .25f, h * .48f, h * .35f, p)
        p.color = 0xff64d8d0.toInt()
        c.drawCircle(w * .76f, h * .72f, h * .38f, p)
        p.color = 0x99ffffff.toInt()
        p.strokeWidth = host.dp(2).toFloat()
        var i = 0
        while (i < w) {
            c.drawLine(i.toFloat(), 0f, i.toFloat(), h.toFloat(), p)
            i += host.dp(22)
        }
        p.color = 0xffffffff.toInt()
        p.textSize = host.dp(17).toFloat()
        p.typeface = Typeface.DEFAULT_BOLD
        c.drawText("BAGSU  •  GLASS", host.dp(12).toFloat(), h * .52f, p)
        leftInset = host.dp(22)
        topInset = host.dp(22)
        val bs = BitmapShader(bitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
        bs.setLocalMatrix(Matrix().apply { setScale(w.toFloat() / bitmap.width, h.toFloat() / bitmap.height) })
        lens = GlassDrawable(host, host.dp(prefs.getInt("radius", 22)).toFloat(), host.bg, host.bg, host.accent, host.card, prefs).apply {
            setBackdrop(bs, leftInset.toFloat(), topInset.toFloat())
            setBounds(leftInset, topInset, w - leftInset, h - topInset)
        }
    }

    override fun onDraw(c: Canvas) {
        super.onDraw(c)
        val bitmap = texture ?: return
        val host = host ?: return
        p.shader = null
        p.isFilterBitmap = true
        p.alpha = 255
        dst.set(0, 0, width, height)
        c.drawBitmap(bitmap, null, dst, p)
        lens?.draw(c)
        p.color = 0xffffffff.toInt()
        p.textSize = host.dp(13).toFloat()
        p.typeface = Typeface.DEFAULT_BOLD
        p.setShadowLayer(host.dp(2).toFloat(), 0f, 1f, 0xff000000.toInt())
        c.drawText("Оптическая линза", (leftInset + host.dp(12)).toFloat(), (topInset + host.dp(22)).toFloat(), p)
        p.clearShadowLayer()
    }
}
