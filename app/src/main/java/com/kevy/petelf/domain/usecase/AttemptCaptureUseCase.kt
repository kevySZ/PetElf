package com.kevy.petelf.domain.usecase

import com.kevy.petelf.core.error.AppError
import com.kevy.petelf.core.result.AppResult
import com.kevy.petelf.data.seed.SeedData
import com.kevy.petelf.domain.repository.DiscoveryRepository
import com.kevy.petelf.domain.repository.InventoryRepository
import com.kevy.petelf.domain.repository.PetRepository
import kotlinx.coroutines.flow.first

data class CaptureOutcome(
    val summary: String,
)

class AttemptCaptureUseCase(
    private val discoveryRepository: DiscoveryRepository,
    private val inventoryRepository: InventoryRepository,
    private val petRepository: PetRepository,
) {
    suspend operator fun invoke(toolItemId: String, now: Long): AppResult<CaptureOutcome> {
        val event = discoveryRepository.observeActiveDiscovery().first()
            ?: return AppResult.Failure(AppError.DiscoveryExpired)
        val toolResult = inventoryRepository.useCaptureTool(toolItemId)
        if (toolResult is AppResult.Failure) return toolResult
        val roll = (now % 100).toInt()
        val summary = when {
            roll < 35 -> {
                val addResult = petRepository.addPetFromSpecies(
                    event.targetSpeciesId ?: SeedData.DEFAULT_SPECIES_ID,
                    now,
                    "发现入口捕捉",
                )
                if (addResult is AppResult.Failure) return addResult
                "捕捉成功，新伙伴已加入。"
            }
            roll < 70 -> {
                inventoryRepository.addItem(SeedData.BASIC_FOOD_ITEM_ID, 2)
                "发现了 2 个食物。"
            }
            else -> {
                inventoryRepository.addItem(SeedData.NORMAL_CAPTURE_ITEM_ID, 1)
                "发现了 1 个普通捕捉工具。"
            }
        }
        discoveryRepository.resolveDiscovery(event.eventId, summary)
        return AppResult.Success(CaptureOutcome(summary))
    }
}
