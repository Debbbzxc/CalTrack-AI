package com.chompmunk.app.ui.components

import android.provider.Settings
import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.chompmunk.app.ui.theme.LogoPeriwinkle
import dev.chrisbanes.haze.ExperimentalHazeApi
import dev.chrisbanes.haze.HazeInputScale
import dev.chrisbanes.haze.HazeProgressive
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt

private const val FOOT_FADE_START = 0.58f
private const val FOOT_FADE_STOPS = 8
private val FootFadeBrush = Brush.verticalGradient(
    colorStops = Array(FOOT_FADE_STOPS + 1) { i ->
        val t = i / FOOT_FADE_STOPS.toFloat()
        val at = FOOT_FADE_START + (1f - FOOT_FADE_START) * t
        at to Color.Black.copy(alpha = 1f - EaseInOut.transform(t))
    }
)

val IosLargeTitleTopSpacing = 14.dp

@Composable
fun iosLargeTitleTopPadding(): Dp =
    WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + IosLargeTitleTopSpacing

/**
 * Opaque iOS systemGroupedBackground backdrop so content surfaces stay crisp while the
 * Liquid Glass navigation layer refracts scrolled content behind bars and floating controls.
 */
@Composable
fun IosGroupedBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val backgroundColor = MaterialTheme.colorScheme.background
    val isLight = MaterialTheme.colorScheme.surface.luminance() > 0.5f
    val ambientWash = LogoPeriwinkle.copy(alpha = if (isLight) 0.18f else 0.16f)
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(ambientWash, Color.Transparent)
                    )
                )
        )
        content()
    }
}

/**
 * Opaque iOS inset grouped container for content sections, charts, and forms.
 */
@Composable
fun IosGroupedSection(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    containerColor: Color = MaterialTheme.colorScheme.surface,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            color = containerColor,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp
        ) {
            Column(content = content)
        }
    } else {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            color = containerColor,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp
        ) {
            Column(content = content)
        }
    }
}

/**
 * Computes item corner shape so virtualized LazyColumn items render as a seamless
 * iOS inset grouped section without wrapping the entire list in an unvirtualized Column.
 */
fun iosGroupedItemShape(
    index: Int,
    count: Int,
    radius: Dp = 20.dp
): RoundedCornerShape = when {
    count <= 1 -> RoundedCornerShape(radius)
    index == 0 -> RoundedCornerShape(topStart = radius, topEnd = radius)
    index == count - 1 -> RoundedCornerShape(bottomStart = radius, bottomEnd = radius)
    else -> RoundedCornerShape(0.dp)
}

@Composable
fun IosSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable RowScope.() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        if (trailing != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                content = trailing
            )
        }
    }
}

@Composable
fun IosSectionFooter(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    )
}

@Composable
fun IosInsetDivider(
    startIndent: Dp = 16.dp,
    modifier: Modifier = Modifier
) {
    HorizontalDivider(
        modifier = modifier.padding(start = startIndent),
        thickness = 0.5.dp,
        color = MaterialTheme.colorScheme.outlineVariant
    )
}

/**
 * High-contrast icon/label tint over clear Liquid Glass surfaces (BitChord pattern).
 */
@Composable
fun glassContentColor(): Color =
    if (MaterialTheme.colorScheme.surface.luminance() > 0.5f) Color.Black else Color.White

/**
 * Raised selection pill fill over Liquid Glass: crisp white lift in both themes (BitChord pattern).
 */
@Composable
fun glassIndicatorColor(): Color =
    if (MaterialTheme.colorScheme.surface.luminance() > 0.5f) {
        Color.White.copy(alpha = 0.56f)
    } else {
        Color.White.copy(alpha = 0.14f)
    }

/**
 * BitChord-inspired iOS 26 Liquid Glass surface modifier for navigation-layer chrome:
 * clear adaptive tint, sharper blur, 45° angular directional specular rim catchlights,
 * subtle inner glass sheen, outer 0.5dp hairline edge, and soft contact shadow.
 */
