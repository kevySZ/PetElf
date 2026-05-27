package com.kevy.petelf.domain.usecase

import com.kevy.petelf.core.result.AppResult
import com.kevy.petelf.domain.model.InventoryItem
import com.kevy.petelf.domain.model.ItemDefinition
import com.kevy.petelf.domain.model.OwnedPet
import com.kevy.petelf.domain.model.PetSpecies
import com.kevy.petelf.domain.repository.InventoryRepository
import com.kevy.petelf.domain.repository.PetRepository
import com.kevy.petelf.domain.repository.SaveRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Test

class StartNewGameUseCaseTest {
    @Test
    fun `start new game initializes save default pet and inventory`() = runTest {
        val saveRepository = FakeSaveRepository()
        val petRepository = FakePetRepository()
        val inventoryRepository = FakeInventoryRepository()
        val useCase = StartNewGameUseCase(
            saveRepository = saveRepository,
            petRepository = petRepository,
            inventoryRepository = inventoryRepository,
        )

        val result = useCase(now = 100L)

        assertTrue(result is AppResult.Success<*>)
        assertTrue(saveRepository.initialized)
        assertTrue(petRepository.defaultPetCreated)
        assertTrue(inventoryRepository.initialItemsAdded)
    }

    private class FakeSaveRepository : SaveRepository {
        var initialized = false
        override fun observeHasSave(): Flow<Boolean> = MutableStateFlow(initialized)

        override suspend fun initializeSave(now: Long): AppResult<Unit> {
            initialized = true
            return AppResult.Success(Unit)
        }
    }

    private class FakePetRepository : PetRepository {
        var defaultPetCreated = false
        override fun observeDisplayPet(): Flow<OwnedPet?> = MutableStateFlow(null)
        override fun observeOwnedPets(): Flow<List<OwnedPet>> = MutableStateFlow(emptyList())

        override suspend fun createDefaultPetIfNeeded(now: Long): AppResult<OwnedPet> {
            defaultPetCreated = true
            return AppResult.Success(TestPetFactory.defaultPet(now))
        }

        override suspend fun addPetFromSpecies(
            speciesId: String,
            now: Long,
            obtainedFrom: String,
        ): AppResult<OwnedPet> = AppResult.Success(TestPetFactory.defaultPet(now))

        override suspend fun updatePet(pet: OwnedPet): AppResult<Unit> = AppResult.Success(Unit)
        override suspend fun setDisplayPet(petId: String): AppResult<Unit> = AppResult.Success(Unit)
        override suspend fun releasePet(petId: String): AppResult<Unit> = AppResult.Success(Unit)
        override suspend fun getSpecies(speciesId: String): PetSpecies? = null
    }

    private class FakeInventoryRepository : InventoryRepository {
        var initialItemsAdded = false
        override fun observeInventory(): Flow<List<Pair<InventoryItem, ItemDefinition>>> =
            MutableStateFlow(emptyList())

        override suspend fun addInitialItems(): AppResult<Unit> {
            initialItemsAdded = true
            return AppResult.Success(Unit)
        }

        override suspend fun addItem(itemId: String, quantity: Int): AppResult<Unit> =
            AppResult.Success(Unit)

        override suspend fun useCaptureTool(itemId: String): AppResult<ItemDefinition> {
            error("Not used")
        }

        override suspend fun consumeItem(itemId: String, amount: Int): AppResult<ItemDefinition> {
            error("Not used")
        }
    }
}
