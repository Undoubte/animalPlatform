package com.example.animalplatform.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.animalplatform.data.local.entity.CommunityPostEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CommunityPostDao {
    @Query("SELECT * FROM community_post ORDER BY post_time DESC")
    fun getAllPostsFlow(): Flow<List<CommunityPostEntity>>

    @Query("SELECT * FROM community_post WHERE user_id = :userId ORDER BY post_time DESC")
    fun getPostsByUserFlow(userId: Long): Flow<List<CommunityPostEntity>>

    @Query("SELECT * FROM community_post WHERE id = :id")
    suspend fun getPostById(id: Long): CommunityPostEntity?

    @Insert
    suspend fun insertPost(post: CommunityPostEntity): Long

    @Update
    suspend fun updatePost(post: CommunityPostEntity)

    @Query("DELETE FROM community_post WHERE id = :id")
    suspend fun deletePost(id: Long)
}