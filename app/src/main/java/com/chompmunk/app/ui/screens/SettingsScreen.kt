package com.chompmunk.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.chompmunk.app.data.DEFAULT_GEMINI_MODEL
import com.chompmunk.app.data.ThemeMode
import com.chompmunk.app.domain.GeminiCalorieClient
import com.chompmunk.app.domain.TdeeCalculator
import com.chompmunk.app.domain.UnitSystem
import com.chompmunk.app.ui.ChompmunkUiState
import com.chompmunk.app.ui.components.AnimatedMascot
import com.chompmunk.app.ui.components.IosGroupedBackdrop
import com.chompmunk.app.ui.components.IosGroupedSection
import com.chompmunk.app.ui.components.IosInsetDivider
import com.chompmunk.app.ui.components.IosSectionFooter
import com.chompmunk.app.ui.components.IosSectionHeader
import com.chompmunk.app.ui.components.IosSegmentedControl
import com.chompmunk.app.ui.components.LiquidGlassBackButton
import com.chompmunk.app.ui.components.MascotMood
import com.chompmunk.app.ui.components.TopFadeBlur
import com.chompmunk.app.ui.components.iosLargeTitleTopPadding
import com.chompmunk.app.ui.components.rememberReduceMotion
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

private const val GEMINI_API_KEYS_URL = "https://aistudio.google.com/app/api-keys"
private const val GITHUB_REPO_URL = "https://github.com/Debbbzxc/Chompmunk"
private const val GITHUB_PROFILE_URL = "https://github.com/Debbbzxc"

private enum class SettingsSection(val title: String) {
    MENU("Settings"),
    PROFILE("Profile"),
    GEMINI_AI("Gemini AI"),
    CLOUD_SYNC("Cloud Sync & Backup"),
    ABOUT("About")
}

