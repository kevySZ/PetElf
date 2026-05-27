package com.kevy.petelf.domain.repository

import com.kevy.petelf.core.result.AppResult
import kotlinx.coroutines.flow.Flow

interface SaveRepository {
    fun observeHasSave(): Flow<Boolean>
    suspend fun initializeSave(now: Long): AppResult<Unit>
}
