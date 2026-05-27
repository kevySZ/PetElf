package com.kevy.petelf.domain.rules

import com.kevy.petelf.domain.model.PetAttribute

class MutationRule {
    fun resolveMutation(rollPercent: Int, attributeIndex: Int): MutationResult = when {
        rollPercent < NORMAL_PERCENT -> MutationResult.Normal
        rollPercent < NORMAL_PERCENT + LIGHT_PERCENT -> {
            MutationResult.Light(PetAttribute.basicMutationAttributes.pick(attributeIndex))
        }
        else -> MutationResult.Rare(PetAttribute.rareMutationAttributes.pick(attributeIndex))
    }

    private fun List<PetAttribute>.pick(index: Int): PetAttribute {
        val safeIndex = index.floorMod(size)
        return this[safeIndex]
    }

    private fun Int.floorMod(modulus: Int): Int = ((this % modulus) + modulus) % modulus

    companion object {
        const val NORMAL_PERCENT = 88
        const val LIGHT_PERCENT = 10
    }
}
