package com.example.emergency

import android.app.Activity
import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.Gravity
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

/**
 * 신고 설정 값 한 가지를 고치는 화면 (수신 번호 / 차량번호 / 신고 메시지).
 * 키보드 입력이 필요해서 주행 중 사용 제한 대상으로 둔다 (AndroidManifest에서 distractionOptimized 선언 안 함).
 * 저장하면 설정을 바로 기록하고 닫는다. 설정 화면이 돌아오면서 새 값을 읽는다.
 */
class EditActivity : Activity() {

    private lateinit var input: EditText
    private var preview: TextView? = null
    private lateinit var field: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        field = intent.getStringExtra(EXTRA_FIELD) ?: VEHICLE
        val s = ReportMessage.load(this)
        val pad = Ui.dp(this, 56)

        val (title, helpText, value) = when (field) {
            RECEIVERS -> Triple("수신 번호", "긴급 요청을 받을 휴대폰 번호입니다. 여러 개는 쉼표(,)로 구분해 주세요.",
                s.receivers.joinToString(", "))
            MESSAGE -> Triple("신고 메시지", "{시각} {위치} {차량} 자리에는 신고 때의 값이 자동으로 들어갑니다.", s.template)
            else -> Triple("차량번호", "메시지의 {차량} 자리에 들어갑니다. 예: 서울 12가 3456", s.vehicle)
        }

        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
        }
        column.addView(Ui.text(this, title, 50f, Ui.TEXT, bold = true))
        column.addView(Ui.text(this, helpText, 28f, Ui.SUB),
            Ui.lin(Ui.MATCH, Ui.WRAP).apply { topMargin = Ui.dp(this@EditActivity, 12) })

        input = EditText(this).apply {
            setText(value)
            textSize = 34f
            setTextColor(Ui.TEXT)
            setHintTextColor(Ui.MUTED)
            hint = when (field) {
                RECEIVERS -> "010-0000-0000"
                MESSAGE -> ReportMessage.DEFAULT_TEMPLATE
                else -> "서울 12가 3456"
            }
            setPadding(Ui.dp(this@EditActivity, 28), Ui.dp(this@EditActivity, 24),
                Ui.dp(this@EditActivity, 28), Ui.dp(this@EditActivity, 24))
            background = Ui.shape(this@EditActivity, Ui.CARD, 20, Ui.STROKE)
            inputType = when (field) {
                RECEIVERS -> InputType.TYPE_CLASS_PHONE
                MESSAGE -> InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
                else -> InputType.TYPE_CLASS_TEXT
            }
            imeOptions = EditorInfo.IME_FLAG_NO_EXTRACT_UI or
                (if (field == MESSAGE) EditorInfo.IME_ACTION_NONE else EditorInfo.IME_ACTION_DONE)
            if (field == MESSAGE) { setLines(5); gravity = Gravity.TOP }
            setSelection(text.length)
        }
        column.addView(input, Ui.lin(Ui.MATCH, Ui.WRAP).apply { topMargin = Ui.dp(this@EditActivity, 28) })

        if (field != RECEIVERS) {
            // 지금 입력한 내용으로 실제 메시지가 어떻게 보일지 보여 준다.
            preview = Ui.text(this, "", 28f, Ui.TEXT)
            column.addView(Ui.text(this, "미리보기", 26f, Ui.SUB),
                Ui.lin(Ui.MATCH, Ui.WRAP).apply { topMargin = Ui.dp(this@EditActivity, 28) })
            column.addView(LinearLayout(this).apply {
                setPadding(Ui.dp(this@EditActivity, 28), Ui.dp(this@EditActivity, 22),
                    Ui.dp(this@EditActivity, 28), Ui.dp(this@EditActivity, 22))
                background = Ui.shape(this@EditActivity, Ui.CARD_ALT, 20, Ui.STROKE)
                addView(preview)
            }, Ui.lin(Ui.MATCH, Ui.WRAP).apply { topMargin = Ui.dp(this@EditActivity, 10) })
            input.addTextChangedListener(object : TextWatcher {
                override fun afterTextChanged(e: Editable?) = updatePreview()
                override fun beforeTextChanged(c: CharSequence?, a: Int, b: Int, d: Int) {}
                override fun onTextChanged(c: CharSequence?, a: Int, b: Int, d: Int) {}
            })
            updatePreview()
        }

        val buttons = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        buttons.addView(Ui.pill(this, "저장", filled = true) { save() },
            Ui.lin(0, Ui.WRAP, 1f).apply { rightMargin = Ui.dp(this@EditActivity, 12) })
        if (field == MESSAGE) {
            buttons.addView(Ui.pill(this, "기본 문구") { input.setText(ReportMessage.DEFAULT_TEMPLATE) },
                Ui.lin(0, Ui.WRAP, 1f).apply { leftMargin = Ui.dp(this@EditActivity, 12); rightMargin = Ui.dp(this@EditActivity, 12) })
        }
        buttons.addView(Ui.pill(this, "취소") { finish() },
            Ui.lin(0, Ui.WRAP, 1f).apply { leftMargin = Ui.dp(this@EditActivity, 12) })
        column.addView(buttons, Ui.lin(Ui.MATCH, Ui.WRAP).apply { topMargin = Ui.dp(this@EditActivity, 36) })

        setContentView(ScrollView(this).apply {
            background = Ui.background()
            addView(column)
        })
    }

    private fun current(): ReportMessage.Settings {
        val s = ReportMessage.load(this)
        val text = input.text.toString()
        return when (field) {
            RECEIVERS -> s.copy(receivers = ReportMessage.parseNumbers(text))
            MESSAGE -> s.copy(template = text.ifBlank { ReportMessage.DEFAULT_TEMPLATE })
            else -> s.copy(vehicle = text.trim())
        }
    }

    private fun updatePreview() {
        preview?.text = ReportMessage.build(current(), System.currentTimeMillis())
    }

    private fun save() {
        val s = current()
        if (field == RECEIVERS && s.receivers.isEmpty()) {
            Toast.makeText(this, "받는 번호를 하나 이상 입력해 주세요.", Toast.LENGTH_SHORT).show()
            return
        }
        ReportMessage.save(this, s)
        EventLog.add(this, "SETTINGS 저장 ($field, 수신 ${s.receivers.size}명)")
        finish()
    }

    companion object {
        const val EXTRA_FIELD = "field"
        const val RECEIVERS = "receivers"
        const val VEHICLE = "vehicle"
        const val MESSAGE = "message"
    }
}
