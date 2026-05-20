package com.example.animalplatform.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.animalplatform.data.local.entity.AttachmentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AttachmentDao {
    @Query("SELECT * FROM attachment WHERE target_type = :targetType AND target_id = :targetId")
    fun getAttachmentsByTargetFlow(targetType: String, targetId: Long): Flow<List<AttachmentEntity>>

    @Insert
    suspend fun insertAttachment(attachment: AttachmentEntity): Long

    @Query("DELETE FROM attachment WHERE id = :id")
    suspend fun deleteAttachment(id: Long)

    @Query("DELETE FROM attachment WHERE target_type = :targetType AND target_id = :targetId")
    suspend fun deleteAttachmentsByTarget(targetType: String, targetId: Long)
}