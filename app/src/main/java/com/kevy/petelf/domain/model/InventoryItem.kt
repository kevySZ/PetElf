package com.kevy.petelf.domain.model

data class InventoryItem(
    val inventoryItemId: String,
    val itemId: String,
    val quantity: Int,
    val durability: Int? = null,
)
