package com.kevy.petelf.domain.repository

import kotlinx.coroutines.flow.Flow

data class FloatingPreference(
    val enabled: Boolean = false,
    val positionX: Int = 0,
    val positionY: Int = 0,
    val permissionGuideShown: Boolean = false,
)

interface FloatingPreferenceRepository {
    fun observeFloatingPreference(): Flow<FloatingPreference>
    suspend fun setFloatingEnabled(enabled: Boolean)
    suspend fun saveFloatingPosition(x: Int, y: Int)
    suspend fun markPermissionGuideShown()
}
