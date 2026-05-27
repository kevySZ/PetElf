package com.kevy.petelf.domain.usecase

import com.kevy.petelf.domain.model.JourneyState
import com.kevy.petelf.domain.model.MutationType
import com.kevy.petelf.domain.model.OwnedPet
import com.kevy.petelf.domain.model.PetAttribute
import com.kevy.petelf.domain.model.PetStage

object TestPetFactory {
    fun defaultPet(now: Long = 0L): OwnedPet = OwnedPet(
        petId = "pet-default",
        speciesId = "P001",
        displayName = "绒耳团",
        stage = PetStage.JUVENILE,
        level = 1,
        experience = 0,
        hunger = 80,
        force = 5,
        magic = 4,
        friendliness = 50,
        hiddenAttribute = PetAttribute.NONE,
        mutationType = MutationType.NORMAL,
        isDisplayPet = true,
        journeyState = JourneyState.IDLE,
        obtainedFrom = "初始赠送",
        obtainedAt = now,
        updatedAt = now,
    )
}
