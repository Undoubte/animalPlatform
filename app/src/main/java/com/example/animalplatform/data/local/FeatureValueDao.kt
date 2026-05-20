package com.example.animalplatform.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.animalplatform.data.local.entity.FeatureValueEntity

@Dao
interface FeatureValueDao {
    @Query("SELECT * FROM feature_value WHERE speciesRecordId = :recordId")
    suspend fun getValuesByRecordId(recordId: Long): List<FeatureValueEntity>

    @Insert
    suspend fun insertFeatureValue(value: FeatureValueEntity)
}