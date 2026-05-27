package com.kevy.petelf.domain.model

data class DiscoveryEvent(
    val eventId: String,
    val openedAt: Long,
    val expiresAt: Long,
    val status: DiscoveryStatus,
    val targetSpeciesId: String? = null,
    val resultSummary: String? = null,
)
