package com.kevy.petelf.data.repository

import com.kevy.petelf.core.error.AppError
import com.kevy.petelf.core.result.AppResult
import com.kevy.petelf.data.local.dao.DiscoveryDao
import com.kevy.petelf.data.mapper.toDomain
import com.kevy.petelf.data.mapper.toEntity
import com.kevy.petelf.domain.model.DiscoveryEvent
import com.kevy.petelf.domain.model.DiscoveryStatus
import com.kevy.petelf.domain.repository.DiscoveryRepository
import kotlinx.coroutines.flow.map

class RoomDiscoveryRepository(
    private val discoveryDao: DiscoveryDao,
) : DiscoveryRepository {
    override fun observeActiveDiscovery() = discoveryDao.observeActive().map { it?.toDomain() }

    override suspend fun openDiscovery(event: DiscoveryEvent): AppResult<Unit> {
        discoveryDao.upsert(event.toEntity())
        return AppResult.Success(Unit)
    }

    override suspend fun resolveDiscovery(eventId: String, summary: String): AppResult<Unit> {
        val event = discoveryDao.getById(eventId)?.toDomain()
            ?: return AppResult.Failure(AppError.DiscoveryExpired)
        discoveryDao.upsert(
            event.copy(status = DiscoveryStatus.RESOLVED, resultSummary = summary).toEntity(),
        )
        return AppResult.Success(Unit)
    }
}
