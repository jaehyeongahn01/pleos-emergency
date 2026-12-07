package com.example.emergency

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.graphics.text.LineBreakConfig
import android.os.Build
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

/**
 * 차량 화면용 공통 스타일. 시안(`docs/design`)의 어두운 남색 바탕, 둥근 카드, 파란 강조색을 따른다.
 * 이 에뮬레이터는 160dpi라 1dp = 1px 이다. 글자는 크게, 터치 영역은 넓게 잡는다.
 */
object Ui {
    const val MATCH = LinearLayout.LayoutParams.MATCH_PARENT
    const val WRAP = LinearLayout.LayoutParams.WRAP_CONTENT

    // 색 (시안에서 뽑은 값)
    val BG_TOP = Color.parseColor("#0A131D")
    val BG_BOTTOM = Color.parseColor("#0E1B2C")
    val CARD = Color.parseColor("#122034")
    val CARD_ALT = Color.parseColor("#152338")
    val STROKE = Color.parseColor("#24395A")
    val DIVIDER = Color.parseColor("#1F3350")
    val TEXT = Color.WHITE
    val SUB = Color.parseColor("#A9BACF")
    val MUTED = Color.parseColor("#6F8199")
    val ACCENT = Color.rgb(33, 118, 255)
    val ACCENT_LIGHT = Color.parseColor("#4C97FF")
    val BUTTON_LEFT = Color.parseColor("#1F4C8E")
    val BUTTON_RIGHT = Color.parseColor("#1A3F74")
    val NAV_LEFT = Color.parseColor("#1B3B6A")
    val NAV_RIGHT = Color.parseColor("#0D1C31")
    val GREEN = Color.parseColor("#3FE281")
    val GREEN_BG = Color.parseColor("#0F3A2E")
    val GREEN_TEXT = Color.parseColor("#7FF0AC")
    val RED = Color.parseColor("#FF6B6B")
    val RED_BG = Color.parseColor("#3A1519")
    val DOT_GRAY = Color.parseColor("#5B6473")

    fun dp(context: Context, v: Int): Int = (v * context.resources.displayMetrics.density + 0.5f).toInt()

    fun lin(w: Int, h: Int, weight: Float = 0f) = LinearLayout.LayoutParams(w, h, weight)

    fun frame(w: Int, h: Int, gravity: Int = Gravity.NO_GRAVITY) = FrameLayout.LayoutParams(w, h, gravity)

