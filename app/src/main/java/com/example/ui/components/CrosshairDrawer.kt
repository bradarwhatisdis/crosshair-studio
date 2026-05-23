package com.example.ui.components

import android.graphics.Color.parseColor
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.data.model.CrosshairConfig
import com.example.data.model.CrosshairLayer
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CrosshairDrawer(
    config: CrosshairConfig,
    modifier: Modifier = Modifier,
    isMovementExpanding: Boolean = false // e.g. expanded dynamically when driving/walking
) {
    // Continuous animation ticks for dynamic effects (Breathing, Rotation, RainBow cycle)
    val infiniteTransition = rememberInfiniteTransition(label = "CrosshairDynamics")
    
    // Wave animation for Breathing/Pulse styles
    val pulseWave by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "PulseDynamics"
    )

    // Rotation multiplier
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "RotationDynamics"
    )

    // Rainbow color cycle state
    val colorCycleIndex by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "RainbowCycle"
    )

    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            
            // Apply global configurations
            val globalScale = config.scale
            
            config.layers.forEach { layer ->
                if (layer.enabled) {
                    // Compose the brush model
                    val mainColor = parseHexColor(layer.primaryColor)
                    val auxColor = parseHexColor(layer.secondaryColor)
                    
                    val brush = when (layer.colorType) {
                        "Gradient" -> Brush.linearGradient(
                            colors = listOf(mainColor, auxColor),
                            start = Offset(center.x - layer.width, center.y - layer.height),
                            end = Offset(center.x + layer.width, center.y + layer.height)
                        )
                        "Rainbow" -> {
                            val hsvColor = Color.hsv(colorCycleIndex, 0.9f, 0.95f)
                            SolidColor(hsvColor)
                        }
                        else -> SolidColor(mainColor)
                    }

                    // Dynamically calculate final layout sizes (adjusting for motion, breathing, pulsing etc.)
                    var scaleMultiplier = globalScale
                    if (layer.pulseEffect == "Breathing") {
                        scaleMultiplier *= pulseWave
                    } else if (layer.pulseEffect == "Pulse") {
                        scaleMultiplier *= (pulseWave * 1.05f)
                    }

                    val dynamicExpansion = if (isMovementExpanding || config.dynamicStateEnabled) {
                        // Expand when walking/recoil simulated
                        20f + config.dynamicExpansionAmount
                    } else {
                        0f
                    }

                    val finalWidth = layer.width * layer.scaleX * scaleMultiplier
                    val finalHeight = layer.height * layer.scaleY * scaleMultiplier
                    val finalGap = (layer.gap + dynamicExpansion) * scaleMultiplier
                    val finalThickness = layer.thickness * scaleMultiplier
                    val finalRadius = layer.radius * scaleMultiplier

                    // Rotate the coordinate space per layer for creative gaming visual setups
                    val activeRotation = layer.rotation + (if (config.rotationSpeed > 0f) {
                        rotationAngle * (config.rotationSpeed / 10f)
                    } else 0f)

                    rotate(degrees = activeRotation, pivot = center) {
                        // 1. Render Glow effects (bloom) if configured
                        if (layer.glowEnabled) {
                            val glowColorParsed = parseHexColor(layer.glowColor).copy(alpha = 0.12f)
                            for (i in 1..4) {
                                val glowSpread = layer.glowRadius * (i / 4.0f) * scaleMultiplier
                                drawLayerShape(
                                    shape = layer.shape,
                                    center = center,
                                    width = finalWidth + glowSpread,
                                    height = finalHeight + glowSpread,
                                    gap = finalGap,
                                    thickness = finalThickness + (glowSpread * 0.5f),
                                    radius = finalRadius + (glowSpread * 0.3f),
                                    brush = SolidColor(glowColorParsed),
                                    outlineEnabled = false,
                                    outlineThickness = 0f,
                                    outlineColor = Color.Transparent
                                )
                            }
                        }

                        // 2. Render Core Crosshair geometry & outline
                        drawLayerShape(
                            shape = layer.shape,
                            center = center,
                            width = finalWidth,
                            height = finalHeight,
                            gap = finalGap,
                            thickness = finalThickness,
                            radius = finalRadius,
                            brush = brush,
                            outlineEnabled = layer.outlineEnabled,
                            outlineThickness = layer.outlineThickness * scaleMultiplier,
                            outlineColor = parseHexColor(layer.outlineColor)
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawLayerShape(
    shape: String,
    center: Offset,
    width: Float,
    height: Float,
    gap: Float,
    thickness: Float,
    radius: Float,
    brush: Brush,
    outlineEnabled: Boolean,
    outlineThickness: Float,
    outlineColor: Color
) {
    when (shape) {
        "Dot" -> {
            val r = (thickness * 1.51f).coerceAtLeast(3f)
            if (outlineEnabled) {
                drawCircle(color = outlineColor, radius = r + outlineThickness, center = center)
            }
            drawCircle(brush = brush, radius = r, center = center)
        }
        
        "Circle" -> {
            if (outlineEnabled) {
                drawCircle(
                    color = outlineColor,
                    radius = radius,
                    style = Stroke(width = thickness + (outlineThickness * 2f))
                )
            }
            drawCircle(
                brush = brush,
                radius = radius,
                style = Stroke(width = thickness)
            )
        }

        "Hollow Circle" -> {
            // Circle with outer and inner border
            if (outlineEnabled) {
                drawCircle(
                    color = outlineColor,
                    radius = radius + (thickness / 2f) + outlineThickness,
                    style = Stroke(width = outlineThickness)
                )
                drawCircle(
                    color = outlineColor,
                    radius = (radius - (thickness / 2f) - outlineThickness).coerceAtLeast(1f),
                    style = Stroke(width = outlineThickness)
                )
            }
            drawCircle(
                brush = brush,
                radius = radius,
                style = Stroke(width = thickness)
            )
        }

        "Plus" -> {
            drawPlusLines(center, width, height, gap, thickness, brush, outlineEnabled, outlineThickness, outlineColor)
        }

        "Cross" -> {
            rotate(45f, center) {
                drawPlusLines(center, width, height, gap, thickness, brush, outlineEnabled, outlineThickness, outlineColor)
            }
        }

        "T-Shape" -> {
            // Left, Right, Bottom lines. Omit top line
            drawTStyleLines(center, width, height, gap, thickness, brush, outlineEnabled, outlineThickness, outlineColor)
        }

        "Chevron" -> {
            // Arrowhead inverted V
            val p = Path().apply {
                moveTo(center.x, center.y - height / 2f)
                lineTo(center.x - width / 2f, center.y + height / 2f)
                moveTo(center.x, center.y - height / 2f)
                lineTo(center.x + width / 2f, center.y + height / 2f)
            }
            if (outlineEnabled) {
                drawPath(
                    path = p,
                    color = outlineColor,
                    style = Stroke(width = thickness + (outlineThickness * 2f), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
            drawPath(
                path = p,
                brush = brush,
                style = Stroke(width = thickness, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }

        "Diamond" -> {
            val p = Path().apply {
                moveTo(center.x, center.y - height / 2f)
                lineTo(center.x + width / 2f, center.y)
                lineTo(center.x, center.y + height / 2f)
                lineTo(center.x - width / 2f, center.y)
                close()
            }
            if (outlineEnabled) {
                drawPath(path = p, color = outlineColor, style = Stroke(width = thickness + (outlineThickness * 2f)))
            }
            drawPath(path = p, brush = brush, style = Stroke(width = thickness))
        }

        "Square" -> {
            val topLeft = Offset(center.x - width / 2f, center.y - height / 2f)
            val size = Size(width, height)
            if (outlineEnabled) {
                drawRect(
                    color = outlineColor,
                    topLeft = Offset(topLeft.x - outlineThickness, topLeft.y - outlineThickness),
                    size = Size(width + (outlineThickness * 2f), height + (outlineThickness * 2f)),
                    style = Stroke(width = thickness)
                )
            }
            drawRect(brush = brush, topLeft = topLeft, size = size, style = Stroke(width = thickness))
        }

        "Triangle" -> {
            val p = Path().apply {
                moveTo(center.x, center.y - height / 2f)
                lineTo(center.x + width / 2f, center.y + height / 2f)
                lineTo(center.x - width / 2f, center.y + height / 2f)
                close()
            }
            if (outlineEnabled) {
                drawPath(path = p, color = outlineColor, style = Stroke(width = thickness + (outlineThickness * 2f)))
            }
            drawPath(path = p, brush = brush, style = Stroke(width = thickness))
        }

        "Sniper" -> {
            // Circular ring + central crosshairs almost meeting
            if (outlineEnabled) {
                drawCircle(color = outlineColor, radius = radius + outlineThickness, style = Stroke(width = thickness))
            }
            drawCircle(brush = brush, radius = radius, style = Stroke(width = thickness))
            drawPlusLines(center, width, height, gap = 1f, thickness = thickness / 1.5f, brush, outlineEnabled, outlineThickness, outlineColor)
        }

        "Tactical" -> {
            // Outer bracket boxes + target circle + mini dot
            val halfW = width * 0.75f
            val halfH = height * 0.75f
            if (outlineEnabled) {
                drawRect(color = outlineColor, topLeft = Offset(center.x - halfW, center.y - halfH), size = Size(halfW * 2f, halfH * 2f), style = Stroke(width = 1f))
                drawCircle(color = outlineColor, radius = radius, style = Stroke(width = 1f))
            }
            drawRect(brush = brush, topLeft = Offset(center.x - halfW, center.y - halfH), size = Size(halfW * 2f, halfH * 2f), style = Stroke(width = thickness / 2f))
            drawCircle(brush = brush, radius = radius, style = Stroke(width = thickness / 2f))
            drawCircle(brush = brush, radius = (thickness * 1.25f), center = center)
        }

        "Minimal" -> {
            // Only 4 small offset lines oriented tightly
            drawPlusLines(center, width = 6f, height = 6f, gap = gap + 2f, thickness = thickness, brush, outlineEnabled, outlineThickness, outlineColor)
        }
    }
}

private fun DrawScope.drawPlusLines(
    center: Offset,
    width: Float,
    height: Float,
    gap: Float,
    thickness: Float,
    brush: Brush,
    outlineEnabled: Boolean,
    outlineThickness: Float,
    outlineColor: Color
) {
    val leftStart = Offset(center.x - gap - width, center.y)
    val leftEnd = Offset(center.x - gap, center.y)

    val rightStart = Offset(center.x + gap, center.y)
    val rightEnd = Offset(center.x + gap + width, center.y)

    val topStart = Offset(center.x, center.y - gap - height)
    val topEnd = Offset(center.x, center.y - gap)

    val bottomStart = Offset(center.x, center.y + gap)
    val bottomEnd = Offset(center.x, center.y + gap + height)

    if (outlineEnabled) {
        val ot = thickness + (outlineThickness * 2f)
        drawLine(color = outlineColor, start = leftStart, end = leftEnd, strokeWidth = ot, cap = StrokeCap.Round)
        drawLine(color = outlineColor, start = rightStart, end = rightEnd, strokeWidth = ot, cap = StrokeCap.Round)
        drawLine(color = outlineColor, start = topStart, end = topEnd, strokeWidth = ot, cap = StrokeCap.Round)
        drawLine(color = outlineColor, start = bottomStart, end = bottomEnd, strokeWidth = ot, cap = StrokeCap.Round)
    }

    drawLine(brush = brush, start = leftStart, end = leftEnd, strokeWidth = thickness, cap = StrokeCap.Round)
    drawLine(brush = brush, start = rightStart, end = rightEnd, strokeWidth = thickness, cap = StrokeCap.Round)
    drawLine(brush = brush, start = topStart, end = topEnd, strokeWidth = thickness, cap = StrokeCap.Round)
    drawLine(brush = brush, start = bottomStart, end = bottomEnd, strokeWidth = thickness, cap = StrokeCap.Round)
}

private fun DrawScope.drawTStyleLines(
    center: Offset,
    width: Float,
    height: Float,
    gap: Float,
    thickness: Float,
    brush: Brush,
    outlineEnabled: Boolean,
    outlineThickness: Float,
    outlineColor: Color
) {
    val leftStart = Offset(center.x - gap - width, center.y)
    val leftEnd = Offset(center.x - gap, center.y)

    val rightStart = Offset(center.x + gap, center.y)
    val rightEnd = Offset(center.x + gap + width, center.y)

    val bottomStart = Offset(center.x, center.y + gap)
    val bottomEnd = Offset(center.x, center.y + gap + height)

    if (outlineEnabled) {
        val ot = thickness + (outlineThickness * 2f)
        drawLine(color = outlineColor, start = leftStart, end = leftEnd, strokeWidth = ot, cap = StrokeCap.Round)
        drawLine(color = outlineColor, start = rightStart, end = rightEnd, strokeWidth = ot, cap = StrokeCap.Round)
        drawLine(color = outlineColor, start = bottomStart, end = bottomEnd, strokeWidth = ot, cap = StrokeCap.Round)
    }

    drawLine(brush = brush, start = leftStart, end = leftEnd, strokeWidth = thickness, cap = StrokeCap.Round)
    drawLine(brush = brush, start = rightStart, end = rightEnd, strokeWidth = thickness, cap = StrokeCap.Round)
    drawLine(brush = brush, start = bottomStart, end = bottomEnd, strokeWidth = thickness, cap = StrokeCap.Round)
}

private fun parseHexColor(hex: String, default: Color = Color.Green): Color {
    return try {
        Color(parseColor(hex))
    } catch (e: Exception) {
        default
    }
}
