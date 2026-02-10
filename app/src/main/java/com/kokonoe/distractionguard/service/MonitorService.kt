package com.kokonoe.distractionguard.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.lifecycleScope
import com.kokonoe.distractionguard.DistractionGuardApp
import com.kokonoe.distractionguard.R
import com.kokonoe.distractionguard.data.model.SessionEntity
import com.kokonoe.distractionguard.data.repository.SessionRepository
import com.kokonoe.distractionguard.overlay.OverlayManager
import com.kokonoe.distractionguard.timer.SessionTimer
import com.kokonoe.distractionguard.ui.MainActivity
import com.kokonoe.distractionguard.util.AppDetector
import com.kokonoe.distractionguard.util.Constants
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class MonitorService : LifecycleService() {

    private lateinit var appDetector: AppDetector
    private lateinit var overlayManager: OverlayManager
    private lateinit var sessionRepository: SessionRepository
    private var sessionTimer: SessionTimer? = null

    private var currentState: MonitorState = MonitorState.IDLE
    private var currentMonitoredPackage: String? = null
    private var sessionStartTime: Long = 0L
    private var intendedDurationMs: Long = 0L
    private var sessionReason: String = ""

    enum class MonitorState { IDLE, PROMPTING, TIMING, BLOCKING }

    override fun onCreate() {
        super.onCreate()
        appDetector = AppDetector(this)
        overlayManager = OverlayManager(this)
        val app = application as DistractionGuardApp
        sessionRepository = app.repository
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        startForeground(Constants.NOTIFICATION_ID, buildNotification("Monitoring active"))
        startPolling()
        return START_STICKY
    }

    private fun startPolling() {
        lifecycleScope.launch {
            while (isActive) {
                val foreground = appDetector.getCurrentForegroundPackage()
                handleForegroundChange(foreground)
                delay(Constants.POLLING_INTERVAL_MS)
            }
        }
    }

    private fun handleForegroundChange(foregroundPackage: String?) {
        when (currentState) {
            MonitorState.IDLE -> {
                if (appDetector.isMonitoredApp(foregroundPackage)) {
                    currentMonitoredPackage = foregroundPackage
                    currentState = MonitorState.PROMPTING
                    overlayManager.showPromptOverlay(
                        appLabel = Constants.PACKAGE_LABELS[foregroundPackage] ?: "App",
                        onConfirm = { durationMs, reason ->
                            onTimerSet(durationMs, reason)
                        }
                    )
                }
            }

            MonitorState.PROMPTING -> {
                if (!appDetector.isMonitoredApp(foregroundPackage) &&
                    foregroundPackage != packageName
                ) {
                    overlayManager.dismissPromptOverlay()
                    currentState = MonitorState.IDLE
                    currentMonitoredPackage = null
                }
            }

            MonitorState.TIMING -> {
                if (!appDetector.isMonitoredApp(foregroundPackage) &&
                    foregroundPackage != packageName
                ) {
                    sessionTimer?.cancel()
                    overlayManager.dismissTimerOverlay()
                    logSession("USER_LEFT")
                    currentState = MonitorState.IDLE
                }
            }

            MonitorState.BLOCKING -> {
                // Blocking overlay is shown, will auto-dismiss
            }
        }
    }

    private fun onTimerSet(durationMs: Long, reason: String) {
        intendedDurationMs = durationMs
        sessionReason = reason
        sessionStartTime = System.currentTimeMillis()
        currentState = MonitorState.TIMING

        overlayManager.dismissPromptOverlay()
        overlayManager.showTimerOverlay(durationMs)

        updateNotification("Timer: ${formatDuration(durationMs)}")

        sessionTimer = SessionTimer(
            durationMs = durationMs,
            onTick = { remainingMs ->
                overlayManager.updateTimerOverlay(remainingMs)
                updateNotification("Time left: ${formatDuration(remainingMs)}")
            },
            onFinish = { onTimerExpired() }
        )
        sessionTimer?.start()
    }

    private fun onTimerExpired() {
        currentState = MonitorState.BLOCKING
        overlayManager.dismissTimerOverlay()
        logSession("TIMER_EXPIRED")

        updateNotification("Time's up!")

        // Send user to home screen
        val homeIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        startActivity(homeIntent)

        // Show blocking overlay briefly
        overlayManager.showBlockingOverlay {
            overlayManager.dismissBlockingOverlay()
            currentState = MonitorState.IDLE
            currentMonitoredPackage = null
            updateNotification("Monitoring active")
        }
    }

    private fun logSession(endReason: String) {
        val endTime = System.currentTimeMillis()
        val session = SessionEntity(
            packageName = currentMonitoredPackage ?: "",
            appLabel = Constants.PACKAGE_LABELS[currentMonitoredPackage] ?: "Unknown",
            reason = sessionReason,
            intendedDurationMs = intendedDurationMs,
            actualDurationMs = endTime - sessionStartTime,
            startedAt = sessionStartTime,
            endedAt = endTime,
            endedBy = endReason
        )
        lifecycleScope.launch(Dispatchers.IO) {
            sessionRepository.logSession(session)
        }
        // Reset session tracking
        currentMonitoredPackage = null
        sessionStartTime = 0L
        intendedDurationMs = 0L
        sessionReason = ""
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            Constants.NOTIFICATION_CHANNEL_ID,
            "Distraction Guard Monitor",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Shows when app monitoring is active"
            setShowBadge(false)
        }
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }

    private fun buildNotification(text: String): Notification {
        val pendingIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, Constants.NOTIFICATION_CHANNEL_ID)
            .setContentTitle("Distraction Guard")
            .setContentText(text)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setSilent(true)
            .build()
    }

    private fun updateNotification(text: String) {
        val manager = getSystemService(NotificationManager::class.java)
        manager.notify(Constants.NOTIFICATION_ID, buildNotification(text))
    }

    private fun formatDuration(ms: Long): String {
        val minutes = (ms / 60_000).toInt()
        val seconds = ((ms % 60_000) / 1000).toInt()
        return String.format("%02d:%02d", minutes, seconds)
    }

    override fun onDestroy() {
        sessionTimer?.cancel()
        overlayManager.dismissAll()
        super.onDestroy()
    }

    override fun onBind(intent: Intent): IBinder? {
        super.onBind(intent)
        return null
    }
}
