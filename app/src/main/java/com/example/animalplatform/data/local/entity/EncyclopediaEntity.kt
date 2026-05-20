package com.example.animalplatform.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.*

@Entity(tableName = "encyclopedia")
data class EncyclopediaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "species_id") val speciesId: Long,
    val content: String = "",
    @ColumnInfo(name = "taxonomy_info") val taxonomyInfo: String = "",
    @ColumnInfo(name = "audio_url") val audioUrl: String = "",
    @ColumnInfo(name = "habitat_info") val habitatInfo: String = "",
    @ColumnInfo(name = "created_at") val createdAt: Date = Date(),
    @ColumnInfo(name = "updated_at") val updatedAt: Date = Date()
)
