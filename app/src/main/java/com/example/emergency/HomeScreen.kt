package com.example.emergency

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 홈: 안전모드 상태를 한눈에 보여 준다.
 *  - 준비됨: 접근성 서비스가 켜져 있고, 인식 기록이 없음
 *  - 꺼짐:   접근성 서비스가 꺼져 있음 → 켜러 가는 버튼
 *  - 인식됨: 신고 패턴이 인식되어 파란 점이 켜져 있음 → '인식 표시 끄기'
 */
class HomeScreen(ctx: Context, private val goTest: () -> Unit) : Screen(ctx) {

    private enum class State { READY, OFF, DETECTED }

    private lateinit var badgeHolder: FrameLayout
    private lateinit var title: TextView
    private lateinit var sub: TextView
    private lateinit var chipHolder: FrameLayout
    private lateinit var action: TextView
    private var shown: String? = null

    override fun build(): View {
        val pad = Ui.dp(ctx, 36)
        val column = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
        }

        // ── 상태 카드: 방패 + 제목 + 설명, 오른쪽 위에 상태 표시
        badgeHolder = FrameLayout(ctx)
        title = Ui.text(ctx, "", 58f, Ui.TEXT, bold = true)
        sub = Ui.text(ctx, "", 30f, Ui.SUB)
        action = Ui.pill(ctx, "", filled = true) { onAction() }
        val texts = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            addView(title)
            addView(sub, Ui.lin(Ui.MATCH, Ui.WRAP).apply { topMargin = Ui.dp(ctx, 18) })
            addView(action, Ui.lin(Ui.WRAP, Ui.WRAP).apply { topMargin = Ui.dp(ctx, 28) })
        }
        val row = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(Ui.dp(ctx, 44), Ui.dp(ctx, 44), Ui.dp(ctx, 44), Ui.dp(ctx, 44))
            addView(badgeHolder, Ui.lin(Ui.dp(ctx, 230), Ui.dp(ctx, 230)).apply { rightMargin = Ui.dp(ctx, 48) })
            addView(texts, Ui.lin(0, Ui.WRAP, 1f))
        }
        chipHolder = FrameLayout(ctx)
        val statusCard = FrameLayout(ctx).apply {
            background = Ui.shape(ctx, Ui.CARD, 28, Ui.STROKE)
            addView(row, Ui.frame(Ui.MATCH, Ui.MATCH))
            addView(chipHolder, Ui.frame(Ui.WRAP, Ui.WRAP, Gravity.TOP or Gravity.END).apply {
                topMargin = Ui.dp(ctx, 28); rightMargin = Ui.dp(ctx, 32)
            })
        }
        column.addView(statusCard, Ui.lin(Ui.MATCH, 0, 1.1f))

        // ── 정보 카드 두 장: 감지 버튼, 입력 패턴
        val gap = String.format(Locale.US, "%.1f", ButtonService.MAX_GAP_MS / 1000.0)
        val infoRow = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL }
        infoRow.addView(infoCard(Icons.MUTE, "감지 버튼", "MUTE (음소거)"),
            Ui.lin(0, Ui.MATCH, 1f).apply { rightMargin = Ui.dp(ctx, 14) })
        infoRow.addView(infoCard(Icons.LAYERS, "입력 패턴", "${ButtonService.PRESS_COUNT}회 연속 (각 ${gap}초 이내)"),
            Ui.lin(0, Ui.MATCH, 1f).apply { leftMargin = Ui.dp(ctx, 14) })
        column.addView(infoRow, Ui.lin(Ui.MATCH, 0, 0.5f).apply { topMargin = Ui.dp(ctx, 28) })

        // ── 작동 테스트로 가는 큰 버튼
        column.addView(Ui.wideButton(ctx, "버튼 감지 테스트", Icons.FLASK) { goTest() },
            Ui.lin(Ui.MATCH, Ui.dp(ctx, 128)).apply { topMargin = Ui.dp(ctx, 28) })

        return scrollOf(column)
    }

    private fun infoCard(icon: List<String>, label: String, value: String): LinearLayout =
        Ui.card(ctx, 22, Ui.CARD).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(Ui.dp(ctx, 32), Ui.dp(ctx, 24), Ui.dp(ctx, 32), Ui.dp(ctx, 24))
            addView(Ui.icon(ctx, icon, 60, Ui.SUB, 1.5f),
                Ui.lin(Ui.dp(ctx, 60), Ui.dp(ctx, 60)).apply { rightMargin = Ui.dp(ctx, 28) })
            addView(LinearLayout(ctx).apply {
                orientation = LinearLayout.VERTICAL
                addView(Ui.text(ctx, label, 26f, Ui.SUB))
                addView(Ui.text(ctx, value, 33f, Ui.TEXT, bold = true),
                    Ui.lin(Ui.MATCH, Ui.WRAP).apply { topMargin = Ui.dp(ctx, 8) })
            }, Ui.lin(0, Ui.WRAP, 1f))
        }

    override fun onShow() = render()
    override fun tick() = render()

    private fun detectedAt(): Long =
        ctx.getSharedPreferences(ButtonService.PREFS, Context.MODE_PRIVATE).getLong(ButtonService.KEY_LAST_DETECT, 0L)

    private fun render() {
        val enabled = ButtonService.isEnabled(ctx)
        val at = detectedAt()
        val state = when {
            !enabled -> State.OFF
            at != 0L -> State.DETECTED
            else -> State.READY
        }
        val key = "$state/$at"
        if (key == shown) return   // 바뀐 게 없으면 다시 그리지 않는다
        shown = key

        val ring: Int; val glow: Int; val chipDot: Int; val chipFill: Int; val chipText: Int
        val chipLabel: String
        when (state) {
            State.READY -> {
                title.text = "안전모드 활성화"
                sub.text = "MUTE 버튼 ${ButtonService.PRESS_COUNT}회 입력을 감지할 준비가 되어 있습니다."
                ring = Color.parseColor("#2F8F7A"); glow = Color.parseColor("#134845")
                chipLabel = "감지 준비 중"; chipDot = Ui.GREEN; chipFill = Ui.GREEN_BG; chipText = Ui.GREEN_TEXT
                action.visibility = View.GONE
            }
            State.OFF -> {
                title.text = "안전모드 꺼짐"
                sub.text = "접근성 설정에서 '${ctx.getString(R.string.a11y_label)}'을(를) 켜야 버튼 입력을 감지합니다."
                ring = Color.parseColor("#A04A4F"); glow = Color.parseColor("#3A1B22")
                chipLabel = "감지 꺼짐"; chipDot = Ui.RED; chipFill = Ui.RED_BG; chipText = Ui.RED
                action.text = "접근성 설정 열기"; action.visibility = View.VISIBLE
            }
            State.DETECTED -> {
                val time = SimpleDateFormat("HH:mm:ss", Locale.KOREA).format(Date(at))
                title.text = "신호가 인식되었습니다"
                sub.text = "$time 에 MUTE 버튼 ${ButtonService.PRESS_COUNT}회 입력이 인식되었습니다. " +
                    "화면의 파란 점은 아래 버튼으로 끌 수 있습니다."
                ring = Color.parseColor("#2F6FD0"); glow = Color.parseColor("#14305C")
                chipLabel = "인식됨"; chipDot = Ui.ACCENT_LIGHT; chipFill = Color.parseColor("#13315C"); chipText = Color.parseColor("#9CC6FF")
                action.text = "인식 표시 끄기"; action.visibility = View.VISIBLE
            }
        }

        badgeHolder.removeAllViews()
        badgeHolder.addView(Ui.shieldBadge(ctx, 230, ring, glow), Ui.frame(Ui.MATCH, Ui.MATCH))
        chipHolder.removeAllViews()
        chipHolder.addView(Ui.chip(ctx, chipLabel, chipDot, chipFill, chipText))
        this.state = state
    }

    private var state = State.READY

    private fun onAction() {
        when (state) {
            State.OFF -> try {
                ctx.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            } catch (e: Exception) {
                Toast.makeText(ctx, "접근성 설정 화면을 열 수 없습니다.", Toast.LENGTH_LONG).show()
            }
            State.DETECTED -> {
                // 점을 끈다. 서비스가 이 값의 변화를 보고 화면의 점을 지운다. 누적 횟수와 기록은 남긴다.
                ctx.getSharedPreferences(ButtonService.PREFS, Context.MODE_PRIVATE).edit()
                    .remove(ButtonService.KEY_LAST_DETECT).apply()
                EventLog.add(ctx, "ACTIVITY 인식 표시 끄기")
                render()
            }
            State.READY -> Unit
        }
    }
}
