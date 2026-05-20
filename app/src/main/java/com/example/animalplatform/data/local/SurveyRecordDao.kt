package com.example.animalplatform.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.animalplatform.data.local.entity.SurveyRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SurveyRecordDao {
    @Query("SELECT * FROM survey_record ORDER BY created_at DESC")
    suspend fun getAllSurveys(): List<SurveyRecordEntity>

    @Query("SELECT * FROM survey_record ORDER BY created_at DESC")
    fun getAllSurveysFlow(): Flow<List<SurveyRecordEntity>>

    @Insert
    suspend fun insertSurvey(survey: SurveyRecordEntity): Long
}
