package com.example.animalplatform.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.*

@Entity(tableName = "feature_field")
data class FeatureFieldEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "taxon_category_id") val taxonCategoryId: Long,
    val name: String,
    val label: String,
    @ColumnInfo(name = "field_type") val fieldType: String,
    val options: String = "",
    @ColumnInfo(name = "is_required") val isRequired: Boolean = false,
    @ColumnInfo(name = "sort_order") val sortOrder: Int = 0,
    @ColumnInfo(name = "created_at") val createdAt: Date = Date()
)
