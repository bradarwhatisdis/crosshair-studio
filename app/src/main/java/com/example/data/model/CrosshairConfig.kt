package com.example.data.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class CrosshairLayer(
    val id: String = java.util.UUID.randomUUID().toString(),
    val name: String = "Layer 1",
    val enabled: Boolean = true,
    val locked: Boolean = false,
    val shape: String = "Plus", // Dot, Circle, Plus, Cross, T-Shape, Chevron, Diamond, Square, Triangle, Sniper, Tactical, Minimal
    val width: Float = 40f,
    val height: Float = 40f,
    val gap: Float = 8f,
    val thickness: Float = 4f,
    val radius: Float = 10f,
    val scaleX: Float = 1f,
    val scaleY: Float = 1f,
    
    // Colors
    val colorType: String = "Solid", // Solid, Gradient, Rainbow
    val primaryColor: String = "#FF00FF00", // Green
    val secondaryColor: String = "#FFFF0000", // Red
    val opacity: Float = 1.0f,
    
    // Effects
    val glowEnabled: Boolean = false,
    val glowRadius: Float = 8f,
    val glowColor: String = "#3300FF00",
    val outlineEnabled: Boolean = true,
    val outlineThickness: Float = 1f,
    val outlineColor: String = "#FF000000", // Black border
    val rotation: Float = 0f,
    
    // Motion / Dynamics
    val pulseEffect: String = "None", // None, Breathing, Pulse
    val animationSpeedFactor: Float = 1.0f
)

@JsonClass(generateAdapter = true)
data class CrosshairConfig(
    val id: String = "default",
    val name: String = "Default Crosshair",
    val layers: List<CrosshairLayer> = listOf(CrosshairLayer()),
    
    // Overlay global settings
    val showFloatingBall: Boolean = true,
    val lockOverlay: Boolean = false,
    val ignoreTouches: Boolean = true,
    val offsetX: Float = 0f,
    val offsetY: Float = 0f,
    val scale: Float = 1.0f,
    
    // Advanced rendering
    val frameRate: Int = 90,
    val performanceMode: Boolean = true,
    val animationSpeed: Float = 1.0f,
    
    // Dynamic behavior states (evaluated at runtime)
    val dynamicStateEnabled: Boolean = false,
    val dynamicMovementExpansion: Boolean = false,
    val dynamicExpansionAmount: Float = 0f,
    val rotationSpeed: Float = 0f
)
