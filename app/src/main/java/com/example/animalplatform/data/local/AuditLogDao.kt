package com.example.animalplatform.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.animalplatform.data.local.entity.AuditLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AuditLogDao {
    @Query("SELECT * FROM audit_log WHERE target_type = :targetType AND target_id = :targetId ORDER BY audit_time DESC")
    fun getLogsByTargetFlow(targetType: String, targetId: Long): Flow<List<AuditLogEntity>>

    @Query("SELECT * FROM audit_log WHERE auditor_id = :auditorId ORDER BY audit_time DESC")
    fun getLogsByAuditorFlow(auditorId: Long): Flow<List<AuditLogEntity>>

    @Insert
    suspend fun insertLog(log: AuditLogEntity): Long
}