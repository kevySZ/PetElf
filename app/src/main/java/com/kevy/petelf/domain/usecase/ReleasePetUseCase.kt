package com.kevy.petelf.domain.usecase

import com.kevy.petelf.domain.repository.PetRepository

class ReleasePetUseCase(
    private val petRepository: PetRepository,
) {
    suspend operator fun invoke(petId: String) = petRepository.releasePet(petId)
}
