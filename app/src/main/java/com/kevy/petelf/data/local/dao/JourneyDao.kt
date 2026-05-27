package com.kevy.petelf.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.kevy.petelf.data.local.entity.JourneyEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface JourneyDao {
    @Query("SELECT * FROM journeys WHERE petId = :petId ORDER BY startedAt DESC LIMIT 1")
    fun observeLatestForPet(petId: String): Flow<JourneyEntity?>

    @Query("SELECT * FROM journeys WHERE petId = :petId ORDER BY startedAt DESC LIMIT 1")
    suspend fun getLatestForPet(petId: String): JourneyEntity?

    @Upsert
    suspend fun upsert(journey: JourneyEntity)
}
