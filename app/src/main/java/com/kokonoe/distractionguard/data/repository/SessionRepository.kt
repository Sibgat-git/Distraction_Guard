package com.kokonoe.distractionguard.data.repository

import com.kokonoe.distractionguard.data.db.SessionDao
import com.kokonoe.distractionguard.data.model.SessionEntity
import kotlinx.coroutines.flow.Flow

class SessionRepository(private val dao: SessionDao) {
    val allSessions: Flow<List<SessionEntity>> = dao.getAllSessions()

    suspend fun logSession(session: SessionEntity): Long = dao.insert(session)

    fun getSessionsForApp(packageName: String): Flow<List<SessionEntity>> =
        dao.getSessionsForApp(packageName)

    fun getSessionsSince(sinceTimestamp: Long): Flow<List<SessionEntity>> =
        dao.getSessionsSince(sinceTimestamp)

    suspend fun deleteAll() = dao.deleteAll()

    suspend fun getSessionCount(): Int = dao.getSessionCount()
}
