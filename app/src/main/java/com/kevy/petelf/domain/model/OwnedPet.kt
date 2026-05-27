package com.kevy.petelf.domain.model

data class OwnedPet(
    val petId: String,
    val speciesId: String,
    val displayName: String,
    val stage: PetStage,
    val level: Int,
    val experience: Int,
    val hunger: Int,
    val force: Int,
    val magic: Int,
    val friendliness: Int,
    val hiddenAttribute: PetAttribute,
    val mutationType: MutationType,
    val isDisplayPet: Boolean,
    val journeyState: JourneyState,
    val obtainedFrom: String,
    val obtainedAt: Long,
    val updatedAt: Long,
)
