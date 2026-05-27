package com.kevy.petelf.domain.usecase

import com.kevy.petelf.core.result.AppResult
import com.kevy.petelf.domain.repository.InventoryRepository
import com.kevy.petelf.domain.repository.PetRepository
import com.kevy.petelf.domain.repository.SaveRepository

class StartNewGameUseCase(
    private val saveRepository: SaveRepository,
    private val petRepository: PetRepository,
    private val inventoryRepository: InventoryRepository,
) {
    suspend operator fun invoke(now: Long): AppResult<Unit> {
        val saveResult = saveRepository.initializeSave(now)
        if (saveResult is AppResult.Failure) return saveResult

        val petResult = petRepository.createDefaultPetIfNeeded(now)
        if (petResult is AppResult.Failure) return petResult

        return inventoryRepository.addInitialItems()
    }
}
