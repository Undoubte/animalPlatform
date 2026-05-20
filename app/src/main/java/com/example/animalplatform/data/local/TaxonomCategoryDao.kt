package com.example.animalplatform.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.animalplatform.data.local.entity.TaxonomCategoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TaxonomCategoryDao {
    @Query("SELECT * FROM taxonom_category WHERE parent_id IS NULL")
    fun getRootCategoriesFlow(): Flow<List<TaxonomCategoryEntity>>

    @Query("SELECT * FROM taxonom_category WHERE parent_id = :parentId")
    suspend fun getChildCategories(parentId: Long): List<TaxonomCategoryEntity>

    @Query("SELECT * FROM taxonom_category WHERE id = :id")
    suspend fun getCategoryById(id: Long): TaxonomCategoryEntity?

    @Query("SELECT * FROM taxonom_category WHERE name LIKE :name")
    suspend fun searchCategories(name: String): List<TaxonomCategoryEntity>

    @Insert
    suspend fun insertCategory(category: TaxonomCategoryEntity): Long

    @Query("DELETE FROM taxonom_category WHERE id = :id")
    suspend fun deleteCategory(id: Long)
}