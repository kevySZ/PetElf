package com.kevy.petelf.domain.repository

import com.kevy.petelf.core.result.AppResult
import com.kevy.petelf.domain.model.Journey
import kotlinx.coroutines.flow.Flow

interface JourneyRepository {
    fun observeJourneyForPet(petId: String): Flow<Journey?>
    suspend fun getLatestJourneyForPet(petId: String): Journey?
    suspend fun startJourney(journey: Journey): AppResult<Unit>
    suspend fun completeJourney(journey: Journey): AppResult<Unit>
}
