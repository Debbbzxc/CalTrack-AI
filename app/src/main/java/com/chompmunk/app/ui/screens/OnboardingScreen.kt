package com.chompmunk.app.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.chompmunk.app.data.UserProfile
import com.chompmunk.app.domain.ActivityLevel
import com.chompmunk.app.domain.GoalType
import com.chompmunk.app.domain.Sex
import com.chompmunk.app.domain.TdeeCalculator
import com.chompmunk.app.domain.UnitSystem
import com.chompmunk.app.ui.components.AnimatedMascot
import com.chompmunk.app.ui.components.IosGroupedBackdrop
import com.chompmunk.app.ui.components.IosGroupedSection
import com.chompmunk.app.ui.components.IosInsetDivider
import com.chompmunk.app.ui.components.IosSectionHeader
import com.chompmunk.app.ui.components.IosSegmentedControl
import com.chompmunk.app.ui.components.LiquidGlassBackButton
import com.chompmunk.app.ui.components.MascotMood
import com.chompmunk.app.ui.components.TopFadeBlur
import com.chompmunk.app.ui.components.iosGroupedItemShape
import com.chompmunk.app.ui.components.iosLargeTitleTopPadding
import com.chompmunk.app.ui.components.liquidGlassSurface
import com.chompmunk.app.ui.components.rememberReduceMotion
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun OnboardingScreen(
    initialProfile: UserProfile,
    isEditingFromSettings: Boolean,
    onBack: (() -> Unit)? = null,
    hazeState: HazeState = remember { HazeState() },
    onComplete: (UserProfile) -> Unit
) {
    var unitSystem by remember { mutableStateOf(initialProfile.unitSystem) }
    var sex by remember { mutableStateOf(initialProfile.sex) }
    var ageText by remember { mutableStateOf(initialProfile.age.toString()) }

    val initialFtIn = remember(initialProfile.heightCm) {
        TdeeCalculator.cmToFeetInches(initialProfile.heightCm)
    }
    var heightCmText by remember { mutableStateOf(initialProfile.heightCm.roundToInt().toString()) }
    var heightFtText by remember { mutableStateOf(initialFtIn.first.toString()) }
    var heightInText by remember { mutableStateOf(initialFtIn.second.toString()) }

    var weightKgText by remember { mutableStateOf(initialProfile.weightKg.roundToInt().toString()) }
    var weightLbsText by remember {
        mutableStateOf(TdeeCalculator.kgToLbs(initialProfile.weightKg).roundToInt().toString())
    }

    var activity by remember { mutableStateOf(initialProfile.activityLevel) }
    var goalType by remember { mutableStateOf(initialProfile.goalType) }
    var manualOverrideText by remember { mutableStateOf("") }

    val age = (ageText.toIntOrNull() ?: 28).coerceIn(13, 100)
    val heightCm = if (unitSystem == UnitSystem.METRIC) {
        (heightCmText.toDoubleOrNull() ?: 175.0).coerceIn(100.0, 240.0)
    } else {
        val ft = (heightFtText.toIntOrNull() ?: 5).coerceIn(3, 8)
        val inches = (heightInText.toIntOrNull() ?: 9).coerceIn(0, 11)
        TdeeCalculator.feetInchesToCm(ft, inches)
    }
    val weightKg = if (unitSystem == UnitSystem.METRIC) {
        (weightKgText.toDoubleOrNull() ?: 72.0).coerceIn(30.0, 300.0)
    } else {
        val lbs = (weightLbsText.toDoubleOrNull() ?: 160.0).coerceIn(66.0, 660.0)
        TdeeCalculator.lbsToKg(lbs)
    }

    val tdeeResult = TdeeCalculator.calculate(
        sex = sex,
        ageYears = age,
        heightCm = heightCm,
        weightKg = weightKg,
        activityLevel = activity,
        goalType = goalType
    )
    val customOverride = manualOverrideText.toIntOrNull()?.coerceIn(800, 10000)
    val finalGoal = customOverride ?: tdeeResult.recommendedGoal
    val reduceMotion = rememberReduceMotion()
    val animatedGoal by animateIntAsState(
        targetValue = finalGoal,
        animationSpec = tween(durationMillis = if (reduceMotion) 0 else 350, easing = FastOutSlowInEasing),
        label = "tdeeTarget"
    )
    val numberFmt = NumberFormat.getIntegerInstance(Locale.getDefault())
    val listState = rememberLazyListState()
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current

    var topBarHeightPx by remember { mutableIntStateOf(0) }
    var bottomBarHeightPx by remember { mutableIntStateOf(0) }
    val topBarHeightDp = with(density) { topBarHeightPx.toDp() }
    val bottomBarHeightDp = with(density) { bottomBarHeightPx.toDp() }
    val hasEditableTopBar = isEditingFromSettings && onBack != null

    IosGroupedBackdrop {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = hazeState),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = if (hasEditableTopBar) topBarHeightDp + 6.dp else iosLargeTitleTopPadding(),
                bottom = bottomBarHeightDp + 20.dp
            )
        ) {
            val onboardingMood = when (goalType) {
                GoalType.LOSE -> MascotMood.CELEBRATING
                GoalType.MAINTAIN -> MascotMood.WAVING
                GoalType.GAIN -> MascotMood.CHOMPING
            }

            if (!isEditingFromSettings) {
                item(key = "onboarding_header") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp)
                    ) {
                        Text(
                            text = "Set Your Daily Goal",
                            style = MaterialTheme.typography.displayLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Calculated with Mifflin-St Jeor",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            // Hero Live Daily Target Card
            item(key = "tdee_hero") {
                IosGroupedSection(shape = RoundedCornerShape(22.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clipToBounds()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Daily Calorie Target",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${numberFmt.format(animatedGoal)} kcal",
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (customOverride != null) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Custom override",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        AnimatedMascot(
                            mood = onboardingMood,
                            size = 72.dp,
                            contentDescription = "Chompmunk peeking mascot",
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .offset(x = 6.dp, y = 14.dp)
                        )
                    }
                    IosInsetDivider(startIndent = 0.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                    ) {
                        TargetBreakdownCell(
                            label = "BMR",
                            value = "${numberFmt.format(tdeeResult.bmr)} kcal",
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .width(0.5.dp)
                                .fillMaxHeight()
                                .background(MaterialTheme.colorScheme.outlineVariant)
                        )
                        TargetBreakdownCell(
                            label = "Maintenance",
                            value = "${numberFmt.format(tdeeResult.tdee)} kcal",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Profile Inset Grouped Form
            item(key = "profile_section") {
                IosSectionHeader(
                    title = "Profile",
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                IosGroupedSection {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Units",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        IosSegmentedControl(
                            options = listOf("Metric", "Imperial"),
                            selectedIndex = if (unitSystem == UnitSystem.METRIC) 0 else 1,
                            onSelect = { idx ->
                                if (idx == 0 && unitSystem != UnitSystem.METRIC) {
                                    heightCmText = heightCm.roundToInt().toString()
                                    weightKgText = weightKg.roundToInt().toString()
                                    unitSystem = UnitSystem.METRIC
                                } else if (idx == 1 && unitSystem != UnitSystem.IMPERIAL) {
                                    val (ft, inch) = TdeeCalculator.cmToFeetInches(heightCm)
                                    heightFtText = ft.toString()
                                    heightInText = inch.toString()
                                    weightLbsText = TdeeCalculator.kgToLbs(weightKg).roundToInt().toString()
                                    unitSystem = UnitSystem.IMPERIAL
                                }
                            }
                        )
                    }
                    IosInsetDivider(startIndent = 16.dp)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Biological Sex",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        IosSegmentedControl(
                            options = Sex.entries.map { it.label },
                            selectedIndex = Sex.entries.indexOf(sex),
                            onSelect = { idx -> sex = Sex.entries[idx] }
                        )
                    }
                    IosInsetDivider(startIndent = 16.dp)
                    IosNumericFormRow(
                        label = "Age",
                        value = ageText,
                        onValueChange = { ageText = it.filter(Char::isDigit).take(3) },
                        unit = "yrs",
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next
                    )
                    IosInsetDivider(startIndent = 16.dp)
                    if (unitSystem == UnitSystem.METRIC) {
                        IosNumericFormRow(
                            label = "Height",
                            value = heightCmText,
                            onValueChange = { heightCmText = it.filter(Char::isDigit).take(3) },
                            unit = "cm",
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Next
                        )
                        IosInsetDivider(startIndent = 16.dp)
                        IosNumericFormRow(
                            label = "Weight",
                            value = weightKgText,
                            onValueChange = { weightKgText = it.filter { c -> c.isDigit() || c == '.' }.take(5) },
                            unit = "kg",
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Done
                        )
                    } else {
                        IosImperialHeightRow(
                            ftValue = heightFtText,
                            onFtChange = { heightFtText = it.filter(Char::isDigit).take(1) },
                            inValue = heightInText,
                            onInChange = { heightInText = it.filter(Char::isDigit).take(2) }
                        )
                        IosInsetDivider(startIndent = 16.dp)
                        IosNumericFormRow(
                            label = "Weight",
                            value = weightLbsText,
                            onValueChange = { weightLbsText = it.filter { c -> c.isDigit() || c == '.' }.take(5) },
                            unit = "lbs",
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Done
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Goal Section
            item(key = "goal_section") {
                IosSectionHeader(
                    title = "Goal",
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                IosGroupedSection {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                    ) {
                        GoalType.entries.forEachIndexed { idx, g ->
                            if (idx > 0) {
                                Box(
                                    modifier = Modifier
                                        .width(0.5.dp)
                                        .fillMaxHeight()
                                        .background(MaterialTheme.colorScheme.outlineVariant)
                                )
                            }
                            val isSelected = goalType == g
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(
                                        if (isSelected) {
                                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                        } else {
                                            Color.Transparent
                                        }
                                    )
                                    .clickable {
                                        if (!isSelected) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            goalType = g
                                        }
                                    }
                                    .semantics {
                                        selected = isSelected
                                        role = Role.RadioButton
                                    }
                                    .padding(horizontal = 8.dp, vertical = 14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = g.label.substringBefore(" "),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                                Text(
                                    text = when (g) {
                                        GoalType.LOSE -> "-500 kcal"
                                        GoalType.MAINTAIN -> "TDEE"
                                        GoalType.GAIN -> "+300 kcal"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Activity Level Section
            item(key = "activity_header") {
                IosSectionHeader(
                    title = "Activity Level",
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            itemsIndexed(ActivityLevel.entries, key = { _, lvl -> lvl.name }) { index, level ->
                val isSelected = activity == level
                val itemShape = iosGroupedItemShape(index, ActivityLevel.entries.size)
                Surface(
                    onClick = {
                        if (!isSelected) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            activity = level
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics {
                            selected = isSelected
                            role = Role.RadioButton
                        },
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
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = level.label,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = level.subtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selected",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Custom Target Section
            item(key = "custom_target") {
                Spacer(modifier = Modifier.height(16.dp))
                IosSectionHeader(
                    title = "Custom Target",
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                IosGroupedSection {
                    IosNumericFormRow(
                        label = "Override (optional)",
                        value = manualOverrideText,
                        onValueChange = { manualOverrideText = it.filter(Char::isDigit).take(4) },
                        unit = "kcal",
                        placeholder = "Auto",
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    )
                }
            }
        }

        if (hasEditableTopBar) {
            if (topBarHeightDp > 0.dp) {
                TopFadeBlur(
                    hazeState = hazeState,
                    height = topBarHeightDp + 16.dp,
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            }
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .onSizeChanged { topBarHeightPx = it.height }
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .heightIn(min = 44.dp)
            ) {
                LiquidGlassBackButton(
                    hazeState = hazeState,
                    onClick = onBack!!,
                    modifier = Modifier.align(Alignment.CenterStart)
                )
                Text(
                    text = "Recalculate Goal",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }

        // Pinned Floating Liquid Glass Bottom Action Bar
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .onSizeChanged { bottomBarHeightPx = it.height }
                .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlassSurface(
                        hazeState = hazeState,
                        shape = RoundedCornerShape(26.dp),
                        elevated = true
                    )
                    .padding(start = 18.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${numberFmt.format(animatedGoal)} kcal/day",
                        style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = goalType.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onComplete(
                            initialProfile.copy(
                                onboardingCompleted = true,
                                dailyGoal = finalGoal,
                                unitSystem = unitSystem,
                                sex = sex,
                                age = age,
                                heightCm = heightCm,
                                weightKg = weightKg,
                                activityLevel = activity,
                                goalType = goalType
                            )
                        )
                    },
                    shape = RoundedCornerShape(999.dp),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    modifier = Modifier.height(46.dp)
                ) {
                    Text(
                        text = if (isEditingFromSettings) "Save Target" else "Start Tracking",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun TargetBreakdownCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 16.dp, vertical = 12.dp),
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
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun IosNumericFormRow(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    unit: String,
    keyboardType: KeyboardType,
    imeAction: ImeAction,
    placeholder: String? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                contentAlignment = Alignment.CenterEnd,
                modifier = Modifier
                    .widthIn(min = 72.dp)
                    .padding(vertical = 4.dp)
            ) {
                if (value.isEmpty() && placeholder != null) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        textAlign = TextAlign.End
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum",
                        textAlign = TextAlign.End,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = keyboardType,
                        imeAction = imeAction
                    ),
                    modifier = Modifier.widthIn(min = 72.dp, max = 120.dp)
                )
            }
            Text(
                text = unit,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun IosImperialHeightRow(
    ftValue: String,
    onFtChange: (String) -> Unit,
    inValue: String,
    onInChange: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "Height",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                BasicTextField(
                    value = ftValue,
                    onValueChange = onFtChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum",
                        textAlign = TextAlign.End,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier
                        .widthIn(min = 44.dp, max = 64.dp)
                        .padding(vertical = 4.dp)
                )
                Text(
                    text = "ft",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                BasicTextField(
                    value = inValue,
                    onValueChange = onInChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum",
                        textAlign = TextAlign.End,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier
                        .widthIn(min = 44.dp, max = 64.dp)
                        .padding(vertical = 4.dp)
                )
                Text(
                    text = "in",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
