package com.kevy.petelf.domain.rules

class JourneyRule {
    fun resolveEvent(rollPercent: Int): JourneyEventType = when {
        rollPercent < 10 -> JourneyEventType.NOTHING
        rollPercent < 60 -> JourneyEventType.EAT_OUTSIDE
        rollPercent < 85 -> JourneyEventType.BRING_FOOD
        rollPercent < 95 -> JourneyEventType.BRING_TOOL
        else -> JourneyEventType.MEET_PET
    }
}
