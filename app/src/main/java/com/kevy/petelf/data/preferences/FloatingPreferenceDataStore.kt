package com.kevy.petelf.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.kevy.petelf.domain.repository.FloatingPreference
import com.kevy.petelf.domain.repository.FloatingPreferenceRepository
import kotlinx.coroutines.flow.map

private val Context.floatingDataStore by preferencesDataStore(name = "floating_preferences")

class FloatingPreferenceDataStore(
    private val context: Context,
) : FloatingPreferenceRepository {
    override fun observeFloatingPreference() = context.floatingDataStore.data.map { preferences ->
        FloatingPreference(
            enabled = preferences[KEY_ENABLED] ?: false,
            positionX = preferences[KEY_POSITION_X] ?: 0,
            positionY = preferences[KEY_POSITION_Y] ?: 0,
            permissionGuideShown = preferences[KEY_PERMISSION_GUIDE_SHOWN] ?: false,
        )
    }

    override suspend fun setFloatingEnabled(enabled: Boolean) {
        context.floatingDataStore.edit { it[KEY_ENABLED] = enabled }
    }

    override suspend fun saveFloatingPosition(x: Int, y: Int) {
        context.floatingDataStore.edit {
            it[KEY_POSITION_X] = x
            it[KEY_POSITION_Y] = y
        }
    }

    override suspend fun markPermissionGuideShown() {
        context.floatingDataStore.edit { it[KEY_PERMISSION_GUIDE_SHOWN] = true }
    }

    private companion object {
        val KEY_ENABLED = booleanPreferencesKey("enabled")
        val KEY_POSITION_X = intPreferencesKey("position_x")
        val KEY_POSITION_Y = intPreferencesKey("position_y")
        val KEY_PERMISSION_GUIDE_SHOWN = booleanPreferencesKey("permission_guide_shown")
    }
}
