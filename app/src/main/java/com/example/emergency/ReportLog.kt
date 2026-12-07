package com.example.emergency

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * '신고 기록' 화면에 보여 줄 이력. 기기 안(SharedPreferences)에만 저장한다.
 * 실제 인식과 작동 테스트를 함께 남기고, 최근 [MAX_ENTRIES]건만 유지한다.
 */
object ReportLog {
    private const val PREFS = "history"
    private const val KEY = "entries"
    private const val MAX_ENTRIES = 100

    data class Entry(
        val time: Long,
        /** true 면 '작동 테스트'로 남은 기록 */
        val test: Boolean,
        /** 인식 당시 화면에 떠 있던 앱의 패키지명 */
        val foreground: String,
        /** 실제 인식에서 만들어진 신고 메시지 (테스트는 null) */
        val message: String?,
    )

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    @Synchronized
    fun add(context: Context, entry: Entry) {
        val list = ArrayList<Entry>(all(context))
        list.add(0, entry)
        val trimmed = if (list.size > MAX_ENTRIES) list.subList(0, MAX_ENTRIES) else list
        val arr = JSONArray()
        for (e in trimmed) {
            arr.put(JSONObject().apply {
                put("time", e.time)
                put("test", e.test)
                put("foreground", e.foreground)
                if (e.message != null) put("message", e.message)
            })
        }
        prefs(context).edit().putString(KEY, arr.toString()).apply()
    }

    /** 최신 기록이 맨 앞 */
    @Synchronized
    fun all(context: Context): List<Entry> {
        val raw = prefs(context).getString(KEY, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                Entry(
                    time = o.getLong("time"),
                    test = o.optBoolean("test", false),
                    foreground = o.optString("foreground", "?"),
                    message = if (o.has("message")) o.getString("message") else null,
                )
            }
        }.getOrDefault(emptyList())
    }

    @Synchronized
    fun clear(context: Context) {
        prefs(context).edit().remove(KEY).apply()
    }
}
