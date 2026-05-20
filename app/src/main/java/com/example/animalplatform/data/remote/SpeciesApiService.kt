package com.example.animalplatform.data.remote

import com.google.gson.annotations.SerializedName
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

data class SpeciesDto(
    val id: Long,
    @SerializedName("scientific_name") val scientificName: String,
    @SerializedName("common_name") val commonName: String,
    @SerializedName("category_id") val categoryId: Long,
    @SerializedName("conservation_level") val conservationLevel: String,
    val description: String,
    @SerializedName("image_url") val imageUrl: String
)

interface SpeciesApiService {
    @GET("species")
    suspend fun getSpecies(): List<SpeciesDto>

    @GET("species/{id}")
    suspend fun getSpeciesById(@Path("id") id: Long): SpeciesDto

    @POST("species")
    suspend fun createSpecies(@Body species: SpeciesDto): SpeciesDto
}
