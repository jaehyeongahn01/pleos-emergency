package com.example.emergency

import android.content.Context
import android.content.Intent
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView

/**
 * 신고 설정: 수신 번호, 차량번호, 신고 메시지와 메시지 미리보기.
 * 목록은 읽기만 하는 화면이라 주행 중에도 볼 수 있다. 값을 고치려면 [EditActivity]가 열리는데,
 * 키보드 입력이 필요해서 그 화면은 주행 중 사용 제한 대상으로 둔다.
 */
class SettingsScreen(ctx: Context) : Screen(ctx) {

    private lateinit var receiversValue: TextView
    private lateinit var vehicleValue: TextView
    private lateinit var messageValue: TextView
    private lateinit var preview: TextView

    override fun build(): View {
        val pad = Ui.dp(ctx, 36)
        val column = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
        }
        column.addView(pageHeader("신고 설정", "긴급 요청 시 전송할 정보를 설정합니다."))

        receiversValue = valueText()
        vehicleValue = valueText()
        messageValue = valueText()

        val list = Ui.card(ctx, 22).apply { orientation = LinearLayout.VERTICAL }
        list.addView(row(Icons.PHONE, "수신 번호", receiversValue, EditActivity.RECEIVERS))
        list.addView(divider())
        list.addView(row(Icons.CAR, "차량번호", vehicleValue, EditActivity.VEHICLE))
        list.addView(divider())
        list.addView(row(Icons.CHAT, "신고 메시지", messageValue, EditActivity.MESSAGE))
        column.addView(list, Ui.lin(Ui.MATCH, Ui.WRAP).apply { topMargin = Ui.dp(ctx, 28) })

        // 미리보기: 지금 설정으로 만들어질 실제 메시지
        preview = Ui.text(ctx, "", 31f, Ui.TEXT)
        val previewCard = Ui.card(ctx, 22, Ui.CARD_ALT).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(Ui.dp(ctx, 36), Ui.dp(ctx, 32), Ui.dp(ctx, 36), Ui.dp(ctx, 32))
            addView(Ui.icon(ctx, Icons.CHAT, 76, Ui.SUB, 1.4f),
                Ui.lin(Ui.dp(ctx, 76), Ui.dp(ctx, 76)).apply { rightMargin = Ui.dp(ctx, 32) })
            addView(LinearLayout(ctx).apply {
                orientation = LinearLayout.VERTICAL
                addView(Ui.text(ctx, "메시지 미리보기", 26f, Ui.SUB))
                addView(preview, Ui.lin(Ui.MATCH, Ui.WRAP).apply { topMargin = Ui.dp(ctx, 12) })
            }, Ui.lin(0, Ui.WRAP, 1f))
        }
        column.addView(previewCard, Ui.lin(Ui.MATCH, Ui.WRAP).apply { topMargin = Ui.dp(ctx, 28) })

        return scrollOf(column)
    }

    private fun valueText(): TextView = Ui.singleLine(Ui.text(ctx, "", 30f, Ui.SUB)).apply {
        gravity = Gravity.END
    }

    private fun divider(): View = View(ctx).apply { setBackgroundColor(Ui.DIVIDER) }.also {
        it.layoutParams = LinearLayout.LayoutParams(Ui.MATCH, Ui.dp(ctx, 1)).apply {
            leftMargin = Ui.dp(ctx, 32); rightMargin = Ui.dp(ctx, 32)
        }
    }

    private fun row(icon: List<String>, label: String, value: TextView, field: String): LinearLayout =
        LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(Ui.dp(ctx, 32), 0, Ui.dp(ctx, 28), 0)
            minimumHeight = Ui.dp(ctx, 124)
            addView(Ui.icon(ctx, icon, 46, Ui.SUB, 1.7f),
                Ui.lin(Ui.dp(ctx, 46), Ui.dp(ctx, 46)).apply { rightMargin = Ui.dp(ctx, 28) })
            addView(Ui.text(ctx, label, 33f, Ui.TEXT, bold = true), Ui.lin(Ui.WRAP, Ui.WRAP))
            addView(value, Ui.lin(0, Ui.WRAP, 1f).apply { leftMargin = Ui.dp(ctx, 28); rightMargin = Ui.dp(ctx, 16) })
            addView(Ui.icon(ctx, Icons.CHEVRON_RIGHT, 34, Ui.MUTED, 2f), Ui.lin(Ui.dp(ctx, 34), Ui.dp(ctx, 34)))
            Ui.ripple(this, 22)
            setOnClickListener {
                ctx.startActivity(Intent(ctx, EditActivity::class.java)
                    .putExtra(EditActivity.EXTRA_FIELD, field))
            }
        }

    override fun onShow() {
        val s = ReportMessage.load(ctx)
        setValue(receiversValue, ReportMessage.receiversSummary(s))
        setValue(vehicleValue, s.vehicle)
        setValue(messageValue, s.template.lineSequence().firstOrNull().orEmpty())
        preview.text = ReportMessage.build(s, System.currentTimeMillis())
    }

    private fun setValue(tv: TextView, value: String) {
        if (value.isBlank()) { tv.text = "설정 안 됨"; tv.setTextColor(Ui.MUTED) }
        else { tv.text = value; tv.setTextColor(Ui.SUB) }
    }
}
