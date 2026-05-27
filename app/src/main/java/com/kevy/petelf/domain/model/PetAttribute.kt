package com.kevy.petelf.domain.model

enum class PetAttribute {
    NONE,
    WATER,
    FIRE,
    METAL,
    EARTH,
    WIND,
    DARK,
    LIGHT,
    THUNDER,
    BLACK_GOLD,
    NIRVANA;

    companion object {
        val default: PetAttribute = NONE

        val basicMutationAttributes: List<PetAttribute> = listOf(
            WATER,
            FIRE,
            METAL,
            EARTH,
            WIND,
        )

        val rareMutationAttributes: List<PetAttribute> = listOf(
            DARK,
            LIGHT,
            THUNDER,
            BLACK_GOLD,
            NIRVANA,
        )
    }
}
