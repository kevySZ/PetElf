package com.kevy.petelf.data.repository

import com.kevy.petelf.core.result.AppResult
import com.kevy.petelf.data.local.dao.JourneyDao
import com.kevy.petelf.data.mapper.toDomain
import com.kevy.petelf.data.mapper.toEntity
import com.kevy.petelf.domain.model.Journey
import com.kevy.petelf.domain.repository.JourneyRepository
import kotlinx.coroutines.flow.map

class RoomJourneyRepository(
    private val journeyDao: JourneyDao,
) : JourneyRepository {
    override fun observeJourneyForPet(petId: String) =
        journeyDao.observeLatestForPet(petId).map { it?.toDomain() }

    override suspend fun getLatestJourneyForPet(petId: String): Journey? =
        journeyDao.getLatestForPet(petId)?.toDomain()

    override suspend fun startJourney(journey: Journey): AppResult<Unit> {
        journeyDao.upsert(journey.toEntity())
        return AppResult.Success(Unit)
    }

    override suspend fun completeJourney(journey: Journey): AppResult<Unit> {
        journeyDao.upsert(journey.toEntity())
        return AppResult.Success(Unit)
    }
}
