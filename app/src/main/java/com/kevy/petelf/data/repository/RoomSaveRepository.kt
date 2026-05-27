package com.kevy.petelf.data.repository

import com.kevy.petelf.core.result.AppResult
import com.kevy.petelf.data.local.dao.GameSaveDao
import com.kevy.petelf.data.local.entity.GameSaveEntity
import com.kevy.petelf.domain.repository.SaveRepository

class RoomSaveRepository(
    private val gameSaveDao: GameSaveDao,
) : SaveRepository {
    override fun observeHasSave() = gameSaveDao.observeExists()

    override suspend fun initializeSave(now: Long): AppResult<Unit> {
        gameSaveDao.upsert(GameSaveEntity(createdAt = now, updatedAt = now))
        return AppResult.Success(Unit)
    }
}
