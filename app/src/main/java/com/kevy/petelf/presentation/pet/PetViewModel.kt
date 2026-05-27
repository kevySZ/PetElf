package com.kevy.petelf.presentation.pet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kevy.petelf.core.result.AppResult
import com.kevy.petelf.data.seed.SeedData
import com.kevy.petelf.domain.model.JourneyState
import com.kevy.petelf.domain.model.OwnedPet
import com.kevy.petelf.domain.usecase.CompleteJourneyUseCase
import com.kevy.petelf.domain.usecase.FeedPetUseCase
import com.kevy.petelf.domain.usecase.InteractWithPetUseCase
import com.kevy.petelf.domain.usecase.ObserveDisplayJourneyUseCase
import com.kevy.petelf.domain.usecase.ObserveDisplayPetUseCase
import com.kevy.petelf.domain.usecase.OpenDiscoveryUseCase
import com.kevy.petelf.domain.usecase.StartJourneyUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PetUiState(
    val name: String = "还没有伙伴",
    val stats: String = "",
    val status: String = "正在等你",
    val hasPet: Boolean = false,
    val journeyButtonText: String = "闯江湖",
    val journeyEnabled: Boolean = false,
)

class PetViewModel(
    observeDisplayPetUseCase: ObserveDisplayPetUseCase,
    observeDisplayJourneyUseCase: ObserveDisplayJourneyUseCase,
    private val feedPetUseCase: FeedPetUseCase,
    private val interactWithPetUseCase: InteractWithPetUseCase,
    private val startJourneyUseCase: StartJourneyUseCase,
    private val completeJourneyUseCase: CompleteJourneyUseCase,
    private val openDiscoveryUseCase: OpenDiscoveryUseCase,
) : ViewModel() {
    val state: StateFlow<PetUiState> = combine(
        observeDisplayPetUseCase(),
        observeDisplayJourneyUseCase(),
    ) { pet, journey ->
        pet?.toUiState(
            canCompleteJourney = journey?.state == JourneyState.OUT &&
                System.currentTimeMillis() >= journey.expectedReturnAt,
            journeyRemainingMillis = journey?.let { it.expectedReturnAt - System.currentTimeMillis() },
        ) ?: PetUiState()
    }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PetUiState())

    private val _events = MutableSharedFlow<String>()
    val events = _events.asSharedFlow()

    private val _navigation = MutableSharedFlow<PetNavigation>()
    val navigation = _navigation.asSharedFlow()

    fun feed() {
        viewModelScope.launch {
            feedPetUseCase(SeedData.BASIC_FOOD_ITEM_ID, System.currentTimeMillis())
        }
    }

    fun interact() {
        viewModelScope.launch {
            interactWithPetUseCase(System.currentTimeMillis())
        }
    }

    fun journey() {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val result = if (state.value.journeyButtonText != "闯江湖") {
                completeJourneyUseCase(now)
            } else {
                startJourneyUseCase(now)
            }
            val message = when (result) {
                is AppResult.Success -> when (val value = result.value) {
                    is com.kevy.petelf.domain.usecase.JourneyCompletion -> value.summary
                    else -> "已经出发"
                }
                is AppResult.Failure -> when (result.error) {
                    com.kevy.petelf.core.error.AppError.JourneyNotReady -> "还没到归来时间"
                    com.kevy.petelf.core.error.AppError.PetIsOnJourney -> "已经在江湖中"
                    else -> "暂时不能出发"
                }
            }
            _events.emit(message)
        }
    }

    fun discover() {
        viewModelScope.launch {
            when (openDiscoveryUseCase(System.currentTimeMillis())) {
                is AppResult.Success -> _navigation.emit(PetNavigation.OpenDiscovery)
                is AppResult.Failure -> _events.emit("现在没有发现入口")
            }
        }
    }

    private fun OwnedPet.toUiState(
        canCompleteJourney: Boolean,
        journeyRemainingMillis: Long?,
    ): PetUiState {
        val isOut = journeyState == JourneyState.OUT
        val remainingSeconds = journeyRemainingMillis?.coerceAtLeast(0L)?.div(1000L) ?: 0L
        return PetUiState(
        name = displayName,
        stats = "饥饿 $hunger/100 · 武力 $force · 法力 $magic · 经验 $experience · 等级 $level · 友好 $friendliness/100",
        status = when {
            isOut -> "出门啦，约 ${remainingSeconds}s 后归来"
            hunger < 30 -> "有点饿"
            friendliness > 70 -> "很亲近你"
            else -> "正在等你"
        },
        hasPet = true,
        journeyButtonText = when {
            canCompleteJourney -> "归来"
            isOut -> "外出中"
            else -> "闯江湖"
        },
        journeyEnabled = true,
    )
    }
}

sealed interface PetNavigation {
    data object OpenDiscovery : PetNavigation
}