@OptIn(ExperimentalHazeApi::class)
@Composable
fun Modifier.liquidGlassSurface(
    hazeState: HazeState,
    shape: Shape,
    emphasized: Boolean = false,
    elevated: Boolean = true
): Modifier {
    val colorScheme = MaterialTheme.colorScheme
    val isLight = colorScheme.surface.luminance() > 0.5f
    val themeTint = if (isLight) Color(0xFFFAFAFA) else Color(0xFF121212)
    val tintAlpha = if (isLight) 0.42f else 0.44f
    val style = HazeStyle(
        backgroundColor = themeTint,
        tints = listOf(HazeTint(themeTint.copy(alpha = tintAlpha))),
        blurRadius = 12.dp,
        noiseFactor = 0.01f
    )
    val directionalRim = Brush.linearGradient(
        colorStops = if (emphasized) {
            arrayOf(
                0.0f to colorScheme.primary.copy(alpha = if (isLight) 0.65f else 0.72f),
                0.45f to Color.White.copy(alpha = if (isLight) 0.20f else 0.08f),
                0.55f to Color.White.copy(alpha = if (isLight) 0.18f else 0.08f),
                1.0f to colorScheme.primary.copy(alpha = if (isLight) 0.52f else 0.58f)
            )
        } else if (isLight) {
            arrayOf(
                0.0f to Color.White.copy(alpha = 0.95f),
                0.38f to Color.White.copy(alpha = 0.25f),
                0.62f to Color.White.copy(alpha = 0.22f),
                1.0f to Color.White.copy(alpha = 0.85f)
            )
        } else {
            arrayOf(
                0.0f to Color.White.copy(alpha = 0.42f),
                0.38f to Color.White.copy(alpha = 0.08f),
                0.62f to Color.White.copy(alpha = 0.07f),
                1.0f to Color.White.copy(alpha = 0.30f)
            )
        },
        start = Offset.Zero,
        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
    )
    val hairlineColor = Color.White.copy(alpha = if (isLight) 0.55f else 0.10f)
    val sheenTop = Color.White.copy(alpha = if (isLight) 0.24f else 0.07f)

    val base = if (elevated) {
        this.shadow(
            elevation = if (isLight) 12.dp else 16.dp,
            shape = shape,
            ambientColor = Color.Black.copy(alpha = 0.10f),
            spotColor = Color.Black.copy(alpha = 0.16f)
        )
    } else {
        this
    }

    return base
        .clip(shape)
        .hazeEffect(state = hazeState, style = style) {
            inputScale = HazeInputScale.Fixed(0.33f)
        }
        .drawWithContent {
            drawContent()
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(sheenTop, Color.Transparent),
                    startY = 0f,
                    endY = size.height * 0.42f
                )
            )
        }
        .border(
            width = if (emphasized) 1.25.dp else 1.dp,
            brush = directionalRim,
            shape = shape
        )
        .border(
            width = 0.5.dp,
            color = hairlineColor,
            shape = shape
        )
}

/**
 * Seamless Apple-style scroll-edge blur at the top of the screen (inspired by BitChord's TopFadeBlur).
 * Progressively frosts scrolling content under the status bar and floating controls with an eased
 * foot fade so there is no hard horizontal line.
 */
@OptIn(ExperimentalHazeApi::class)
@Composable
fun TopFadeBlur(
    hazeState: HazeState,
    height: Dp,
    modifier: Modifier = Modifier
) {
    val pageColor = MaterialTheme.colorScheme.background
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawWithContent {
                drawContent()
                drawRect(FootFadeBrush, blendMode = BlendMode.DstIn)
            }
            .hazeEffect(state = hazeState) {
                backgroundColor = pageColor
                tints = emptyList()
                blurRadius = 22.dp
                noiseFactor = 0f
                inputScale = HazeInputScale.Fixed(0.33f)
                progressive = HazeProgressive.verticalGradient(
                    easing = EaseInOut,
                    startIntensity = 1f,
                    endIntensity = 0f
                )
            }
    )
}

