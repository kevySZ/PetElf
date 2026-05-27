package com.kevy.petelf.domain.usecase

import com.kevy.petelf.domain.repository.PetRepository

class ObserveOwnedPetsUseCase(
    private val petRepository: PetRepository,
) {
    operator fun invoke() = petRepository.observeOwnedPets()
}
