package com.caltrack.ai.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeProgressive
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

/**
 * Ambient atmospheric backdrop so Telegram-style frosted glass bars and translucent cards
 * always have soft emerald and citrus depth to refract, even on sparse screens.
 */
@Composable
fun AmbientGlassBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val isLight = colorScheme.background.luminance() > 0.5f
    val emeraldGlow = colorScheme.primary.copy(alpha = if (isLight) 0.13f else 0.18f)
    val citrusGlow = colorScheme.secondary.copy(alpha = if (isLight) 0.10f else 0.12f)
    val skyGlow = colorScheme.tertiary.copy(alpha = if (isLight) 0.08f else 0.11f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colorScheme.background)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(emeraldGlow, Color.Transparent),
                        center = Offset(size.width * 0.15f, size.height * 0.08f),
                        radius = size.width * 0.85f
                    ),
                    radius = size.width * 0.85f,
                    center = Offset(size.width * 0.15f, size.height * 0.08f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(citrusGlow, Color.Transparent),
                        center = Offset(size.width * 0.92f, size.height * 0.34f),
                        radius = size.width * 0.72f
                    ),
                    radius = size.width * 0.72f,
                    center = Offset(size.width * 0.92f, size.height * 0.34f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(skyGlow, Color.Transparent),
                        center = Offset(size.width * 0.25f, size.height * 0.92f),
                        radius = size.width * 0.8f
                    ),
                    radius = size.width * 0.8f,
                    center = Offset(size.width * 0.25f, size.height * 0.92f)
                )
            },
        content = content
    )
}

@Composable
fun telegramGlassStyle(
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    blurRadius: Dp = 22.dp,
    tintAlpha: Float? = null
): HazeStyle {
    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val alpha = tintAlpha ?: if (isLight) 0.72f else 0.68f
    return HazeStyle(
        backgroundColor = containerColor,
        tints = listOf(HazeTint(containerColor.copy(alpha = alpha))),
        blurRadius = blurRadius,
        noiseFactor = if (isLight) 0.05f else 0.08f
    )
}

@Composable
fun glassBorderColor(emphasized: Boolean = false): Color {
    val colorScheme = MaterialTheme.colorScheme
    val isLight = colorScheme.background.luminance() > 0.5f
    return when {
        emphasized -> colorScheme.primary.copy(alpha = if (isLight) 0.42f else 0.55f)
        isLight -> Color.White.copy(alpha = 0.75f)
        else -> Color.White.copy(alpha = 0.12f)
    }
}

@Composable
fun Modifier.frostedBar(
    hazeState: HazeState,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    progressiveTopToBottom: Boolean? = null
): Modifier {
    val style = telegramGlassStyle(containerColor = containerColor, blurRadius = 24.dp)
    return this.hazeEffect(state = hazeState, style = style) {
        if (progressiveTopToBottom != null) {
            progressive = HazeProgressive.verticalGradient(
                startIntensity = if (progressiveTopToBottom) 1f else 0.65f,
                endIntensity = if (progressiveTopToBottom) 0.65f else 1f
            )
        }
    }
}

@Composable
fun Modifier.frostedPill(
    hazeState: HazeState,
    shape: Shape = RoundedCornerShape(28.dp),
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    emphasizedBorder: Boolean = false,
    blurRadius: Dp = 22.dp
): Modifier {
    val style = telegramGlassStyle(containerColor = containerColor, blurRadius = blurRadius)
    val borderColor = glassBorderColor(emphasized = emphasizedBorder)
    return this
        .clip(shape)
        .hazeEffect(state = hazeState, style = style)
        .border(
            width = if (emphasizedBorder) 1.25.dp else 1.dp,
            color = borderColor,
            shape = shape
        )
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLowest,
    emphasized: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val translucentFill = containerColor.copy(alpha = if (isLight) 0.84f else 0.78f)
    val border = BorderStroke(
        width = if (emphasized) 1.5.dp else 1.dp,
        color = glassBorderColor(emphasized = emphasized)
    )

    if (onClick != null) {
        Card(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            colors = CardDefaults.cardColors(containerColor = translucentFill),
            border = border,
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            content = content
        )
    } else {
        Card(
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            colors = CardDefaults.cardColors(containerColor = translucentFill),
            border = border,
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            content = content
        )
    }
}