@Composable
fun LiquidGlassIconButton(
    hazeState: HazeState,
    onClick: () -> Unit,
    contentDescription: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    iconSize: Dp = 22.dp,
    tint: Color = MaterialTheme.colorScheme.primary,
    enabled: Boolean = true
) {
    Box(
        modifier = modifier
            .size(size)
            .liquidGlassSurface(
                hazeState = hazeState,
                shape = CircleShape,
                elevated = true
            )
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true),
                onClick = onClick
            )
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (enabled) tint else glassContentColor().copy(alpha = 0.35f),
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
fun LiquidGlassBackButton(
    hazeState: HazeState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    contentDescription: String = "Back"
) {
    val tint = MaterialTheme.colorScheme.primary
    if (label.isNullOrBlank()) {
        Box(
            modifier = modifier
                .size(44.dp)
                .liquidGlassSurface(
                    hazeState = hazeState,
                    shape = CircleShape,
                    elevated = true
                )
                .clickable(
                    role = Role.Button,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(bounded = true),
                    onClick = onClick
                )
                .semantics { this.contentDescription = contentDescription },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(24.dp)
            )
        }
    } else {
        Row(
            modifier = modifier
                .heightIn(min = 44.dp)
                .liquidGlassSurface(
                    hazeState = hazeState,
                    shape = RoundedCornerShape(999.dp),
                    elevated = true
                )
                .clickable(
                    role = Role.Button,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(bounded = true),
                    onClick = onClick
                )
                .padding(start = 8.dp, end = 14.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = tint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun IosSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (options.isEmpty()) return
    val haptic = LocalHapticFeedback.current
    val reduceMotion = rememberReduceMotion()
    val safeIndex = selectedIndex.coerceIn(0, options.lastIndex)
    val density = LocalDensity.current

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(3.dp)
    ) {
        val segmentWidth = maxWidth / options.size
        val segmentWidthPx = with(density) { segmentWidth.toPx() }
        val indicatorOffsetPx by animateFloatAsState(
            targetValue = segmentWidthPx * safeIndex,
            animationSpec = if (reduceMotion) tween(0) else spring(dampingRatio = 0.85f, stiffness = 460f),
            label = "iosSegmentedOffset"
        )

        Box(
            modifier = Modifier
                .offset { IntOffset(indicatorOffsetPx.roundToInt(), 0) }
                .width(segmentWidth)
                .height(38.dp)
                .shadow(
                    elevation = 2.dp,
                    shape = RoundedCornerShape(9.dp),
                    ambientColor = Color.Black.copy(alpha = 0.08f),
                    spotColor = Color.Black.copy(alpha = 0.12f)
                )
                .clip(RoundedCornerShape(9.dp))
                .background(MaterialTheme.colorScheme.surface)
        )

        Row(modifier = Modifier.fillMaxWidth()) {
            options.forEachIndexed { index, label ->
                val isSelected = index == safeIndex
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            if (index != safeIndex) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelect(index)
                            }
                        }
                        .semantics {
                            selected = isSelected
                            role = Role.Tab
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

enum class BottomTab(val label: String, val icon: ImageVector) {
    TODAY("Today", Icons.Rounded.Today),
    HISTORY("History", Icons.Rounded.BarChart),
    SETTINGS("Settings", Icons.Rounded.Settings)
}

/**
 * BitChord-inspired floating Liquid Glass tab bar with tap and horizontal drag gestures,
 * under-damped traveling spring, and lifted glass pill feedback.
 */
@Composable
fun LiquidGlassTabBar(
    hazeState: HazeState,
    selectedTab: BottomTab,
    onSelectTab: (BottomTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = BottomTab.entries
    val selectedIndex = tabs.indexOf(selectedTab).coerceAtLeast(0)
    val currentSelectedIndex by rememberUpdatedState(selectedIndex)
    val currentOnSelectTab by rememberUpdatedState(onSelectTab)
    val haptic = LocalHapticFeedback.current
    val reduceMotion = rememberReduceMotion()
    val density = LocalDensity.current
    val isLight = MaterialTheme.colorScheme.surface.luminance() > 0.5f

    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(selectedIndex.toFloat()) }
    var isTapLifted by remember { mutableStateOf(false) }

    LaunchedEffect(selectedIndex) {
        if (!reduceMotion && !isDragging) {
            isTapLifted = true
            delay(220)
            isTapLifted = false
        }
    }

    val animatedTabFraction by animateFloatAsState(
        targetValue = if (isDragging) dragFraction else selectedIndex.toFloat(),
        animationSpec = if (reduceMotion || isDragging) {
            tween(0)
        } else {
            spring(dampingRatio = 0.72f, stiffness = 360f)
        },
        label = "liquidGlassTabFraction"
    )
    val isLifted = !reduceMotion && (isDragging || isTapLifted || abs(animatedTabFraction - selectedIndex) > 0.03f)
    val pillScaleX by animateFloatAsState(
        targetValue = if (isLifted) 1.07f else 1f,
        animationSpec = if (reduceMotion) tween(0) else spring(dampingRatio = 0.60f, stiffness = 340f),
        label = "pillScaleX"
    )
    val pillScaleY by animateFloatAsState(
        targetValue = if (isLifted) 1.12f else 1f,
        animationSpec = if (reduceMotion) tween(0) else spring(dampingRatio = 0.66f, stiffness = 340f),
        label = "pillScaleY"
    )
    val pillRimAlpha by animateFloatAsState(
        targetValue = if (isLifted) 1f else 0f,
        animationSpec = tween(if (reduceMotion) 0 else 150),
        label = "pillRimAlpha"
    )

    val indicatorBase = glassIndicatorColor()
    val inactiveColor = glassContentColor().copy(alpha = 0.68f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp)
                .liquidGlassSurface(
                    hazeState = hazeState,
                    shape = RoundedCornerShape(31.dp),
                    elevated = true
                )
                .padding(4.dp)
        ) {
            val tabWidth = maxWidth / tabs.size
            val tabWidthPx = with(density) { tabWidth.toPx() }.coerceAtLeast(1f)
            var lastHapticIdx by remember { mutableIntStateOf(selectedIndex) }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(tabs.size, tabWidthPx) {
                        detectHorizontalDragGestures(
                            onDragStart = {
                                isDragging = true
                                dragFraction = currentSelectedIndex.toFloat()
                                lastHapticIdx = currentSelectedIndex
                            },
                            onHorizontalDrag = { change, dragAmount ->
                                change.consume()
                                dragFraction = (dragFraction + dragAmount / tabWidthPx)
                                    .coerceIn(0f, tabs.lastIndex.toFloat())
                                val hovered = dragFraction.roundToInt().coerceIn(0, tabs.lastIndex)
                                if (hovered != lastHapticIdx) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    lastHapticIdx = hovered
                                }
                            },
                            onDragEnd = {
                                isDragging = false
                                val target = dragFraction.roundToInt().coerceIn(0, tabs.lastIndex)
                                if (target != currentSelectedIndex) {
                                    currentOnSelectTab(tabs[target])
                                }
                            },
                            onDragCancel = {
                                isDragging = false
                            }
                        )
                    }
            ) {
                Box(
                    modifier = Modifier
                        .offset { IntOffset((tabWidthPx * animatedTabFraction).roundToInt(), 0) }
                        .width(tabWidth)
                        .fillMaxHeight()
                        .graphicsLayer {
                            scaleX = pillScaleX
                            scaleY = pillScaleY
                        }
                        .shadow(
                            elevation = if (pillRimAlpha > 0.05f) 6.dp * pillRimAlpha else 0.dp,
                            shape = RoundedCornerShape(27.dp),
                            ambientColor = Color.Black.copy(alpha = 0.14f),
                            spotColor = Color.Black.copy(alpha = 0.20f)
                        )
                        .clip(RoundedCornerShape(27.dp))
                        .background(
                            indicatorBase.copy(
                                alpha = indicatorBase.alpha * (1f - 0.35f * pillRimAlpha)
                            )
                        )
                        .border(
                            width = (0.6f + 0.45f * pillRimAlpha).dp,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = if (isLight) 0.90f else 0.36f),
                                    Color.White.copy(alpha = if (isLight) 0.35f else 0.12f)
                                ),
                                start = Offset.Zero,
                                end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                            ),
                            shape = RoundedCornerShape(27.dp)
                        )
                )

                Row(modifier = Modifier.fillMaxSize()) {
                    tabs.forEachIndexed { idx, tab ->
                        val isSelected = if (isDragging) {
                            dragFraction.roundToInt().coerceIn(0, tabs.lastIndex) == idx
                        } else {
                            tab == selectedTab
                        }
                        val tint = if (isSelected) MaterialTheme.colorScheme.primary else inactiveColor
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(27.dp))
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    if (idx != currentSelectedIndex) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSelectTab(tab)
                                    }
                                }
                                .semantics {
                                    selected = isSelected
                                    role = Role.Tab
                                },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = null,
                                tint = tint,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                color = tint,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun rememberReduceMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        }.getOrDefault(false)
    }
}
