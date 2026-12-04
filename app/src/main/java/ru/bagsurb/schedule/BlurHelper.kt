package ru.bagsurb.schedule

import android.graphics.Canvas
import android.graphics.RenderEffect
import android.graphics.RenderNode
import android.graphics.Shader
import android.graphics.drawable.Drawable
import android.view.View
import androidx.annotation.RequiresApi

@RequiresApi(31)
internal class BlurHelper {
    private var node: RenderNode? = null

    fun drawBlurredScrollTop(target: Canvas, w: Int, h: Int, radiusPx: Float,
                             bgDrawable: Drawable?, scrollView: View?, fullH: Int) {
        if (w <= 0 || h <= 0 || !target.isHardwareAccelerated) return
        val renderNode = node ?: RenderNode("headerBlur").also { node = it }
        renderNode.setPosition(0, 0, w, h)
        renderNode.setRenderEffect(RenderEffect.createBlurEffect(radiusPx, radiusPx, Shader.TileMode.CLAMP))
        val recording = renderNode.beginRecording(w, h)
        if (bgDrawable != null) {
            bgDrawable.setBounds(0, 0, w, maxOf(fullH, h))
            bgDrawable.draw(recording)
        }
        scrollView?.draw(recording)
        renderNode.endRecording()
        target.drawRenderNode(renderNode)
    }
}
