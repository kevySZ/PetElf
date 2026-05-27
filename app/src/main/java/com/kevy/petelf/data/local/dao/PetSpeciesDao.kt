package com.kevy.petelf.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.kevy.petelf.data.local.entity.PetSpeciesEntity

@Dao
interface PetSpeciesDao {
    @Query("SELECT COUNT(*) FROM pet_species")
    suspend fun count(): Int

    @Query("SELECT * FROM pet_species WHERE speciesId = :speciesId")
    suspend fun getById(speciesId: String): PetSpeciesEntity?

    @Upsert
    suspend fun upsertAll(species: List<PetSpeciesEntity>)
}
