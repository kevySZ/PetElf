package com.kevy.petelf.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kevy.petelf.core.result.AppResult
import com.kevy.petelf.domain.usecase.ObserveHomeStateUseCase
import com.kevy.petelf.domain.usecase.StartNewGameUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(
    observeHomeStateUseCase: ObserveHomeStateUseCase,
    private val startNewGameUseCase: StartNewGameUseCase,
) : ViewModel() {
    val state: StateFlow<HomeUiState> = observeHomeStateUseCase.state
        .map { state ->
            HomeUiState(
                hasSave = state.hasSave,
                buttonText = if (state.hasSave) "继续游戏" else "开始",
                petSummary = state.displayPet?.let { "${it.displayName} Lv.${it.level} 正在等你" }
                    ?: "获得你的第一只桌面伙伴",
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    private val _events = MutableSharedFlow<HomeEvent>()
    val events = _events.asSharedFlow()

    fun onPrimaryClick() {
        viewModelScope.launch {
            if (!state.value.hasSave) {
                val result = startNewGameUseCase(System.currentTimeMillis())
                if (result is AppResult.Failure) {
                    _events.emit(HomeEvent.Message("开局失败"))
                    return@launch
                }
            }
            _events.emit(HomeEvent.OpenGame)
        }
    }
}

sealed interface HomeEvent {
    data object OpenGame : HomeEvent
    data class Message(val text: String) : HomeEvent
}
