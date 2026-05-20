package com.example.animalplatform.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.*

@Entity(tableName = "sensitive_species")
data class SensitiveSpeciesEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "species_id") val speciesId: Long,
    @ColumnInfo(name = "scientific_name") val scientificName: String,
    @ColumnInfo(name = "protection_level") val protectionLevel: String = "",
    @ColumnInfo(name = "is_coordinate_encrypted") val isCoordinateEncrypted: Boolean = false,
    @ColumnInfo(name = "fuzzy_radius_km") val fuzzyRadiusKm: Float = 0f,
    @ColumnInfo(name = "created_at") val createdAt: Date = Date()
)
