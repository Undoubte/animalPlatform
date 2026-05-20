package com.example.animalplatform.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.*

@Entity(tableName = "survey_record")
data class SurveyRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "user_id") val userId: Long = 1,
    val location: String = "",
    val longitude: Double = 0.0,
    val latitude: Double = 0.0,
    val altitude: Double = 0.0,
    val weather: String = "",
    val temperature: Double = 0.0,
    val humidity: Double = 0.0,
    @ColumnInfo(name = "habitat_type") val habitatType: String = "",
    @ColumnInfo(name = "start_time") val startTime: Date = Date(),
    @ColumnInfo(name = "end_time") val endTime: Date? = null,
    val notes: String = "",
    @ColumnInfo(name = "created_at") val createdAt: Date = Date(),
    @ColumnInfo(name = "updated_at") val updatedAt: Date = Date()
)
