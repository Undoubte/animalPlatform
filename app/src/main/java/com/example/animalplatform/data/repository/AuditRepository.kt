package com.example.animalplatform.data.repository

import com.example.animalplatform.data.local.AuditLogDao
import com.example.animalplatform.data.local.SpeciesDao
import com.example.animalplatform.data.local.SpeciesRecordDao
import com.example.animalplatform.data.local.entity.AuditLogEntity
import com.example.animalplatform.data.local.entity.SpeciesEntity
import com.example.animalplatform.data.local.entity.SpeciesRecordEntity
import kotlinx.coroutines.flow.Flow
import java.util.*

class AuditRepository(
    private val speciesRecordDao: SpeciesRecordDao,
    private val auditLogDao: AuditLogDao,
    private val speciesDao: SpeciesDao
) {
    fun getPendingRecords(): Flow<List<SpeciesRecordEntity>> {
        return speciesRecordDao.getRecordsByStatusFlow("pending")
    }

    suspend fun getRecordById(id: Long): SpeciesRecordEntity? {
        return speciesRecordDao.getRecordById(id)
    }

    suspend fun auditRecord(
        recordId: Long,
        auditorId: Long,
        isApproved: Boolean,
        feedback: String
    ) {
        val status = if (isApproved) "approved" else "rejected"
        val now = Date()
        
        // 1. Update record status
        speciesRecordDao.updateAuditStatus(recordId, status, now)
        
        // 2. Create audit log
        val log = AuditLogEntity(
            targetType = "SPECIES_RECORD",
            targetId = recordId,
            auditorId = auditorId,
            action = status,
            feedback = feedback,
            auditTime = now,
            createdAt = now
        )
        auditLogDao.insertLog(log)

        // 3. If approved, sync to Encyclopedia (SpeciesEntity)
        if (isApproved) {
            val record = speciesRecordDao.getRecordById(recordId)
            if (record != null) {
                val existingSpecies = speciesDao.getSpeciesByScientificName(record.scientificName)
                if (existingSpecies == null) {
                    val newSpecies = SpeciesEntity(
                        scientificName = record.scientificName,
                        commonName = record.commonName,
                        categoryId = 1, // Default to Mammals or add logic to map category String to ID
                        description = "由用户在调查中发现。微生境: ${record.microHabitat}",
                        conservationLevel = "待定",
                        createdAt = now,
                        updatedAt = now
                    )
                    speciesDao.insertSpecies(newSpecies)
                }
            }
        }
    }

    fun getAuditLogs(recordId: Long): Flow<List<AuditLogEntity>> {
        return auditLogDao.getLogsByTargetFlow("SPECIES_RECORD", recordId)
    }
}
