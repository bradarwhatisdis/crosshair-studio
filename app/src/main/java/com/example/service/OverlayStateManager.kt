package com.example.service

import com.example.data.model.CrosshairConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

object OverlayStateManager {
    private val _currentConfig = MutableStateFlow(CrosshairConfig())
    val currentConfig: StateFlow<CrosshairConfig> = _currentConfig

    private val _isServiceActive = MutableStateFlow(false)
    val isServiceActive: StateFlow<Boolean> = _isServiceActive

    private val _showStatsHud = MutableStateFlow(true)
    val showStatsHud: StateFlow<Boolean> = _showStatsHud

    fun setStatsHudVisible(visible: Boolean) {
        _showStatsHud.value = visible
    }

    fun updateConfig(config: CrosshairConfig) {
        _currentConfig.value = config
    }

    fun setServiceActive(active: Boolean) {
        _isServiceActive.value = active
    }

    // Direct modifications for high-performance sliders
    fun updateOffsetX(offset: Float) {
        _currentConfig.value = _currentConfig.value.copy(offsetX = offset)
    }

    fun updateOffsetY(offset: Float) {
        _currentConfig.value = _currentConfig.value.copy(offsetY = offset)
    }

    fun updateScale(scale: Float) {
        _currentConfig.value = _currentConfig.value.copy(scale = scale)
    }

    fun toggleLock() {
        val current = _currentConfig.value
        _currentConfig.value = current.copy(lockOverlay = !current.lockOverlay)
    }

    fun toggleIgnoreTouches() {
        val current = _currentConfig.value
        _currentConfig.value = current.copy(ignoreTouches = !current.ignoreTouches)
    }
}
