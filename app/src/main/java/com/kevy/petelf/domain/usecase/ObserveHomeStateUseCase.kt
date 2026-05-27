package com.kevy.petelf.domain.usecase

import com.kevy.petelf.domain.model.OwnedPet
import com.kevy.petelf.domain.repository.PetRepository
import com.kevy.petelf.domain.repository.SaveRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

data class HomeState(
    val hasSave: Boolean,
    val displayPet: OwnedPet?,
)

class ObserveHomeStateUseCase(
    saveRepository: SaveRepository,
    petRepository: PetRepository,
) {
    val state: Flow<HomeState> = combine(
        saveRepository.observeHasSave(),
        petRepository.observeDisplayPet(),
    ) { hasSave, displayPet ->
        HomeState(hasSave = hasSave, displayPet = displayPet)
    }
}
