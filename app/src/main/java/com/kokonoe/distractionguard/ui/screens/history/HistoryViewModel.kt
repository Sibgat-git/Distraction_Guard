package com.kokonoe.distractionguard.ui.screens.history

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kokonoe.distractionguard.DistractionGuardApp
import com.kokonoe.distractionguard.data.model.SessionEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class HistoryViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as DistractionGuardApp

    val allSessions: StateFlow<List<SessionEntity>> = app.repository.allSessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}
