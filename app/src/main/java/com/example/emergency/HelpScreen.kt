package com.example.emergency

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView

/**
 * 도움말(사용 방법) 6쪽. 앱을 처음 열면 자동으로 보여 주고, 이후에는 왼쪽 메뉴의 '도움말'로 다시 본다.
 * 마지막 쪽에서 '시작하기'를 누르면 홈으로 간다.
 */
class HelpScreen(ctx: Context, private val onFinish: () -> Unit) : Screen(ctx) {

    private class Page(
        val title: String,
        val body: String,
        val art: GuideArt.Kind?,
        /** 본문 아래 상자에 보여 줄 글 (예: 예시 신고 메시지) */
        val extra: (() -> String)? = null,
    )

    private val pages: List<Page> by lazy { buildPages() }
    private var index = 0
    private lateinit var cardBody: FrameLayout

    override fun build(): View {
        val pad = Ui.dp(ctx, 36)
        val column = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
        }
        column.addView(pageHeader("사용 방법", "앱을 안전하게 사용하는 방법을 안내합니다."))
        cardBody = FrameLayout(ctx)
        val card = Ui.card(ctx, 28).apply {
            addView(cardBody, Ui.lin(Ui.MATCH, Ui.MATCH))
        }
        column.addView(card, Ui.lin(Ui.MATCH, 0, 1f).apply { topMargin = Ui.dp(ctx, 28) })
        render()
        return column
    }

    override fun onShow() {
        // 처음 열었을 때만 1쪽부터. 이후에는 보던 쪽을 유지한다.
        markSeen(ctx)
    }

    private fun go(i: Int) {
        index = i.coerceIn(0, pages.lastIndex)
        render()
    }

    private fun render() {
        val p = pages[index]
        val inner = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(Ui.dp(ctx, 44), Ui.dp(ctx, 36), Ui.dp(ctx, 44), Ui.dp(ctx, 32))
        }

        // 위: 글(왼쪽) + 그림(오른쪽)
        val top = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val left = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL }
        left.addView(Ui.chip(ctx, "${index + 1} / ${pages.size}", Ui.ACCENT_LIGHT, Color13315C, Color9CC6FF),
            Ui.lin(Ui.WRAP, Ui.WRAP))
        left.addView(Ui.text(ctx, p.title, 44f, Ui.TEXT, bold = true),
            Ui.lin(Ui.MATCH, Ui.WRAP).apply { topMargin = Ui.dp(ctx, 26) })
        left.addView(Ui.text(ctx, p.body, 29f, Ui.SUB),
            Ui.lin(Ui.MATCH, Ui.WRAP).apply { topMargin = Ui.dp(ctx, 18) })
        p.extra?.invoke()?.let { extra ->
            left.addView(TextView(ctx).apply {
                text = extra
                textSize = 26f
                setTextColor(Ui.TEXT)
                setLineSpacing(0f, 1.15f)
                setPadding(Ui.dp(ctx, 24), Ui.dp(ctx, 18), Ui.dp(ctx, 24), Ui.dp(ctx, 18))
                background = Ui.shape(ctx, Ui.CARD_ALT, 16, Ui.STROKE)
                Ui.keepWords(this)
            }, Ui.lin(Ui.MATCH, Ui.WRAP).apply { topMargin = Ui.dp(ctx, 20) })
        }
        top.addView(left, Ui.lin(0, Ui.WRAP, 1f).apply { rightMargin = Ui.dp(ctx, 36) })

        val right = FrameLayout(ctx)
        if (p.art != null) {
            right.addView(GuideArt(ctx, p.art, 1f), Ui.frame(Ui.MATCH, Ui.WRAP, Gravity.CENTER))
        } else {
            right.addView(Ui.shieldBadge(ctx, 260, android.graphics.Color.parseColor("#2F6FD0"),
                android.graphics.Color.parseColor("#14305C")), Ui.frame(Ui.dp(ctx, 260), Ui.dp(ctx, 260), Gravity.CENTER))
        }
        top.addView(right, Ui.lin(0, Ui.WRAP, 1.3f))
        inner.addView(top, Ui.lin(Ui.MATCH, 0, 1f))

        // 아래: 이전 / 점 / 다음
        val nav = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        nav.addView(Ui.roundButton(ctx, Icons.CHEVRON_LEFT, enabled = index > 0) { go(index - 1) },
            Ui.lin(Ui.dp(ctx, 84), Ui.dp(ctx, 84)))
        val dots = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        pages.indices.forEach { i ->
            val active = i == index
            dots.addView(View(ctx).apply {
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(if (active) android.graphics.Color.parseColor("#F4F4F4") else android.graphics.Color.parseColor("#263A56"))
                }
            }, Ui.lin(Ui.dp(ctx, if (active) 18 else 14), Ui.dp(ctx, if (active) 18 else 14)).apply {
                leftMargin = Ui.dp(ctx, 9); rightMargin = Ui.dp(ctx, 9)
            })
        }
        nav.addView(dots, Ui.lin(0, Ui.WRAP, 1f))
        if (index == pages.lastIndex) {
            nav.addView(Ui.pill(ctx, "시작하기", filled = true) { markSeen(ctx); onFinish() }, Ui.lin(Ui.WRAP, Ui.dp(ctx, 84)))
        } else {
            nav.addView(Ui.roundButton(ctx, Icons.CHEVRON_RIGHT, enabled = true) { go(index + 1) },
                Ui.lin(Ui.dp(ctx, 84), Ui.dp(ctx, 84)))
        }
        inner.addView(nav, Ui.lin(Ui.MATCH, Ui.WRAP).apply { topMargin = Ui.dp(ctx, 20) })

        cardBody.removeAllViews()
        cardBody.addView(inner, Ui.frame(Ui.MATCH, Ui.MATCH))
    }

    private fun buildPages(): List<Page> {
        val count = ButtonService.PRESS_COUNT
        return listOf(
            Page(
                "강도 몰래 신고",
                "위협을 받아 휴대폰이나 화면을 쓸 수 없을 때, 핸들의 버튼만 눌러 조용히 도움을 요청하는 앱입니다.\n\n" +
                    "처음 한 번만 설정하고 나면, 앱을 열어 두지 않아도 내비게이션이나 음악 앱을 쓰는 중에 동작합니다.",
                null
            ),
            Page(
                "1. 화면은 이렇게 생겼습니다",
                "왼쪽은 속도와 주행거리가 보이는 주행 정보 영역, 오른쪽은 내비게이션 같은 앱 화면, 아래는 앱 바(독)입니다.\n" +
                    "아무 앱을 쓰고 있어도 괜찮습니다.",
                GuideArt.Kind.DISPLAY_PLAIN
            ),
            Page(
                "2. 핸들 버튼을 누릅니다",
                "핸들의 음소거(MUTE) 버튼을 ${count}번 연속으로 빠르게 누르세요. 누르는 사이가 1.5초 이상 벌어지면 처음부터 다시 셉니다.\n\n" +
                    "평소 소리를 끄고 켜는 동작과 같아서 옆 사람에게 특별해 보이지 않습니다.\n" +
                    "(그림은 예시이며 버튼 모양과 위치는 차종마다 다릅니다.)",
                GuideArt.Kind.WHEEL
            ),
            Page(
                "3. 인식되면",
                (if (SEND_IMPLEMENTED)
                    "화면 왼쪽 위, 주행거리와 속도 사이에 파란 점이 켜지고 설정한 번호로 신고 메시지가 자동으로 전송됩니다."
                else
                    "화면 왼쪽 위, 주행거리와 속도 사이에 파란 점이 켜지고 신고 메시지가 준비됩니다.\n" +
                        "(현재 버전은 메시지 전송 기능을 준비 중입니다.)") +
                    "\n소리나 팝업은 나오지 않습니다.\n\n신고 메시지 예시:",
                GuideArt.Kind.DISPLAY_DOT,
                extra = { ReportMessage.build(ReportMessage.load(ctx), System.currentTimeMillis()) }
            ),
            Page(
                "4. 파란 점을 끄려면",
                "• 앱을 열고 홈 화면의 '인식 표시 끄기'를 누르세요.\n" +
                    "• 시동을 껐다 켜면 자동으로 꺼집니다.\n\n" +
                    "파란 점은 직접 끄기 전까지 계속 켜져 있습니다.",
                GuideArt.Kind.OFF
            ),
            Page(
                "5. 다시 보고 싶으면",
                "이 설명은 언제든 다시 볼 수 있습니다. 앱을 열고 왼쪽 메뉴의 '도움말'을 누르세요.\n\n" +
                    "신고 메시지와 받는 번호는 '신고 설정'에서, 버튼이 잘 감지되는지는 '작동 테스트'에서 확인할 수 있습니다.",
                GuideArt.Kind.HELP
            ),
        )
    }

    companion object {
        private const val PREFS = "app"
        private const val KEY_SEEN = "guide_seen"
        private val Color13315C = android.graphics.Color.parseColor("#13315C")
        private val Color9CC6FF = android.graphics.Color.parseColor("#9CC6FF")

        /** 신고 메시지를 실제로 전송하는 기능이 들어가면 true 로 바꾼다. 안내 문구가 함께 바뀐다. */
        const val SEND_IMPLEMENTED = false

        fun isSeen(context: Context): Boolean =
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_SEEN, false)

        fun markSeen(context: Context) {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(KEY_SEEN, true).apply()
        }
    }
}
