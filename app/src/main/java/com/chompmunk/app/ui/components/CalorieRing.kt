package com.chompmunk.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.chompmunk.app.ui.theme.LogoHoneyGold
import com.chompmunk.app.ui.theme.LogoLettuceBright
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun CalorieRingCard(
    consumed: Int,
    goal: Int,
    modifier: Modifier = Modifier,
    headerContent: (@Composable () -> Unit)? = null
) {
    val safeGoal = goal.coerceAtLeast(1)
    val rawProgress = consumed.toFloat() / safeGoal.toFloat()
    val pct = (rawProgress * 100f).roundToInt()
    val reduceMotion = rememberReduceMotion()
    val progressDuration = if (reduceMotion) 0 else 600
    val numberDuration = if (reduceMotion) 0 else 450

    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = progressDuration, easing = FastOutSlowInEasing),
        label = "calorieRingProgress"
    )

    val ringColorTarget = when {
        rawProgress > 1.0f -> MaterialTheme.colorScheme.error
        rawProgress >= 0.85f -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.primary
    }
    val ringColor by animateColorAsState(
        targetValue = ringColorTarget,
        animationSpec = tween(if (reduceMotion) 0 else 350),
        label = "calorieRingColor"
    )

    val remaining = goal - consumed
    val isOver = remaining < 0
    val animatedRemaining by animateIntAsState(
        targetValue = abs(remaining),
        animationSpec = tween(durationMillis = numberDuration, easing = FastOutSlowInEasing),
        label = "remainingKcal"
    )
    val isLight = MaterialTheme.colorScheme.surface.luminance() > 0.5f
    val trackColor = if (isLight) {
        MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.72f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val ringTonalEnd = when {
        rawProgress > 1.0f -> MaterialTheme.colorScheme.error.copy(alpha = 0.82f)
        rawProgress >= 0.85f -> LogoLettuceBright
        else -> LogoHoneyGold
    }
    val numberFmt = NumberFormat.getIntegerInstance(Locale.getDefault())

    IosGroupedSection(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 20.dp,
                    end = 20.dp,
                    top = if (headerContent != null) 16.dp else 22.dp,
                    bottom = 22.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (headerContent != null) {
                headerContent()
                Spacer(modifier = Modifier.height(16.dp))
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(210.dp)
                    .semantics(mergeDescendants = true) {
                        contentDescription = if (isOver) {
                            "${abs(remaining)} calories over your $goal calorie goal. $consumed calories eaten."
                        } else {
                            "$remaining calories left of your $goal calorie goal. $consumed calories eaten."
                        }
                    }
            ) {
                Canvas(modifier = Modifier.size(204.dp)) {
                    val strokeWidth = 18.dp.toPx()
                    val inset = strokeWidth / 2f
                    val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                    val topLeft = Offset(inset, inset)

                    drawArc(
                        color = trackColor,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )

                    if (animatedProgress > 0f) {
                        drawArc(
                            brush = Brush.linearGradient(
                                colors = listOf(ringColor, ringTonalEnd),
                                start = Offset(0f, 0f),
                                end = Offset(size.width, size.height)
                            ),
                            startAngle = -90f,
                            sweepAngle = 360f * animatedProgress,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 26.dp)
                ) {
                    Text(
                        text = numberFmt.format(animatedRemaining),
                        style = MaterialTheme.typography.displaySmall,
                        color = if (isOver) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isOver) "kcal over" else "kcal left",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isOver) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "$pct% of goal",
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        IosInsetDivider(startIndent = 0.dp)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            RingStatColumn(
                label = "Eaten",
                value = "${numberFmt.format(consumed)} kcal",
                accent = ringColor,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .width(0.5.dp)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.outlineVariant)
            )
            RingStatColumn(
                label = "Daily Goal",
                value = "${numberFmt.format(goal)} kcal",
                accent = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun RingStatColumn(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
            fontWeight = FontWeight.SemiBold,
            color = accent
        )
    }
}
