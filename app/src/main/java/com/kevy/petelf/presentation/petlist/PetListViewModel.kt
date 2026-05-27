package com.kevy.petelf.presentation.petlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kevy.petelf.domain.model.OwnedPet
import com.kevy.petelf.domain.usecase.ObserveOwnedPetsUseCase
import com.kevy.petelf.domain.usecase.ReleasePetUseCase
import com.kevy.petelf.domain.usecase.SetDisplayPetUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PetListUiState(
    val lines: List<String> = emptyList(),
)

class PetListViewModel(
    observeOwnedPetsUseCase: ObserveOwnedPetsUseCase,
    private val setDisplayPetUseCase: SetDisplayPetUseCase,
    private val releasePetUseCase: ReleasePetUseCase,
) : ViewModel() {
    private val pets = observeOwnedPetsUseCase()

    val state: StateFlow<PetListUiState> = observeOwnedPetsUseCase()
        .map { pets -> PetListUiState(pets.map { it.toLine() }) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PetListUiState())

    private val _events = MutableSharedFlow<String>()
    val events = _events.asSharedFlow()

    fun setDisplayPet(petId: String) {
        viewModelScope.launch { setDisplayPetUseCase(petId) }
    }

    fun releaseFirstNonDisplayPet() {
        viewModelScope.launch {
            val target = pets.valueOrNull().firstOrNull { !it.isDisplayPet }
            if (target == null) {
                _events.emit("没有可放生的非展示伙伴")
            } else {
                releasePetUseCase(target.petId)
                _events.emit("${target.displayName} 已放生")
            }
        }
    }

    private suspend fun kotlinx.coroutines.flow.Flow<List<OwnedPet>>.valueOrNull(): List<OwnedPet> {
        return kotlinx.coroutines.withTimeoutOrNull(1_000L) {
            first()
        } ?: emptyList()
    }

    private fun OwnedPet.toLine(): String {
        val mark = if (isDisplayPet) "当前展示" else "可展示"
        return "$displayName · Lv.$level · $stage · $mark"
    }
}
