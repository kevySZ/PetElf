package com.kevy.petelf.data.mapper

import com.kevy.petelf.data.local.entity.DiscoveryEventEntity
import com.kevy.petelf.data.local.entity.JourneyEntity
import com.kevy.petelf.domain.model.DiscoveryEvent
import com.kevy.petelf.domain.model.DiscoveryStatus
import com.kevy.petelf.domain.model.Journey
import com.kevy.petelf.domain.model.JourneyState
import com.kevy.petelf.domain.rules.JourneyEventType

fun JourneyEntity.toDomain(): Journey = Journey(
    journeyId = journeyId,
    petId = petId,
    startedAt = startedAt,
    expectedReturnAt = expectedReturnAt,
    completedAt = completedAt,
    state = JourneyState.valueOf(state),
    resultType = resultType?.let(JourneyEventType::valueOf),
    rewardSummary = rewardSummary,
)

fun Journey.toEntity(): JourneyEntity = JourneyEntity(
    journeyId = journeyId,
    petId = petId,
    startedAt = startedAt,
    expectedReturnAt = expectedReturnAt,
    completedAt = completedAt,
    state = state.name,
    resultType = resultType?.name,
    rewardSummary = rewardSummary,
)

fun DiscoveryEventEntity.toDomain(): DiscoveryEvent = DiscoveryEvent(
    eventId = eventId,
    openedAt = openedAt,
    expiresAt = expiresAt,
    status = DiscoveryStatus.valueOf(status),
    targetSpeciesId = targetSpeciesId,
    resultSummary = resultSummary,
)

fun DiscoveryEvent.toEntity(): DiscoveryEventEntity = DiscoveryEventEntity(
    eventId = eventId,
    openedAt = openedAt,
    expiresAt = expiresAt,
    status = status.name,
    targetSpeciesId = targetSpeciesId,
    resultSummary = resultSummary,
)
