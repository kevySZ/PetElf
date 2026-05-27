package com.kevy.petelf.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "item_definitions")
data class ItemDefinitionEntity(
    @PrimaryKey val itemId: String,
    val name: String,
    val category: String,
    val description: String,
    val effectType: String,
    val effectValue: Int,
    val maxDurability: Int?,
    val captureRank: String?,
)
