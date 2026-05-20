package com.example.animalplatform.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.animalplatform.data.local.entity.SpeciesRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SpeciesRecordDao {
    @Query("SELECT * FROM species_record ORDER BY created_at DESC")
    suspend fun getAllSpeciesRecords(): List<SpeciesRecordEntity>

    @Query("SELECT * FROM species_record ORDER BY created_at DESC")
    fun getAllSpeciesRecordsFlow(): Flow<List<SpeciesRecordEntity>>

    @Query("SELECT * FROM species_record WHERE audit_status = :status ORDER BY created_at DESC")
    fun getRecordsByStatusFlow(status: String): Flow<List<SpeciesRecordEntity>>

    @Query("SELECT * FROM species_record WHERE id = :id")
    suspend fun getRecordById(id: Long): SpeciesRecordEntity?

    @Insert
    suspend fun insertSpeciesRecord(record: SpeciesRecordEntity): Long

    @Query("UPDATE species_record SET audit_status = :status, updated_at = :updatedAt WHERE id = :id")
    suspend fun updateAuditStatus(id: Long, status: String, updatedAt: java.util.Date)
}
