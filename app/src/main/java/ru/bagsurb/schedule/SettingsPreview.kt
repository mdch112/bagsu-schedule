package ru.bagsurb.schedule

import android.graphics.Color
import android.graphics.Typeface
import android.text.TextUtils
import android.widget.LinearLayout

internal object SettingsPreview {
    @JvmStatic fun refresh(a: MainActivity) {
        a.loadTheme()
        if (a.useCompose()) ComposeUi.bumpRevision()
        a.appearanceRoot?.setBackgroundColor(Color.TRANSPARENT)
        a.appearanceBlurHeader?.invalidate()
        a.appearanceBottomFade?.invalidate()
        val preview = a.preview ?: return
        preview.removeAllViews()
        preview.setBackgroundColor(Color.TRANSPARENT)
        val p = a.getPreferences(0)
        val radius = p.getInt("radius", 22)
        val cap = a.txt("Предпросмотр · " + a.currentThemeSummary(), 12, a.accent)
        cap.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        val capLp = LinearLayout.LayoutParams(-1, -2)
        capLp.bottomMargin = a.dp(4)
        preview.addView(cap, capLp)

        val sample = LinearLayout(a).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(a.dp(11), a.dp(7), a.dp(11), a.dp(7))
            background = a.shape(a.card, radius)
        }
        sample.addView(a.txt("2 пара  •  10:10–11:40", 11, a.accent))
        val sampleTitle = a.txt("История государственного и муниципального управления", 14, -1)
        sampleTitle.setSingleLine(true)
        sampleTitle.ellipsize = TextUtils.TruncateAt.END
        sample.addView(sampleTitle)
        val sampleMeta = a.txt("Севастьянов С. А.  ·  401Ц", 11, a.secondaryAccent)
        sampleMeta.setSingleLine(true)
        sampleMeta.ellipsize = TextUtils.TruncateAt.END
        sample.addView(sampleMeta)
        val sampleLp = LinearLayout.LayoutParams(-1, -2)
        sampleLp.bottomMargin = a.dp(5)
        preview.addView(sample, sampleLp)

        val pairRow = LinearLayout(a).apply { orientation = LinearLayout.HORIZONTAL }
        val hlPractice = p.getBoolean("highlightPractice", true)
        val pCol = a.resolvedPracticeAccent()
        val practical = LinearLayout(a).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(a.dp(10), a.dp(6), a.dp(10), a.dp(6))
            background = if (hlPractice) a.highlightShape(pCol, a.bagsu() && p.getInt("practiceColorCustom", 0) == 0) else a.shape(a.card, radius)
        }
        val pHead = a.txt("3 пара · Практика", 11, if (hlPractice) pCol else a.accent)
        pHead.setSingleLine(true)
        pHead.ellipsize = TextUtils.TruncateAt.END
        practical.addView(pHead)
        val pTitle = a.txt("Самоменеджмент", 13, -1)
        pTitle.setSingleLine(true)
        pTitle.ellipsize = TextUtils.TruncateAt.END
        practical.addView(pTitle)
        val pLp = LinearLayout.LayoutParams(0, -2, 1f)
        pLp.rightMargin = a.dp(4)
        pairRow.addView(practical, pLp)

        val hlCredit = p.getBoolean("highlightCredit", true)
        val cCol = a.resolvedCreditAccent()
        val credit = LinearLayout(a).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(a.dp(10), a.dp(6), a.dp(10), a.dp(6))
            background = if (hlCredit) a.highlightShape(cCol, false) else a.shape(a.card, radius)
        }
        val cHead = a.txt("4 пара · Зачёт", 11, if (hlCredit) cCol else a.accent)
        cHead.setSingleLine(true)
        cHead.ellipsize = TextUtils.TruncateAt.END
        credit.addView(cHead)
        val cTitle = a.txt("Философия", 13, -1)
        cTitle.setSingleLine(true)
        cTitle.ellipsize = TextUtils.TruncateAt.END
        credit.addView(cTitle)
        val cLp = LinearLayout.LayoutParams(0, -2, 1f)
        cLp.leftMargin = a.dp(4)
        pairRow.addView(credit, cLp)
        preview.addView(pairRow)
    }
}
