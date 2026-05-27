package com.kevy.petelf.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "journeys")
data class JourneyEntity(
    @PrimaryKey val journeyId: String,
    val petId: String,
    val startedAt: Long,
    val expectedReturnAt: Long,
    val completedAt: Long?,
    val state: String,
    val resultType: String?,
    val rewardSummary: String?,
)