@Composable
fun SettingsScreen(
    state: ChompmunkUiState,
    onUpdateGoal: (Int) -> Unit,
    onUpdateThemeMode: (ThemeMode) -> Unit,
    onUpdateApiKey: (String) -> Unit,
    onUpdateGeminiModel: (String) -> Unit,
    onSyncEncryptedApiKey: suspend (String, String) -> Result<String>,
    onRestoreEncryptedApiKey: suspend (String) -> Result<String>,
    onDeleteSyncedApiKey: suspend () -> Result<String>,
    onRecalculateTdee: () -> Unit,
    onSignOutCloud: () -> Unit,
    onSyncCloudNow: suspend () -> Result<String>,
    onBuildJsonExport: suspend () -> String,
    onBuildCsvExport: suspend () -> String,
    onImportBackup: suspend (String) -> Result<String>,
    onBack: () -> Unit = {},
    hazeState: HazeState = remember { HazeState() },
    bottomTabBarClearance: Dp = 0.dp,
    onSubSectionChanged: (Boolean) -> Unit = {}
) {
    var activeSection by rememberSaveable { mutableStateOf(SettingsSection.MENU) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val reduceMotion = rememberReduceMotion()
    val density = LocalDensity.current

    LaunchedEffect(activeSection) {
        onSubSectionChanged(activeSection != SettingsSection.MENU)
    }

    fun showFeedback(message: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    BackHandler(enabled = activeSection != SettingsSection.MENU) {
        activeSection = SettingsSection.MENU
    }

    var topBarHeightPx by remember { mutableIntStateOf(0) }
    val topBarHeightDp = with(density) { topBarHeightPx.toDp() }
    val menuListState = rememberLazyListState()
    val isMenuScrolled by remember {
        derivedStateOf {
            menuListState.firstVisibleItemIndex > 0 || menuListState.firstVisibleItemScrollOffset > 28
        }
    }
    val showTopBlur = activeSection != SettingsSection.MENU || isMenuScrolled

    IosGroupedBackdrop {
        AnimatedContent(
            targetState = activeSection,
            modifier = Modifier.fillMaxSize(),
            transitionSpec = {
                val duration = if (reduceMotion) 0 else 240
                when {
                    !reduceMotion && targetState != SettingsSection.MENU ->
                        (slideInHorizontally(tween(duration)) { it } + fadeIn(tween(duration))) togetherWith
                            (slideOutHorizontally(tween(duration)) { -it / 4 } + fadeOut(tween(150)))
                    !reduceMotion && targetState == SettingsSection.MENU ->
                        (slideInHorizontally(tween(duration)) { -it / 4 } + fadeIn(tween(duration))) togetherWith
                            (slideOutHorizontally(tween(duration)) { it } + fadeOut(tween(150)))
                    else ->
                        fadeIn(tween(if (reduceMotion) 0 else 160)) togetherWith
                            fadeOut(tween(if (reduceMotion) 0 else 120))
                }
            },
            label = "settingsSectionTransition"
        ) { section ->
            val sectionListState = if (section == SettingsSection.MENU) menuListState else rememberLazyListState()
            LazyColumn(
                state = sectionListState,
                modifier = Modifier
                    .fillMaxSize()
                    .hazeSource(state = hazeState),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = if (section == SettingsSection.MENU) iosLargeTitleTopPadding() else topBarHeightDp + 6.dp,
                    bottom = bottomTabBarClearance + 24.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (section) {
                    SettingsSection.MENU -> {
                        item(key = "menu_title") {
                            Text(
                                text = "Settings",
                                style = MaterialTheme.typography.displayLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }
                        item(key = "menu_content") {
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                SettingsMenuList(
                                    state = state,
                                    onUpdateThemeMode = onUpdateThemeMode,
                                    onSelectSection = { activeSection = it }
                                )
                            }
                        }
                        item(key = "menu_sign_out") {
                            IosGroupedSection {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 50.dp)
                                        .clickable(enabled = !state.cloudSync.isSyncing) {
                                            onSignOutCloud()
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Sign Out",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (state.cloudSync.isSyncing) {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        } else {
                                            MaterialTheme.colorScheme.error
                                        }
                                    )
                                }
                            }
                        }
                    }

                    SettingsSection.PROFILE -> {
                        item(key = "profile_content") {
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                ProfileSectionContent(
                                    state = state,
                                    onUpdateGoal = onUpdateGoal,
                                    onRecalculateTdee = onRecalculateTdee,
                                    onFeedback = ::showFeedback
                                )
                            }
                        }
                    }

                    SettingsSection.GEMINI_AI -> {
                        item(key = "gemini_content") {
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                GeminiAiSectionContent(
                                    state = state,
                                    onUpdateApiKey = onUpdateApiKey,
                                    onUpdateGeminiModel = onUpdateGeminiModel,
                                    onSyncEncryptedApiKey = onSyncEncryptedApiKey,
                                    onRestoreEncryptedApiKey = onRestoreEncryptedApiKey,
                                    onDeleteSyncedApiKey = onDeleteSyncedApiKey,
                                    onFeedback = ::showFeedback
                                )
                            }
                        }
                    }

                    SettingsSection.CLOUD_SYNC -> {
                        item(key = "cloud_content") {
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                CloudSyncSectionContent(
                                    state = state,
                                    onSyncCloudNow = onSyncCloudNow,
                                    onBuildJsonExport = onBuildJsonExport,
                                    onBuildCsvExport = onBuildCsvExport,
                                    onImportBackup = onImportBackup,
                                    onFeedback = ::showFeedback
                                )
                            }
                        }
                    }

                    SettingsSection.ABOUT -> {
                        item(key = "about_content") {
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                AboutSectionContent(
                                    onFeedback = ::showFeedback
                                )
                            }
                        }
                    }
                }
            }
        }

        if (showTopBlur && topBarHeightDp > 0.dp) {
            TopFadeBlur(
                hazeState = hazeState,
                height = topBarHeightDp + 16.dp,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }

        SettingsTopBar(
            hazeState = hazeState,
            activeSection = activeSection,
            isMenuScrolled = isMenuScrolled,
            onBackToMenu = { activeSection = SettingsSection.MENU },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .onSizeChanged { topBarHeightPx = it.height }
        )

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = bottomTabBarClearance + 12.dp)
                .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
        )
    }
}

