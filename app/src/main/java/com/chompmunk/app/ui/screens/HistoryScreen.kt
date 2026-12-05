package com.chompmunk.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.chompmunk.app.data.WeightEntry
import com.chompmunk.app.domain.TdeeCalculator
import com.chompmunk.app.domain.UnitSystem
import com.chompmunk.app.ui.DayCalorieSummary
import com.chompmunk.app.ui.components.AnimatedMascot
import com.chompmunk.app.ui.components.IosGroupedBackdrop
import com.chompmunk.app.ui.components.IosGroupedSection
import com.chompmunk.app.ui.components.IosInsetDivider
import com.chompmunk.app.ui.components.IosSectionHeader
import com.chompmunk.app.ui.components.IosSegmentedControl
import com.chompmunk.app.ui.components.MascotMood
import com.chompmunk.app.ui.components.TopFadeBlur
import com.chompmunk.app.ui.components.iosGroupedItemShape
import com.chompmunk.app.ui.components.iosLargeTitleTopPadding
import com.chompmunk.app.ui.components.liquidGlassSurface
import com.chompmunk.app.ui.components.rememberReduceMotion
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt

private enum class HistoryTab { CALORIES, WEIGHT }

@Composable
fun HistoryScreen(
    last7Days: List<DayCalorieSummary>,
    dailyGoal: Int,
    selectedDate: LocalDate,
    weightEntries: List<WeightEntry>,
    unitSystem: UnitSystem,
    defaultWeightKg: Double,
    onSelectDate: (LocalDate) -> Unit,
    onLogWeight: (LocalDate, Double) -> Unit,
    onDeleteWeight: (WeightEntry) -> Unit,
    hazeState: HazeState = remember { HazeState() },
    bottomTabBarClearance: Dp = 0.dp,
    initialShowWeight: Boolean = false,
    onBack: () -> Unit = {}
) {
    var activeTab by rememberSaveable(initialShowWeight) {
        mutableStateOf(if (initialShowWeight) HistoryTab.WEIGHT else HistoryTab.CALORIES)
    }
    var editingWeightEntry by remember { mutableStateOf<WeightEntry?>(null) }
    var newWeightDate by remember { mutableStateOf<LocalDate?>(null) }
    var newWeightInitialKg by remember { mutableStateOf(defaultWeightKg) }

    val loggedDays = last7Days.filter { it.totalCalories > 0 }
    val avgCalories = if (loggedDays.isEmpty()) 0 else loggedDays.map { it.totalCalories }.average().roundToInt()
    val daysOnTarget = loggedDays.count { it.totalCalories <= dailyGoal }
    val maxChartValue = max(dailyGoal, last7Days.maxOfOrNull { it.totalCalories } ?: dailyGoal)
        .coerceAtLeast(1000) * 1.22f
    val numberFmt = NumberFormat.getIntegerInstance(Locale.getDefault())
    val today = LocalDate.now()
    val reduceMotion = rememberReduceMotion()
    val listState = rememberLazyListState()
    val density = LocalDensity.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    var topBarHeightPx by remember { mutableIntStateOf(0) }
    val topBarHeightDp = with(density) { topBarHeightPx.toDp() }
    val isScrolled by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 28
        }
    }

    val reversedDays = remember(last7Days) { last7Days.reversed() }
    val reversedWeights = remember(weightEntries) { weightEntries.reversed() }

    val unitLabel = if (unitSystem == UnitSystem.METRIC) "kg" else "lbs"
    fun toDisplay(kg: Double): Double =
        if (unitSystem == UnitSystem.METRIC) kg else TdeeCalculator.kgToLbs(kg)
    fun formatWeight(kg: Double): String = String.format(Locale.getDefault(), "%.1f %s", toDisplay(kg), unitLabel)

    fun openNewWeightSheet() {
        newWeightDate = today
        newWeightInitialKg = weightEntries.lastOrNull()?.weightKg ?: defaultWeightKg
    }

    fun triggerWeightDeleteWithUndo(entry: WeightEntry) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        onDeleteWeight(entry)
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = "Deleted ${formatWeight(entry.weightKg)}",
                actionLabel = "Undo",
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                onLogWeight(LocalDate.ofEpochDay(entry.dateEpochDay), entry.weightKg)
            }
        }
    }

    IosGroupedBackdrop {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = hazeState),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = iosLargeTitleTopPadding(),
                bottom = bottomTabBarClearance + 24.dp
            )
        ) {
            item(key = "large_title") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (activeTab == HistoryTab.CALORIES) "History" else "Weight",
                        style = MaterialTheme.typography.displayLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    if (activeTab == HistoryTab.WEIGHT) {
                        LogWeightPillButton(
                            hazeState = hazeState,
                            onClick = ::openNewWeightSheet
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                IosSegmentedControl(
                    options = listOf("Calories", "Weight"),
                    selectedIndex = if (activeTab == HistoryTab.CALORIES) 0 else 1,
                    onSelect = { index ->
                        activeTab = if (index == 0) HistoryTab.CALORIES else HistoryTab.WEIGHT
                    }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            if (activeTab == HistoryTab.CALORIES) {
                item(key = "calories_summary") {
                    TwoColumnSummarySection(
                        leftLabel = "7-Day Avg",
                        leftValue = if (loggedDays.isEmpty()) "—" else "${numberFmt.format(avgCalories)} kcal",
                        rightLabel = "On Target",
                        rightValue = if (loggedDays.isEmpty()) "—" else "$daysOnTarget / ${loggedDays.size} days",
                        trailingBadge = if (daysOnTarget > 0) {
                            {
                                AnimatedMascot(
                                    mood = MascotMood.CELEBRATING,
                                    size = 44.dp,
                                    contentDescription = null
                                )
                            }
                        } else {
                            null
                        }
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }

                item(key = "calories_chart") {
                    CaloriesChartCard(
                        last7Days = last7Days,
                        dailyGoal = dailyGoal,
                        selectedDate = selectedDate,
                        maxChartValue = maxChartValue,
                        reduceMotion = reduceMotion,
                        numberFmt = numberFmt,
                        onSelectDate = onSelectDate
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }

                item(key = "calories_breakdown_header") {
                    IosSectionHeader(
                        title = "Daily Breakdown",
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                itemsIndexed(reversedDays, key = { _, day -> day.date.toEpochDay() }) { index, day ->
                    val dateFmt = remember { DateTimeFormatter.ofPattern("EEE, MMM d") }
                    val label = when (day.date) {
                        today -> "Today"
                        today.minusDays(1) -> "Yesterday"
                        else -> day.date.format(dateFmt)
                    }
                    val isOver = day.totalCalories > dailyGoal
                    val statusText = when {
                        day.totalCalories == 0 -> "No entries"
                        isOver -> "+${numberFmt.format(day.totalCalories - dailyGoal)} over"
                        else -> "On target"
                    }
                    val statusColor = when {
                        day.totalCalories == 0 -> MaterialTheme.colorScheme.onSurfaceVariant
                        isOver -> MaterialTheme.colorScheme.error
                        else -> MaterialTheme.colorScheme.secondary
                    }
                    val itemShape = iosGroupedItemShape(index, reversedDays.size)

                    Surface(
                        onClick = { onSelectDate(day.date) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = itemShape,
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp,
                        shadowElevation = 0.dp
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            if (index > 0) {
                                IosInsetDivider(startIndent = 16.dp)
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = if (day.date == selectedDate) FontWeight.SemiBold else FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${numberFmt.format(day.totalCalories)} kcal",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = statusText,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                                    fontWeight = FontWeight.Medium,
                                    color = statusColor
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            } else {
                item(key = "weight_summary") {
                    val latest = weightEntries.lastOrNull()
                    val first = weightEntries.firstOrNull()
                    val deltaDisplay = if (latest != null && first != null && weightEntries.size >= 2) {
                        val diff = toDisplay(latest.weightKg) - toDisplay(first.weightKg)
                        val sign = if (diff > 0.05) "+" else ""
                        String.format(Locale.getDefault(), "%s%.1f %s", sign, diff, unitLabel)
                    } else {
                        "—"
                    }

                    TwoColumnSummarySection(
                        leftLabel = "Latest Weight",
                        leftValue = latest?.let { formatWeight(it.weightKg) } ?: "—",
                        rightLabel = "Total Change",
                        rightValue = deltaDisplay
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }

                if (weightEntries.isEmpty()) {
                    item(key = "weight_empty") {
                        IosGroupedSection(shape = RoundedCornerShape(20.dp)) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 28.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                AnimatedMascot(
                                    mood = MascotMood.HUNGRY,
                                    size = 100.dp,
                                    contentDescription = "Chompmunk mascot"
                                )
                                Text(
                                    text = "No weight logs yet",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Log your weight to track progress over time.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Button(
                                    onClick = ::openNewWeightSheet,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.heightIn(min = 46.dp)
                                ) {
                                    Text("Log Weight")
                                }
                            }
                        }
                    }
                } else {
                    item(key = "weight_chart") {
                        WeightTrendChartCard(
                            weightEntries = weightEntries,
                            unitLabel = unitLabel,
                            toDisplay = ::toDisplay
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    item(key = "weight_entries_header") {
                        IosSectionHeader(
                            title = "Entries",
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    itemsIndexed(reversedWeights, key = { _, entry -> entry.dateEpochDay }) { index, entry ->
                        WeightEntryRow(
                            entry = entry,
                            formattedWeight = formatWeight(entry.weightKg),
                            showTopDivider = index > 0,
                            shape = iosGroupedItemShape(index, reversedWeights.size),
                            today = today,
                            onClick = { editingWeightEntry = entry },
                            onDelete = { triggerWeightDeleteWithUndo(entry) }
                        )
                    }
                }
            }
        }

        if (isScrolled && topBarHeightDp > 0.dp) {
            TopFadeBlur(
                hazeState = hazeState,
                height = topBarHeightDp + 16.dp,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }

        AnimatedVisibility(
            visible = isScrolled,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            HistoryTopBar(
                hazeState = hazeState,
                title = if (activeTab == HistoryTab.CALORIES) "History" else "Weight",
                showLogButton = activeTab == HistoryTab.WEIGHT,
                onLogClick = ::openNewWeightSheet,
                modifier = Modifier.onSizeChanged { topBarHeightPx = it.height }
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = bottomTabBarClearance + 12.dp)
                .windowInsetsPadding(WindowInsets.navigationBars)
        )
    }

    newWeightDate?.let { initialDate ->
        LogWeightSheet(
            title = "Log Weight",
            initialDate = initialDate,
            initialWeightKg = newWeightInitialKg,
            unitSystem = unitSystem,
            onDismiss = { newWeightDate = null },
            onSave = { date, kg ->
                onLogWeight(date, kg)
                newWeightDate = null
            }
        )
    }

    editingWeightEntry?.let { entry ->
        LogWeightSheet(
            title = "Edit Weight",
            initialDate = LocalDate.ofEpochDay(entry.dateEpochDay),
            initialWeightKg = entry.weightKg,
            unitSystem = unitSystem,
            onDismiss = { editingWeightEntry = null },
            onSave = { date, kg ->
                onLogWeight(date, kg)
                editingWeightEntry = null
            },
            onDelete = {
                editingWeightEntry = null
                triggerWeightDeleteWithUndo(entry)
            }
        )
    }
}

@Composable
private fun HistoryTopBar(
    hazeState: HazeState,
    title: String,
    showLogButton: Boolean,
    onLogClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )

        if (showLogButton) {
            LogWeightPillButton(
                hazeState = hazeState,
                onClick = onLogClick
            )
        }
    }
}

@Composable
private fun LogWeightPillButton(
    hazeState: HazeState,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .heightIn(min = 44.dp)
            .liquidGlassSurface(
                hazeState = hazeState,
                shape = RoundedCornerShape(999.dp),
                elevated = true
            )
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = "Log",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun TwoColumnSummarySection(
    leftLabel: String,
    leftValue: String,
    rightLabel: String,
    rightValue: String,
    trailingBadge: (@Composable () -> Unit)? = null
) {
    IosGroupedSection {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SummaryMetricColumn(
                label = leftLabel,
                value = leftValue,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .width(0.5.dp)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.outlineVariant)
            )
            SummaryMetricColumn(
                label = rightLabel,
                value = rightValue,
                modifier = Modifier.weight(1f)
            )
            if (trailingBadge != null) {
                Box(modifier = Modifier.padding(end = 12.dp)) {
                    trailingBadge()
                }
            }
        }
    }
}

@Composable
private fun SummaryMetricColumn(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun CaloriesChartCard(
    last7Days: List<DayCalorieSummary>,
    dailyGoal: Int,
    selectedDate: LocalDate,
    maxChartValue: Float,
    reduceMotion: Boolean,
    numberFmt: NumberFormat,
    onSelectDate: (LocalDate) -> Unit
) {
    IosGroupedSection(shape = RoundedCornerShape(22.dp)) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Daily Calories",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Goal ${numberFmt.format(dailyGoal)} kcal",
                    style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendBarSwatch(color = MaterialTheme.colorScheme.secondary, label = "On target")
                LegendBarSwatch(color = MaterialTheme.colorScheme.error, label = "Over goal")
            }

            Spacer(modifier = Modifier.height(16.dp))

            val goalLineColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
            val goalFraction = (dailyGoal / maxChartValue).coerceIn(0f, 1f)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val y = size.height * (1f - goalFraction)
                    drawLine(
                        color = goalLineColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 3f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f))
                    )
                }

                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom
                ) {
                    last7Days.forEach { day ->
                        val targetFraction = (day.totalCalories / maxChartValue).coerceIn(0f, 1f)
                        val animatedFraction by animateFloatAsState(
                            targetValue = targetFraction,
                            animationSpec = tween(
                                durationMillis = if (reduceMotion) 0 else 500,
                                easing = FastOutSlowInEasing
                            ),
                            label = "barHeight_${day.date}"
                        )
                        val isOver = day.totalCalories > dailyGoal
                        val isSelected = day.date == selectedDate
                        val barColor = when {
                            day.totalCalories == 0 -> MaterialTheme.colorScheme.surfaceVariant
                            isOver -> MaterialTheme.colorScheme.error
                            else -> MaterialTheme.colorScheme.secondary
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isSelected) {
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                                    } else {
                                        Color.Transparent
                                    }
                                )
                                .clickable { onSelectDate(day.date) }
                                .semantics(mergeDescendants = true) {
                                    contentDescription = "${day.date.format(DateTimeFormatter.ofPattern("EEEE"))}, ${day.totalCalories} calories"
                                }
                                .padding(horizontal = 3.dp, vertical = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom
                        ) {
                            if (day.totalCalories > 0) {
                                Text(
                                    text = "${day.totalCalories}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.onSurface
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                            }
                            Box(
                                modifier = Modifier
                                    .width(24.dp)
                                    .fillMaxHeight(animatedFraction.coerceAtLeast(0.04f))
                                    .clip(RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp))
                                    .background(barColor)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                val dayFmt = DateTimeFormatter.ofPattern("EEE")
                last7Days.forEach { day ->
                    val isSelected = day.date == selectedDate
                    Text(
                        text = day.date.format(dayFmt),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun WeightTrendChartCard(
    weightEntries: List<WeightEntry>,
    unitLabel: String,
    toDisplay: (Double) -> Double
) {
    val chartEntries = weightEntries.takeLast(30)
    val displayValues = chartEntries.map { toDisplay(it.weightKg) }
    val minVal = displayValues.min()
    val maxVal = displayValues.max()
    val pad = ((maxVal - minVal) * 0.15).coerceAtLeast(1.0)
    val yMin = (minVal - pad).coerceAtLeast(0.0)
    val yMax = maxVal + pad
    val ySpan = (yMax - yMin).coerceAtLeast(0.1)

    IosGroupedSection(shape = RoundedCornerShape(22.dp)) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Weight Trend",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${String.format(Locale.getDefault(), "%.1f", minVal)} – ${String.format(Locale.getDefault(), "%.1f", maxVal)} $unitLabel",
                    style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(14.dp))

            val lineColor = MaterialTheme.colorScheme.tertiary
            val surfaceColor = MaterialTheme.colorScheme.surface
            val gridColor = MaterialTheme.colorScheme.outlineVariant
            val latestVal = displayValues.last()

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .semantics {
                        contentDescription = "Weight trend from ${String.format(Locale.getDefault(), "%.1f", minVal)} to ${String.format(Locale.getDefault(), "%.1f", maxVal)} $unitLabel, latest ${String.format(Locale.getDefault(), "%.1f", latestVal)} $unitLabel"
                    }
            ) {
                val h = size.height
                val w = size.width
                val horizontalPadding = 16f
                val verticalPadding = 16f
                val plotW = (w - horizontalPadding * 2).coerceAtLeast(1f)
                val plotH = (h - verticalPadding * 2).coerceAtLeast(1f)

                listOf(0f, 0.5f, 1f).forEach { frac ->
                    val y = verticalPadding + plotH * frac
                    drawLine(
                        color = gridColor.copy(alpha = 0.65f),
                        start = Offset(horizontalPadding, y),
                        end = Offset(w - horizontalPadding, y),
                        strokeWidth = 2f
                    )
                }

                val points = displayValues.mapIndexed { idx, v ->
                    val x = if (displayValues.size == 1) {
                        w / 2f
                    } else {
                        horizontalPadding + plotW * (idx.toFloat() / (displayValues.size - 1))
                    }
                    val norm = ((v - yMin) / ySpan).toFloat().coerceIn(0f, 1f)
                    val y = verticalPadding + plotH * (1f - norm)
                    Offset(x, y)
                }

                if (points.size >= 2) {
                    val linePath = Path().apply {
                        moveTo(points.first().x, points.first().y)
                        points.drop(1).forEach { lineTo(it.x, it.y) }
                    }
                    val fillPath = Path().apply {
                        addPath(linePath)
                        lineTo(points.last().x, h - verticalPadding)
                        lineTo(points.first().x, h - verticalPadding)
                        close()
                    }
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(lineColor.copy(alpha = 0.20f), Color.Transparent),
                            startY = verticalPadding,
                            endY = h - verticalPadding
                        )
                    )
                    drawPath(
                        path = linePath,
                        color = lineColor,
                        style = Stroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }

                points.forEach { pt ->
                    drawCircle(color = lineColor, radius = 9f, center = pt)
                    drawCircle(color = surfaceColor, radius = 4.5f, center = pt)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            val shortFmt = DateTimeFormatter.ofPattern("MMM d")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = LocalDate.ofEpochDay(chartEntries.first().dateEpochDay).format(shortFmt),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (chartEntries.size > 1) {
                    Text(
                        text = LocalDate.ofEpochDay(chartEntries.last().dateEpochDay).format(shortFmt),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun WeightEntryRow(
    entry: WeightEntry,
    formattedWeight: String,
    showTopDivider: Boolean,
    shape: RoundedCornerShape,
    today: LocalDate,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val dateFmt = remember { DateTimeFormatter.ofPattern("EEE, MMM d, yyyy") }
    val date = LocalDate.ofEpochDay(entry.dateEpochDay)
    val dateLabel = when (date) {
        today -> "Today"
        today.minusDays(1) -> "Yesterday"
        else -> date.format(dateFmt)
    }
    val currentOnDelete by rememberUpdatedState(onDelete)
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                currentOnDelete()
                true
            } else {
                false
            }
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        enableDismissFromEndToStart = true,
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape)
                    .background(MaterialTheme.colorScheme.error)
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete weight entry",
                    tint = MaterialTheme.colorScheme.onError
                )
            }
        }
    ) {
        Surface(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth(),
            shape = shape,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (showTopDivider) {
                    IosInsetDivider(startIndent = 16.dp)
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = dateLabel,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = formattedWeight,
                        style = MaterialTheme.typography.bodyLarge.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LogWeightSheet(
    title: String,
    initialDate: LocalDate,
    initialWeightKg: Double,
    unitSystem: UnitSystem,
    onDismiss: () -> Unit,
    onSave: (LocalDate, Double) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val today = LocalDate.now()
    val unitLabel = if (unitSystem == UnitSystem.METRIC) "kg" else "lbs"
    val initialDisplay = if (unitSystem == UnitSystem.METRIC) {
        initialWeightKg
    } else {
        TdeeCalculator.kgToLbs(initialWeightKg)
    }

    var selectedDate by remember { mutableStateOf(initialDate) }
    var weightText by remember {
        mutableStateOf(String.format(Locale.US, "%.1f", initialDisplay))
    }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val parsed = weightText.toDoubleOrNull()
    val parsedKg = parsed?.let {
        if (unitSystem == UnitSystem.METRIC) it else TdeeCalculator.lbsToKg(it)
    }
    val canSave = parsedKg != null && parsedKg in 20.0..400.0
    val dateFmt = DateTimeFormatter.ofPattern("EEE, MMM d")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
                .padding(horizontal = 16.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onDismiss) { Text("Cancel") }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                TextButton(
                    enabled = canSave,
                    onClick = {
                        if (canSave) {
                            onSave(selectedDate, parsedKg)
                        }
                    }
                ) {
                    Text("Save", fontWeight = FontWeight.SemiBold)
                }
            }

            IosGroupedSection {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { selectedDate = selectedDate.minusDays(1) },
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = "Previous day"
                            )
                        }
                        Text(
                            text = if (selectedDate == today) "Today" else selectedDate.format(dateFmt),
                            style = MaterialTheme.typography.titleMedium
                        )
                        IconButton(
                            onClick = { selectedDate = selectedDate.plusDays(1) },
                            enabled = selectedDate < today,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Next day"
                            )
                        }
                    }
                    OutlinedTextField(
                        value = weightText,
                        onValueChange = { input ->
                            val filtered = input.filter { it.isDigit() || it == '.' }
                            if (filtered.count { it == '.' } <= 1 && filtered.length <= 6) {
                                weightText = filtered
                            }
                        },
                        label = { Text("Weight ($unitLabel)") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Done
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            if (onDelete != null) {
                IosGroupedSection(onClick = onDelete) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Delete Entry",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendBarSwatch(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .width(12.dp)
                .height(5.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
