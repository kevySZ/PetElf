package com.kevy.petelf.core.error

sealed interface AppError {
    data object SaveNotFound : AppError
    data object PetNotFound : AppError
    data object InventoryItemNotFound : AppError
    data object InventoryItemNotUsable : AppError
    data object NotEnoughItem : AppError
    data object PetIsOnJourney : AppError
    data object JourneyNotReady : AppError
    data object PetLimitReached : AppError
    data object CannotReleaseDisplayPet : AppError
    data object DiscoveryExpired : AppError
    data object FloatingPermissionMissing : AppError
    data class DatabaseError(val message: String) : AppError
}
