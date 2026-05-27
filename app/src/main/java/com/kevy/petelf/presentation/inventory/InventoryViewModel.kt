package com.kevy.petelf.presentation.inventory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kevy.petelf.domain.model.InventoryItem
import com.kevy.petelf.domain.model.ItemDefinition
import com.kevy.petelf.domain.usecase.ObserveInventoryUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class InventoryUiState(
    val lines: List<String> = emptyList(),
)

class InventoryViewModel(
    observeInventoryUseCase: ObserveInventoryUseCase,
) : ViewModel() {
    val state: StateFlow<InventoryUiState> = observeInventoryUseCase()
        .map { items -> InventoryUiState(items.map { it.toLine() }) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), InventoryUiState())

    private fun Pair<InventoryItem, ItemDefinition>.toLine(): String {
        val (inventory, definition) = this
        val count = inventory.durability?.let { "耐久 $it" } ?: "数量 ${inventory.quantity}"
        return "${definition.name} · ${definition.category} · $count"
    }
}
