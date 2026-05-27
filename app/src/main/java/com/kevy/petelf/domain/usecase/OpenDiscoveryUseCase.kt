package com.kevy.petelf.domain.usecase

import com.kevy.petelf.core.error.AppError
import com.kevy.petelf.core.result.AppResult
import com.kevy.petelf.data.seed.SeedData
import com.kevy.petelf.domain.model.DiscoveryEvent
import com.kevy.petelf.domain.model.DiscoveryStatus
import com.kevy.petelf.domain.repository.DiscoveryRepository
import com.kevy.petelf.domain.repository.PetRepository
import com.kevy.petelf.domain.rules.DiscoveryEntranceRule
import kotlinx.coroutines.flow.first

class OpenDiscoveryUseCase(
    private val petRepository: PetRepository,
    private val discoveryRepository: DiscoveryRepository,
    private val rule: DiscoveryEntranceRule = DiscoveryEntranceRule(minIntervalMillis = 0L),
) {
    suspend operator fun invoke(now: Long): AppResult<Unit> {
        val pet = petRepository.observeDisplayPet().first()
            ?: return AppResult.Failure(AppError.PetNotFound)
        if (!rule.canOpen(pet.hunger, lastOpenedAt = null, now = now, openedToday = 0)) {
            return AppResult.Failure(AppError.DiscoveryExpired)
        }
        return discoveryRepository.openDiscovery(
            DiscoveryEvent(
                eventId = "discovery-$now",
                openedAt = now,
                expiresAt = now + 5 * 60_000L,
                status = DiscoveryStatus.ACTIVE,
                targetSpeciesId = SeedData.DEFAULT_SPECIES_ID,
            ),
        )
    }
}
