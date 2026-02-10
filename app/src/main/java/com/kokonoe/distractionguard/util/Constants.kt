package com.kokonoe.distractionguard.util

object Constants {
    val MONITORED_PACKAGES = setOf(
        "com.google.android.youtube",
        "com.instagram.android",
        "com.android.chrome"
    )

    val PACKAGE_LABELS = mapOf(
        "com.google.android.youtube" to "YouTube",
        "com.instagram.android" to "Instagram",
        "com.android.chrome" to "Chrome"
    )

    const val POLLING_INTERVAL_MS = 1000L
    const val USAGE_STATS_QUERY_WINDOW_MS = 5000L
    const val NOTIFICATION_CHANNEL_ID = "monitor_channel"
    const val NOTIFICATION_ID = 1001
    const val PREFS_NAME = "app_prefs"
    const val PREF_SERVICE_ENABLED = "service_enabled"
}
