package com.kevy.petelf.presentation.discovery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kevy.petelf.core.result.AppResult
import com.kevy.petelf.data.seed.SeedData
import com.kevy.petelf.domain.usecase.AttemptCaptureUseCase
import com.kevy.petelf.domain.usecase.ObserveDiscoveryUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DiscoveryUiState(
    val title: String = "附近有动静",
    val description: String = "选择捕捉工具试试看，也可能发现别的东西。",
    val active: Boolean = false,
)

class DiscoveryViewModel(
    observeDiscoveryUseCase: ObserveDiscoveryUseCase,
    private val attemptCaptureUseCase: AttemptCaptureUseCase,
) : ViewModel() {
    val state: StateFlow<DiscoveryUiState> = observeDiscoveryUseCase()
        .map { event ->
            DiscoveryUiState(active = event != null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DiscoveryUiState())

    private val _events = MutableSharedFlow<String>()
    val events = _events.asSharedFlow()

    fun captureWithBasicTool() {
        viewModelScope.launch {
            val result = attemptCaptureUseCase(SeedData.BASIC_CAPTURE_ITEM_ID, System.currentTimeMillis())
            _events.emit(
                when (result) {
                    is AppResult.Success -> result.value.summary
                    is AppResult.Failure -> "捕捉失败，事件可能已经结束"
                },
            )
        }
    }
}
