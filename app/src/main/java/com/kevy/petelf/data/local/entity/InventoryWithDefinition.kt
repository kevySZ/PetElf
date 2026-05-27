package com.kevy.petelf.data.local.entity

import androidx.room.Embedded
import androidx.room.Relation

data class InventoryWithDefinition(
    @Embedded val inventory: InventoryItemEntity,
    @Relation(
        parentColumn = "itemId",
        entityColumn = "itemId",
    )
    val definition: ItemDefinitionEntity,
)
