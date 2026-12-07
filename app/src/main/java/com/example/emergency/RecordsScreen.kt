package com.example.emergency

import android.app.AlertDialog
import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 신고 기록: 버튼 입력이 인식된 이력(실제 / 테스트). 항목을 누르면 자세한 내용을 본다.
 * 파란 점은 실제 인식, 회색 점은 작동 테스트.
 */
class RecordsScreen(ctx: Context) : Screen(ctx) {

    private lateinit var holder: FrameLayout
    private var openIndex = -1

    override fun build(): View {
        holder = FrameLayout(ctx)
        return holder
    }

    override fun onShow() {
        // 다른 메뉴에 다녀오면 목록으로 돌아온다
        openIndex = -1
        showList()
    }

    override fun tick() {
        // 목록을 보는 중에 새 기록이 생기면 바로 반영한다
        if (openIndex < 0 && listSize != ReportLog.all(ctx).size) showList()
    }

    private var listSize = -1

    private fun fmt(time: Long, withSeconds: Boolean = false): String =
        SimpleDateFormat(if (withSeconds) "yyyy.MM.dd HH:mm:ss" else "yyyy.MM.dd HH:mm", Locale.KOREA).format(Date(time))

    private fun title(e: ReportLog.Entry) = if (e.test) "입력 패턴 감지 (테스트)" else "입력 패턴 감지"

    // ── 목록 ────────────────────────────────────────────────────
    private fun showList() {
        val entries = ReportLog.all(ctx)
        listSize = entries.size
        val pad = Ui.dp(ctx, 36)
        val column = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
        }
        column.addView(pageHeader("신고 기록", "버튼 입력 감지 및 신고 전송 이력을 확인합니다."))

