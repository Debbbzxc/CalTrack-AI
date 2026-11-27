package com.caltrack.ai.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.caltrack.ai.data.WeightEntry
import com.caltrack.ai.domain.TdeeCalculator
import com.caltrack.ai.domain.UnitSystem
import com.caltrack.ai.ui.DayCalorieSummary
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt

private enum class HistoryTab { CALORIES, WEIGHT }

@OptIn(ExperimentalMaterial3Api::class)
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
    onBack: () -> Unit
) {
    var activeTab by rememberSaveable { mutableStateOf(HistoryTab.CALORIES) }
    var editingWeightDate by remember { mutableStateOf<LocalDate?>(null) }
    var editingWeightInitialKg by remember { mutableStateOf(defaultWeightKg) }

    val loggedDays = last7Days.filter { it.totalCalories > 0 }
    val avgCalories = if (loggedDays.isEmpty()) 0 else loggedDays.map { it.totalCalories }.average().roundToInt()
    val daysOnTarget = loggedDays.count { it.totalCalories <= dailyGoal }
    val maxChartValue = max(dailyGoal, last7Days.maxOfOrNull { it.totalCalories } ?: dailyGoal)
        .coerceAtLeast(1000) * 1.15f
    val numberFmt = NumberFormat.getIntegerInstance(Locale.getDefault())
    val today = LocalDate.now()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (activeTab == HistoryTab.CALORIES) "History" else "Weight Trend",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    if (activeTab == HistoryTab.WEIGHT) {
                        FilledTonalButton(
                            onClick = {
                                editingWeightDate = today
                                editingWeightInitialKg = weightEntries.lastOrNull()?.weightKg ?: defaultWeightKg
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Log")
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            HistoryTabToggle(
                activeTab = activeTab,
                onSelectTab = { activeTab = it }
            )

            AnimatedContent(
                targetState = activeTab,
                transitionSpec = {
                    fadeIn(tween(200)) togetherWith fadeOut(tween(150))
                },
                label = "historyTabTransition"
            ) { tab ->
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            if (tab == HistoryTab.WEIGHT) {
                WeightHistoryContent(
                    weightEntries = weightEntries,
                    unitSystem = unitSystem,
                    onLogToday = {
                        editingWeightDate = today
                        editingWeightInitialKg = weightEntries.lastOrNull()?.weightKg ?: defaultWeightKg
                    },
                    onEditEntry = { entry ->
                        editingWeightDate = LocalDate.ofEpochDay(entry.dateEpochDay)
                        editingWeightInitialKg = entry.weightKg
                    },
                    onDeleteEntry = onDeleteWeight
                )
            } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SummaryMetricCard(
                    label = "7-Day Avg",
                    value = if (loggedDays.isEmpty()) "—" else "${numberFmt.format(avgCalories)} kcal",
                    modifier = Modifier.weight(1f)
                )
                SummaryMetricCard(
                    label = "On Target",
                    value = if (loggedDays.isEmpty()) "—" else "$daysOnTarget / ${loggedDays.size} days",
                    modifier = Modifier.weight(1f)
                )
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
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
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .padding(horizontal = 10.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "Goal ${numberFmt.format(dailyGoal)} kcal",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LegendDot(color = MaterialTheme.colorScheme.primary, label = "On target")
                        LegendDot(color = MaterialTheme.colorScheme.error, label = "Over goal")
                    }

                    Spacer(modifier = Modifier.height(18.dp))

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
                                    animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
                                    label = "barHeight_${day.date}"
                                )
                                val isOver = day.totalCalories > dailyGoal
                                val isSelected = day.date == selectedDate
                                val barColor = when {
                                    day.totalCalories == 0 -> MaterialTheme.colorScheme.surfaceVariant
                                    isOver -> MaterialTheme.colorScheme.error
                                    else -> MaterialTheme.colorScheme.primary
                                }

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(12.dp))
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
                                            style = MaterialTheme.typography.labelMedium,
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
                                            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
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
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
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

            // Daily Breakdown List
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    Text(
                        text = "Daily Breakdown",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                    )
                    val dateFmt = DateTimeFormatter.ofPattern("EEE, MMM d")
                    last7Days.reversed().forEachIndexed { idx, day ->
                        if (idx > 0) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 18.dp),
                                color = MaterialTheme.colorScheme.outlineVariant
                            )
                        }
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
                        val statusBg = when {
                            day.totalCalories == 0 -> MaterialTheme.colorScheme.surfaceVariant
                            isOver -> MaterialTheme.colorScheme.errorContainer
                            else -> MaterialTheme.colorScheme.primaryContainer
                        }
                        val statusFg = when {
                            day.totalCalories == 0 -> MaterialTheme.colorScheme.onSurfaceVariant
                            isOver -> MaterialTheme.colorScheme.onErrorContainer
                            else -> MaterialTheme.colorScheme.onPrimaryContainer
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectDate(day.date) }
                                .padding(horizontal = 18.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = if (day.date == selectedDate) FontWeight.Bold else FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${numberFmt.format(day.totalCalories)} kcal",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(statusBg)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = statusText,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = statusFg
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
            }
                }
            }
        }
    }

    editingWeightDate?.let { initialDate ->
        LogWeightDialog(
            initialDate = initialDate,
            initialWeightKg = editingWeightInitialKg,
            unitSystem = unitSystem,
            onDismiss = { editingWeightDate = null },
            onSave = { date, kg ->
                onLogWeight(date, kg)
                editingWeightDate = null
            }
        )
    }
}

