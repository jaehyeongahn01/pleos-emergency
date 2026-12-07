package com.example.emergency

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import java.util.Locale

/**
 * 작동 테스트: 실제 신고 없이 MUTE 버튼 입력이 잘 감지되는지 시험한다.
 * 이 화면이 보이는 동안에는 [TestMode]가 켜져서, 4번을 눌러도 파란 점이나 신고 메시지가 만들어지지 않는다.
 * 완료한 시험은 '신고 기록'에 (테스트)로 남는다.
 */
class TestScreen(ctx: Context) : Screen(ctx), TestMode.Listener {

    private val handler = Handler(Looper.getMainLooper())
    private val circles = ArrayList<FrameLayout>()
    private lateinit var heading: TextView
    private lateinit var hint: TextView
    private lateinit var note: TextView
    private var count = 0

    /** 시험 모드 유지: 화면이 보이는 동안 1초마다 연장한다 (끊기면 몇 초 뒤 저절로 꺼짐) */
    private val lease = object : Runnable {
        override fun run() {
            TestMode.renew()
            handler.postDelayed(this, 1_000L)
        }
    }

    /** 누름 사이가 너무 길어져 서비스가 처음부터 다시 세는 시점에 맞춰 화면도 비운다 */
    private val reset = Runnable { show(0, done = false) }

    override fun build(): View {
        val pad = Ui.dp(ctx, 36)
        val gap = String.format(Locale.US, "%.1f", ButtonService.MAX_GAP_MS / 1000.0)
        val column = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
        }
        column.addView(pageHeader("버튼 감지 테스트", "실제 신고 없이 MUTE 버튼 입력 감지를 시험합니다."))

        val center = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
        }
        val mute = ImageView(ctx).apply { setImageDrawable(PathIcon(Icons.MUTE, Color.parseColor("#BFD9F5"), 1.6f)) }
        center.addView(Ui.glowBadge(ctx, 190, Color.parseColor("#2C5CA0"), Color.parseColor("#102746"), mute, 100),
            Ui.lin(Ui.dp(ctx, 190), Ui.dp(ctx, 190)))
        heading = Ui.text(ctx, "MUTE 버튼을\n${ButtonService.PRESS_COUNT}회 연속으로 눌러보세요.", 46f, Ui.TEXT, bold = true)
            .apply { gravity = Gravity.CENTER }
        center.addView(heading, Ui.lin(Ui.WRAP, Ui.WRAP).apply { topMargin = Ui.dp(ctx, 36) })
        hint = Ui.text(ctx, "각 입력 사이 ${gap}초 이내", 29f, Ui.SUB).apply { gravity = Gravity.CENTER }
        center.addView(hint, Ui.lin(Ui.WRAP, Ui.WRAP).apply { topMargin = Ui.dp(ctx, 16) })

        val dots = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        repeat(ButtonService.PRESS_COUNT) {
            val c = FrameLayout(ctx)
            circles.add(c)
            dots.addView(c, Ui.lin(Ui.dp(ctx, 92), Ui.dp(ctx, 92)).apply {
                leftMargin = Ui.dp(ctx, 16); rightMargin = Ui.dp(ctx, 16)
            })
        }
        center.addView(dots, Ui.lin(Ui.WRAP, Ui.WRAP).apply { topMargin = Ui.dp(ctx, 40) })

        note = Ui.text(ctx, "", 28f, Ui.GREEN_TEXT, bold = true).apply { gravity = Gravity.CENTER }
        center.addView(note, Ui.lin(Ui.WRAP, Ui.WRAP).apply { topMargin = Ui.dp(ctx, 28) })

        column.addView(center, Ui.lin(Ui.MATCH, Ui.WRAP).apply { topMargin = Ui.dp(ctx, 24) })
        show(0, done = false)
        return scrollOf(column)
    }

    override fun onShow() {
        show(0, done = false)
        TestMode.listener = this
        handler.removeCallbacks(lease)
        lease.run()
    }

    override fun onHide() {
        handler.removeCallbacks(lease)
        handler.removeCallbacks(reset)
        TestMode.end()
        if (TestMode.listener === this) TestMode.listener = null
    }

    override fun onProgress(count: Int) {
        show(count, done = false)
        handler.removeCallbacks(reset)
        handler.postDelayed(reset, ButtonService.MAX_GAP_MS + 300L)
    }

    override fun onCompleted() {
        show(ButtonService.PRESS_COUNT, done = true)
        handler.removeCallbacks(reset)
        handler.postDelayed(reset, 3_500L)
    }

    private fun show(count: Int, done: Boolean) {
        this.count = count
        circles.forEachIndexed { i, c ->
            c.removeAllViews()
            if (i < count) {
                c.background = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                    intArrayOf(Color.parseColor("#3D8BFF"), Color.parseColor("#1F5FC4"))).apply { shape = GradientDrawable.OVAL }
                c.addView(Ui.icon(ctx, Icons.CHECK, 52, Ui.TEXT, 2.6f), Ui.frame(Ui.dp(ctx, 52), Ui.dp(ctx, 52), Gravity.CENTER))
            } else {
                c.background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(Color.parseColor("#111E2F"))
                    setStroke(Ui.dp(ctx, 2), Color.parseColor("#2A3F5C"))
                }
            }
        }
        note.text = if (done) "감지 성공! ${ButtonService.PRESS_COUNT}회 입력이 확인되었습니다.\n신고 기록에 (테스트)로 남았습니다." else ""
    }
}
