package com.kevy.petelf.domain.model

data class ItemDefinition(
    val itemId: String,
    val name: String,
    val category: ItemCategory,
    val description: String,
    val effectType: ItemEffectType,
    val effectValue: Int,
    val maxDurability: Int? = null,
    val captureRank: CaptureToolRank? = null,
)
