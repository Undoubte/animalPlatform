package com.example.animalplatform.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.*

@Entity(tableName = "recognition_history")
data class RecognitionHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "user_id") val userId: Long,
    @ColumnInfo(name = "attachment_id") val attachmentId: Long,
    @ColumnInfo(name = "result_species_id") val resultSpeciesId: Long? = null,
    val confidence: Float = 0f,
    @ColumnInfo(name = "model_version") val modelVersion: String = "",
    @ColumnInfo(name = "user_feedback") val userFeedback: String = "",
    @ColumnInfo(name = "is_correct") val isCorrect: Boolean = false,
    @ColumnInfo(name = "created_at") val createdAt: Date = Date()
)