        if (entries.isEmpty()) {
            column.addView(LinearLayout(ctx).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(0, Ui.dp(ctx, 120), 0, 0)
                addView(Ui.icon(ctx, Icons.LIST, 96, Ui.MUTED, 1.2f), Ui.lin(Ui.dp(ctx, 96), Ui.dp(ctx, 96)))
                addView(Ui.text(ctx, "아직 기록이 없습니다.", 36f, Ui.TEXT, bold = true),
                    Ui.lin(Ui.WRAP, Ui.WRAP).apply { topMargin = Ui.dp(ctx, 28) })
                addView(Ui.text(ctx, "MUTE 버튼을 ${ButtonService.PRESS_COUNT}회 연속으로 누르면 여기에 남습니다.", 28f, Ui.SUB),
                    Ui.lin(Ui.WRAP, Ui.WRAP).apply { topMargin = Ui.dp(ctx, 14) })
            }, Ui.lin(Ui.MATCH, Ui.WRAP))
        } else {
            entries.forEachIndexed { i, e ->
                column.addView(item(i, e), Ui.lin(Ui.MATCH, Ui.WRAP).apply {
                    topMargin = Ui.dp(ctx, if (i == 0) 28 else 16)
                })
            }
            column.addView(Ui.pill(ctx, "기록 모두 지우기") { confirmClear() },
                Ui.lin(Ui.WRAP, Ui.WRAP).apply { topMargin = Ui.dp(ctx, 36) })
        }
        holder.removeAllViews()
        holder.addView(scrollOf(column), Ui.frame(Ui.MATCH, Ui.MATCH))
    }

    private fun item(index: Int, e: ReportLog.Entry): LinearLayout =
        Ui.card(ctx, 22).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(Ui.dp(ctx, 36), Ui.dp(ctx, 30), Ui.dp(ctx, 32), Ui.dp(ctx, 30))
            addView(dot(e), Ui.lin(Ui.dp(ctx, 28), Ui.dp(ctx, 28)).apply { rightMargin = Ui.dp(ctx, 30) })
            addView(LinearLayout(ctx).apply {
                orientation = LinearLayout.VERTICAL
                addView(Ui.text(ctx, title(e), 34f, Ui.TEXT, bold = true))
                addView(Ui.text(ctx, fmt(e.time), 27f, Ui.SUB), Ui.lin(Ui.MATCH, Ui.WRAP).apply { topMargin = Ui.dp(ctx, 8) })
            }, Ui.lin(0, Ui.WRAP, 1f))
            addView(Ui.icon(ctx, Icons.CHEVRON_RIGHT, 34, Ui.MUTED, 2f), Ui.lin(Ui.dp(ctx, 34), Ui.dp(ctx, 34)))
            Ui.ripple(this, 22)
            setOnClickListener { showDetail(index, e) }
        }

    private fun dot(e: ReportLog.Entry): View = View(ctx).apply {
        background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(if (e.test) Ui.DOT_GRAY else Ui.ACCENT_LIGHT)
        }
    }

    // ── 자세히 ──────────────────────────────────────────────────
    private fun showDetail(index: Int, e: ReportLog.Entry) {
        openIndex = index
        val pad = Ui.dp(ctx, 36)
        val column = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
        }
        val back = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, Ui.dp(ctx, 8), Ui.dp(ctx, 28), Ui.dp(ctx, 8))
            addView(Ui.icon(ctx, Icons.CHEVRON_LEFT, 40, Ui.SUB, 2f), Ui.lin(Ui.dp(ctx, 40), Ui.dp(ctx, 40)))
            addView(Ui.text(ctx, "신고 기록", 30f, Ui.SUB, bold = true))
            Ui.ripple(this, 16)
            setOnClickListener { openIndex = -1; showList() }
        }
        column.addView(back, Ui.lin(Ui.WRAP, Ui.WRAP))
        column.addView(Ui.text(ctx, title(e), 46f, Ui.TEXT, bold = true),
            Ui.lin(Ui.MATCH, Ui.WRAP).apply { topMargin = Ui.dp(ctx, 20) })

        val card = Ui.card(ctx, 22).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(Ui.dp(ctx, 36), Ui.dp(ctx, 12), Ui.dp(ctx, 36), Ui.dp(ctx, 12))
        }
        card.addView(field("유형", if (e.test) "작동 테스트 (실제 신고 아님)" else "실제 인식"))
        card.addView(field("시각", fmt(e.time, withSeconds = true)))
        card.addView(field("당시 화면", appLabel(e.foreground)))
        card.addView(field("전송 상태", if (e.test) "해당 없음" else "메시지만 생성됨 (전송 기능 준비 중)"))
        column.addView(card, Ui.lin(Ui.MATCH, Ui.WRAP).apply { topMargin = Ui.dp(ctx, 24) })

        if (e.message != null) {
            val msg = Ui.card(ctx, 22, Ui.CARD_ALT).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(Ui.dp(ctx, 36), Ui.dp(ctx, 28), Ui.dp(ctx, 36), Ui.dp(ctx, 28))
                addView(Ui.text(ctx, "만들어진 신고 메시지", 26f, Ui.SUB))
                addView(Ui.text(ctx, e.message, 30f, Ui.TEXT), Ui.lin(Ui.MATCH, Ui.WRAP).apply { topMargin = Ui.dp(ctx, 12) })
            }
            column.addView(msg, Ui.lin(Ui.MATCH, Ui.WRAP).apply { topMargin = Ui.dp(ctx, 20) })
        }
        holder.removeAllViews()
        holder.addView(scrollOf(column), Ui.frame(Ui.MATCH, Ui.MATCH))
    }

    private fun field(label: String, value: String): LinearLayout = LinearLayout(ctx).apply {
        orientation = LinearLayout.HORIZONTAL
        setPadding(0, Ui.dp(ctx, 20), 0, Ui.dp(ctx, 20))
        addView(Ui.text(ctx, label, 28f, Ui.SUB), Ui.lin(Ui.dp(ctx, 190), Ui.WRAP))
        addView(Ui.text(ctx, value, 30f, Ui.TEXT), Ui.lin(0, Ui.WRAP, 1f))
    }

    /** 패키지명을 사람이 읽는 앱 이름으로. 못 찾으면 패키지명 그대로 */
    private fun appLabel(pkg: String): String {
        if (pkg == "?" || pkg.isBlank()) return "알 수 없음"
        if (pkg == ctx.packageName) return ctx.getString(R.string.app_name)
        return runCatching {
            val pm = ctx.packageManager
            pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString()
        }.getOrDefault(pkg)
    }

    private fun confirmClear() {
        AlertDialog.Builder(ctx)
            .setTitle("기록을 모두 지울까요?")
            .setMessage("실제 인식과 테스트 기록이 모두 지워집니다.")
            .setPositiveButton("지우기") { _, _ -> ReportLog.clear(ctx); EventLog.add(ctx, "ACTIVITY 신고 기록 삭제"); showList() }
            .setNegativeButton("취소", null)
            .show()
    }
}
