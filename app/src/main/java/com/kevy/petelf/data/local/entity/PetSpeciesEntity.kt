package com.kevy.petelf.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pet_species")
data class PetSpeciesEntity(
    @PrimaryKey val speciesId: String,
    val speciesName: String,
    val sourceAnimal: String,
    val juvenileFormName: String,
    val subAdultFormName: String,
    val adultFormName: String,
    val rarity: Int,
    val defaultAttribute: String,
    val baseHunger: Int,
    val baseForce: Int,
    val baseMagic: Int,
    val baseFriendliness: Int,
    val discoveryWeight: Int,
    val captureDifficulty: Int,
    val bestiaryDescription: String,
)
