package com.example.animalplatform.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.*

@Entity(tableName = "species_feature_value")
data class SpeciesFeatureValueEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "species_record_id") val speciesRecordId: Long,
    @ColumnInfo(name = "field_id") val fieldId: Long,
    @ColumnInfo(name = "value_text") val valueText: String? = null,
    @ColumnInfo(name = "value_number") val valueNumber: Double? = null,
    @ColumnInfo(name = "value_option") val valueOption: String? = null,
    @ColumnInfo(name = "created_at") val createdAt: Date = Date()
)
