package ru.bagsurb.schedule

import android.animation.ValueAnimator
import android.app.AlertDialog
import android.content.res.ColorStateList
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.animation.PathInterpolator
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import java.util.function.IntConsumer

object GradientAngleDialog {
    @JvmStatic
    fun open(
        activity: MainActivity,
        stops: IntArray?,
        onChanged: IntConsumer?,
        onDone: Runnable?
    ) {
        val colors = activity.bgGradientColors.takeIf { it.size >= 2 }
            ?: stops?.takeIf { it.size >= 2 }
            ?: intArrayOf(activity.bg, activity.bg2)
        var currentDegrees = activity.getGradientDegrees(activity.getPreferences(0))
        var animator: ValueAnimator? = null

        val panel = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(activity.dp(20), activity.dp(18), activity.dp(20), activity.dp(18))
        }

        val topRow = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val titleView = activity.txt("Направление градиента", 18, -1).apply {
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        topRow.addView(titleView, LinearLayout.LayoutParams(0, -2, 1f))
        val degreeBadge = activity.txt("$currentDegrees°", 13, activity.contrast(activity.accent)).apply {
            setTextColor(activity.contrast(activity.accent))
            typeface = android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL)
            setPadding(activity.dp(10), activity.dp(4), activity.dp(10), activity.dp(4))
            background = activity.shape(activity.accent, 12)
        }
        topRow.addView(degreeBadge, LinearLayout.LayoutParams(-2, -2))
        panel.addView(topRow)

