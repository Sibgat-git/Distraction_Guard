package com.kokonoe.distractionguard.overlay

import android.content.Context
import android.graphics.PixelFormat
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.NumberPicker
import android.widget.TextView
import com.kokonoe.distractionguard.R

class OverlayManager(private val context: Context) {

    private val windowManager =
        context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private var promptView: View? = null
    private var timerView: View? = null
    private var blockingView: View? = null

    fun showPromptOverlay(appLabel: String, onConfirm: (Long, String) -> Unit) {
        if (promptView != null) return
        if (!Settings.canDrawOverlays(context)) return

        val inflater = LayoutInflater.from(context)
        val view = inflater.inflate(R.layout.overlay_prompt, null)

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                    or WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH,
            PixelFormat.TRANSLUCENT
        )
        params.gravity = Gravity.CENTER

        val titleText = view.findViewById<TextView>(R.id.titleText)
        titleText.text = "You opened $appLabel"

        val minutesPicker = view.findViewById<NumberPicker>(R.id.minutesPicker)
        minutesPicker.minValue = 1
        minutesPicker.maxValue = 120
        minutesPicker.value = 5

        val reasonEditText = view.findViewById<EditText>(R.id.reasonEditText)

        val confirmButton = view.findViewById<Button>(R.id.confirmButton)
        confirmButton.setOnClickListener {
            val minutes = minutesPicker.value
            val reason = reasonEditText.text.toString().ifBlank { "No reason given" }
            onConfirm(minutes * 60_000L, reason)
        }

        try {
            windowManager.addView(view, params)
            promptView = view
        } catch (e: Exception) {
            // Failed to add overlay
        }
    }

    fun dismissPromptOverlay() {
        removeView(promptView)
        promptView = null
    }

    fun showTimerOverlay(durationMs: Long) {
        if (timerView != null) return
        if (!Settings.canDrawOverlays(context)) return

        val inflater = LayoutInflater.from(context)
        val view = inflater.inflate(R.layout.overlay_timer, null)

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                    or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        )
        params.gravity = Gravity.TOP or Gravity.END
        params.x = 16
        params.y = 100

        val timerText = view.findViewById<TextView>(R.id.timerText)
        val minutes = (durationMs / 60_000).toInt()
        val seconds = ((durationMs % 60_000) / 1000).toInt()
        timerText.text = String.format("%02d:%02d", minutes, seconds)

        try {
            windowManager.addView(view, params)
            timerView = view
        } catch (e: Exception) {
            // Failed to add overlay
        }
    }

    fun updateTimerOverlay(remainingMs: Long) {
        timerView?.let { view ->
            val timerText = view.findViewById<TextView>(R.id.timerText)
            val minutes = (remainingMs / 60_000).toInt()
            val seconds = ((remainingMs % 60_000) / 1000).toInt()
            timerText.text = String.format("%02d:%02d", minutes, seconds)
        }
    }

    fun dismissTimerOverlay() {
        removeView(timerView)
        timerView = null
    }

    fun showBlockingOverlay(onDismiss: () -> Unit) {
        if (blockingView != null) return
        if (!Settings.canDrawOverlays(context)) {
            onDismiss()
            return
        }

        val inflater = LayoutInflater.from(context)
        val view = inflater.inflate(R.layout.overlay_blocking, null)

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            0,
            PixelFormat.TRANSLUCENT
        )

        val okButton = view.findViewById<Button>(R.id.okButton)
        okButton.setOnClickListener { onDismiss() }

        // Auto-dismiss after 3 seconds
        Handler(Looper.getMainLooper()).postDelayed({ onDismiss() }, 3000L)

        try {
            windowManager.addView(view, params)
            blockingView = view
        } catch (e: Exception) {
            onDismiss()
        }
    }

    fun dismissBlockingOverlay() {
        removeView(blockingView)
        blockingView = null
    }

    fun dismissAll() {
        dismissPromptOverlay()
        dismissTimerOverlay()
        dismissBlockingOverlay()
    }

    private fun removeView(view: View?) {
        try {
            view?.let {
                if (it.isAttachedToWindow) {
                    windowManager.removeView(it)
                }
            }
        } catch (e: IllegalArgumentException) {
            // View not attached
        }
    }
}
