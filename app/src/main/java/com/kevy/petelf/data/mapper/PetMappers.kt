package com.kevy.petelf.data.mapper

import com.kevy.petelf.data.local.entity.OwnedPetEntity
import com.kevy.petelf.data.local.entity.PetSpeciesEntity
import com.kevy.petelf.domain.model.JourneyState
import com.kevy.petelf.domain.model.MutationType
import com.kevy.petelf.domain.model.OwnedPet
import com.kevy.petelf.domain.model.PetAttribute
import com.kevy.petelf.domain.model.PetSpecies
import com.kevy.petelf.domain.model.PetStage

fun PetSpeciesEntity.toDomain(): PetSpecies = PetSpecies(
    speciesId = speciesId,
    speciesName = speciesName,
    sourceAnimal = sourceAnimal,
    juvenileFormName = juvenileFormName,
    subAdultFormName = subAdultFormName,
    adultFormName = adultFormName,
    rarity = rarity,
    defaultAttribute = PetAttribute.valueOf(defaultAttribute),
    baseHunger = baseHunger,
    baseForce = baseForce,
    baseMagic = baseMagic,
    baseFriendliness = baseFriendliness,
    discoveryWeight = discoveryWeight,
    captureDifficulty = captureDifficulty,
    bestiaryDescription = bestiaryDescription,
)

fun OwnedPetEntity.toDomain(): OwnedPet = OwnedPet(
    petId = petId,
    speciesId = speciesId,
    displayName = displayName,
    stage = PetStage.valueOf(stage),
    level = level,
    experience = experience,
    hunger = hunger,
    force = force,
    magic = magic,
    friendliness = friendliness,
    hiddenAttribute = PetAttribute.valueOf(hiddenAttribute),
    mutationType = MutationType.valueOf(mutationType),
    isDisplayPet = isDisplayPet,
    journeyState = JourneyState.valueOf(journeyState),
    obtainedFrom = obtainedFrom,
    obtainedAt = obtainedAt,
    updatedAt = updatedAt,
)

fun OwnedPet.toEntity(): OwnedPetEntity = OwnedPetEntity(
    petId = petId,
    speciesId = speciesId,
    displayName = displayName,
    stage = stage.name,
    level = level,
    experience = experience,
    hunger = hunger,
    force = force,
    magic = magic,
    friendliness = friendliness,
    hiddenAttribute = hiddenAttribute.name,
    mutationType = mutationType.name,
    isDisplayPet = isDisplayPet,
    journeyState = journeyState.name,
    obtainedFrom = obtainedFrom,
    obtainedAt = obtainedAt,
    updatedAt = updatedAt,
)
