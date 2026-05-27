package com.kevy.petelf.domain.usecase

import com.kevy.petelf.core.error.AppError
import com.kevy.petelf.core.result.AppResult
import com.kevy.petelf.domain.repository.PetRepository
import kotlinx.coroutines.flow.first
import kotlin.math.min

class InteractWithPetUseCase(
    private val petRepository: PetRepository,
) {
    suspend operator fun invoke(now: Long): AppResult<Unit> {
        val pet = petRepository.observeDisplayPet().first()
            ?: return AppResult.Failure(AppError.PetNotFound)
        return petRepository.updatePet(
            pet.copy(
                friendliness = min(100, pet.friendliness + 3),
                experience = pet.experience + 1,
                updatedAt = now,
            ),
        )
    }
}
