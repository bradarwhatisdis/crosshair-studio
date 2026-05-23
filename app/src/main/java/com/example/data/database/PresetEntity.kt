package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.CrosshairConfig

@Entity(tableName = "presets")
data class PresetEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val category: String = "Custom", // FPS, Sniper, Streamer, Neon, Anime, Competitive, Minimal, Military, Sci-Fi, Custom
    val isFavorite: Boolean = false,
    val isDefault: Boolean = false,
    val config: CrosshairConfig,
    val lastModified: Long = System.currentTimeMillis()
)
