package com.kevy.petelf.domain.model

import com.kevy.petelf.domain.rules.JourneyEventType

data class Journey(
    val journeyId: String,
    val petId: String,
    val startedAt: Long,
    val expectedReturnAt: Long,
    val completedAt: Long? = null,
    val state: JourneyState,
    val resultType: JourneyEventType? = null,
    val rewardSummary: String? = null,
)
