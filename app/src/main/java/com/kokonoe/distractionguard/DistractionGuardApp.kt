package com.kokonoe.distractionguard

import android.app.Application
import com.kokonoe.distractionguard.data.db.AppDatabase
import com.kokonoe.distractionguard.data.repository.SessionRepository

class DistractionGuardApp : Application() {
    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val repository: SessionRepository by lazy { SessionRepository(database.sessionDao()) }
}
