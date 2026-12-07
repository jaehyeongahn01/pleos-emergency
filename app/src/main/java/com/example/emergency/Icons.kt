package com.example.emergency

import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.Shader
import android.graphics.drawable.Drawable
import androidx.core.graphics.PathParser

/**
 * 앱에서 쓰는 선(line) 아이콘. 이미지 파일 없이 24x24 좌표의 경로로 그린다.
 * 색과 선 굵기는 사용하는 곳에서 정한다. [Ui.icon] 참고.
 */
object Icons {
    val HOME = listOf("M3,11.2 L12,3.6 L21,11.2", "M5.6,9.6 V20 H10 V14.5 H14 V20 H18.4 V9.6")

    /** 설정(톱니바퀴). 바깥 윤곽과 가운데 구멍을 한 경로로 그린다. */
    val GEAR = listOf(
        "M19.43,12.98c0.04,-0.32 0.07,-0.64 0.07,-0.98s-0.03,-0.66 -0.07,-0.98l2.11,-1.65c0.19,-0.15 0.24,-0.42 0.12,-0.64l-2,-3.46" +
            "c-0.12,-0.22 -0.39,-0.3 -0.61,-0.22l-2.49,1c-0.52,-0.4 -1.08,-0.73 -1.69,-0.98l-0.38,-2.65C14.46,2.18 14.25,2 14,2h-4" +
            "c-0.25,0 -0.46,0.18 -0.49,0.42l-0.38,2.65c-0.61,0.25 -1.17,0.59 -1.69,0.98l-2.49,-1c-0.23,-0.09 -0.49,0 -0.61,0.22l-2,3.46" +
            "c-0.13,0.22 -0.07,0.49 0.12,0.64l2.11,1.65c-0.04,0.32 -0.07,0.65 -0.07,0.98s0.03,0.66 0.07,0.98l-2.11,1.65" +
            "c-0.19,0.15 -0.24,0.42 -0.12,0.64l2,3.46c0.12,0.22 0.39,0.3 0.61,0.22l2.49,-1c0.52,0.4 1.08,0.73 1.69,0.98l0.38,2.65" +
            "c0.03,0.24 0.24,0.42 0.49,0.42h4c0.25,0 0.46,-0.18 0.49,-0.42l0.38,-2.65c0.61,-0.25 1.17,-0.59 1.69,-0.98l2.49,1" +
            "c0.23,0.09 0.49,0 0.61,-0.22l2,-3.46c0.12,-0.22 0.07,-0.49 -0.12,-0.64l-2.11,-1.65z",
        "M12,15.5c-1.93,0 -3.5,-1.57 -3.5,-3.5s1.57,-3.5 3.5,-3.5 3.5,1.57 3.5,3.5 -1.57,3.5 -3.5,3.5z"
    )

    /** 시험(플라스크) */
    val FLASK = listOf(
        "M9.2,3.5 H14.8",
        "M10,3.5 V9.4 L4.8,18.6 A1.6,1.6 0 0 0 6.2,21 H17.8 A1.6,1.6 0 0 0 19.2,18.6 L14,9.4 V3.5",
        "M7.6,15 H16.4"
    )

    /** 기록(목록) */
    val LIST = listOf(
        "M6,4 H18 A2,2 0 0 1 20,6 V18 A2,2 0 0 1 18,20 H6 A2,2 0 0 1 4,18 V6 A2,2 0 0 1 6,4 Z",
        "M8,9 H8.2", "M11.5,9 H16", "M8,12.5 H8.2", "M11.5,12.5 H16", "M8,16 H8.2", "M11.5,16 H16"
    )

    val HELP = listOf(
        "M3,12 A9,9 0 1 0 21,12 A9,9 0 1 0 3,12 Z",
        "M9.4,9.6 A2.7,2.7 0 1 1 12.9,12.2 C12.2,12.6 12,13.1 12,14",
        "M12,17.2 H12.2"
    )

    val PHONE = listOf(
        "M6.62,10.79c1.44,2.83 3.76,5.14 6.59,6.59l2.2,-2.2c0.27,-0.27 0.67,-0.36 1.02,-0.24 1.12,0.37 2.33,0.57 3.57,0.57" +
            " 0.55,0 1,0.45 1,1V20c0,0.55 -0.45,1 -1,1 -9.39,0 -17,-7.61 -17,-17 0,-0.55 0.45,-1 1,-1h3.5c0.55,0 1,0.45 1,1" +
            " 0,1.25 0.2,2.45 0.57,3.57 0.11,0.35 0.03,0.74 -0.25,1.02l-2.2,2.2z"
    )

