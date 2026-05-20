package com.example.animalplatform.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.animalplatform.data.local.entity.SpeciesFeatureValueEntity

@Dao
interface SpeciesFeatureValueDao {
    @Query("SELECT * FROM species_feature_value WHERE species_record_id = :recordId")
    suspend fun getValuesByRecordId(recordId: Long): List<SpeciesFeatureValueEntity>

    @Query("DELETE FROM species_feature_value WHERE species_record_id = :recordId")
    suspend fun deleteValuesByRecordId(recordId: Long)

    @Insert
    suspend fun insertValue(value: SpeciesFeatureValueEntity): Long

    @Insert
    suspend fun insertValues(values: List<SpeciesFeatureValueEntity>)
}