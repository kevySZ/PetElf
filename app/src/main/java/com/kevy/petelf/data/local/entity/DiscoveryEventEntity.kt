package com.kevy.petelf.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "discovery_events")
data class DiscoveryEventEntity(
    @PrimaryKey val eventId: String,
    val openedAt: Long,
    val expiresAt: Long,
    val status: String,
    val targetSpeciesId: String?,
    val resultSummary: String?,
)
