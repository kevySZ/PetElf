package com.kevy.petelf.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.kevy.petelf.data.local.entity.DiscoveryEventEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DiscoveryDao {
    @Query("SELECT * FROM discovery_events WHERE status = 'ACTIVE' ORDER BY openedAt DESC LIMIT 1")
    fun observeActive(): Flow<DiscoveryEventEntity?>

    @Query("SELECT * FROM discovery_events WHERE eventId = :eventId")
    suspend fun getById(eventId: String): DiscoveryEventEntity?

    @Upsert
    suspend fun upsert(event: DiscoveryEventEntity)
}
