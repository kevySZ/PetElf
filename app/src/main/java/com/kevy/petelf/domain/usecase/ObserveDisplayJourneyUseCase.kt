package com.kevy.petelf.domain.usecase

import com.kevy.petelf.domain.model.Journey
import com.kevy.petelf.domain.repository.JourneyRepository
import com.kevy.petelf.domain.repository.PetRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf

class ObserveDisplayJourneyUseCase(
    private val petRepository: PetRepository,
    private val journeyRepository: JourneyRepository,
) {
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    operator fun invoke(): Flow<Journey?> = petRepository.observeDisplayPet().flatMapLatest { pet ->
        pet?.let { journeyRepository.observeJourneyForPet(it.petId) } ?: flowOf(null)
    }
}
