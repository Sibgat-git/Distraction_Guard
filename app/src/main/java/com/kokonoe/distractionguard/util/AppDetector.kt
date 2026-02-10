package com.kokonoe.distractionguard.util

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context

class AppDetector(context: Context) {
    private val usageStatsManager =
        context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
    private var lastKnownForeground: String? = null

    fun getCurrentForegroundPackage(): String? {
        val now = System.currentTimeMillis()
        val events = try {
            usageStatsManager.queryEvents(
                now - Constants.USAGE_STATS_QUERY_WINDOW_MS, now
            )
        } catch (e: SecurityException) {
            return lastKnownForeground
        } ?: return lastKnownForeground

        var foregroundPackage: String? = null
        val event = UsageEvents.Event()

        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            when (event.eventType) {
                UsageEvents.Event.MOVE_TO_FOREGROUND -> {
                    foregroundPackage = event.packageName
                }
                UsageEvents.Event.MOVE_TO_BACKGROUND -> {
                    if (event.packageName == foregroundPackage) {
                        foregroundPackage = null
                    }
                }
            }
        }

        if (foregroundPackage != null) {
            lastKnownForeground = foregroundPackage
        }
        return lastKnownForeground
    }

    fun isMonitoredApp(packageName: String?): Boolean {
        return packageName in Constants.MONITORED_PACKAGES
    }
}
