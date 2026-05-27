package com.kevy.petelf.domain.usecase

import com.kevy.petelf.core.error.AppError
import com.kevy.petelf.core.result.AppResult
import com.kevy.petelf.domain.model.Journey
import com.kevy.petelf.domain.model.JourneyState
import com.kevy.petelf.domain.repository.JourneyRepository
import com.kevy.petelf.domain.repository.PetRepository
import kotlinx.coroutines.flow.first

class StartJourneyUseCase(
    private val petRepository: PetRepository,
    private val journeyRepository: JourneyRepository,
) {
    suspend operator fun invoke(now: Long): AppResult<Unit> {
        val pet = petRepository.observeDisplayPet().first()
            ?: return AppResult.Failure(AppError.PetNotFound)
        if (pet.journeyState == JourneyState.OUT) {
            return AppResult.Failure(AppError.PetIsOnJourney)
        }
        val journey = Journey(
            journeyId = "journey-${pet.petId}-$now",
            petId = pet.petId,
            startedAt = now,
            expectedReturnAt = now + DEBUG_JOURNEY_DURATION_MILLIS,
            state = JourneyState.OUT,
        )
        val journeyResult = journeyRepository.startJourney(journey)
        if (journeyResult is AppResult.Failure) return journeyResult
        return petRepository.updatePet(pet.copy(journeyState = JourneyState.OUT, updatedAt = now))
    }

    companion object {
        const val DEBUG_JOURNEY_DURATION_MILLIS = 10_000L
    }
}
