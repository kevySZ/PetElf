package com.kevy.petelf.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.kevy.petelf.data.local.entity.OwnedPetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface OwnedPetDao {
    @Query("SELECT * FROM owned_pets ORDER BY obtainedAt ASC")
    fun observeAll(): Flow<List<OwnedPetEntity>>

    @Query("SELECT * FROM owned_pets WHERE isDisplayPet = 1 LIMIT 1")
    fun observeDisplayPet(): Flow<OwnedPetEntity?>

    @Query("SELECT * FROM owned_pets WHERE petId = :petId")
    suspend fun getById(petId: String): OwnedPetEntity?

    @Query("SELECT COUNT(*) FROM owned_pets")
    suspend fun count(): Int

    @Upsert
    suspend fun upsert(pet: OwnedPetEntity)

    @Query("UPDATE owned_pets SET isDisplayPet = 0")
    suspend fun clearDisplayPet()

    @Query("UPDATE owned_pets SET isDisplayPet = 1 WHERE petId = :petId")
    suspend fun markDisplayPet(petId: String)

    @Query("DELETE FROM owned_pets WHERE petId = :petId")
    suspend fun deleteById(petId: String)
}