@Composable
private fun SettingsTopBar(
    hazeState: HazeState,
    activeSection: SettingsSection,
    isMenuScrolled: Boolean,
    onBackToMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val inSubSection = activeSection != SettingsSection.MENU
    Box(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .heightIn(min = 44.dp)
    ) {
        if (inSubSection) {
            LiquidGlassBackButton(
                hazeState = hazeState,
                onClick = onBackToMenu,
                modifier = Modifier.align(Alignment.CenterStart)
            )
            Text(
                text = activeSection.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.align(Alignment.Center)
            )
        } else {
            AnimatedVisibility(
                visible = isMenuScrolled,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.CenterStart)
            ) {
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun SettingsMenuList(
    state: ChompmunkUiState,
    onUpdateThemeMode: (ThemeMode) -> Unit,
    onSelectSection: (SettingsSection) -> Unit
) {
    val numberFmt = NumberFormat.getIntegerInstance(Locale.getDefault())
    val email = state.cloudSync.userEmail
    val goalSummary = "Daily goal · ${numberFmt.format(state.profile.dailyGoal)} kcal"

    val hasKey = state.effectiveApiKey.isNotBlank()
    val modelLabel = GeminiCalorieClient.formatModelDisplayName(state.profile.geminiModel)
    val geminiSubtitle = "$modelLabel · ${if (hasKey) "Key active" else "Key not set"}"

    val sync = state.cloudSync
    val syncSubtitle = when {
        !sync.isConfigured -> "Setup needed"
        sync.lastSyncedAtMillis != null -> {
            val formatted = DateTimeFormatter.ofPattern("MMM d, HH:mm")
                .withZone(ZoneId.systemDefault())
                .format(Instant.ofEpochMilli(sync.lastSyncedAtMillis))
            "Last synced $formatted"
        }
        sync.isSignedIn -> "Connected · Backup & export"
        else -> "Signed out"
    }

    // Account & Profile summary card (Apple Account style)
    IosGroupedSection {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onSelectSection(SettingsSection.PROFILE) }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.tertiaryContainer,
                                MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                AnimatedMascot(
                    mood = MascotMood.CHOMPING,
                    size = 44.dp,
                    contentDescription = "Profile mascot"
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = email ?: "Chompmunk Account",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = goalSummary,
                    style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                modifier = Modifier.size(18.dp)
            )
        }
    }

    // Appearance (Light / Dark / System)
    IosSectionHeader(title = "Appearance")
    IosGroupedSection {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.tertiaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (state.profile.themeMode == ThemeMode.LIGHT) {
                            Icons.Rounded.LightMode
                        } else {
                            Icons.Rounded.DarkMode
                        },
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Theme",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = state.profile.themeMode.label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IosSegmentedControl(
                options = ThemeMode.entries.map { it.label },
                selectedIndex = ThemeMode.entries.indexOf(state.profile.themeMode),
                onSelect = { idx -> onUpdateThemeMode(ThemeMode.entries[idx]) }
            )
        }
    }

    // AI & Data
    IosSectionHeader(title = "AI & Data")
    IosGroupedSection {
        SettingsMenuRow(
            icon = Icons.Rounded.Tune,
            title = "Gemini AI",
            subtitle = geminiSubtitle,
            badgeContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
            badgeContentColor = MaterialTheme.colorScheme.tertiary,
            onClick = { onSelectSection(SettingsSection.GEMINI_AI) }
        )
        IosInsetDivider(startIndent = 66.dp)
        SettingsMenuRow(
            icon = Icons.Rounded.CloudDone,
            title = "Cloud Sync & Backup",
            subtitle = syncSubtitle,
            badgeContainerColor = MaterialTheme.colorScheme.secondaryContainer,
            badgeContentColor = MaterialTheme.colorScheme.secondary,
            onClick = { onSelectSection(SettingsSection.CLOUD_SYNC) }
        )
    }

    // About
    IosGroupedSection {
        SettingsMenuRow(
            icon = Icons.Rounded.Info,
            title = "About Chompmunk",
            subtitle = "Privacy, formulas & open source",
            badgeContainerColor = MaterialTheme.colorScheme.primaryContainer,
            badgeContentColor = MaterialTheme.colorScheme.primary,
            onClick = { onSelectSection(SettingsSection.ABOUT) }
        )
    }
}

