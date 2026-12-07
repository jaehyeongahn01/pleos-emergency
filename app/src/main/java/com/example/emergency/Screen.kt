package com.example.emergency

import android.content.Context
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView

/**
 * 왼쪽 메뉴로 오가는 화면 한 장. [MainActivity]가 보관하고 보일 때/숨길 때 알려 준다.
 */
abstract class Screen(protected val ctx: Context) {

    val view: View by lazy { build() }

    protected abstract fun build(): View

    /** 화면이 보이기 시작할 때(메뉴 선택, 앱으로 돌아옴) */
    open fun onShow() {}

    /** 화면이 가려질 때(다른 메뉴 선택, 앱이 뒤로 감) */
    open fun onHide() {}

    /** 화면이 보이는 동안 1초마다 */
    open fun tick() {}

    /** 화면 위쪽의 큰 제목과 한 줄 설명 */
    protected fun pageHeader(title: String, subtitle: String): LinearLayout =
        LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            addView(Ui.text(ctx, title, 50f, Ui.TEXT, bold = true))
            addView(Ui.text(ctx, subtitle, 28f, Ui.SUB),
                Ui.lin(Ui.MATCH, Ui.WRAP).apply { topMargin = Ui.dp(ctx, 10) })
        }

    /** 내용이 길어질 수 있는 화면용 세로 스크롤 */
    protected fun scrollOf(inner: View): ScrollView = ScrollView(ctx).apply {
        isVerticalScrollBarEnabled = false
        isFillViewport = true
        addView(inner)
    }
}
