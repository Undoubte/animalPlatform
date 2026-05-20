package com.example.animalplatform.data.repository

import com.example.animalplatform.data.local.SpeciesDao
import com.example.animalplatform.data.local.entity.SpeciesEntity
import com.example.animalplatform.data.remote.SpeciesApiService
import com.example.animalplatform.data.remote.SpeciesDto
import kotlinx.coroutines.flow.Flow

class SpeciesRepository(
    private val speciesDao: SpeciesDao,
    private val apiService: SpeciesApiService
) {
    fun getAllSpecies(): Flow<List<SpeciesEntity>> {
        return speciesDao.getAllSpeciesFlow()
    }

    suspend fun refreshSpecies() {
        try {
            val speciesList = apiService.getSpecies()
            val entities = speciesList.map { it.toEntity() }
            entities.forEach { entity ->
                val existing = speciesDao.getSpeciesById(entity.id)
                if (existing == null) {
                    speciesDao.insertSpecies(entity)
                } else {
                    speciesDao.updateSpecies(entity)
                }
            }
        } catch (e: Exception) {
            // Handle error
        }
    }

    suspend fun getSpeciesById(id: Long): SpeciesEntity? {
        // Try local first
        var species = speciesDao.getSpeciesById(id)
        if (species == null) {
            // Try remote
            try {
                val dto = apiService.getSpeciesById(id)
                species = dto.toEntity()
                speciesDao.insertSpecies(species)
            } catch (e: Exception) {
                // Handle error
            }
        }
        return species
    }
}

fun SpeciesDto.toEntity(): SpeciesEntity {
    return SpeciesEntity(
        id = this.id,
        scientificName = this.scientificName,
        commonName = this.commonName,
        categoryId = this.categoryId,
        conservationLevel = this.conservationLevel,
        description = this.description,
        imageUrl = this.imageUrl
    )
}
