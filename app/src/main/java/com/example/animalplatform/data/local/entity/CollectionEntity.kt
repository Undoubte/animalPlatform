package com.example.animalplatform.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.*

@Entity(tableName = "collection")
data class CollectionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "user_id") val userId: Long,
    @ColumnInfo(name = "collectible_type") val collectibleType: String,
    @ColumnInfo(name = "collectible_id") val collectibleId: Long,
    @ColumnInfo(name = "collected_at") val collectedAt: Date = Date(),
    @ColumnInfo(name = "created_at") val createdAt: Date = Date()
)
