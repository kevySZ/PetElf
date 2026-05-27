package com.kevy.petelf.domain.rules

import com.kevy.petelf.domain.model.PetAttribute
import com.kevy.petelf.domain.model.MutationType

sealed interface MutationResult {
    val type: MutationType
    val attribute: PetAttribute

    data object Normal : MutationResult {
        override val type: MutationType = MutationType.NORMAL
        override val attribute: PetAttribute = PetAttribute.NONE
    }

    data class Light(override val attribute: PetAttribute) : MutationResult {
        override val type: MutationType = MutationType.LIGHT
    }

    data class Rare(override val attribute: PetAttribute) : MutationResult {
        override val type: MutationType = MutationType.RARE
    }
}
