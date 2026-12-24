package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ClockPreferencesRepository
import com.example.model.ClockUiState
import com.example.model.DialStyle
import com.example.model.MovementType
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar

class ClockViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ClockPreferencesRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(ClockUiState())
    val uiState: StateFlow<ClockUiState> = _uiState.asStateFlow()

    private var previewJob: Job? = null

    init {
        viewModelScope.launch {
            repository.preferencesFlow.collect { stored ->
                _uiState.update { current ->
                    stored.copy(
                        isImmersive = current.isImmersive,
                        previewOffsetSeconds = current.previewOffsetSeconds,
                        isPreviewActive = current.isPreviewActive,
                    )
                }
            }
        }
    }

    fun selectMovement(movementType: MovementType) {
        _uiState.update {
            it.copy(
                movementType = movementType,
                overshootFactor = movementType.defaultOvershoot,
                dampingFactor = movementType.defaultDamping,
            )
        }
        viewModelScope.launch { repository.saveMovement(movementType) }
    }

    fun selectDialStyle(dialStyle: DialStyle) {
        _uiState.update { it.copy(dialStyle = dialStyle) }
        viewModelScope.launch { repository.saveDialStyle(dialStyle) }
    }

    fun toggleLume() {
        val next = !_uiState.value.lumeEnabled
        _uiState.update { it.copy(lumeEnabled = next) }
        viewModelScope.launch { repository.saveLume(next) }
    }

    fun toggleDateWindow() {
        val next = !_uiState.value.showDateWindow
        _uiState.update { it.copy(showDateWindow = next) }
        viewModelScope.launch { repository.saveShowDate(next) }
    }

    fun toggleDigitalReadout() {
        val next = !_uiState.value.showDigitalReadout
        _uiState.update { it.copy(showDigitalReadout = next) }
        viewModelScope.launch { repository.saveShowDigital(next) }
    }

    fun toggleSound() {
        val next = !_uiState.value.soundEnabled
        _uiState.update { it.copy(soundEnabled = next) }
        viewModelScope.launch { repository.saveSound(next) }
    }

    fun toggleHaptics() {
        val next = !_uiState.value.hapticsEnabled
        _uiState.update { it.copy(hapticsEnabled = next) }
        viewModelScope.launch { repository.saveHaptics(next) }
    }

    fun toggleKeepScreenOn() {
        val next = !_uiState.value.keepScreenOn
        _uiState.update { it.copy(keepScreenOn = next) }
        viewModelScope.launch { repository.saveKeepScreenOn(next) }
    }

    fun updateOvershoot(value: Float) {
        val clamped = value.coerceIn(0f, 1f)
        _uiState.update { it.copy(overshootFactor = clamped) }
        viewModelScope.launch {
            repository.savePhysics(clamped, _uiState.value.dampingFactor)
        }
    }

    fun updateDamping(value: Float) {
        val clamped = value.coerceIn(0.22f, 1f)
        _uiState.update { it.copy(dampingFactor = clamped) }
        viewModelScope.launch {
            repository.savePhysics(_uiState.value.overshootFactor, clamped)
        }
    }

    fun resetPhysics() {
        val m = _uiState.value.movementType
        _uiState.update {
            it.copy(
                overshootFactor = m.defaultOvershoot,
                dampingFactor = m.defaultDamping,
            )
        }
        viewModelScope.launch {
            repository.savePhysics(m.defaultOvershoot, m.defaultDamping)
        }
    }

    fun toggleImmersive() {
        _uiState.update { it.copy(isImmersive = !it.isImmersive) }
    }

    fun exitImmersive() {
        _uiState.update { it.copy(isImmersive = false) }
    }

    /**
     * Temporarily shifts display time so the second hand approaches :55s,
     * allowing users to immediately inspect the 12 o'clock Swiss Railway stop-to-go pause
     * and crisp minute hand jump without waiting up to a minute.
     */
    fun triggerTopOfMinutePreview() {
        previewJob?.cancel()
        val cal = Calendar.getInstance()
        val curSec = cal.get(Calendar.SECOND) + cal.get(Calendar.MILLISECOND) / 1000f
        val targetSec = 55.2f
        var offset = targetSec - curSec
        if (offset < 0f) offset += 60f

        _uiState.update {
            it.copy(previewOffsetSeconds = offset, isPreviewActive = true)
        }
        previewJob = viewModelScope.launch {
            delay(7500L)
            _uiState.update {
                it.copy(previewOffsetSeconds = 0f, isPreviewActive = false)
            }
        }
    }

    fun clearPreview() {
        previewJob?.cancel()
        _uiState.update { it.copy(previewOffsetSeconds = 0f, isPreviewActive = false) }
    }
}
