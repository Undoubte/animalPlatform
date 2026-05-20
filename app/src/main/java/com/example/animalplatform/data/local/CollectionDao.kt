package com.example.animalplatform.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.example.animalplatform.data.local.entity.CollectionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CollectionDao {
    @Query("SELECT * FROM collection WHERE user_id = :userId ORDER BY collected_at DESC")
    fun getCollectionsByUserFlow(userId: Long): Flow<List<CollectionEntity>>

    @Query("SELECT * FROM collection WHERE user_id = :userId AND collectible_type = :type AND collectible_id = :collectibleId")
    suspend fun getCollection(userId: Long, type: String, collectibleId: Long): CollectionEntity?

    @Insert
    suspend fun insertCollection(collection: CollectionEntity): Long

    @Delete
    suspend fun deleteCollection(collection: CollectionEntity)
}