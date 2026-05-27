package com.kevy.petelf.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.kevy.petelf.data.local.entity.InventoryItemEntity
import com.kevy.petelf.data.local.entity.InventoryWithDefinition
import kotlinx.coroutines.flow.Flow

@Dao
interface InventoryDao {
    @Transaction
    @Query("SELECT * FROM inventory_items ORDER BY inventoryItemId ASC")
    fun observeInventory(): Flow<List<InventoryWithDefinition>>

    @Query("SELECT * FROM inventory_items WHERE itemId = :itemId LIMIT 1")
    suspend fun getByItemId(itemId: String): InventoryItemEntity?

    @Upsert
    suspend fun upsert(item: InventoryItemEntity)

    @Upsert
    suspend fun upsertAll(items: List<InventoryItemEntity>)

    @Query("DELETE FROM inventory_items WHERE inventoryItemId = :inventoryItemId")
    suspend fun deleteById(inventoryItemId: String)
}
