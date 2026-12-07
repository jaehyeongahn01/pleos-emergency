package com.example.emergency

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Path
import android.graphics.Rect
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.view.View

/**
 * 사용법 안내에 쓰는 그림.
 *  - DISPLAY_PLAIN / DISPLAY_DOT: 에뮬레이터에서 찍은 실제 Pleos 화면 위에 설명 표시
 *  - WHEEL: 제공받은 오디오 버튼 사진 위에 MUTE 버튼 강조
 *  - HELP:  왼쪽 메뉴의 '도움말' 위치 (코드로 그린 작은 그림)
 *  - OFF:   홈 화면의 '인식 표시 끄기' 버튼 위치 (코드로 그린 작은 그림)
 */
class GuideArt(
    context: Context,
    private val kind: Kind,
    /** 안내 화면 폭에서 그림이 차지하는 비율 */
    private val widthFraction: Float = 0.6f,
) : View(context) {

    enum class Kind { DISPLAY_PLAIN, DISPLAY_DOT, WHEEL, HELP, OFF }

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val d = context.resources.displayMetrics.density

    override fun onMeasure(widthSpec: Int, heightSpec: Int) {
        val w = (MeasureSpec.getSize(widthSpec) * widthFraction).toInt()
        // Pleos 화면 비율(16:9)로 높이를 정한다.
        val ratio = if (kind == Kind.WHEEL) 438f / 686f else 9f / 16f
        setMeasuredDimension(w, (w * ratio).toInt())
    }

    override fun onDraw(c: Canvas) {
        when (kind) {
            Kind.DISPLAY_PLAIN -> drawScreenshot(c, R.drawable.guide_screen_plain, withDot = false)
            Kind.DISPLAY_DOT -> drawScreenshot(c, R.drawable.guide_screen_dot, withDot = true)
            Kind.WHEEL -> drawWheel(c)
            Kind.HELP -> drawMenuMini(c)
            Kind.OFF -> drawOffMini(c)
        }
    }

    // ── Pleos 화면 (실제 에뮬레이터 캡처 위에 설명 표시) ─────────────────
    private fun drawScreenshot(c: Canvas, resId: Int, withDot: Boolean) {
        val w = width.toFloat()
        val h = height.toFloat()
        val bmp = bitmap(resId) ?: return

        // 모서리를 둥글게 자르고 캡처를 그린다.
        val clip = Path().apply { addRoundRect(RectF(0f, 0f, w, h), 14f * d, 14f * d, Path.Direction.CW) }
        c.save()
        c.clipPath(clip)
        c.drawBitmap(bmp, Rect(0, 0, bmp.width, bmp.height), RectF(0f, 0f, w, h), bitmapPaint)
        c.restore()

        // 실제 화면(2560x1440) 비율 기준 좌표
        fun x(px: Float) = w * px / 2560f
        fun y(py: Float) = h * py / 1440f

        if (withDot) {
            // 파란 점 위치 (중심 294, 44)
            val cx = x(294f)
            val cy = y(44f)
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 4f * d
            paint.color = Color.rgb(255, 60, 60)
            c.drawCircle(cx, cy, h * 0.05f, paint)
            c.drawLine(cx + h * 0.035f, cy + h * 0.035f, x(560f), y(250f), paint)
            tag(c, "여기에 파란 점이 켜집니다", x(420f), y(250f), h * 0.05f)
        } else {
            tag(c, "① 주행 정보", x(200f), y(870f), h * 0.05f)
            tag(c, "② 앱 화면 (내비게이션·음악 등)", x(1150f), y(300f), h * 0.05f)
            tag(c, "③ 앱 바 (독)", x(1900f), y(1272f), h * 0.05f)
        }
    }

    private var cached: Pair<Int, Bitmap>? = null
    private val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

    private fun bitmap(resId: Int): Bitmap? {
        cached?.let { if (it.first == resId) return it.second }
        val bmp = BitmapFactory.decodeResource(resources, resId) ?: return null
        cached = resId to bmp
        return bmp
    }

    // ── 핸들 (사용자가 제공한 오디오 버튼 사진 위에 MUTE 강조) ─────────────
    private fun drawWheel(c: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        val bmp = bitmap(R.drawable.guide_wheel) ?: return
        val clip = Path().apply { addRoundRect(RectF(0f, 0f, w, h), 14f * d, 14f * d, Path.Direction.CW) }
        c.save()
        c.clipPath(clip)
        c.drawBitmap(bmp, Rect(0, 0, bmp.width, bmp.height), RectF(0f, 0f, w, h), bitmapPaint)
        c.restore()

        // 사진(686x438) 좌표 기준. ③ 음소거 버튼 = (648, 277)
        fun x(px: Float) = w * px / 686f
        fun y(py: Float) = h * py / 438f
        val cx = x(642f)
        val cy = y(277f)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 4f * d
        paint.color = Color.rgb(255, 60, 60)
        c.drawCircle(cx, cy, h * 0.085f, paint)
        c.drawLine(cx, cy - h * 0.085f, x(560f), y(112f), paint)
        tag(c, "③ 음소거(MUTE) 버튼을", x(330f), y(58f), h * 0.07f)
        tag(c, "빠르게 4번 누르세요", x(330f), y(100f), h * 0.07f)
    }

    // ── 왼쪽 메뉴에서 '도움말' 위치 ───────────────────────────────
    private fun drawMenuMini(c: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        fill(c, RectF(0f, 0f, w, h), Ui.BG_TOP, 14f * d)
        // 로고 줄
        text(c, "강도 몰래 신고", w * 0.07f, h * 0.12f, h * 0.06f, Color.WHITE, bold = true)
        val names = listOf("홈", "신고 설정", "작동 테스트", "신고 기록", "도움말")
        val itemH = h * 0.125f
        val top = h * 0.2f
        names.forEachIndexed { i, n ->
            val r = RectF(w * 0.04f, top + i * (itemH + h * 0.018f), w * 0.40f, top + i * (itemH + h * 0.018f) + itemH)
            val on = i == names.lastIndex
            if (on) fill(c, r, Ui.NAV_LEFT, 10f * d)
            text(c, n, r.left + w * 0.04f, r.centerY() + h * 0.02f, h * 0.056f, if (on) Color.WHITE else Ui.MUTED, bold = on)
            if (on) {
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 3f * d
                paint.color = Color.rgb(255, 80, 80)
                c.drawRoundRect(RectF(r.left - 6f * d, r.top - 6f * d, r.right + 6f * d, r.bottom + 6f * d), 12f * d, 12f * d, paint)
                tag(c, "여기를 누르세요", r.right + w * 0.07f, r.centerY() + h * 0.02f, h * 0.056f)
            }
        }
    }

    // ── 홈 화면의 '인식 표시 끄기' 위치 ───────────────────────────
    private fun drawOffMini(c: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        fill(c, RectF(0f, 0f, w, h), Ui.BG_TOP, 14f * d)
        val card = RectF(w * 0.05f, h * 0.10f, w * 0.95f, h * 0.90f)
        fill(c, card, Ui.CARD, 18f * d)
        // 방패
        val shield = ShieldDrawable(Color.parseColor("#F2F7FF"), Color.parseColor("#8DB7F5"), Color.parseColor("#1F66D6"))
        val sz = h * 0.34f
        shield.setBounds((card.left + w * 0.07f).toInt(), (card.top + h * 0.12f).toInt(),
            (card.left + w * 0.07f + sz).toInt(), (card.top + h * 0.12f + sz).toInt())
        shield.draw(c)
        text(c, "신호가 인식되었습니다", card.left + w * 0.07f + sz + w * 0.04f, card.top + h * 0.22f, h * 0.065f, Color.WHITE, bold = true)
        text(c, "화면의 파란 점은 아래 버튼으로 끌 수 있습니다", card.left + w * 0.07f + sz + w * 0.04f, card.top + h * 0.31f, h * 0.045f, Ui.SUB)
        // 버튼
        val btn = RectF(card.left + w * 0.07f + sz + w * 0.04f, card.top + h * 0.38f, card.left + w * 0.07f + sz + w * 0.04f + w * 0.40f, card.top + h * 0.38f + h * 0.15f)
        fill(c, btn, Ui.BUTTON_LEFT, 40f * d)
        text(c, "인식 표시 끄기", btn.left + w * 0.06f, btn.centerY() + h * 0.02f, h * 0.056f, Color.WHITE, bold = true)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 3f * d
        paint.color = Color.rgb(255, 80, 80)
        c.drawRoundRect(RectF(btn.left - 6f * d, btn.top - 6f * d, btn.right + 6f * d, btn.bottom + 6f * d), 44f * d, 44f * d, paint)
        tag(c, "여기를 누르세요", btn.left, btn.bottom + h * 0.11f, h * 0.05f)
    }

    // ── 그리기 도우미 ─────────────────────────────────────────────
    private fun fill(c: Canvas, r: RectF, color: Int, radius: Float) {
        paint.style = Paint.Style.FILL
        paint.color = color
        if (radius > 0f) c.drawRoundRect(r, radius, radius, paint) else c.drawRect(r, paint)
    }

    private fun text(c: Canvas, s: String, x: Float, y: Float, size: Float, color: Int, bold: Boolean = false) {
        paint.style = Paint.Style.FILL
        paint.color = color
        paint.textSize = size
        paint.typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        c.drawText(s, x, y, paint)
    }

    /** 사진 위에서도 잘 읽히도록 빨간 바탕에 흰 글씨를 쓴다. (x, y 는 글씨 왼쪽 아래 기준) */
    private fun tag(c: Canvas, s: String, x: Float, y: Float, size: Float) {
        paint.style = Paint.Style.FILL
        paint.textSize = size
        paint.typeface = Typeface.DEFAULT_BOLD
        val tw = paint.measureText(s)
        val padX = size * 0.45f
        val padY = size * 0.35f
        paint.color = Color.rgb(230, 40, 40)
        c.drawRoundRect(RectF(x - padX, y - size - padY * 0.2f, x + tw + padX, y + padY), 8f * d, 8f * d, paint)
        paint.color = Color.WHITE
        c.drawText(s, x, y, paint)
    }

    /** 줄바꿈이 있는 빨간 설명 글씨 */
    private fun label(c: Canvas, s: String, x: Float, y: Float, size: Float) {
        s.split("\n").forEachIndexed { i, line ->
            text(c, line, x, y + i * size * 1.3f, size, Color.rgb(255, 80, 80), bold = true)
        }
    }
}
