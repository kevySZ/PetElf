package com.kevy.petelf.domain.usecase

import com.kevy.petelf.core.error.AppError
import com.kevy.petelf.core.result.AppResult
import com.kevy.petelf.data.seed.SeedData
import com.kevy.petelf.domain.model.JourneyState
import com.kevy.petelf.domain.repository.InventoryRepository
import com.kevy.petelf.domain.repository.JourneyRepository
import com.kevy.petelf.domain.repository.PetRepository
import com.kevy.petelf.domain.rules.JourneyEventType
import com.kevy.petelf.domain.rules.JourneyRule
import kotlinx.coroutines.flow.first
import kotlin.math.min

data class JourneyCompletion(
    val eventType: JourneyEventType,
    val summary: String,
)

class CompleteJourneyUseCase(
    private val petRepository: PetRepository,
    private val journeyRepository: JourneyRepository,
    private val inventoryRepository: InventoryRepository,
    private val journeyRule: JourneyRule = JourneyRule(),
) {
    suspend operator fun invoke(now: Long): AppResult<JourneyCompletion> {
        val pet = petRepository.observeDisplayPet().first()
            ?: return AppResult.Failure(AppError.PetNotFound)
        val journey = journeyRepository.getLatestJourneyForPet(pet.petId)
            ?: return AppResult.Failure(AppError.PetIsOnJourney)
        if (journey.state != JourneyState.OUT) {
            return AppResult.Failure(AppError.PetIsOnJourney)
        }
        if (now < journey.expectedReturnAt) {
            return AppResult.Failure(AppError.JourneyNotReady)
        }

        val event = journeyRule.resolveEvent((now % 100).toInt())
        val summary = when (event) {
            JourneyEventType.NOTHING -> "这次一无所获。"
            JourneyEventType.EAT_OUTSIDE -> {
                petRepository.updatePet(
                    pet.copy(
                        hunger = min(100, pet.hunger + 25),
                        journeyState = JourneyState.IDLE,
                        updatedAt = now,
                    ),
                )
                "在外面吃饱了，饥饿值恢复。"
            }
            JourneyEventType.BRING_FOOD -> {
                inventoryRepository.addItem(SeedData.BASIC_FOOD_ITEM_ID, quantity = 2)
                "带回了 2 个食物。"
            }
            JourneyEventType.BRING_TOOL -> {
                inventoryRepository.addItem(SeedData.NORMAL_CAPTURE_ITEM_ID, quantity = 1)
                "带回了 1 个普通捕捉工具。"
            }
            JourneyEventType.MEET_PET -> {
                petRepository.addPetFromSpecies(SeedData.DEFAULT_SPECIES_ID, now, "闯江湖相遇")
                "遇到了一只新伙伴，已经加入伙伴列表。"
            }
        }
        val currentPet = petRepository.observeDisplayPet().first() ?: pet
        petRepository.updatePet(currentPet.copy(journeyState = JourneyState.IDLE, updatedAt = now))
        journeyRepository.completeJourney(
            journey.copy(
                completedAt = now,
                state = JourneyState.RETURNED,
                resultType = event,
                rewardSummary = summary,
            ),
        )
        return AppResult.Success(JourneyCompletion(event, summary))
    }
}
