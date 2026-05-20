package com.example.animalplatform.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.*

@Entity(tableName = "species_record")
data class SpeciesRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "survey_id") val surveyId: Long? = null,
    @ColumnInfo(name = "user_id") val userId: Long = 1,
    @ColumnInfo(name = "species_id") val speciesId: Long? = null,
    @ColumnInfo(name = "scientific_name") val scientificName: String = "",
    @ColumnInfo(name = "common_name") val commonName: String = "",
    val count: Int = 1,
    @ColumnInfo(name = "micro_habitat") val microHabitat: String = "",
    @ColumnInfo(name = "audit_status") val auditStatus: String = "draft",
    @ColumnInfo(name = "fuzzy_latitude") val fuzzyLatitude: Double? = null,
    @ColumnInfo(name = "fuzzy_longitude") val fuzzyLongitude: Double? = null,
    @ColumnInfo(name = "precise_coord_encrypted") val preciseCoordEncrypted: String? = null,
    val category: String = "",
    @ColumnInfo(name = "created_at") val createdAt: Date = Date(),
    @ColumnInfo(name = "updated_at") val updatedAt: Date = Date()
)
