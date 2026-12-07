package com.example.emergency

import android.os.SystemClock

/**
 * '작동 테스트' 화면이 열려 있는 동안만 켜지는 시험 모드.
 *
 * 시험 모드에서는 MUTE를 4번 눌러도 실제 신고(파란 점, 신고 메시지)를 만들지 않고,
 * 눌린 횟수만 화면에 알려 준다. ([ButtonService]와 앱 화면은 같은 프로세스라 직접 연결한다.)
 *
 * 안전장치: 시험 모드는 '임대' 방식이다. 화면이 열려 있는 동안 1초마다 [renew]로 연장해야 하고,
 * 화면을 닫거나 앱이 죽어서 연장이 끊기면 [LEASE_MS] 뒤에 저절로 꺼진다.
 * 그래서 시험 화면을 열어 둔 채로 잊어버려도 실제 신고가 계속 막히는 일은 없다.
 */
object TestMode {
    private const val LEASE_MS = 4_000L
    private var leaseUntil = 0L

    interface Listener {
        /** 현재까지 연속으로 눌린 횟수 (간격이 길어져 처음부터 다시 센 경우 1) */
        fun onProgress(count: Int)
        /** 필요한 횟수를 채웠을 때 */
        fun onCompleted()
    }

    var listener: Listener? = null

    val active: Boolean get() = SystemClock.uptimeMillis() < leaseUntil

    fun renew() {
        leaseUntil = SystemClock.uptimeMillis() + LEASE_MS
    }

    fun end() {
        leaseUntil = 0L
    }
}
