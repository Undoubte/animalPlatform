package com.example.animalplatform.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.animalplatform.data.local.entity.SensitiveSpeciesEntity

@Dao
interface SensitiveSpeciesDao {
    @Query("SELECT * FROM sensitive_species")
    suspend fun getAllSensitiveSpecies(): List<SensitiveSpeciesEntity>

    @Query("SELECT * FROM sensitive_species WHERE species_id = :speciesId")
    suspend fun getSensitiveSpeciesBySpeciesId(speciesId: Long): SensitiveSpeciesEntity?

    @Insert
    suspend fun insertSensitiveSpecies(species: SensitiveSpeciesEntity): Long

    @Query("DELETE FROM sensitive_species WHERE id = :id")
    suspend fun deleteSensitiveSpecies(id: Long)
}