package com.kevy.petelf.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_save")
data class GameSaveEntity(
    @PrimaryKey val saveId: String = DEFAULT_SAVE_ID,
    val createdAt: Long,
    val updatedAt: Long,
) {
    companion object {
        const val DEFAULT_SAVE_ID = "local"
    }
}
