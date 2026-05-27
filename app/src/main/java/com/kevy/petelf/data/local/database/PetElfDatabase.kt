package com.kevy.petelf.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.kevy.petelf.data.local.dao.DiscoveryDao
import com.kevy.petelf.data.local.dao.GameSaveDao
import com.kevy.petelf.data.local.dao.InventoryDao
import com.kevy.petelf.data.local.dao.ItemDefinitionDao
import com.kevy.petelf.data.local.dao.JourneyDao
import com.kevy.petelf.data.local.dao.OwnedPetDao
import com.kevy.petelf.data.local.dao.PetSpeciesDao
import com.kevy.petelf.data.local.entity.DiscoveryEventEntity
import com.kevy.petelf.data.local.entity.GameSaveEntity
import com.kevy.petelf.data.local.entity.InventoryItemEntity
import com.kevy.petelf.data.local.entity.ItemDefinitionEntity
import com.kevy.petelf.data.local.entity.JourneyEntity
import com.kevy.petelf.data.local.entity.OwnedPetEntity
import com.kevy.petelf.data.local.entity.PetSpeciesEntity

@Database(
    entities = [
        PetSpeciesEntity::class,
        OwnedPetEntity::class,
        ItemDefinitionEntity::class,
        InventoryItemEntity::class,
        GameSaveEntity::class,
        JourneyEntity::class,
        DiscoveryEventEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class PetElfDatabase : RoomDatabase() {
    abstract fun petSpeciesDao(): PetSpeciesDao
    abstract fun ownedPetDao(): OwnedPetDao
    abstract fun itemDefinitionDao(): ItemDefinitionDao
    abstract fun inventoryDao(): InventoryDao
    abstract fun gameSaveDao(): GameSaveDao
    abstract fun journeyDao(): JourneyDao
    abstract fun discoveryDao(): DiscoveryDao
}
