package com.example.emergency

import android.app.Activity
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView

/**
 * 앱의 모든 화면을 담는 틀: 위쪽 로고, 왼쪽 메뉴, 오른쪽 내용.
 * 메뉴: 홈 / 신고 설정 / 작동 테스트 / 신고 기록 / 도움말.
 * 앱을 처음 열면 도움말부터 보여 주고, 그 뒤로는 홈으로 시작한다.
 * (신고 값을 고치는 화면만 키보드가 필요해서 [EditActivity]로 따로 열린다.)
 */
class MainActivity : Activity() {

    enum class Section(val label: String, val icon: List<String>) {
        HOME("홈", Icons.HOME),
        SETTINGS("신고 설정", Icons.GEAR),
        TEST("작동 테스트", Icons.FLASK),
        RECORDS("신고 기록", Icons.LIST),
        HELP("도움말", Icons.HELP),
    }

    private class NavItem(val row: LinearLayout, val accent: View, val icon: android.widget.ImageView, val label: TextView)

    private lateinit var content: FrameLayout
    private val screens = HashMap<Section, Screen>()
    private val navItems = HashMap<Section, NavItem>()
    private var current: Section? = null
    private val handler = Handler(Looper.getMainLooper())

    private val ticker = object : Runnable {
        override fun run() {
            current?.let { screens[it]?.tick() }
            handler.postDelayed(this, 1_000L)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        EventLog.add(this, "ACTIVITY onCreate")
        ButtonService.clearIfNewBoot(this)
        setContentView(buildShell())

        val saved = savedInstanceState?.getString(KEY_SECTION)?.let { runCatching { Section.valueOf(it) }.getOrNull() }
        select(saved ?: if (HelpScreen.isSeen(this)) Section.HOME else Section.HELP)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        current?.let { outState.putString(KEY_SECTION, it.name) }
    }

    override fun onResume() {
        super.onResume()
        current?.let { screens[it]?.onShow() }
        handler.removeCallbacks(ticker)
        handler.postDelayed(ticker, 1_000L)
    }

    override fun onPause() {
        handler.removeCallbacks(ticker)
        current?.let { screens[it]?.onHide() }
        super.onPause()
    }

    // ── 틀 만들기 ───────────────────────────────────────────────
    private fun buildShell(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = Ui.background()
        }

        // 위: 로고 + 앱 이름
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(Ui.dp(this@MainActivity, 40), 0, Ui.dp(this@MainActivity, 40), 0)
            addView(Ui.logo(this@MainActivity, 60), Ui.lin(Ui.dp(this@MainActivity, 60), Ui.dp(this@MainActivity, 60)).apply {
                rightMargin = Ui.dp(this@MainActivity, 22)
            })
            addView(Ui.text(this@MainActivity, getString(R.string.app_name), 36f, Ui.TEXT, bold = true))
        }
        root.addView(header, Ui.lin(Ui.MATCH, Ui.dp(this, 116)))

        // 아래: 왼쪽 메뉴 + 오른쪽 내용
        val body = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val side = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(Ui.dp(this@MainActivity, 24), Ui.dp(this@MainActivity, 8), Ui.dp(this@MainActivity, 8), Ui.dp(this@MainActivity, 24))
        }
        Section.values().forEach { sec ->
            val item = navItem(sec)
            navItems[sec] = item
            side.addView(wrapNav(item), Ui.lin(Ui.MATCH, Ui.dp(this, 108)).apply { bottomMargin = Ui.dp(this@MainActivity, 14) })
        }
        body.addView(side, Ui.lin(Ui.dp(this, 320), Ui.MATCH))

        content = FrameLayout(this)
        body.addView(content, Ui.lin(0, Ui.MATCH, 1f))
        root.addView(body, Ui.lin(Ui.MATCH, 0, 1f))
        return root
    }

    private fun navItem(sec: Section): NavItem {
        val icon = Ui.icon(this, sec.icon, 44, Ui.SUB, 1.7f)
        val label = Ui.text(this, sec.label, 31f, Ui.SUB)
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(Ui.dp(this@MainActivity, 36), 0, Ui.dp(this@MainActivity, 16), 0)
            addView(icon, Ui.lin(Ui.dp(this@MainActivity, 44), Ui.dp(this@MainActivity, 44)).apply {
                rightMargin = Ui.dp(this@MainActivity, 26)
            })
            addView(label)
            Ui.ripple(this, 22)
            setOnClickListener { select(sec) }
        }
        val accent = View(this).apply {
            background = Ui.shape(this@MainActivity, Ui.ACCENT_LIGHT, 3)
            visibility = View.INVISIBLE
        }
        return NavItem(row, accent, icon, label)
    }

    /** 메뉴 한 칸 = 눌리는 줄 + 왼쪽의 파란 막대(선택 표시) */
    private fun wrapNav(item: NavItem): FrameLayout = FrameLayout(this).apply {
        addView(item.row, Ui.frame(Ui.MATCH, Ui.MATCH))
        addView(item.accent, Ui.frame(Ui.dp(this@MainActivity, 6), Ui.dp(this@MainActivity, 56), Gravity.START or Gravity.CENTER_VERTICAL))
    }

    private fun screenFor(sec: Section): Screen = screens.getOrPut(sec) {
        when (sec) {
            Section.HOME -> HomeScreen(this) { select(Section.TEST) }
            Section.SETTINGS -> SettingsScreen(this)
            Section.TEST -> TestScreen(this)
            Section.RECORDS -> RecordsScreen(this)
            Section.HELP -> HelpScreen(this) { select(Section.HOME) }
        }
    }

    // ── 화면 바꾸기 ─────────────────────────────────────────────
    private fun select(sec: Section) {
        current?.let { screens[it]?.onHide() }
        current = sec

        navItems.forEach { (s, item) ->
            val on = s == sec
            item.accent.visibility = if (on) View.VISIBLE else View.INVISIBLE
            item.label.setTextColor(if (on) Ui.TEXT else Ui.SUB)
            item.icon.setImageDrawable(PathIcon(s.icon, if (on) Ui.TEXT else Ui.SUB, 1.7f))
            item.row.background = if (on)
                GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, intArrayOf(Ui.NAV_LEFT, Ui.NAV_RIGHT)).apply {
                    cornerRadius = Ui.dp(this@MainActivity, 22).toFloat()
                }
            else null
        }

        val screen = screenFor(sec)
        content.removeAllViews()
        content.addView(screen.view, Ui.frame(Ui.MATCH, Ui.MATCH))
        screen.onShow()
    }

    companion object {
        private const val KEY_SECTION = "section"
    }
}