@Composable
private fun SettingsMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badgeContainerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    badgeContentColor: Color = MaterialTheme.colorScheme.primary,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(badgeContainerColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = badgeContentColor,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun ProfileSectionContent(
    state: ChompmunkUiState,
    onUpdateGoal: (Int) -> Unit,
    onRecalculateTdee: () -> Unit,
    onFeedback: (String) -> Unit
) {
    var goalText by remember(state.profile.dailyGoal) {
        mutableStateOf(state.profile.dailyGoal.toString())
    }
    var goalError by remember { mutableStateOf<String?>(null) }

    val profile = state.profile
    val heightDisplay = if (profile.unitSystem == UnitSystem.METRIC) {
        "${profile.heightCm.roundToInt()} cm"
    } else {
        val (ft, inch) = TdeeCalculator.cmToFeetInches(profile.heightCm)
        "${ft}'${inch}\""
    }
    val weightDisplay = if (profile.unitSystem == UnitSystem.METRIC) {
        String.format(Locale.getDefault(), "%.1f kg", profile.weightKg)
    } else {
        String.format(Locale.getDefault(), "%.1f lbs", TdeeCalculator.kgToLbs(profile.weightKg))
    }

    IosSectionHeader(title = "Account")
    IosGroupedSection {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = state.cloudSync.userEmail ?: "No email linked",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.width(8.dp))
            InlineStatusText(
                active = state.cloudSync.isSignedIn,
                label = if (state.cloudSync.isSignedIn) "Signed in" else "Signed out"
            )
        }
    }

    IosSectionHeader(title = "Body Stats")
    IosGroupedSection {
        ProfileStatRow("Biological Sex", profile.sex.label)
        IosInsetDivider(startIndent = 16.dp)
        ProfileStatRow("Age", "${profile.age} years")
        IosInsetDivider(startIndent = 16.dp)
        ProfileStatRow("Height", heightDisplay)
        IosInsetDivider(startIndent = 16.dp)
        ProfileStatRow("Weight", weightDisplay)
        IosInsetDivider(startIndent = 16.dp)
        ProfileStatRow("Activity", profile.activityLevel.label)
        IosInsetDivider(startIndent = 16.dp)
        ProfileStatRow("Goal", profile.goalType.label)
    }

    IosSectionHeader(title = "Daily Calorie Goal")
    IosGroupedSection {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = goalText,
                onValueChange = {
                    goalText = it.filter(Char::isDigit).take(4)
                    goalError = null
                },
                label = { Text("Calories per day (kcal)") },
                isError = goalError != null,
                supportingText = goalError?.let { err -> { Text(err) } },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    val parsed = goalText.toIntOrNull()
                    if (parsed != null && parsed in 800..10000) {
                        goalError = null
                        onUpdateGoal(parsed)
                        onFeedback("Daily goal updated to $parsed kcal.")
                    } else {
                        goalError = "Enter a goal between 800 and 10,000 kcal."
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Save Goal", maxLines = 1)
            }
            OutlinedButton(
                onClick = onRecalculateTdee,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Recalculate TDEE", maxLines = 1)
            }
        }
    }
}

