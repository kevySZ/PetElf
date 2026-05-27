package com.kevy.petelf.data.repository

import com.kevy.petelf.core.error.AppError
import com.kevy.petelf.core.result.AppResult
import com.kevy.petelf.data.local.dao.OwnedPetDao
import com.kevy.petelf.data.local.dao.PetSpeciesDao
import com.kevy.petelf.data.mapper.toDomain
import com.kevy.petelf.data.mapper.toEntity
import com.kevy.petelf.data.seed.SeedData
import com.kevy.petelf.domain.model.JourneyState
import com.kevy.petelf.domain.model.MutationType
import com.kevy.petelf.domain.model.OwnedPet
import com.kevy.petelf.domain.model.PetAttribute
import com.kevy.petelf.domain.model.PetSpecies
import com.kevy.petelf.domain.model.PetStage
import com.kevy.petelf.domain.repository.PetRepository
import kotlinx.coroutines.flow.map

class RoomPetRepository(
    private val petSpeciesDao: PetSpeciesDao,
    private val ownedPetDao: OwnedPetDao,
) : PetRepository {
    override fun observeDisplayPet() = ownedPetDao.observeDisplayPet().map { it?.toDomain() }

    override fun observeOwnedPets() = ownedPetDao.observeAll().map { pets ->
        pets.map { it.toDomain() }
    }

    override suspend fun createDefaultPetIfNeeded(now: Long): AppResult<OwnedPet> {
        val existingCount = ownedPetDao.count()
        if (existingCount > 0) {
            return ownedPetDao.getById(DEFAULT_PET_ID)?.toDomain()?.let { AppResult.Success(it) }
                ?: AppResult.Failure(AppError.PetNotFound)
        }
        val species = petSpeciesDao.getById(SeedData.DEFAULT_SPECIES_ID)
            ?: return AppResult.Failure(AppError.PetNotFound)
        val pet = OwnedPet(
            petId = DEFAULT_PET_ID,
            speciesId = species.speciesId,
            displayName = species.juvenileFormName,
            stage = PetStage.JUVENILE,
            level = 1,
            experience = 0,
            hunger = species.baseHunger,
            force = species.baseForce,
            magic = species.baseMagic,
            friendliness = species.baseFriendliness,
            hiddenAttribute = PetAttribute.NONE,
            mutationType = MutationType.NORMAL,
            isDisplayPet = true,
            journeyState = JourneyState.IDLE,
            obtainedFrom = "初始赠送",
            obtainedAt = now,
            updatedAt = now,
        )
        ownedPetDao.upsert(pet.toEntity())
        return AppResult.Success(pet)
    }

    override suspend fun addPetFromSpecies(
        speciesId: String,
        now: Long,
        obtainedFrom: String,
    ): AppResult<OwnedPet> {
        if (ownedPetDao.count() >= MAX_OWNED_PETS) {
            return AppResult.Failure(AppError.PetLimitReached)
        }
        val species = petSpeciesDao.getById(speciesId)
            ?: return AppResult.Failure(AppError.PetNotFound)
        val pet = OwnedPet(
            petId = "pet-${species.speciesId}-$now",
            speciesId = species.speciesId,
            displayName = species.juvenileFormName,
            stage = PetStage.JUVENILE,
            level = 1,
            experience = 0,
            hunger = species.baseHunger,
            force = species.baseForce,
            magic = species.baseMagic,
            friendliness = species.baseFriendliness,
            hiddenAttribute = PetAttribute.NONE,
            mutationType = MutationType.NORMAL,
            isDisplayPet = false,
            journeyState = JourneyState.IDLE,
            obtainedFrom = obtainedFrom,
            obtainedAt = now,
            updatedAt = now,
        )
        ownedPetDao.upsert(pet.toEntity())
        return AppResult.Success(pet)
    }

    override suspend fun updatePet(pet: OwnedPet): AppResult<Unit> {
        ownedPetDao.upsert(pet.toEntity())
        return AppResult.Success(Unit)
    }

    override suspend fun setDisplayPet(petId: String): AppResult<Unit> {
        ownedPetDao.getById(petId) ?: return AppResult.Failure(AppError.PetNotFound)
        ownedPetDao.clearDisplayPet()
        ownedPetDao.markDisplayPet(petId)
        return AppResult.Success(Unit)
    }

    override suspend fun releasePet(petId: String): AppResult<Unit> {
        val pet = ownedPetDao.getById(petId) ?: return AppResult.Failure(AppError.PetNotFound)
        if (pet.isDisplayPet) return AppResult.Failure(AppError.CannotReleaseDisplayPet)
        ownedPetDao.deleteById(petId)
        return AppResult.Success(Unit)
    }

    override suspend fun getSpecies(speciesId: String): PetSpecies? =
        petSpeciesDao.getById(speciesId)?.toDomain()

    companion object {
        private const val DEFAULT_PET_ID = "pet-default"
        private const val MAX_OWNED_PETS = 10
    }
}
