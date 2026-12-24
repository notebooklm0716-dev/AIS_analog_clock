package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.ClockUiState
import com.example.model.DialStyle
import com.example.model.MovementType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.clockDataStore: DataStore<Preferences> by preferencesDataStore(name = "clock_prefs")

class ClockPreferencesRepository(private val context: Context) {

    private object Keys {
        val MOVEMENT_ID = stringPreferencesKey("movement_id")
        val DIAL_ID = stringPreferencesKey("dial_id")
        val LUME_ENABLED = booleanPreferencesKey("lume_enabled")
        val SHOW_DATE = booleanPreferencesKey("show_date")
        val SHOW_DIGITAL = booleanPreferencesKey("show_digital")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val OVERSHOOT = floatPreferencesKey("overshoot")
        val DAMPING = floatPreferencesKey("damping")
    }

    val preferencesFlow: Flow<ClockUiState> = context.clockDataStore.data.map { prefs ->
        val movement = MovementType.fromId(prefs[Keys.MOVEMENT_ID])
        ClockUiState(
            movementType = movement,
            dialStyle = DialStyle.fromId(prefs[Keys.DIAL_ID]),
            lumeEnabled = prefs[Keys.LUME_ENABLED] ?: false,
            showDateWindow = prefs[Keys.SHOW_DATE] ?: true,
            showDigitalReadout = prefs[Keys.SHOW_DIGITAL] ?: true,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: false,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: false,
            keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: true,
            overshootFactor = prefs[Keys.OVERSHOOT] ?: movement.defaultOvershoot,
            dampingFactor = prefs[Keys.DAMPING] ?: movement.defaultDamping,
        )
    }

    suspend fun saveMovement(movementType: MovementType) {
        context.clockDataStore.edit { prefs ->
            prefs[Keys.MOVEMENT_ID] = movementType.id
            prefs[Keys.OVERSHOOT] = movementType.defaultOvershoot
            prefs[Keys.DAMPING] = movementType.defaultDamping
        }
    }

    suspend fun saveDialStyle(dialStyle: DialStyle) {
        context.clockDataStore.edit { prefs ->
            prefs[Keys.DIAL_ID] = dialStyle.id
        }
    }

    suspend fun saveLume(enabled: Boolean) {
        context.clockDataStore.edit { prefs -> prefs[Keys.LUME_ENABLED] = enabled }
    }

    suspend fun saveShowDate(show: Boolean) {
        context.clockDataStore.edit { prefs -> prefs[Keys.SHOW_DATE] = show }
    }

    suspend fun saveShowDigital(show: Boolean) {
        context.clockDataStore.edit { prefs -> prefs[Keys.SHOW_DIGITAL] = show }
    }

    suspend fun saveSound(enabled: Boolean) {
        context.clockDataStore.edit { prefs -> prefs[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun saveHaptics(enabled: Boolean) {
        context.clockDataStore.edit { prefs -> prefs[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun saveKeepScreenOn(keepOn: Boolean) {
        context.clockDataStore.edit { prefs -> prefs[Keys.KEEP_SCREEN_ON] = keepOn }
    }

    suspend fun savePhysics(overshoot: Float, damping: Float) {
        context.clockDataStore.edit { prefs ->
            prefs[Keys.OVERSHOOT] = overshoot
            prefs[Keys.DAMPING] = damping
        }
    }
}
