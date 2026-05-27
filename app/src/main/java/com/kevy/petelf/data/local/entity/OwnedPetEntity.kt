package com.kevy.petelf.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "owned_pets")
data class OwnedPetEntity(
    @PrimaryKey val petId: String,
    val speciesId: String,
    val displayName: String,
    val stage: String,
    val level: Int,
    val experience: Int,
    val hunger: Int,
    val force: Int,
    val magic: Int,
    val friendliness: Int,
    val hiddenAttribute: String,
    val mutationType: String,
    val isDisplayPet: Boolean,
    val journeyState: String,
    val obtainedFrom: String,
    val obtainedAt: Long,
    val updatedAt: Long,
)
