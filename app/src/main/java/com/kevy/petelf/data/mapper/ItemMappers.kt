package com.kevy.petelf.data.mapper

import com.kevy.petelf.data.local.entity.InventoryItemEntity
import com.kevy.petelf.data.local.entity.InventoryWithDefinition
import com.kevy.petelf.data.local.entity.ItemDefinitionEntity
import com.kevy.petelf.domain.model.CaptureToolRank
import com.kevy.petelf.domain.model.InventoryItem
import com.kevy.petelf.domain.model.ItemCategory
import com.kevy.petelf.domain.model.ItemDefinition
import com.kevy.petelf.domain.model.ItemEffectType

fun ItemDefinitionEntity.toDomain(): ItemDefinition = ItemDefinition(
    itemId = itemId,
    name = name,
    category = ItemCategory.valueOf(category),
    description = description,
    effectType = ItemEffectType.valueOf(effectType),
    effectValue = effectValue,
    maxDurability = maxDurability,
    captureRank = captureRank?.let(CaptureToolRank::valueOf),
)

fun InventoryItemEntity.toDomain(): InventoryItem = InventoryItem(
    inventoryItemId = inventoryItemId,
    itemId = itemId,
    quantity = quantity,
    durability = durability,
)

fun InventoryWithDefinition.toDomainPair(): Pair<InventoryItem, ItemDefinition> =
    inventory.toDomain() to definition.toDomain()
