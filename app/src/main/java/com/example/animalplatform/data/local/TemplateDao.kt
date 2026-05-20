package com.example.animalplatform.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.animalplatform.data.local.entity.TemplateEntity

@Dao
interface TemplateDao {
    @Query("SELECT * FROM template_cache WHERE category = :category")
    suspend fun getTemplate(category: String): TemplateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTemplate(template: TemplateEntity)
}