package com.kevy.petelf.domain.usecase

import com.kevy.petelf.domain.repository.InventoryRepository

class ObserveInventoryUseCase(
    private val inventoryRepository: InventoryRepository,
) {
    operator fun invoke() = inventoryRepository.observeInventory()
}
