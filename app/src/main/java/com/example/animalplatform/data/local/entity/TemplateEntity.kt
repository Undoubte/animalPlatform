package com.example.animalplatform.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "template_cache")
data class TemplateEntity(
    @PrimaryKey val category: String,
    val json: String
)