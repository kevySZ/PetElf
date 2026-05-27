package com.kevy.petelf.domain.repository

import com.kevy.petelf.core.result.AppResult
import com.kevy.petelf.domain.model.DiscoveryEvent
import kotlinx.coroutines.flow.Flow

interface DiscoveryRepository {
    fun observeActiveDiscovery(): Flow<DiscoveryEvent?>
    suspend fun openDiscovery(event: DiscoveryEvent): AppResult<Unit>
    suspend fun resolveDiscovery(eventId: String, summary: String): AppResult<Unit>
}
