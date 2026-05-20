package com.example.animalplatform.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.*

@Entity(tableName = "community_post")
data class CommunityPostEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "user_id") val userId: Long,
    @ColumnInfo(name = "species_record_id") val speciesRecordId: Long? = null,
    val content: String = "",
    val likes: Int = 0,
    @ColumnInfo(name = "post_time") val postTime: Date = Date(),
    @ColumnInfo(name = "created_at") val createdAt: Date = Date()
)
