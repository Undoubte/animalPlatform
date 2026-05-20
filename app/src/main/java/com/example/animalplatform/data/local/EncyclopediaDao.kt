package com.example.animalplatform.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.animalplatform.data.local.entity.EncyclopediaEntity

@Dao
interface EncyclopediaDao {
    @Query("SELECT * FROM encyclopedia WHERE species_id = :speciesId")
    suspend fun getEncyclopediaBySpeciesId(speciesId: Long): EncyclopediaEntity?

    @Insert
    suspend fun insertEncyclopedia(encyclopedia: EncyclopediaEntity): Long

    @Update
    suspend fun updateEncyclopedia(encyclopedia: EncyclopediaEntity)
}