package com.kevy.petelf.domain.repository

import com.kevy.petelf.core.result.AppResult
import com.kevy.petelf.domain.model.InventoryItem
import com.kevy.petelf.domain.model.ItemDefinition
import kotlinx.coroutines.flow.Flow

interface InventoryRepository {
    fun observeInventory(): Flow<List<Pair<InventoryItem, ItemDefinition>>>
    suspend fun addInitialItems(): AppResult<Unit>
    suspend fun addItem(itemId: String, quantity: Int): AppResult<Unit>
    suspend fun useCaptureTool(itemId: String): AppResult<ItemDefinition>
    suspend fun consumeItem(itemId: String, amount: Int): AppResult<ItemDefinition>
}
