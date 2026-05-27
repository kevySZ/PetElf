package com.kevy.petelf.data.repository

import com.kevy.petelf.core.error.AppError
import com.kevy.petelf.core.result.AppResult
import com.kevy.petelf.data.local.dao.InventoryDao
import com.kevy.petelf.data.local.dao.ItemDefinitionDao
import com.kevy.petelf.data.mapper.toDomain
import com.kevy.petelf.data.mapper.toDomainPair
import com.kevy.petelf.data.seed.SeedData
import com.kevy.petelf.domain.model.ItemDefinition
import com.kevy.petelf.domain.repository.InventoryRepository
import kotlinx.coroutines.flow.map

class RoomInventoryRepository(
    private val itemDefinitionDao: ItemDefinitionDao,
    private val inventoryDao: InventoryDao,
) : InventoryRepository {
    override fun observeInventory() = inventoryDao.observeInventory().map { items ->
        items.map { it.toDomainPair() }
    }

    override suspend fun addInitialItems(): AppResult<Unit> {
        inventoryDao.upsertAll(SeedData.initialInventory)
        return AppResult.Success(Unit)
    }

    override suspend fun addItem(itemId: String, quantity: Int): AppResult<Unit> {
        val definition = itemDefinitionDao.getById(itemId)
            ?: return AppResult.Failure(AppError.InventoryItemNotFound)
        val existing = inventoryDao.getByItemId(itemId)
        val updated = existing?.copy(quantity = existing.quantity + quantity)
            ?: com.kevy.petelf.data.local.entity.InventoryItemEntity(
                inventoryItemId = "inv_$itemId",
                itemId = itemId,
                quantity = quantity,
                durability = definition.maxDurability,
            )
        inventoryDao.upsert(updated)
        return AppResult.Success(Unit)
    }

    override suspend fun useCaptureTool(itemId: String): AppResult<ItemDefinition> {
        val definition = itemDefinitionDao.getById(itemId)?.toDomain()
            ?: return AppResult.Failure(AppError.InventoryItemNotFound)
        if (definition.effectType != com.kevy.petelf.domain.model.ItemEffectType.CAPTURE) {
            return AppResult.Failure(AppError.InventoryItemNotUsable)
        }
        val inventory = inventoryDao.getByItemId(itemId)
            ?: return AppResult.Failure(AppError.InventoryItemNotFound)
        val updatedDurability = inventory.durability?.minus(1)
        when {
            updatedDurability == null -> Unit
            updatedDurability <= 0 && inventory.quantity <= 1 -> inventoryDao.deleteById(inventory.inventoryItemId)
            updatedDurability <= 0 -> inventoryDao.upsert(
                inventory.copy(quantity = inventory.quantity - 1, durability = definition.maxDurability),
            )
            else -> inventoryDao.upsert(inventory.copy(durability = updatedDurability))
        }
        return AppResult.Success(definition)
    }

    override suspend fun consumeItem(itemId: String, amount: Int): AppResult<ItemDefinition> {
        val definition = itemDefinitionDao.getById(itemId)?.toDomain()
            ?: return AppResult.Failure(AppError.InventoryItemNotFound)
        val inventory = inventoryDao.getByItemId(itemId)
            ?: return AppResult.Failure(AppError.InventoryItemNotFound)
        if (inventory.quantity < amount) {
            return AppResult.Failure(AppError.NotEnoughItem)
        }
        val updatedQuantity = inventory.quantity - amount
        if (updatedQuantity == 0) {
            inventoryDao.deleteById(inventory.inventoryItemId)
        } else {
            inventoryDao.upsert(inventory.copy(quantity = updatedQuantity))
        }
        return AppResult.Success(definition)
    }
}
