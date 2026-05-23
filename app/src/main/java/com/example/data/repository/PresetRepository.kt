package com.example.data.repository

import com.example.data.database.PresetDao
import com.example.data.database.PresetEntity
import com.example.data.model.CrosshairConfig
import com.example.data.model.CrosshairLayer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class PresetRepository(private val presetDao: PresetDao) {
    val allPresets: Flow<List<PresetEntity>> = presetDao.getAllPresetsFlow()

    suspend fun getPresetById(id: Int): PresetEntity? = presetDao.getPresetById(id)

    suspend fun insertPreset(preset: PresetEntity): Long = presetDao.insertPreset(preset)

    suspend fun updatePreset(preset: PresetEntity) = presetDao.updatePreset(preset)

    suspend fun deletePreset(preset: PresetEntity) = presetDao.deletePreset(preset)

    suspend fun deletePresetById(id: Int) = presetDao.deletePresetById(id)

    suspend fun toggleFavorite(id: Int, currentFav: Boolean) = presetDao.updateFavoriteStatus(id, !currentFav)

    suspend fun prepopulateIfEmpty() {
        val existing = allPresets.first()
        if (existing.isEmpty()) {
            val defaults = createDefaultPresets()
            presetDao.insertAll(defaults)
        }
    }

    private fun createDefaultPresets(): List<PresetEntity> {
        return listOf(
            PresetEntity(
                name = "FPS Pro",
                category = "FPS",
                isDefault = true,
                isFavorite = true,
                config = CrosshairConfig(
                    id = "fps_pro",
                    name = "FPS Pro",
                    layers = listOf(
                        CrosshairLayer(
                            name = "Core Cross",
                            shape = "Plus",
                            width = 28f,
                            height = 28f,
                            gap = 6f,
                            thickness = 3f,
                            primaryColor = "#FF00FF00", // Bright Green
                            outlineEnabled = true,
                            outlineThickness = 1f,
                            outlineColor = "#FF000000"
                        )
                    )
                )
            ),
            PresetEntity(
                name = "Sniper Elite",
                category = "Sniper",
                isDefault = true,
                isFavorite = false,
                config = CrosshairConfig(
                    id = "sniper_elite",
                    name = "Sniper Elite",
                    layers = listOf(
                        CrosshairLayer(
                            name = "Outer Ring",
                            shape = "Circle",
                            width = 60f,
                            height = 60f,
                            gap = 0f,
                            thickness = 2f,
                            primaryColor = "#FFFF3300", // Amber Orange-Red
                            secondaryColor = "#FFFF3300",
                            outlineEnabled = true,
                            outlineThickness = 1f,
                            outlineColor = "#FF000000"
                        ),
                        CrosshairLayer(
                            name = "Inner Target",
                            shape = "Plus",
                            width = 20f,
                            height = 20f,
                            gap = 2f,
                            thickness = 2f,
                            primaryColor = "#FFFF3300",
                            outlineEnabled = false
                        ),
                        CrosshairLayer(
                            name = "Center Dot",
                            shape = "Dot",
                            width = 6f,
                            height = 6f,
                            gap = 0f,
                            thickness = 4f,
                            primaryColor = "#FFFF3300",
                            outlineEnabled = true,
                            outlineColor = "#FF000000"
                        )
                    )
                )
            ),
            PresetEntity(
                name = "Minimal Dot",
                category = "Minimal",
                isDefault = true,
                isFavorite = true,
                config = CrosshairConfig(
                    id = "minimal_dot",
                    name = "Minimal Dot",
                    layers = listOf(
                        CrosshairLayer(
                            name = "Pro Dot",
                            shape = "Dot",
                            width = 6f,
                            height = 6f,
                            gap = 0f,
                            thickness = 5f,
                            primaryColor = "#FF00FFFF", // Cyan
                            outlineEnabled = true,
                            outlineThickness = 1.5f,
                            outlineColor = "#FF000000"
                        )
                    )
                )
            ),
            PresetEntity(
                name = "Neon Bloom",
                category = "Neon",
                isDefault = true,
                isFavorite = false,
                config = CrosshairConfig(
                    id = "neon_bloom",
                    name = "Neon Bloom",
                    layers = listOf(
                        CrosshairLayer(
                            name = "Pink Glow",
                            shape = "Circle",
                            width = 44f,
                            height = 44f,
                            gap = 0f,
                            thickness = 4f,
                            colorType = "Gradient",
                            primaryColor = "#FFFF00FF", // Hot Pink
                            secondaryColor = "#FF00FFFF", // Neon Cyan
                            opacity = 0.9f,
                            glowEnabled = true,
                            glowRadius = 12f,
                            glowColor = "#55FF00FF",
                            outlineEnabled = false
                        ),
                        CrosshairLayer(
                            name = "White Core",
                            shape = "Dot",
                            width = 5f,
                            height = 5f,
                            gap = 0f,
                            primaryColor = "#FFFFFFFF",
                            outlineEnabled = true,
                            outlineColor = "#FF000000"
                        )
                    )
                )
            ),
            PresetEntity(
                name = "Tactical Grid",
                category = "Tactical",
                isDefault = true,
                isFavorite = false,
                config = CrosshairConfig(
                    id = "tactical_grid",
                    name = "Tactical Grid",
                    layers = listOf(
                        CrosshairLayer(
                            name = "Hollow Diamond",
                            shape = "Diamond",
                            width = 30f,
                            height = 30f,
                            gap = 0f,
                            thickness = 2f,
                            primaryColor = "#FF00FFCC", // Mint
                            outlineEnabled = true,
                            outlineColor = "#FF000000"
                        ),
                        CrosshairLayer(
                            name = "Horizontal T",
                            shape = "T-Shape",
                            width = 32f,
                            height = 32f,
                            gap = 5f,
                            thickness = 2f,
                            primaryColor = "#FF00FFCC",
                            outlineEnabled = true
                        )
                    )
                )
            ),
            PresetEntity(
                name = "Esports Competitor",
                category = "Competitive",
                isDefault = true,
                isFavorite = true,
                config = CrosshairConfig(
                    id = "esports_competitor",
                    name = "Esports Competitor",
                    layers = listOf(
                        CrosshairLayer(
                            name = "Yellow Cross",
                            shape = "Plus",
                            width = 24f,
                            height = 24f,
                            gap = 4f,
                            thickness = 3f,
                            primaryColor = "#FFFFFF00", // Yellow
                            outlineEnabled = true,
                            outlineColor = "#FF000000"
                        )
                    )
                )
            ),
            PresetEntity(
                name = "Military Chevron",
                category = "Military",
                isDefault = true,
                isFavorite = false,
                config = CrosshairConfig(
                    id = "military_chevron",
                    name = "Military Chevron",
                    layers = listOf(
                        CrosshairLayer(
                            name = "Inverted V",
                            shape = "Chevron",
                            width = 20f,
                            height = 20f,
                            thickness = 4f,
                            primaryColor = "#FF4CAF50", // Green Olive
                            outlineEnabled = true,
                            outlineColor = "#FF1B5E20"
                        ),
                        CrosshairLayer(
                            name = "Indicator Dot",
                            shape = "Dot",
                            width = 4f,
                            height = 4f,
                            primaryColor = "#FFFF0000" // Red core dot
                        )
                    )
                )
            ),
            PresetEntity(
                name = "Retro Arcade",
                category = "Custom",
                isDefault = true,
                isFavorite = false,
                config = CrosshairConfig(
                    id = "retro_arcade",
                    name = "Retro Arcade",
                    layers = listOf(
                        CrosshairLayer(
                            name = "Thick Box",
                            shape = "Square",
                            width = 24f,
                            height = 24f,
                            thickness = 4f,
                            primaryColor = "#FFFF6600", // Neon Orange
                            outlineEnabled = true
                        )
                    )
                )
            ),
            PresetEntity(
                name = "Streamer Dual",
                category = "Streamer",
                isDefault = true,
                isFavorite = true,
                config = CrosshairConfig(
                    id = "streamer_dual",
                    name = "Streamer Dual",
                    layers = listOf(
                        CrosshairLayer(
                            name = "Blue Layer",
                            shape = "Plus",
                            width = 30f,
                            height = 30f,
                            gap = 8f,
                            thickness = 4f,
                            colorType = "Gradient",
                            primaryColor = "#FF00CCFF",
                            secondaryColor = "#FF9900FF",
                            glowEnabled = true,
                            glowRadius = 10f,
                            glowColor = "#4400CCFF",
                            outlineEnabled = true
                        )
                    )
                )
            ),
            PresetEntity(
                name = "Apex Precision",
                category = "Competitive",
                isDefault = true,
                isFavorite = false,
                config = CrosshairConfig(
                    id = "apex_precision",
                    name = "Apex Precision",
                    layers = listOf(
                        CrosshairLayer(
                            name = "Inner Cross",
                            shape = "Plus",
                            width = 16f,
                            height = 16f,
                            gap = 3f,
                            thickness = 2f,
                            primaryColor = "#FFFF0055", // Magenta
                            outlineEnabled = true
                        ),
                        CrosshairLayer(
                            name = "Outer Bracket",
                            shape = "Circle",
                            width = 36f,
                            height = 36f,
                            thickness = 1.5f,
                            primaryColor = "#FFFFFFFF",
                            opacity = 0.6f
                        )
                    )
                )
            )
        )
    }
}
