package com.kevy.petelf.presentation.home

data class HomeUiState(
    val hasSave: Boolean = false,
    val buttonText: String = "开始",
    val petSummary: String = "获得你的第一只桌面伙伴",
)
