package com.example.animalplatform.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "feature_value")
data class FeatureValueEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val speciesRecordId: Long,
    val fieldId: String,
    val valueText: String? = null,
    val valueNumber: Double? = null,
    val valueOption: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)