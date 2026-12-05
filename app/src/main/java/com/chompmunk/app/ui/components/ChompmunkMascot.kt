package com.chompmunk.app.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chompmunk.app.R
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

enum class MascotMood(@DrawableRes val drawableRes: Int) {
    CHOMPING(R.drawable.chompmunk_mascot),
    WAVING(R.drawable.chompmunk_mascot_celebrate),
    CELEBRATING(R.drawable.chompmunk_mascot_celebrate),
    THINKING(R.drawable.chompmunk_mascot_thinking),
    HUNGRY(R.drawable.chompmunk_mascot_thinking),
    OOPS(R.drawable.chompmunk_mascot_thinking)
}

/**
 * Animated Chompmunk mascot that transitions smoothly between poses and applies gentle,
 * mood-specific idle motion while respecting the system Reduce Motion setting.
 */
@Composable
fun AnimatedMascot(
    mood: MascotMood,
    size: Dp,
    modifier: Modifier = Modifier,
    contentDescription: String? = "Chompmunk mascot"
) {
    val reduceMotion = rememberReduceMotion()
    val density = LocalDensity.current

    val floatPx: Float
    val tiltDeg: Float
    val scalePulse: Float

    if (reduceMotion) {
        floatPx = 0f
        tiltDeg = 0f
        scalePulse = 1f
    } else {
        val transition = rememberInfiniteTransition(label = "chompmunkMascotIdle")
        val amplitudeDp = when (mood) {
            MascotMood.CELEBRATING -> 4.5f
            MascotMood.WAVING -> 3.0f
            MascotMood.CHOMPING -> 2.5f
            MascotMood.THINKING -> 2.0f
            MascotMood.HUNGRY -> 2.5f
            MascotMood.OOPS -> 1.5f
        }
        val periodMs = when (mood) {
            MascotMood.CELEBRATING -> 1150
            MascotMood.THINKING -> 1400
            MascotMood.OOPS -> 1500
            else -> 1850
        }
        val rawFloat by transition.animateFloat(
            initialValue = -1f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = periodMs, easing = EaseInOutSine),
                repeatMode = RepeatMode.Reverse
            ),
            label = "mascotFloat"
        )
        val rawTilt by transition.animateFloat(
            initialValue = -1f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = (periodMs * 1.25f).toInt(), easing = EaseInOutSine),
                repeatMode = RepeatMode.Reverse
            ),
            label = "mascotTilt"
        )
        val maxTilt = when (mood) {
            MascotMood.WAVING -> 4.5f
            MascotMood.CELEBRATING -> 3.5f
            MascotMood.HUNGRY -> 3.0f
            MascotMood.OOPS -> 2.5f
            MascotMood.THINKING -> 1.8f
            MascotMood.CHOMPING -> 2.0f
        }
        floatPx = with(density) { (rawFloat * amplitudeDp).dp.toPx() }
        tiltDeg = rawTilt * maxTilt
        scalePulse = if (mood == MascotMood.CELEBRATING) 1f + (1f - abs(rawFloat)) * 0.03f else 1f
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = mood,
            transitionSpec = {
                val dur = if (reduceMotion) 0 else 220
                (fadeIn(tween(dur)) + scaleIn(tween(dur), initialScale = 0.92f)) togetherWith
                    fadeOut(tween(if (reduceMotion) 0 else 140))
            },
            label = "mascotMoodSwap"
        ) { targetMood ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        translationY = floatPx
                        rotationZ = tiltDeg
                        scaleX = scalePulse
                        scaleY = scalePulse
                    },
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(targetMood.drawableRes),
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )

                val badgeSymbol = when (targetMood) {
                    MascotMood.HUNGRY -> "?"
                    MascotMood.OOPS -> "!"
                    else -> null
                }
                if (badgeSymbol != null) {
                    val badgeContainer = if (targetMood == MascotMood.OOPS) {
                        MaterialTheme.colorScheme.errorContainer
                    } else {
                        MaterialTheme.colorScheme.tertiaryContainer
                    }
                    val badgeContent = if (targetMood == MascotMood.OOPS) {
                        MaterialTheme.colorScheme.onErrorContainer
                    } else {
                        MaterialTheme.colorScheme.onTertiaryContainer
                    }
                    val badgeSize = (size.value * 0.27f).coerceIn(18f, 28f).dp
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(badgeSize)
                            .clip(CircleShape)
                            .background(badgeContainer)
                            .border(1.dp, MaterialTheme.colorScheme.surface, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = badgeSymbol,
                            fontSize = (badgeSize.value * 0.56f).sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = badgeContent
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MascotSpeechBubble(
    text: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.tertiaryContainer,
        tonalElevation = 0.dp
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onTertiaryContainer,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

@Composable
fun MascotCompanionBanner(
    consumed: Int,
    goal: Int,
    isToday: Boolean,
    modifier: Modifier = Modifier
) {
    val safeGoal = goal.coerceAtLeast(1)
    val progress = consumed.toFloat() / safeGoal.toFloat()
    val remaining = (goal - consumed).coerceAtLeast(0)
    val over = (consumed - goal).coerceAtLeast(0)
    val numberFmt = NumberFormat.getIntegerInstance(Locale.getDefault())

    val mood: MascotMood
    val title: String
    val subtitle: String

    when {
        consumed == 0 -> {
            mood = MascotMood.WAVING
            title = if (isToday) "Ready to chomp?" else "No meals logged"
            subtitle = if (isToday) {
                "Log a meal below or tap + to add one."
            } else {
                "Add a meal below to fill in this day."
            }
        }
        progress > 1.0f -> {
            mood = MascotMood.OOPS
            title = if (isToday) "A little over today" else "Over daily goal"
            subtitle = "${numberFmt.format(over)} kcal over — tomorrow's a fresh start!"
        }
        progress >= 0.80f -> {
            mood = MascotMood.CELEBRATING
            title = "Right on target!"
            subtitle = if (remaining == 0) {
                "You hit your exact calorie goal!"
            } else {
                "Awesome balance — ${numberFmt.format(remaining)} kcal left in your sweet spot."
            }
        }
        else -> {
            mood = MascotMood.CHOMPING
            title = "Steady pace!"
            subtitle = "${numberFmt.format(remaining)} kcal left to hit your daily goal."
        }
    }

    val isLight = MaterialTheme.colorScheme.surface.luminance() > 0.5f
    val startTint = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = if (isLight) 0.92f else 0.72f)
    val endTint = MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (isLight) 0.92f else 0.72f)
    val borderColor = MaterialTheme.colorScheme.outline.copy(alpha = if (isLight) 0.35f else 0.45f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.horizontalGradient(colors = listOf(startTint, endTint))
            )
            .border(0.75.dp, borderColor, RoundedCornerShape(22.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AnimatedMascot(
                mood = mood,
                size = 62.dp,
                contentDescription = title
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
