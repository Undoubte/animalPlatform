package com.example.animalplatform.data.local

import android.content.Context
import com.example.animalplatform.data.local.entity.SpeciesEntity
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.InputStreamReader
import java.util.Date

object DataImporter {
    
    // Internal DTO to safely handle JSON parsing where fields might be missing
    private data class SpeciesJsonDto(
        val commonName: String?,
        val scientificName: String?,
        val categoryId: Long?,
        val conservationLevel: String?,
        val description: String?,
        val imageUrl: String?
    )

    fun importSpeciesFromJson(context: Context, fileName: String): List<SpeciesEntity> {
        return try {
            context.assets.open(fileName).use { inputStream ->
                val reader = InputStreamReader(inputStream)
                val type = object : TypeToken<List<SpeciesJsonDto>>() {}.type
                val dtoList: List<SpeciesJsonDto> = Gson().fromJson(reader, type)
                
                dtoList.map { dto ->
                    SpeciesEntity(
                        commonName = dto.commonName ?: "",
                        scientificName = dto.scientificName ?: "Unknown",
                        categoryId = dto.categoryId ?: 1L,
                        conservationLevel = dto.conservationLevel ?: "",
                        description = dto.description ?: "",
                        imageUrl = dto.imageUrl ?: "",
                        createdAt = Date(),
                        updatedAt = Date()
                    )
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
}
