package com.kevy.petelf.domain.rules

class DiscoveryEntranceRule(
    private val minIntervalMillis: Long = DEFAULT_MIN_INTERVAL_MILLIS,
    private val dailyLimit: Int = DEFAULT_DAILY_LIMIT,
    private val minHunger: Int = DEFAULT_MIN_HUNGER,
) {
    fun canOpen(
        hunger: Int,
        lastOpenedAt: Long?,
        now: Long,
        openedToday: Int,
    ): Boolean {
        if (hunger < minHunger) return false
        if (openedToday >= dailyLimit) return false
        if (lastOpenedAt == null) return true
        return now - lastOpenedAt >= minIntervalMillis
    }

    companion object {
        const val DEFAULT_MIN_INTERVAL_MILLIS = 2 * 60 * 60 * 1000L
        const val DEFAULT_DAILY_LIMIT = 3
        const val DEFAULT_MIN_HUNGER = 30
    }
}
