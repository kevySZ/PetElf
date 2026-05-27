package com.kevy.petelf.domain.rules

import com.kevy.petelf.domain.model.PetStage
import kotlin.math.max

class GrowthRule {
    fun stageForLevel(level: Int): PetStage = when {
        max(level, 1) <= JUVENILE_MAX_LEVEL -> PetStage.JUVENILE
        level <= SUB_ADULT_MAX_LEVEL -> PetStage.SUB_ADULT
        else -> PetStage.ADULT
    }

    companion object {
        const val JUVENILE_MAX_LEVEL = 10
        const val SUB_ADULT_MAX_LEVEL = 30
    }
}
