package com.kevy.petelf.app

import android.content.Context
import androidx.room.Room
import com.kevy.petelf.data.local.database.PetElfDatabase
import com.kevy.petelf.data.preferences.FloatingPreferenceDataStore
import com.kevy.petelf.data.repository.RoomDiscoveryRepository
import com.kevy.petelf.data.repository.RoomInventoryRepository
import com.kevy.petelf.data.repository.RoomJourneyRepository
import com.kevy.petelf.data.repository.RoomPetRepository
import com.kevy.petelf.data.repository.RoomSaveRepository
import com.kevy.petelf.data.seed.DatabaseSeeder
import com.kevy.petelf.domain.usecase.FeedPetUseCase
import com.kevy.petelf.domain.usecase.InteractWithPetUseCase
import com.kevy.petelf.domain.usecase.CompleteJourneyUseCase
import com.kevy.petelf.domain.usecase.AttemptCaptureUseCase
import com.kevy.petelf.domain.usecase.ObserveDiscoveryUseCase
import com.kevy.petelf.domain.usecase.ObserveDisplayJourneyUseCase
import com.kevy.petelf.domain.usecase.ObserveDisplayPetUseCase
import com.kevy.petelf.domain.usecase.ObserveHomeStateUseCase
import com.kevy.petelf.domain.usecase.ObserveInventoryUseCase
import com.kevy.petelf.domain.usecase.ObserveOwnedPetsUseCase
import com.kevy.petelf.domain.usecase.ReleasePetUseCase
import com.kevy.petelf.domain.usecase.SetDisplayPetUseCase
import com.kevy.petelf.domain.usecase.StartNewGameUseCase
import com.kevy.petelf.domain.usecase.StartJourneyUseCase
import com.kevy.petelf.domain.usecase.OpenDiscoveryUseCase

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val database: PetElfDatabase = Room.databaseBuilder(
        appContext,
        PetElfDatabase::class.java,
        "petelf.db",
    ).build()

    private val saveRepository = RoomSaveRepository(database.gameSaveDao())
    private val petRepository = RoomPetRepository(database.petSpeciesDao(), database.ownedPetDao())
    private val inventoryRepository = RoomInventoryRepository(
        database.itemDefinitionDao(),
        database.inventoryDao(),
    )
    private val journeyRepository = RoomJourneyRepository(database.journeyDao())
    private val discoveryRepository = RoomDiscoveryRepository(database.discoveryDao())
    val floatingPreferenceRepository = FloatingPreferenceDataStore(appContext)

    val databaseSeeder = DatabaseSeeder(database.petSpeciesDao(), database.itemDefinitionDao())

    val observeHomeStateUseCase = ObserveHomeStateUseCase(saveRepository, petRepository)
    val startNewGameUseCase = StartNewGameUseCase(
        saveRepository = saveRepository,
        petRepository = petRepository,
        inventoryRepository = inventoryRepository,
    )
    val observeDisplayPetUseCase = ObserveDisplayPetUseCase(petRepository)
    val observeInventoryUseCase = ObserveInventoryUseCase(inventoryRepository)
    val observeOwnedPetsUseCase = ObserveOwnedPetsUseCase(petRepository)
    val feedPetUseCase = FeedPetUseCase(petRepository, inventoryRepository)
    val interactWithPetUseCase = InteractWithPetUseCase(petRepository)
    val setDisplayPetUseCase = SetDisplayPetUseCase(petRepository)
    val releasePetUseCase = ReleasePetUseCase(petRepository)
    val observeDisplayJourneyUseCase = ObserveDisplayJourneyUseCase(petRepository, journeyRepository)
    val startJourneyUseCase = StartJourneyUseCase(petRepository, journeyRepository)
    val completeJourneyUseCase = CompleteJourneyUseCase(
        petRepository = petRepository,
        journeyRepository = journeyRepository,
        inventoryRepository = inventoryRepository,
    )
    val observeDiscoveryUseCase = ObserveDiscoveryUseCase(discoveryRepository)
    val openDiscoveryUseCase = OpenDiscoveryUseCase(petRepository, discoveryRepository)
    val attemptCaptureUseCase = AttemptCaptureUseCase(
        discoveryRepository = discoveryRepository,
        inventoryRepository = inventoryRepository,
        petRepository = petRepository,
    )
}