@Composable
private fun HistoryTabToggle(
    activeTab: HistoryTab,
    onSelectTab: (HistoryTab) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf(HistoryTab.CALORIES to "Calories (7d)", HistoryTab.WEIGHT to "Weight").forEach { (tab, label) ->
                val selected = activeTab == tab
                Surface(
                    onClick = { onSelectTab(tab) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
                    shadowElevation = if (selected) 1.dp else 0.dp
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (selected) {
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
}

@Composable
private fun WeightHistoryContent(
    weightEntries: List<WeightEntry>,
    unitSystem: UnitSystem,
    onLogToday: () -> Unit,
    onEditEntry: (WeightEntry) -> Unit,
    onDeleteEntry: (WeightEntry) -> Unit
) {
    val unitLabel = if (unitSystem == UnitSystem.METRIC) "kg" else "lbs"
    fun toDisplay(kg: Double): Double =
        if (unitSystem == UnitSystem.METRIC) kg else TdeeCalculator.kgToLbs(kg)
    fun formatWeight(kg: Double): String = String.format(Locale.getDefault(), "%.1f %s", toDisplay(kg), unitLabel)

    val latest = weightEntries.lastOrNull()
    val first = weightEntries.firstOrNull()
    val deltaDisplay = if (latest != null && first != null && weightEntries.size >= 2) {
        val diff = toDisplay(latest.weightKg) - toDisplay(first.weightKg)
        val sign = if (diff > 0.05) "+" else ""
        String.format(Locale.getDefault(), "%s%.1f %s", sign, diff, unitLabel)
    } else {
        "—"
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SummaryMetricCard(
            label = "Latest Weight",
            value = latest?.let { formatWeight(it.weightKg) } ?: "—",
            modifier = Modifier.weight(1f)
        )
        SummaryMetricCard(
            label = "Total Change",
            value = deltaDisplay,
            modifier = Modifier.weight(1f)
        )
    }

    if (weightEntries.isEmpty()) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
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
                Button(onClick = onLogToday, shape = RoundedCornerShape(14.dp)) {
                    Text("Log Weight")
                }
            }
        }
        return
    }

    // Trend Chart Card (last 30 entries)
    val chartEntries = weightEntries.takeLast(30)
    val displayValues = chartEntries.map { toDisplay(it.weightKg) }
    val minVal = displayValues.min()
    val maxVal = displayValues.max()
    val pad = ((maxVal - minVal) * 0.15).coerceAtLeast(1.0)
    val yMin = (minVal - pad).coerceAtLeast(0.0)
    val yMax = maxVal + pad
    val ySpan = (yMax - yMin).coerceAtLeast(0.1)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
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
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(14.dp))

            val lineColor = MaterialTheme.colorScheme.primary
            val surfaceColor = MaterialTheme.colorScheme.surface
            val gridColor = MaterialTheme.colorScheme.outlineVariant

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                val h = size.height
                val w = size.width
                val horizontalPadding = 16f
                val verticalPadding = 16f
                val plotW = (w - horizontalPadding * 2).coerceAtLeast(1f)
                val plotH = (h - verticalPadding * 2).coerceAtLeast(1f)

                // Subtle horizontal guide lines
                listOf(0f, 0.5f, 1f).forEach { frac ->
                    val y = verticalPadding + plotH * frac
                    drawLine(
                        color = gridColor.copy(alpha = 0.5f),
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
                            colors = listOf(lineColor.copy(alpha = 0.22f), Color.Transparent),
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

    // Weight History List
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(vertical = 8.dp)) {
            Text(
                text = "Weight Entries",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
            )
            val dateFmt = DateTimeFormatter.ofPattern("EEE, MMM d, yyyy")
            val today = LocalDate.now()
            weightEntries.reversed().forEachIndexed { idx, entry ->
                if (idx > 0) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 18.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                }
                val date = LocalDate.ofEpochDay(entry.dateEpochDay)
                val dateLabel = when (date) {
                    today -> "Today"
                    today.minusDays(1) -> "Yesterday"
                    else -> date.format(dateFmt)
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onEditEntry(entry) }
                        .padding(start = 18.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = dateLabel,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = formatWeight(entry.weightKg),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = { onDeleteEntry(entry) }) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete weight entry",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LogWeightDialog(
    initialDate: LocalDate,
    initialWeightKg: Double,
    unitSystem: UnitSystem,
    onDismiss: () -> Unit,
    onSave: (LocalDate, Double) -> Unit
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

    val parsed = weightText.toDoubleOrNull()
    val parsedKg = parsed?.let {
        if (unitSystem == UnitSystem.METRIC) it else TdeeCalculator.lbsToKg(it)
    }
    val canSave = parsedKg != null && parsedKg in 20.0..400.0
    val dateFmt = DateTimeFormatter.ofPattern("EEE, MMM d")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Weight") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { selectedDate = selectedDate.minusDays(1) }) {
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
                        enabled = selectedDate < today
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
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Done
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                enabled = canSave,
                onClick = {
                    if (canSave && parsedKg != null) {
                        onSave(selectedDate, parsedKg)
                    }
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SummaryMetricCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
