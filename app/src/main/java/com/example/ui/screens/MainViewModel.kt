package com.example.ui.screens

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.database.PresetEntity
import com.example.data.model.CrosshairConfig
import com.example.data.model.CrosshairLayer
import com.example.data.repository.PresetRepository
import com.example.service.CrosshairOverlayService
import com.example.service.OverlayStateManager
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = PresetRepository(db.presetDao())

    // All presets flow from DB
    val presets: StateFlow<List<PresetEntity>> = repository.allPresets
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Current app theme selection: "System", "Light", "Dark", "Amoled"
    private val _themeSelection = MutableStateFlow("Dark")
    val themeSelection: StateFlow<String> = _themeSelection

    // Search query & category filter
    val searchQuery = MutableStateFlow("")
    val selectedCategory = MutableStateFlow("All")

    // Filtered presets
    val filteredPresets: StateFlow<List<PresetEntity>> = combine(
        presets,
        searchQuery,
        selectedCategory
    ) { list, query, cat ->
        list.filter {
            val matchesQuery = it.name.contains(query, ignoreCase = true)
            val matchesCategory = cat == "All" || it.testCategory(cat)
            matchesQuery && matchesCategory
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Current overlay service status
    val isOverlayActive: StateFlow<Boolean> = OverlayStateManager.isServiceActive

    // Current active custom configuration being edited
    val activeConfig: StateFlow<CrosshairConfig> = OverlayStateManager.currentConfig

    // UI state for Toast/Logs notifications, onboarding states
    val uiNotification = MutableSharedFlow<String>()
    
    // Cloud sync simulation variables
    private val _cloudSyncing = MutableStateFlow(false)
    val cloudSyncing: StateFlow<Boolean> = _cloudSyncing

    private val _cloudSyncTime = MutableStateFlow<Long?>(null)
    val cloudSyncTime: StateFlow<Long?> = _cloudSyncTime

    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val configAdapter = moshi.adapter(CrosshairConfig::class.java)

    init {
        // Pre-populate with pre-built premium presets on launch
        viewModelScope.launch {
            repository.prepopulateIfEmpty()
        }
        
        // Load stored theme in settings
        val prefs = application.getSharedPreferences("crosshair_studio_prefs", Context.MODE_PRIVATE)
        _themeSelection.value = prefs.getString("theme", "Dark") ?: "Dark"
    }

    private fun PresetEntity.testCategory(cat: String): Boolean {
        return this.category.equals(cat, ignoreCase = true)
    }

    fun setTheme(theme: String) {
        _themeSelection.value = theme
        getApplication<Application>().getSharedPreferences("crosshair_studio_prefs", Context.MODE_PRIVATE)
            .edit()
            .putString("theme", theme)
            .apply()
    }

    // Overlay control managers
    fun startOverlay() {
        val context = getApplication<Application>()
        if (Settings.canDrawOverlays(context)) {
            val intent = Intent(context, CrosshairOverlayService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
            viewModelScope.launch {
                uiNotification.emit("Overlay Berhasil Dimulai!")
            }
        } else {
            viewModelScope.launch {
                uiNotification.emit("Izin Overlay Belum Diberikan!")
            }
        }
    }

    fun stopOverlay() {
        val context = getApplication<Application>()
        val intent = Intent(context, CrosshairOverlayService::class.java)
        context.stopService(intent)
        viewModelScope.launch {
            uiNotification.emit("Overlay Berhasil Dihentikan.")
        }
    }

    // Config manipulations
    fun selectPreset(config: CrosshairConfig) {
        OverlayStateManager.updateConfig(config)
        viewModelScope.launch {
            uiNotification.emit("Template '${config.name}' Dipasang!")
        }
    }

    fun saveCurrentPreset(name: String, category: String, isFavorite: Boolean = false) {
        viewModelScope.launch {
            val cleanConfig = activeConfig.value.copy(name = name)
            OverlayStateManager.updateConfig(cleanConfig)
            
            val newPreset = PresetEntity(
                name = name,
                category = category,
                isFavorite = isFavorite,
                isDefault = false,
                config = cleanConfig,
                lastModified = System.currentTimeMillis()
            )
            repository.insertPreset(newPreset)
            uiNotification.emit("Preset '$name' berhasil disimpan ke Library!")
        }
    }

    fun deletePreset(preset: PresetEntity) {
        viewModelScope.launch {
            repository.deletePreset(preset)
            uiNotification.emit("Preset '${preset.name}' berhasil dihapus.")
        }
    }

    fun toggleFavorite(preset: PresetEntity) {
        viewModelScope.launch {
            repository.toggleFavorite(preset.id, preset.isFavorite)
        }
    }

    fun duplicatePreset(preset: PresetEntity) {
        viewModelScope.launch {
            val duplicated = PresetEntity(
                name = "${preset.name} (Copy)",
                category = preset.category,
                isFavorite = preset.isFavorite,
                isDefault = false,
                config = preset.config.copy(name = "${preset.name} (Copy)"),
                lastModified = System.currentTimeMillis()
            )
            repository.insertPreset(duplicated)
            uiNotification.emit("Preset '${preset.name}' diduplikasi!")
        }
    }

    // Layers handling in active editing config
    fun addLayer() {
        val current = activeConfig.value
        val newLayers = current.layers.toMutableList()
        val count = newLayers.size + 1
        newLayers.add(
            CrosshairLayer(
                name = "Layer $count",
                shape = "Circle",
                width = 32f,
                height = 32f,
                thickness = 2.5f,
                primaryColor = "#FFFF3300" // Red-orange
            )
        )
        OverlayStateManager.updateConfig(current.copy(layers = newLayers))
    }

    fun removeLayer(index: Int) {
        val current = activeConfig.value
        if (current.layers.size <= 1) return // Keep at least 1 layer
        val newLayers = current.layers.toMutableList()
        newLayers.removeAt(index)
        OverlayStateManager.updateConfig(current.copy(layers = newLayers))
    }

    fun updateLayer(index: Int, updatedLayer: CrosshairLayer) {
        val current = activeConfig.value
        val newLayers = current.layers.toMutableList()
        if (index in newLayers.indices) {
            newLayers[index] = updatedLayer
            OverlayStateManager.updateConfig(current.copy(layers = newLayers))
        }
    }

    fun reorderLayers(fromIndex: Int, toIndex: Int) {
        val current = activeConfig.value
        val newLayers = current.layers.toMutableList()
        if (fromIndex in newLayers.indices && toIndex in newLayers.indices) {
            val moved = newLayers.removeAt(fromIndex)
            newLayers.add(toIndex, moved)
            OverlayStateManager.updateConfig(current.copy(layers = newLayers))
        }
    }

    fun updateGlobalParams(scale: Float, ignoreTouches: Boolean, lockOverlay: Boolean, offsetX: Float, offsetY: Float) {
        val current = activeConfig.value
        OverlayStateManager.updateConfig(
            current.copy(
                scale = scale,
                ignoreTouches = ignoreTouches,
                lockOverlay = lockOverlay,
                offsetX = offsetX,
                offsetY = offsetY
            )
        )
    }

    // Export/Import JSON presets
    fun exportPresetToJson(): String {
        return try {
            configAdapter.toJson(activeConfig.value)
        } catch (e: Exception) {
            ""
        }
    }

    fun importPresetFromJson(jsonStr: String): Boolean {
        return try {
            val loadedConfig = configAdapter.fromJson(jsonStr)
            if (loadedConfig != null) {
                OverlayStateManager.updateConfig(loadedConfig)
                viewModelScope.launch {
                    uiNotification.emit("Preset Berhasil Diimpor!")
                }
                true
            } else false
        } catch (e: Exception) {
            false
        }
    }

    // Cloud integration simulation for real-time user profiles syncing
    fun syncWithCloud() {
        viewModelScope.launch {
            _cloudSyncing.value = true
            // Simulate networking sync call and database transmission securely
            delay(1500)
            _cloudSyncTime.value = System.currentTimeMillis()
            _cloudSyncing.value = false
            uiNotification.emit("Profil & Kustomisasi berhasil disimpan di Cloud secara real-time!")
        }
    }
}

// Utility extension
private suspend fun delay(timeMs: Long) {
    withContext(Dispatchers.IO) {
        Thread.sleep(timeMs)
    }
}
