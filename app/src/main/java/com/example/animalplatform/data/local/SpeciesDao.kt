package com.example.animalplatform.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.animalplatform.data.local.entity.SpeciesEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SpeciesDao {
    @Query("SELECT * FROM species ORDER BY scientific_name")
    fun getAllSpeciesFlow(): Flow<List<SpeciesEntity>>

    @Query("SELECT * FROM species WHERE category_id = :categoryId ORDER BY scientific_name")
    fun getSpeciesByCategoryFlow(categoryId: Long): Flow<List<SpeciesEntity>>

    @Query("SELECT * FROM species WHERE id = :id")
    suspend fun getSpeciesById(id: Long): SpeciesEntity?

    @Query("SELECT * FROM species WHERE scientific_name = :scientificName")
    suspend fun getSpeciesByScientificName(scientificName: String): SpeciesEntity?

    @Query("SELECT * FROM species WHERE common_name LIKE :name OR scientific_name LIKE :name")
    suspend fun searchSpecies(name: String): List<SpeciesEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSpecies(species: SpeciesEntity): Long

    @Update
    suspend fun updateSpecies(species: SpeciesEntity)

    @Query("DELETE FROM species WHERE id = :id")
    suspend fun deleteSpecies(id: Long)
}