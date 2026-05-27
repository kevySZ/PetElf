package com.kevy.petelf.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.kevy.petelf.data.local.entity.ItemDefinitionEntity

@Dao
interface ItemDefinitionDao {
    @Query("SELECT COUNT(*) FROM item_definitions")
    suspend fun count(): Int

    @Query("SELECT * FROM item_definitions WHERE itemId = :itemId")
    suspend fun getById(itemId: String): ItemDefinitionEntity?

    @Upsert
    suspend fun upsertAll(items: List<ItemDefinitionEntity>)
}