    val CAR = listOf(
        "M4.2,15.5 L5.8,9.6 A2,2 0 0 1 7.7,8 H16.3 A2,2 0 0 1 18.2,9.6 L19.8,15.5 V19 H17.5 V17.5 H6.5 V19 H4.2 Z",
        "M4.2,15.5 H19.8", "M7.4,12.4 H7.6", "M16.4,12.4 H16.6"
    )

    val CHAT = listOf(
        "M4,6 A2,2 0 0 1 6,4 H14 A2,2 0 0 1 16,6 V10 A2,2 0 0 1 14,12 H9.5 L6,14.6 V12 A2,2 0 0 1 4,10 Z",
        "M18,9 A2,2 0 0 1 20.5,11 V15 A2,2 0 0 1 18.5,17 V19.6 L15,17 H11 A2,2 0 0 1 9,15 V14"
    )

    /** 음소거(스피커에 X) */
    val MUTE = listOf("M4,9.5 H7.5 L12.5,5.5 V18.5 L7.5,14.5 H4 Z", "M16,9.5 L20.5,14.5", "M20.5,9.5 L16,14.5")

    val LAYERS = listOf(
        "M12,3.5 L20.5,8.2 L12,12.9 L3.5,8.2 Z", "M3.5,12 L12,16.7 L20.5,12", "M3.5,15.8 L12,20.5 L20.5,15.8"
    )

    val CHEVRON_RIGHT = listOf("M9.5,5.5 L16,12 L9.5,18.5")
    val CHEVRON_LEFT = listOf("M14.5,5.5 L8,12 L14.5,18.5")
    val CHECK = listOf("M5,12.6 L9.9,17.4 L19,7.4")
    val SHIELD = listOf("M12,2.8 L4.8,5.6 V11.4 C4.8,16 7.9,19.8 12,21.2 C16.1,19.8 19.2,16 19.2,11.4 V5.6 Z")

    const val SHIELD_PATH = "M12,2.8 L4.8,5.6 V11.4 C4.8,16 7.9,19.8 12,21.2 C16.1,19.8 19.2,16 19.2,11.4 V5.6 Z"
    const val CHECK_PATH = "M8.2,12.2 L11,15 L16,9.2"
}

/** [Icons]의 경로들을 한 가지 색의 선으로 그리는 드로어블. */
class PathIcon(
    paths: List<String>,
    color: Int,
    private val strokeWidth: Float = 1.8f,
) : Drawable() {

    private val parsed: List<Path> = paths.map {
        requireNotNull(PathParser.createPathFromPathData(it)) { "아이콘 경로를 읽을 수 없음: $it" }
    }
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        this.color = color
    }

    override fun draw(canvas: Canvas) {
        val b = bounds
        if (b.isEmpty) return
        canvas.save()
        canvas.translate(b.left.toFloat(), b.top.toFloat())
        val s = b.width() / 24f
        canvas.scale(s, s)
        paint.strokeWidth = strokeWidth
        for (p in parsed) canvas.drawPath(p, paint)
        canvas.restore()
    }

    override fun setAlpha(alpha: Int) { paint.alpha = alpha }
    override fun setColorFilter(colorFilter: ColorFilter?) { paint.colorFilter = colorFilter }
    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}

/** 로고와 상태 표시에 쓰는 방패 모양(위에서 아래로 번지는 색 + 체크). */
class ShieldDrawable(
    private val topColor: Int,
    private val bottomColor: Int,
    checkColor: Int,
    private val withCheck: Boolean = true,
) : Drawable() {

    private val shield = requireNotNull(PathParser.createPathFromPathData(Icons.SHIELD_PATH))
    private val check = requireNotNull(PathParser.createPathFromPathData(Icons.CHECK_PATH))
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val checkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        strokeWidth = 2.4f
        color = checkColor
    }

    override fun draw(canvas: Canvas) {
        val b = bounds
        if (b.isEmpty) return
        canvas.save()
        canvas.translate(b.left.toFloat(), b.top.toFloat())
        val s = b.width() / 24f
        canvas.scale(s, s)
        fillPaint.shader = LinearGradient(0f, 2f, 0f, 22f, topColor, bottomColor, Shader.TileMode.CLAMP)
        canvas.drawPath(shield, fillPaint)
        if (withCheck) canvas.drawPath(check, checkPaint)
        canvas.restore()
    }

    override fun setAlpha(alpha: Int) { fillPaint.alpha = alpha; checkPaint.alpha = alpha }
    override fun setColorFilter(colorFilter: ColorFilter?) {
        fillPaint.colorFilter = colorFilter; checkPaint.colorFilter = colorFilter
    }
    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}
