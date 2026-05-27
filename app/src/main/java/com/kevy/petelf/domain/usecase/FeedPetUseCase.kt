package com.kevy.petelf.domain.usecase

import com.kevy.petelf.core.error.AppError
import com.kevy.petelf.core.result.AppResult
import com.kevy.petelf.domain.model.ItemEffectType
import com.kevy.petelf.domain.repository.InventoryRepository
import com.kevy.petelf.domain.repository.PetRepository
import kotlinx.coroutines.flow.first
import kotlin.math.min

class FeedPetUseCase(
    private val petRepository: PetRepository,
    private val inventoryRepository: InventoryRepository,
) {
    suspend operator fun invoke(itemId: String, now: Long): AppResult<Unit> {
        val pet = petRepository.observeDisplayPet().first()
            ?: return AppResult.Failure(AppError.PetNotFound)
        val itemResult = inventoryRepository.consumeItem(itemId, amount = 1)
        if (itemResult is AppResult.Failure) return itemResult
        val item = (itemResult as AppResult.Success).value
        if (item.effectType != ItemEffectType.HUNGER) {
            return AppResult.Failure(AppError.InventoryItemNotUsable)
        }
        val updated = pet.copy(
            hunger = min(100, pet.hunger + item.effectValue),
            friendliness = min(100, pet.friendliness + 1),
            updatedAt = now,
        )
        return petRepository.updatePet(updated)
    }
}