    /** 화면 전체 바탕 */
    fun background() = GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(BG_TOP, BG_BOTTOM))

    fun shape(context: Context, fill: Int, radiusDp: Int, strokeColor: Int? = null, strokeDp: Int = 1) =
        GradientDrawable().apply {
            setColor(fill)
            cornerRadius = dp(context, radiusDp).toFloat()
            if (strokeColor != null) setStroke(dp(context, strokeDp), strokeColor)
        }

    fun gradientShape(
        context: Context, left: Int, right: Int, radiusDp: Int, strokeColor: Int? = null,
        orientation: GradientDrawable.Orientation = GradientDrawable.Orientation.LEFT_RIGHT,
    ) = GradientDrawable(orientation, intArrayOf(left, right)).apply {
        cornerRadius = dp(context, radiusDp).toFloat()
        if (strokeColor != null) setStroke(dp(context, 1), strokeColor)
    }

    /** 눌렀을 때 물결 효과를 준다. */
    fun ripple(view: View, radiusDp: Int) {
        val mask = GradientDrawable().apply {
            setColor(Color.WHITE)
            cornerRadius = dp(view.context, radiusDp).toFloat()
        }
        view.foreground = RippleDrawable(ColorStateList.valueOf(0x33FFFFFF), null, mask)
        view.isClickable = true
    }

    fun text(context: Context, s: String, sp: Float, color: Int = TEXT, bold: Boolean = false) =
        TextView(context).apply {
            text = s
            textSize = sp
            setTextColor(color)
            if (bold) typeface = Typeface.DEFAULT_BOLD
            includeFontPadding = false
            setLineSpacing(0f, 1.18f)
            keepWords(this)
        }

    /** 한글이 글자 중간에서 줄바꿈되지 않고 어절 단위로 넘어가게 한다 (Android 13 이상) */
    fun keepWords(tv: TextView) {
        if (Build.VERSION.SDK_INT >= 33) {
            tv.setLineBreakWordStyle(LineBreakConfig.LINE_BREAK_WORD_STYLE_PHRASE)
        }
    }

    fun singleLine(tv: TextView): TextView = tv.apply {
        maxLines = 1
        ellipsize = TextUtils.TruncateAt.END
    }

    fun icon(context: Context, paths: List<String>, sizeDp: Int, color: Int = TEXT, stroke: Float = 1.8f) =
        ImageView(context).apply {
            setImageDrawable(PathIcon(paths, color, stroke))
            layoutParams = LinearLayout.LayoutParams(dp(context, sizeDp), dp(context, sizeDp))
        }

    /** 둥근 모서리와 얇은 테두리가 있는 카드 */
    fun card(context: Context, radiusDp: Int = 22, fill: Int = CARD): LinearLayout =
        LinearLayout(context).apply { background = shape(context, fill, radiusDp, STROKE) }

    /** 시안의 "감지 준비 중" 같은 작은 상태 표시 (점 + 글자) */
    fun chip(context: Context, label: String, dot: Int, fill: Int, textColor: Int): LinearLayout =
        LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(context, 22), dp(context, 12), dp(context, 26), dp(context, 12))
            background = shape(context, fill, 40)
            addView(View(context).apply {
                background = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(dot) }
            }, lin(dp(context, 16), dp(context, 16)).apply { rightMargin = dp(context, 12) })
            addView(text(context, label, 26f, textColor, bold = true))
        }

    /** 넓은 파란 버튼 (시안의 "버튼 감지 테스트 >") */
    fun wideButton(context: Context, label: String, iconPaths: List<String>?, onClick: () -> Unit): FrameLayout =
        FrameLayout(context).apply {
            background = gradientShape(context, BUTTON_LEFT, BUTTON_RIGHT, 24, Color.parseColor("#2C5CA0"))
            val center = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
                if (iconPaths != null) {
                    addView(icon(context, iconPaths, 44, TEXT, 1.7f), lin(dp(context, 44), dp(context, 44)).apply {
                        rightMargin = dp(context, 20)
                    })
                }
                addView(text(context, label, 36f, TEXT, bold = true))
            }
            addView(center, frame(MATCH, MATCH, Gravity.CENTER))
            addView(icon(context, Icons.CHEVRON_RIGHT, 36, TEXT, 2f),
                frame(dp(context, 36), dp(context, 36), Gravity.END or Gravity.CENTER_VERTICAL).apply {
                    rightMargin = dp(context, 32)
                })
            ripple(this, 24)
            setOnClickListener { onClick() }
        }

    /** 작은 알약 모양 버튼. filled 이면 파란색, 아니면 어두운 카드색 */
    fun pill(context: Context, label: String, filled: Boolean = false, onClick: () -> Unit): TextView =
        TextView(context).apply {
            text = label
            textSize = 30f
            setTextColor(TEXT)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            minHeight = dp(context, 88)
            setPadding(dp(context, 40), 0, dp(context, 40), 0)
            background = if (filled) gradientShape(context, BUTTON_LEFT, BUTTON_RIGHT, 44, Color.parseColor("#2C5CA0"))
            else shape(context, CARD, 44, STROKE)
            ripple(this, 44)
            setOnClickListener { onClick() }
        }

    /** 동그란 아이콘 버튼 (도움말의 이전/다음) */
    fun roundButton(context: Context, iconPaths: List<String>, enabled: Boolean, onClick: () -> Unit): FrameLayout =
        FrameLayout(context).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(if (enabled) Color.parseColor("#17407A") else Color.parseColor("#14233A"))
                setStroke(dp(context, 1), if (enabled) Color.parseColor("#2C5CA0") else STROKE)
            }
            addView(icon(context, iconPaths, 36, if (enabled) TEXT else MUTED, 2f),
                frame(dp(context, 36), dp(context, 36), Gravity.CENTER))
            if (enabled) { ripple(this, 40); setOnClickListener { onClick() } }
            alpha = if (enabled) 1f else 0.5f
        }

    /** 은은한 빛이 퍼진 원 안에 내용을 놓는 배지 (방패, 음소거 아이콘) */
    fun glowBadge(context: Context, sizeDp: Int, ring: Int, glow: Int, content: View, contentDp: Int): FrameLayout =
        FrameLayout(context).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                gradientType = GradientDrawable.RADIAL_GRADIENT
                gradientRadius = dp(context, sizeDp) / 2f
                colors = intArrayOf(Color.parseColor("#1A3558"), glow)
                setStroke(dp(context, 3), ring)
            }
            addView(content, frame(dp(context, contentDp), dp(context, contentDp), Gravity.CENTER))
        }

    /** 큰 방패 배지 (홈 화면, 도움말 첫 쪽) */
    fun shieldBadge(context: Context, sizeDp: Int, ring: Int, glow: Int): FrameLayout {
        val shield = ImageView(context).apply {
            setImageDrawable(ShieldDrawable(Color.parseColor("#F2F7FF"), Color.parseColor("#8DB7F5"), Color.parseColor("#1F66D6")))
        }
        return glowBadge(context, sizeDp, ring, glow, shield, sizeDp * 55 / 100)
    }

    /** 위쪽 로고용 작은 방패 */
    fun logo(context: Context, sizeDp: Int) = ImageView(context).apply {
        setImageDrawable(ShieldDrawable(Color.parseColor("#4C97FF"), Color.parseColor("#1F55C8"), Color.WHITE))
        layoutParams = LinearLayout.LayoutParams(dp(context, sizeDp), dp(context, sizeDp))
    }
}
