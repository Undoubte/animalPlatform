package com.example.animalplatform.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.animalplatform.data.local.entity.FeatureFieldEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FeatureFieldDao {
    @Query("SELECT * FROM feature_field WHERE taxon_category_id = :categoryId ORDER BY sort_order")
    fun getFieldsByCategoryFlow(categoryId: Long): Flow<List<FeatureFieldEntity>>

    @Query("SELECT * FROM feature_field WHERE id = :id")
    suspend fun getFieldById(id: Long): FeatureFieldEntity?

    @Insert
    suspend fun insertField(field: FeatureFieldEntity): Long

    @Query("DELETE FROM feature_field WHERE id = :id")
    suspend fun deleteField(id: Long)
}