package com.kevy.petelf.domain.model

enum class CaptureToolRank(val maxDurability: Int?) {
    BASIC(null),
    NORMAL(10),
    ADVANCED(5),
    RARE(3),
}