        val previewWrap = FrameLayout(activity)
        val previewFill = View(activity)
        previewWrap.addView(previewFill, FrameLayout.LayoutParams(-1, -1))
        val previewBorder = View(activity)
        val previewBorderDrawable = GradientDrawable().apply {
            setColor(Color.TRANSPARENT)
            cornerRadius = activity.dp(16).toFloat()
            setStroke(activity.dp(1), activity.tone(activity.bg, activity.ink, 0.2f))
        }
        previewBorder.background = previewBorderDrawable
        previewWrap.addView(previewBorder, FrameLayout.LayoutParams(-1, -1))
        val previewLabel = activity.txt("", 12, -1).apply {
            typeface = android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL)
            setPadding(activity.dp(12), activity.dp(5), activity.dp(12), activity.dp(5))
            background = activity.shape((activity.card and 0x00ffffff) or 0xcc000000.toInt(), 12)
        }
        previewWrap.addView(previewLabel, FrameLayout.LayoutParams(-2, -2, Gravity.CENTER))
        val previewWrapParams = LinearLayout.LayoutParams(-1, activity.dp(58)).apply {
            topMargin = activity.dp(12)
        }
        panel.addView(previewWrap, previewWrapParams)

        val presetsCaption = activity.txt("Пресеты направления", 13, activity.muted)
        val presetsCaptionParams = LinearLayout.LayoutParams(-1, -2).apply {
            topMargin = activity.dp(14)
            bottomMargin = activity.dp(6)
        }
        panel.addView(presetsCaption, presetsCaptionParams)

        val presetAngles = intArrayOf(0, 45, 90, 135, 180, 225, 270, 315)
        val presetLabels = arrayOf("↑ 0°", "↗ 45°", "→ 90°", "↘ 135°", "↓ 180°", "↙ 225°", "← 270°", "↖ 315°")
        val presetButtons = ArrayList<TextView>(8)
        for (row in 0 until 2) {
            val rowLayout = LinearLayout(activity).apply { orientation = LinearLayout.HORIZONTAL }
            for (column in 0 until 4) {
                val index = row * 4 + column
                val button = activity.txt(presetLabels[index], 12, activity.ink).apply {
                    gravity = Gravity.CENTER
                    isSingleLine = true
                    setPadding(activity.dp(4), activity.dp(9), activity.dp(4), activity.dp(9))
                    typeface = android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL)
                    tag = activity.dp(12)
                }
                presetButtons.add(button)
                val params = LinearLayout.LayoutParams(0, -2, 1f).apply {
                    setMargins(activity.dp(3), activity.dp(3), activity.dp(3), activity.dp(3))
                }
                rowLayout.addView(button, params)
            }
            panel.addView(rowLayout)
        }

        val dialCaption = activity.txt("Самовольный выбор угла (0°–360°)", 13, activity.muted)
        val dialCaptionParams = LinearLayout.LayoutParams(-1, -2).apply {
            topMargin = activity.dp(14)
            bottomMargin = activity.dp(6)
        }
        panel.addView(dialCaption, dialCaptionParams)

        var seekBar: SeekBar? = null
        var dialView: View? = null

        val syncUi = {
            val degree = currentDegrees
            degreeBadge.text = "$degree°"
            previewFill.background = activity.gradientDrawable(colors, degree, activity.dp(16).toFloat())
            previewLabel.text = "${activity.gradientDirectionName(degree)} · $degree°"
            for (index in presetAngles.indices) {
                val selected = presetAngles[index] == degree
                presetButtons[index].apply {
                    isSelected = selected
                    setTextColor(if (selected) activity.contrast(activity.accent) else activity.ink)
                    background = activity.shape(if (selected) activity.accent else activity.card, 12)
                }
            }
            seekBar?.let { if (it.progress != degree) it.progress = degree }
            dialView?.invalidate()
        }

        val applyAngle: (Int) -> Unit = { degree ->
            val normalized = ((degree % 360) + 360) % 360
            currentDegrees = normalized
            activity.setGradientDegrees(activity.getPreferences(0), normalized)
            syncUi()
            activity.refreshPreview()
            onChanged?.accept(normalized)
        }

        val animateToAngle: (Int) -> Unit = { target ->
            animator?.cancel()
            val start = currentDegrees
            val normalizedTarget = ((target % 360) + 360) % 360
            val difference = ((normalizedTarget - start + 540) % 360) - 180
            if (difference == 0) {
                applyAngle(normalizedTarget)
            } else {
                animator = ValueAnimator.ofInt(0, difference).apply {
                    duration = 220
                    interpolator = PathInterpolator(0.22f, 1f, 0.36f, 1f)
                    addUpdateListener { valueAnimator ->
                        applyAngle(start + (valueAnimator.animatedValue as Int))
                    }
                    start()
                }
            }
        }

        for (index in presetAngles.indices) {
            val target = presetAngles[index]
            presetButtons[index].setOnClickListener { animateToAngle(target) }
        }

        val dial = object : View(activity) {
            private val dialPaint = Paint(Paint.ANTI_ALIAS_FLAG)
            private val discClip = Path()
            private val transform = android.graphics.Matrix()
            private val discGradient = LinearGradient(
                0f, 1f, 0f, -1f, colors, null, Shader.TileMode.CLAMP
            )

            override fun onDraw(canvas: Canvas) {
                val width = width.toFloat()
                val height = height.toFloat()
                if (width <= 0f || height <= 0f) return
                val centerX = width * 0.5f
                val centerY = height * 0.5f
                val ringRadius = minOf(centerX, centerY) - activity.dp(14)
                val innerRadius = maxOf(activity.dp(18).toFloat(), ringRadius - activity.dp(14))

                val radians = Math.toRadians(currentDegrees.toDouble())
                val unitX = Math.sin(radians).toFloat()
                val unitY = -Math.cos(radians).toFloat()

                // Inner circular gradient preview
                canvas.save()
                discClip.reset()
                discClip.addCircle(centerX, centerY, innerRadius, Path.Direction.CW)
                canvas.clipPath(discClip)
                dialPaint.style = Paint.Style.FILL
                transform.setScale(innerRadius, innerRadius)
                transform.postRotate(currentDegrees.toFloat())
                transform.postTranslate(centerX, centerY)
                discGradient.setLocalMatrix(transform)
                dialPaint.shader = discGradient
                canvas.drawCircle(centerX, centerY, innerRadius, dialPaint)
                dialPaint.shader = null
                canvas.restore()

                // Inner disc border
                dialPaint.style = Paint.Style.STROKE
                dialPaint.strokeWidth = activity.dp(1).toFloat()
                dialPaint.color = activity.tone(activity.card, activity.ink, 0.2f)
                canvas.drawCircle(centerX, centerY, innerRadius, dialPaint)

                // Outer track circle
                dialPaint.strokeWidth = activity.dp(2).toFloat()
                dialPaint.color = activity.tone(activity.card, activity.ink, 0.18f)
                canvas.drawCircle(centerX, centerY, ringRadius, dialPaint)

                // 8 preset tick dots
                dialPaint.style = Paint.Style.FILL
                val dotRadius = activity.dp(25) / 10f
                for (index in 0 until 8) {
                    val tickRadians = Math.toRadians(index * 45.0)
                    val x = centerX + Math.sin(tickRadians).toFloat() * ringRadius
                    val y = centerY - Math.cos(tickRadians).toFloat() * ringRadius
                    dialPaint.color = if (currentDegrees == index * 45) {
                        activity.accent
                    } else {
                        activity.tone(activity.card, activity.ink, 0.32f)
                    }
                    canvas.drawCircle(x, y, dotRadius, dialPaint)
                }

                // Direction vector line inside disc
                val arrowLength = innerRadius * 0.62f
                val arrowX = centerX + unitX * arrowLength
                val arrowY = centerY + unitY * arrowLength
                val baseX = centerX - unitX * arrowLength * 0.45f
                val baseY = centerY - unitY * arrowLength * 0.45f
                val firstHeadAngle = radians + Math.toRadians(145.0)
                val secondHeadAngle = radians - Math.toRadians(145.0)
                val headLength = activity.dp(7)
                val firstHeadX = arrowX + Math.sin(firstHeadAngle).toFloat() * headLength
                val firstHeadY = arrowY - Math.cos(firstHeadAngle).toFloat() * headLength
                val secondHeadX = arrowX + Math.sin(secondHeadAngle).toFloat() * headLength
                val secondHeadY = arrowY - Math.cos(secondHeadAngle).toFloat() * headLength
                dialPaint.style = Paint.Style.STROKE
                dialPaint.strokeCap = Paint.Cap.ROUND
                dialPaint.strokeWidth = activity.dp(4).toFloat()
                dialPaint.color = if (activity.contrast(colors[0]) == -1) 0x55000000 else 0x55ffffff
                canvas.drawLine(baseX, baseY, arrowX, arrowY, dialPaint)
                canvas.drawLine(arrowX, arrowY, firstHeadX, firstHeadY, dialPaint)
                canvas.drawLine(arrowX, arrowY, secondHeadX, secondHeadY, dialPaint)
                dialPaint.strokeWidth = activity.dp(25) / 10f
                dialPaint.color = activity.accent
                canvas.drawLine(baseX, baseY, arrowX, arrowY, dialPaint)
                canvas.drawLine(arrowX, arrowY, firstHeadX, firstHeadY, dialPaint)
                canvas.drawLine(arrowX, arrowY, secondHeadX, secondHeadY, dialPaint)

                // Draggable knob on ring
                val knobX = centerX + unitX * ringRadius
                val knobY = centerY + unitY * ringRadius
                dialPaint.style = Paint.Style.FILL
                dialPaint.color = activity.accent
                canvas.drawCircle(knobX, knobY, activity.dp(9).toFloat(), dialPaint)
                dialPaint.style = Paint.Style.STROKE
                dialPaint.strokeWidth = activity.dp(2).toFloat()
                dialPaint.color = activity.contrast(activity.accent)
                canvas.drawCircle(knobX, knobY, activity.dp(9).toFloat(), dialPaint)
            }

            override fun performClick(): Boolean = super.performClick()

            override fun onTouchEvent(event: MotionEvent): Boolean {
                val action = event.actionMasked
                if (action == MotionEvent.ACTION_DOWN) {
                    parent?.requestDisallowInterceptTouchEvent(true)
                    animator?.cancel()
                } else if (action == MotionEvent.ACTION_UP) {
                    performClick()
                }
                if (action == MotionEvent.ACTION_DOWN ||
                    action == MotionEvent.ACTION_MOVE ||
                    action == MotionEvent.ACTION_UP
                ) {
                    val centerX = width * 0.5f
                    val centerY = height * 0.5f
                    val degrees = Math.toDegrees(
                        Math.atan2((event.x - centerX).toDouble(), -(event.y - centerY).toDouble())
                    )
                    applyAngle(Math.round(degrees).toInt())
                }
                return true
            }
        }
        dialView = dial
        val dialParams = LinearLayout.LayoutParams(activity.dp(146), activity.dp(146)).apply {
            gravity = Gravity.CENTER_HORIZONTAL
        }
        panel.addView(dial, dialParams)

        val slider = SeekBar(activity).apply {
            max = 360
            progress = currentDegrees
            progressTintList = ColorStateList.valueOf(activity.accent)
            thumbTintList = ColorStateList.valueOf(activity.accent)
            progressBackgroundTintList = ColorStateList.valueOf(
                activity.tone(activity.card, activity.ink, 0.25f)
            )
        }
        slider.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                if (!fromUser) return
                animator?.cancel()
                applyAngle(progress)
            }

            override fun onStartTrackingTouch(seekBar: SeekBar) = Unit
            override fun onStopTrackingTouch(seekBar: SeekBar) = Unit
        })
        seekBar = slider
        val sliderParams = LinearLayout.LayoutParams(-1, -2).apply {
            topMargin = activity.dp(8)
        }
        panel.addView(slider, sliderParams)

        val buttonRow = LinearLayout(activity).apply { orientation = LinearLayout.HORIZONTAL }
        val buttonRowParams = LinearLayout.LayoutParams(-1, -2).apply {
            topMargin = activity.dp(14)
        }

        val resetButton = activity.txt("Сброс (135°)", 14, activity.ink).apply {
            gravity = Gravity.CENTER
            setPadding(activity.dp(14), activity.dp(12), activity.dp(14), activity.dp(12))
            background = activity.shape(activity.card, 14)
            tag = activity.dp(14)
            setOnClickListener { animateToAngle(135) }
        }
        val resetParams = LinearLayout.LayoutParams(-2, -2).apply {
            rightMargin = activity.dp(8)
        }
        buttonRow.addView(resetButton, resetParams)

        val doneButton = activity.txt("Готово", 14, activity.contrast(activity.accent)).apply {
            setTextColor(activity.contrast(activity.accent))
            gravity = Gravity.CENTER
            typeface = android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL)
            setPadding(activity.dp(14), activity.dp(12), activity.dp(14), activity.dp(12))
            background = activity.shape(activity.accent, 14)
            tag = activity.dp(14)
        }
        buttonRow.addView(doneButton, LinearLayout.LayoutParams(0, -2, 1f))
        panel.addView(buttonRow, buttonRowParams)

        syncUi()
        activity.applyPressFeedback(panel)

        val dialog = AlertDialog.Builder(activity)
            .setView(panel)
            .setOnDismissListener {
                animator?.cancel()
                onDone?.run()
            }
            .create()
        doneButton.setOnClickListener { dialog.dismiss() }
        dialog.window?.let { window ->
            val dialogBackground = GradientDrawable().apply {
                setColor(activity.bg)
                cornerRadius = activity.dp(24).toFloat()
                setStroke(activity.dp(1), activity.tone(activity.bg, activity.ink, 0.16f))
            }
            window.setBackgroundDrawable(dialogBackground)
        }
        dialog.show()
    }
}
