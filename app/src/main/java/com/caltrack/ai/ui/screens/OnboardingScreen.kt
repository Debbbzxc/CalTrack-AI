package com.caltrack.ai.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.caltrack.ai.R
import com.caltrack.ai.data.UserProfile
import com.caltrack.ai.ui.components.AmbientGlassBackdrop
import com.caltrack.ai.ui.components.GlassCard
import com.caltrack.ai.ui.components.frostedBar
import com.caltrack.ai.ui.components.glassBorderColor
import com.caltrack.ai.ui.theme.EmeraldPrimary
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import com.caltrack.ai.domain.ActivityLevel
import com.caltrack.ai.domain.GoalType
import com.caltrack.ai.domain.Sex
import com.caltrack.ai.domain.TdeeCalculator
import com.caltrack.ai.domain.UnitSystem
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
    initialProfile: UserProfile,
    isEditingFromSettings: Boolean,
    onBack: (() -> Unit)? = null,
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
    val finalGoal = manualOverrideText.toIntOrNull()?.coerceIn(800, 10000)
        ?: tdeeResult.recommendedGoal
    val animatedGoal by animateIntAsState(
        targetValue = finalGoal,
        animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing),
        label = "tdeeTarget"
    )
    val numberFmt = NumberFormat.getIntegerInstance(Locale.getDefault())
    val hazeState = remember { HazeState() }

    AmbientGlassBackdrop {
    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            if (isEditingFromSettings && onBack != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .frostedBar(hazeState = hazeState, progressiveTopToBottom = true)
                ) {
                    TopAppBar(
                        title = { Text("Recalculate Goal", style = MaterialTheme.typography.titleLarge) },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent
                        ),
                        navigationIcon = {
                            IconButton(onClick = onBack) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back"
                                )
                            }
                        }
                    )
                    HorizontalDivider(thickness = 0.75.dp, color = glassBorderColor())
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = hazeState)
                .then(if (!isEditingFromSettings) Modifier.statusBarsPadding() else Modifier)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .imePadding()
                .padding(
                    start = 20.dp,
                    end = 20.dp,
                    top = innerPadding.calculateTopPadding() + 14.dp,
                    bottom = innerPadding.calculateBottomPadding() + 18.dp
                ),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            if (!isEditingFromSettings) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(EmeraldPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ic_caltrack_mark),
                            contentDescription = null,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Welcome to CalTrack AI",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Let's calculate your daily calorie target.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Metric / Imperial Toggle
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = unitSystem == UnitSystem.METRIC,
                    onClick = {
                        if (unitSystem != UnitSystem.METRIC) {
                            heightCmText = heightCm.roundToInt().toString()
                            weightKgText = weightKg.roundToInt().toString()
                            unitSystem = UnitSystem.METRIC
                        }
                    },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                ) {
                    Text("Metric (kg / cm)")
                }
                SegmentedButton(
                    selected = unitSystem == UnitSystem.IMPERIAL,
                    onClick = {
                        if (unitSystem != UnitSystem.IMPERIAL) {
                            val (ft, inch) = TdeeCalculator.cmToFeetInches(heightCm)
                            heightFtText = ft.toString()
                            heightInText = inch.toString()
                            weightLbsText = TdeeCalculator.kgToLbs(weightKg).roundToInt().toString()
                            unitSystem = UnitSystem.IMPERIAL
                        }
                    },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                ) {
                    Text("Imperial (lbs / ft)")
                }
            }

            // Sex
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Biological Sex", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Sex.entries.forEach { option ->
                        FilterChip(
                            selected = sex == option,
                            onClick = { sex = option },
                            label = { Text(option.label) }
                        )
                    }
                }
            }

            // Age, Height, Weight
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = ageText,
                    onValueChange = { ageText = it.filter(Char::isDigit).take(3) },
                    label = { Text("Age") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier.weight(0.8f)
                )
                if (unitSystem == UnitSystem.METRIC) {
                    OutlinedTextField(
                        value = heightCmText,
                        onValueChange = { heightCmText = it.filter(Char::isDigit).take(3) },
                        label = { Text("Height (cm)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = weightKgText,
                        onValueChange = { weightKgText = it.filter { c -> c.isDigit() || c == '.' }.take(5) },
                        label = { Text("Weight (kg)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Done
                        ),
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    OutlinedTextField(
                        value = heightFtText,
                        onValueChange = { heightFtText = it.filter(Char::isDigit).take(1) },
                        label = { Text("ft") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier.weight(0.65f)
                    )
                    OutlinedTextField(
                        value = heightInText,
                        onValueChange = { heightInText = it.filter(Char::isDigit).take(2) },
                        label = { Text("in") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier.weight(0.65f)
                    )
                    OutlinedTextField(
                        value = weightLbsText,
                        onValueChange = { weightLbsText = it.filter { c -> c.isDigit() || c == '.' }.take(5) },
                        label = { Text("lbs") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Done
                        ),
                        modifier = Modifier.weight(0.95f)
                    )
                }
            }

            // Activity level
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Activity Level", style = MaterialTheme.typography.labelLarge)
                ActivityLevel.entries.forEach { level ->
                    SelectableOptionCard(
                        title = level.label,
                        subtitle = level.subtitle,
                        selected = activity == level,
                        onClick = { activity = level }
                    )
                }
            }

            // Goal type
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Your Goal", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GoalType.entries.forEach { g ->
                        val isSelected = goalType == g
                        Card(
                            onClick = { goalType = g },
                            modifier = Modifier
                                .weight(1f)
                                .semantics {
                                    selected = isSelected
                                    role = Role.RadioButton
                                },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surface
                                }
                            ),
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant
                                }
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = g.label.substringBefore(" "),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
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
                                        MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Live TDEE Result Preview Card
            GlassCard(
                shape = RoundedCornerShape(28.dp),
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                emphasized = true
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Your Daily Target",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${numberFmt.format(animatedGoal)} kcal",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "BMR ${numberFmt.format(tdeeResult.bmr)} • Maintenance ${numberFmt.format(tdeeResult.tdee)} kcal/day",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedTextField(
                        value = manualOverrideText,
                        onValueChange = { manualOverrideText = it.filter(Char::isDigit).take(4) },
                        placeholder = { Text("Optional: custom kcal target") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        ),
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Button(
                onClick = {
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
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text(
                    text = if (isEditingFromSettings) "Save New Target" else "Start Tracking",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
    }
}

@Composable
private fun SelectableOptionCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    GlassCard(
        onClick = onClick,
        modifier = Modifier
            .semantics {
                this.selected = selected
                role = Role.RadioButton
            },
        shape = RoundedCornerShape(18.dp),
        containerColor = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerLowest
        },
        emphasized = selected
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = if (selected) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (selected) {
                        MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
            Icon(
                imageVector = if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.outline
                },
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
