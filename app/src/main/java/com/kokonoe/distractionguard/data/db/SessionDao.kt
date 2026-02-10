package com.kokonoe.distractionguard.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.kokonoe.distractionguard.data.model.SessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SessionDao {
    @Insert
    suspend fun insert(session: SessionEntity): Long

    @Query("SELECT * FROM sessions ORDER BY started_at DESC")
    fun getAllSessions(): Flow<List<SessionEntity>>

    @Query("SELECT * FROM sessions WHERE package_name = :packageName ORDER BY started_at DESC")
    fun getSessionsForApp(packageName: String): Flow<List<SessionEntity>>

    @Query("SELECT * FROM sessions WHERE started_at >= :sinceTimestamp ORDER BY started_at DESC")
    fun getSessionsSince(sinceTimestamp: Long): Flow<List<SessionEntity>>

    @Query("DELETE FROM sessions")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM sessions")
    suspend fun getSessionCount(): Int
}
