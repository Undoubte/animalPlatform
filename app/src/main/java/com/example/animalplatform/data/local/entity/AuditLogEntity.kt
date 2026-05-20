package com.example.animalplatform.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.*

@Entity(tableName = "audit_log")
data class AuditLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "target_type") val targetType: String,
    @ColumnInfo(name = "target_id") val targetId: Long,
    @ColumnInfo(name = "auditor_id") val auditorId: Long,
    val action: String,
    val feedback: String = "",
    @ColumnInfo(name = "audit_time") val auditTime: Date = Date(),
    @ColumnInfo(name = "created_at") val createdAt: Date = Date()
)
