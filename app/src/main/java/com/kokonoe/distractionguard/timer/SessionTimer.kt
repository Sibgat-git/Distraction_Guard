package com.kokonoe.distractionguard.timer

import android.os.CountDownTimer

class SessionTimer(
    private val durationMs: Long,
    private val onTick: (remainingMs: Long) -> Unit,
    private val onFinish: () -> Unit
) {
    private var countDownTimer: CountDownTimer? = null

    fun start() {
        countDownTimer = object : CountDownTimer(durationMs, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                this@SessionTimer.onTick(millisUntilFinished)
            }

            override fun onFinish() {
                this@SessionTimer.onFinish()
            }
        }.start()
    }

    fun cancel() {
        countDownTimer?.cancel()
        countDownTimer = null
    }
}
