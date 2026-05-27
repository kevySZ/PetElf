package com.kevy.petelf.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.kevy.petelf.data.local.entity.GameSaveEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GameSaveDao {
    @Query("SELECT EXISTS(SELECT 1 FROM game_save WHERE saveId = :saveId)")
    fun observeExists(saveId: String = GameSaveEntity.DEFAULT_SAVE_ID): Flow<Boolean>

    @Query("SELECT EXISTS(SELECT 1 FROM game_save WHERE saveId = :saveId)")
    suspend fun exists(saveId: String = GameSaveEntity.DEFAULT_SAVE_ID): Boolean

    @Upsert
    suspend fun upsert(save: GameSaveEntity)
}
