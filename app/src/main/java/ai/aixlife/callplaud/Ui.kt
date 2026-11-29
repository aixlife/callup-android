package ai.aixlife.callplaud

import android.content.Context
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.view.Gravity
import android.widget.TextView

/**
 * 화면 토큰. unslop 기준: 회색 계열 하나 + 강조색 하나(아이콘과 같은 주황), 4dp 간격, 굵기 400/500.
 * 강조색은 주요 버튼·선택 표시·키워드 표시에만 쓴다.
 */
object Ui {
    // unslop tokens.md 'Warm' 램프 (통화 기록·녹음 라벨이라는 세계에 맞춤). 밝게/어둡게 두 벌.
    var isDark = true; private set
    var BG = 0; private set
    var SURFACE = 0; private set
    var RAISED = 0; private set
    var SURFACE_SEL = 0; private set
    var HAIRLINE = 0; private set
    var TEXT = 0; private set
    var TEXT_2 = 0; private set
    var TEXT_3 = 0; private set
    val ACCENT = Color.parseColor("#F28C28")
    val ON_ACCENT = Color.parseColor("#1F1B16")
    var OK = 0; private set
    /** 강조색을 글자로 쓸 때. 밝은 바탕에선 진하게 해서 대비 4.5:1 이상 */
    var ACCENT_TEXT = 0; private set

    const val MODE_SYSTEM = 0
    const val MODE_LIGHT = 1
    const val MODE_DARK = 2

    /** 화면 그리기 전에 한 번. 설정값(자동/밝게/어둡게)과 폰 설정을 보고 색을 고른다. */
    fun apply(ctx: Context, mode: Int) {
        val sysDark = (ctx.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        isDark = when (mode) { MODE_LIGHT -> false; MODE_DARK -> true; else -> sysDark }
        fun c(s: String) = Color.parseColor(s)
        if (isDark) {
            BG = c("#161513"); SURFACE = c("#1C1A18"); RAISED = c("#262421"); SURFACE_SEL = c("#2E2721")
            HAIRLINE = c("#14EFE9DE"); TEXT = c("#EFE9DE"); TEXT_2 = c("#AAA398"); TEXT_3 = c("#8A847A"); OK = c("#4CC38A"); ACCENT_TEXT = ACCENT
        } else {
            BG = c("#F7F4EE"); SURFACE = c("#FDFBF7"); RAISED = c("#EFE9DF"); SURFACE_SEL = c("#FBE7D2")
            HAIRLINE = c("#141F1B16"); TEXT = c("#1F1B16"); TEXT_2 = c("#5E554A"); TEXT_3 = c("#7B7266"); OK = c("#16A34A"); ACCENT_TEXT = c("#A3520C")
        }
    }

    val MEDIUM: Typeface = Typeface.create(Typeface.DEFAULT, 500, false)
    val REGULAR: Typeface = Typeface.create(Typeface.DEFAULT, 400, false)

    fun dp(ctx: Context, v: Int) = (v * ctx.resources.displayMetrics.density).toInt()

    fun rounded(ctx: Context, color: Int, radiusDp: Int, strokeColor: Int? = null): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(ctx, radiusDp).toFloat()
            if (strokeColor != null) setStroke(dp(ctx, 1), strokeColor)
        }

    fun pressable(ctx: Context, base: GradientDrawable): RippleDrawable =
        RippleDrawable(ColorStateList.valueOf(Color.parseColor(if (isDark) "#22FFFFFF" else "#1A1F1B16")), base, null)

    fun text(ctx: Context, s: String = "", size: Float, color: Int, medium: Boolean = false) =
        TextView(ctx).apply {
            text = s; textSize = size; setTextColor(color)
            typeface = if (medium) MEDIUM else REGULAR
            includeFontPadding = false
        }

    /** 글자형 버튼(테두리·배경 없음). 보조 동작용. */
    fun textButton(ctx: Context, s: String, color: Int = ACCENT_TEXT) = text(ctx, s, 15f, color, medium = true).apply {
        gravity = Gravity.CENTER
        val p = dp(ctx, 12)
        setPadding(p, p, p, p)
        minHeight = dp(ctx, 48)
        background = pressable(ctx, rounded(ctx, Color.TRANSPARENT, 8))
        isClickable = true
    }
}
