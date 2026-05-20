package com.example.animalplatform.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.animalplatform.data.local.entity.RecognitionHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecognitionHistoryDao {
    @Query("SELECT * FROM recognition_history WHERE user_id = :userId ORDER BY created_at DESC")
    fun getHistoryByUserFlow(userId: Long): Flow<List<RecognitionHistoryEntity>>

    @Insert
    suspend fun insertHistory(history: RecognitionHistoryEntity): Long
}