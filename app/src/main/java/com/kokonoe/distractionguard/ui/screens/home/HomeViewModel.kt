package com.kokonoe.distractionguard.ui.screens.home

import android.app.Application
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kokonoe.distractionguard.DistractionGuardApp
import com.kokonoe.distractionguard.data.model.SessionEntity
import com.kokonoe.distractionguard.service.MonitorService
import com.kokonoe.distractionguard.util.Constants
import com.kokonoe.distractionguard.util.PermissionHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as DistractionGuardApp
    private val prefs = application.getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE)

    private val _isServiceRunning = MutableStateFlow(
        prefs.getBoolean(Constants.PREF_SERVICE_ENABLED, false)
    )
    val isServiceRunning: StateFlow<Boolean> = _isServiceRunning.asStateFlow()

    val todaySessions: StateFlow<List<SessionEntity>> = app.repository
        .getSessionsSince(getTodayStartMillis())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun toggleService() {
        val context = getApplication<Application>()
        if (_isServiceRunning.value) {
            stopService(context)
        } else {
            startService(context)
        }
    }

    private fun startService(context: Context) {
        val intent = Intent(context, MonitorService::class.java)
        ContextCompat.startForegroundService(context, intent)
        prefs.edit().putBoolean(Constants.PREF_SERVICE_ENABLED, true).apply()
        _isServiceRunning.value = true
    }

    private fun stopService(context: Context) {
        val intent = Intent(context, MonitorService::class.java)
        context.stopService(intent)
        prefs.edit().putBoolean(Constants.PREF_SERVICE_ENABLED, false).apply()
        _isServiceRunning.value = false
    }

    fun hasAllPermissions(): Boolean {
        val context = getApplication<Application>()
        return PermissionHelper.hasUsageStatsPermission(context)
                && PermissionHelper.hasOverlayPermission(context)
                && PermissionHelper.hasNotificationPermission(context)
    }

    private fun getTodayStartMillis(): Long {
        val cal = java.util.Calendar.getInstance()
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0)
        cal.set(java.util.Calendar.MINUTE, 0)
        cal.set(java.util.Calendar.SECOND, 0)
        cal.set(java.util.Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }
}
