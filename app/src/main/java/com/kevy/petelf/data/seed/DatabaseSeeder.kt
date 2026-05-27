package com.kevy.petelf.data.seed

import com.kevy.petelf.data.local.dao.ItemDefinitionDao
import com.kevy.petelf.data.local.dao.PetSpeciesDao

class DatabaseSeeder(
    private val petSpeciesDao: PetSpeciesDao,
    private val itemDefinitionDao: ItemDefinitionDao,
) {
    suspend fun seedIfNeeded() {
        if (petSpeciesDao.count() == 0) {
            petSpeciesDao.upsertAll(SeedData.species)
        }
        if (itemDefinitionDao.count() == 0) {
            itemDefinitionDao.upsertAll(SeedData.itemDefinitions)
        }
    }
}
