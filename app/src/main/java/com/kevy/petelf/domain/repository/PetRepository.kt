package com.kevy.petelf.domain.repository

import com.kevy.petelf.core.result.AppResult
import com.kevy.petelf.domain.model.OwnedPet
import com.kevy.petelf.domain.model.PetSpecies
import kotlinx.coroutines.flow.Flow

interface PetRepository {
    fun observeDisplayPet(): Flow<OwnedPet?>
    fun observeOwnedPets(): Flow<List<OwnedPet>>
    suspend fun createDefaultPetIfNeeded(now: Long): AppResult<OwnedPet>
    suspend fun addPetFromSpecies(speciesId: String, now: Long, obtainedFrom: String): AppResult<OwnedPet>
    suspend fun updatePet(pet: OwnedPet): AppResult<Unit>
    suspend fun setDisplayPet(petId: String): AppResult<Unit>
    suspend fun releasePet(petId: String): AppResult<Unit>
    suspend fun getSpecies(speciesId: String): PetSpecies?
}
