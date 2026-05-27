package com.kevy.petelf.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "inventory_items")
data class InventoryItemEntity(
    @PrimaryKey val inventoryItemId: String,
    val itemId: String,
    val quantity: Int,
    val durability: Int?,
)