@Composable
private fun ProfileStatRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge.copy(fontFeatureSettings = "tnum"),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun GeminiAiSectionContent(
    state: ChompmunkUiState,
    onUpdateApiKey: (String) -> Unit,
    onUpdateGeminiModel: (String) -> Unit,
    onSyncEncryptedApiKey: suspend (String, String) -> Result<String>,
    onRestoreEncryptedApiKey: suspend (String) -> Result<String>,
    onDeleteSyncedApiKey: suspend () -> Result<String>,
    onFeedback: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    val uriHandler = LocalUriHandler.current
    var apiKeyText by remember(state.profile.customApiKey) {
        mutableStateOf(state.profile.customApiKey)
    }
    var showKey by remember { mutableStateOf(false) }

    var syncPassphrase by remember { mutableStateOf("") }
    var showPassphrase by remember { mutableStateOf(false) }
    var syncKeyBusy by remember { mutableStateOf(false) }
    var syncKeyError by remember { mutableStateOf<String?>(null) }

    var modelText by remember(state.profile.geminiModel) {
        mutableStateOf(state.profile.geminiModel)
    }
    var modelError by remember { mutableStateOf<String?>(null) }

    val hasKey = state.effectiveApiKey.isNotBlank()
    val keyStatus = when {
        state.profile.customApiKey.isNotBlank() -> "Custom key saved on device"
        state.hasBuildConfigKey -> "Loaded from local.properties"
        else -> "Add a Gemini API key to enable AI logging"
    }

    IosSectionHeader(title = "Gemini Model")
    IosGroupedSection {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Defaults to $DEFAULT_GEMINI_MODEL. Enter any Gemini API model ID to override.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = modelText,
                onValueChange = {
                    modelText = it
                    modelError = null
                },
                label = { Text("Model ID") },
                placeholder = { Text(DEFAULT_GEMINI_MODEL) },
                isError = modelError != null,
                supportingText = modelError?.let { err -> { Text(err) } },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        modelText = DEFAULT_GEMINI_MODEL
                        modelError = null
                        onUpdateGeminiModel(DEFAULT_GEMINI_MODEL)
                        onFeedback("Model reset to $DEFAULT_GEMINI_MODEL.")
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Reset")
                }
                Button(
                    onClick = {
                        runCatching { GeminiCalorieClient.normalizeModelId(modelText) }
                            .onSuccess { normalized ->
                                modelText = normalized
                                modelError = null
                                onUpdateGeminiModel(normalized)
                                onFeedback("Model set to $normalized.")
                            }
                            .onFailure { err ->
                                modelError = err.message
                            }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Save Model")
                }
            }
        }
    }

    IosSectionHeader(
        title = "Gemini API Key",
        trailing = {
            InlineStatusText(active = hasKey, label = if (hasKey) "Active" else "Not set")
        }
    )
    IosGroupedSection {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = keyStatus,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(
                onClick = {
                    runCatching { uriHandler.openUri(GEMINI_API_KEYS_URL) }
                        .onFailure { onFeedback("Could not open browser.") }
                },
                contentPadding = PaddingValues(horizontal = 0.dp, vertical = 4.dp)
            ) {
                Text("Get a Gemini API key in Google AI Studio")
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
            OutlinedTextField(
                value = apiKeyText,
                onValueChange = { apiKeyText = it },
                label = { Text("API Key") },
                placeholder = { Text("AIza...") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                visualTransformation = if (showKey) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                trailingIcon = {
                    IconButton(
                        onClick = { showKey = !showKey },
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            imageVector = if (showKey) {
                                Icons.Rounded.VisibilityOff
                            } else {
                                Icons.Rounded.Visibility
                            },
                            contentDescription = if (showKey) "Hide API key" else "Show API key"
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        apiKeyText = ""
                        onUpdateApiKey("")
                        onFeedback("Custom API key cleared.")
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Clear")
                }
                Button(
                    onClick = {
                        onUpdateApiKey(apiKeyText)
                        onFeedback("Gemini API key saved on device.")
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Save Key")
                }
            }
        }
    }
    IosSectionFooter(text = "Encrypted locally via Android Keystore (AES-256-GCM).")

    if (state.cloudSync.isSignedIn) {
        val sync = state.cloudSync
        val syncedLabel = sync.syncedApiKeyUpdatedAtMillis?.let { millis ->
            val formatted = DateTimeFormatter.ofPattern("MMM d, HH:mm")
                .withZone(ZoneId.systemDefault())
                .format(Instant.ofEpochMilli(millis))
            "Encrypted copy synced $formatted. Enter your passphrase to restore on any device."
        } ?: "Optionally encrypt your API key with a sync passphrase so you can restore it on another device. Only ciphertext is stored in Firestore."

        IosSectionHeader(
            title = "Encrypted Key Sync",
            trailing = {
                InlineStatusText(
                    active = sync.hasSyncedApiKey,
                    label = if (sync.hasSyncedApiKey) "Synced" else "Local only"
                )
            }
        )
        IosGroupedSection {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = syncedLabel,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = syncPassphrase,
                    onValueChange = {
                        syncPassphrase = it
                        syncKeyError = null
                    },
                    label = { Text("Sync Passphrase (6+ chars)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    enabled = !syncKeyBusy,
                    isError = syncKeyError != null,
                    supportingText = syncKeyError?.let { err -> { Text(err) } },
                    visualTransformation = if (showPassphrase) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    trailingIcon = {
                        IconButton(
                            onClick = { showPassphrase = !showPassphrase },
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(
                                imageVector = if (showPassphrase) {
                                    Icons.Rounded.VisibilityOff
                                } else {
                                    Icons.Rounded.Visibility
                                },
                                contentDescription = if (showPassphrase) "Hide passphrase" else "Show passphrase"
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (sync.hasSyncedApiKey) {
                        OutlinedButton(
                            onClick = {
                                syncKeyError = null
                                syncKeyBusy = true
                                scope.launch {
                                    onRestoreEncryptedApiKey(syncPassphrase)
                                        .onSuccess { msg ->
                                            syncPassphrase = ""
                                            onFeedback(msg)
                                        }
                                        .onFailure { err ->
                                            syncKeyError = err.message ?: "Could not restore key."
                                        }
                                    syncKeyBusy = false
                                }
                            },
                            enabled = !syncKeyBusy && syncPassphrase.isNotEmpty(),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = "Restore Key",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    Button(
                        onClick = {
                            syncKeyError = null
                            syncKeyBusy = true
                            scope.launch {
                                onSyncEncryptedApiKey(apiKeyText, syncPassphrase)
                                    .onSuccess { msg ->
                                        syncPassphrase = ""
                                        onFeedback(msg)
                                    }
                                    .onFailure { err ->
                                        syncKeyError = err.message ?: "Could not sync key."
                                    }
                                syncKeyBusy = false
                            }
                        },
                        enabled = !syncKeyBusy && apiKeyText.isNotBlank() && syncPassphrase.length >= 6,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        if (syncKeyBusy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Text(
                                text = if (sync.hasSyncedApiKey) "Update Cloud Key" else "Encrypt & Sync",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
                if (sync.hasSyncedApiKey) {
                    OutlinedButton(
                        onClick = {
                            syncKeyError = null
                            syncKeyBusy = true
                            scope.launch {
                                onDeleteSyncedApiKey()
                                    .onSuccess { msg -> onFeedback(msg) }
                                    .onFailure { err -> syncKeyError = err.message ?: "Could not delete cloud key." }
                                syncKeyBusy = false
                            }
                        },
                        enabled = !syncKeyBusy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Remove Synced Key from Cloud", maxLines = 1)
                    }
                }
            }
        }
        IosSectionFooter(
            text = "If you forget your sync passphrase, re-enter your Gemini key above and tap Update Cloud Key."
        )
    }
}

@Composable
private fun CloudSyncSectionContent(
    state: ChompmunkUiState,
    onSyncCloudNow: suspend () -> Result<String>,
    onBuildJsonExport: suspend () -> String,
    onBuildCsvExport: suspend () -> String,
    onImportBackup: suspend (String) -> Result<String>,
    onFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sync = state.cloudSync

    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            runCatching {
                val json = onBuildJsonExport()
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    } ?: error("Could not open destination file.")
                }
            }.onSuccess {
                onFeedback("Exported full JSON backup.")
            }.onFailure { err ->
                onFeedback(err.message ?: "Export failed.")
            }
        }
    }

    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            runCatching {
                val csv = onBuildCsvExport()
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(csv.toByteArray(Charsets.UTF_8))
                    } ?: error("Could not open destination file.")
                }
            }.onSuccess {
                onFeedback("Exported food log as CSV.")
            }.onFailure { err ->
                onFeedback(err.message ?: "Export failed.")
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val result = runCatching {
                val raw = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)
                        ?.use { it.readText() }
                        ?: error("Could not read selected file.")
                }
                onImportBackup(raw).getOrThrow()
            }
            result.onSuccess { msg -> onFeedback(msg) }
                .onFailure { err -> onFeedback(err.message ?: "Import failed.") }
        }
    }

    IosSectionHeader(
        title = "Cloud Sync (Firestore)",
        trailing = {
            InlineStatusText(
                active = sync.isSignedIn,
                label = when {
                    !sync.isConfigured -> "Setup needed"
                    sync.isSignedIn -> "Connected"
                    else -> "Signed out"
                }
            )
        }
    )
    IosGroupedSection {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (!sync.isConfigured) {
                Text(
                    text = "Add app/google-services.json from your Firebase project and rebuild to enable cloud sync.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                val lastSyncedText = sync.lastSyncedAtMillis?.let { millis ->
                    val formatted = DateTimeFormatter.ofPattern("MMM d, HH:mm")
                        .withZone(ZoneId.systemDefault())
                        .format(Instant.ofEpochMilli(millis))
                    "Last synced: $formatted"
                } ?: "Auto-syncs food logs, weight history, profile, and Gemini model (API key sync is optional & passphrase-encrypted)."
                Text(
                    text = "Syncing as ${sync.userEmail}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = lastSyncedText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                sync.error?.let { err ->
                    Text(
                        text = err,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                Button(
                    onClick = {
                        scope.launch {
                            onSyncCloudNow()
                                .onSuccess { onFeedback(it) }
                                .onFailure { onFeedback(it.message ?: "Sync failed.") }
                        }
                    },
                    enabled = !sync.isSyncing && sync.isSignedIn,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    if (sync.isSyncing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text("Sync Now")
                    }
                }
            }
        }
    }

    IosSectionHeader(title = "Data Backup & Export")
    IosGroupedSection {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        exportJsonLauncher.launch("chompmunk-backup-${LocalDate.now()}.json")
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Export JSON")
                }
                OutlinedButton(
                    onClick = {
                        exportCsvLauncher.launch("chompmunk-food-${LocalDate.now()}.csv")
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Export CSV")
                }
            }
            Button(
                onClick = {
                    importLauncher.launch(
                        arrayOf(
                            "application/json",
                            "text/csv",
                            "text/comma-separated-values",
                            "text/plain",
                            "*/*"
                        )
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Import JSON / CSV")
            }
        }
    }
    IosSectionFooter(
        text = "Export your diary and weight history as JSON (full backup) or CSV (food log). API keys are never included."
    )
}

@Composable
private fun AboutSectionContent(
    onFeedback: (String) -> Unit
) {
    val uriHandler = LocalUriHandler.current

    fun openLink(url: String) {
        runCatching { uriHandler.openUri(url) }
            .onFailure { onFeedback("Could not open browser.") }
    }

    IosGroupedSection {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.72f)),
                contentAlignment = Alignment.Center
            ) {
                AnimatedMascot(
                    mood = MascotMood.CHOMPING,
                    size = 76.dp,
                    contentDescription = "Chompmunk mascot"
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Chompmunk",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "AI Calorie & Weight Tracker",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    IosSectionHeader(title = "Privacy & Security")
    IosGroupedSection {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AboutInfoRow(
                title = "Local-first storage",
                body = "Your food diary, weight history, and profile preferences are stored locally on your device using Android Room and DataStore so logging works fast and offline."
            )
            IosInsetDivider(startIndent = 0.dp)
            AboutInfoRow(
                title = "API key encryption",
                body = "Your Gemini API key is encrypted at rest via Android Keystore (AES-256-GCM) and is never included in JSON/CSV exports. If you enable Encrypted Key Sync, it is encrypted client-side with your passphrase (PBKDF2-HMAC-SHA256 + AES-256-GCM) so only ciphertext is stored in Firestore."
            )
            IosInsetDivider(startIndent = 0.dp)
            AboutInfoRow(
                title = "Network & cloud sync",
                body = "Chompmunk only contacts generativelanguage.googleapis.com when you submit a meal prompt, and Firebase Authentication/Firestore to sync your account data. There are no ads, trackers, or third-party analytics SDKs."
            )
            IosInsetDivider(startIndent = 0.dp)
            AboutInfoRow(
                title = "Data control",
                body = "Export your full backup as JSON or food log as CSV anytime from Cloud Sync, or delete your synced cloud API key whenever you choose."
            )
        }
    }

    IosSectionHeader(title = "Sources & Formulas")
    IosGroupedSection {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AboutInfoRow(
                title = "BMR & TDEE calculation",
                body = "Daily calorie targets use the Mifflin-St Jeor (1990) Basal Metabolic Rate equation scaled by standard activity multipliers (Sedentary 1.2x through Very Active 1.9x), adjusted for your weight goal with a 1,200 kcal/day minimum safety floor."
            )
            IosInsetDivider(startIndent = 0.dp)
            AboutInfoRow(
                title = "AI calorie estimation",
                body = "Natural-language meal prompts are parsed by Google Gemini using USDA FoodData Central-aligned reference portions. Estimates are approximations for personal tracking and are not medical or dietary advice."
            )
        }
    }

    IosSectionHeader(title = "Open Source & Developer")
    IosGroupedSection {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Chompmunk is open source. View the code, report issues, or explore more projects on GitHub.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedButton(
                onClick = { openLink(GITHUB_REPO_URL) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("GitHub Repository (Debbbzxc/Chompmunk)", maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
            OutlinedButton(
                onClick = { openLink(GITHUB_PROFILE_URL) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("GitHub Profile (@Debbbzxc)", maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun InlineStatusText(active: Boolean, label: String) {
    val color = if (active) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = if (active) Icons.Rounded.CheckCircle else Icons.Rounded.Info,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(15.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            color = color
        )
    }
}

@Composable
private fun AboutInfoRow(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
