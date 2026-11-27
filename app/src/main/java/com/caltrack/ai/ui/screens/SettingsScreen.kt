package com.caltrack.ai.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.caltrack.ai.data.DEFAULT_GEMINI_MODEL
import com.caltrack.ai.domain.GeminiCalorieClient
import com.caltrack.ai.domain.TdeeCalculator
import com.caltrack.ai.domain.UnitSystem
import com.caltrack.ai.ui.CalTrackUiState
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

private val MODEL_PRESETS = listOf(
    "gemini-3.5-flash-lite" to "Gemini 3.5 Flash-Lite",
    "gemini-2.5-flash-lite" to "Gemini 2.5 Flash-Lite",
    "gemini-2.5-flash" to "Gemini 2.5 Flash",
    "gemini-2.5-pro" to "Gemini 2.5 Pro"
)

private enum class SettingsSection(val title: String) {
    MENU("Settings"),
    PROFILE("Profile"),
    GEMINI_AI("Gemini AI"),
    CLOUD_SYNC("Cloud Sync"),
    PRIVACY("Privacy & Sources")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    state: CalTrackUiState,
    onUpdateGoal: (Int) -> Unit,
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
    onBack: () -> Unit
) {
    var activeSection by rememberSaveable { mutableStateOf(SettingsSection.MENU) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun showFeedback(message: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    BackHandler(enabled = activeSection != SettingsSection.MENU) {
        activeSection = SettingsSection.MENU
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    AnimatedContent(
                        targetState = activeSection.title,
                        transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(140)) },
                        label = "settingsTitle"
                    ) { title ->
                        Text(title, style = MaterialTheme.typography.titleLarge)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (activeSection == SettingsSection.MENU) {
                                onBack()
                            } else {
                                activeSection = SettingsSection.MENU
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        AnimatedContent(
            targetState = activeSection,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            transitionSpec = {
                fadeIn(tween(200)) togetherWith fadeOut(tween(150))
            },
            label = "settingsSectionTransition"
        ) { section ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (section) {
                    SettingsSection.MENU -> SettingsMenuList(
                        state = state,
                        onSelectSection = { activeSection = it }
                    )

                    SettingsSection.PROFILE -> ProfileSectionContent(
                        state = state,
                        onUpdateGoal = onUpdateGoal,
                        onRecalculateTdee = onRecalculateTdee,
                        onSignOutCloud = onSignOutCloud,
                        onFeedback = ::showFeedback
                    )

                    SettingsSection.GEMINI_AI -> GeminiAiSectionContent(
                        state = state,
                        onUpdateApiKey = onUpdateApiKey,
                        onUpdateGeminiModel = onUpdateGeminiModel,
                        onSyncEncryptedApiKey = onSyncEncryptedApiKey,
                        onRestoreEncryptedApiKey = onRestoreEncryptedApiKey,
                        onDeleteSyncedApiKey = onDeleteSyncedApiKey,
                        onFeedback = ::showFeedback
                    )

                    SettingsSection.CLOUD_SYNC -> CloudSyncSectionContent(
                        state = state,
                        onSyncCloudNow = onSyncCloudNow,
                        onBuildJsonExport = onBuildJsonExport,
                        onBuildCsvExport = onBuildCsvExport,
                        onImportBackup = onImportBackup,
                        onFeedback = ::showFeedback
                    )

                    SettingsSection.PRIVACY -> PrivacySectionContent()
                }
            }
        }
    }
}

@Composable
private fun SettingsMenuList(
    state: CalTrackUiState,
    onSelectSection: (SettingsSection) -> Unit
) {
    val numberFmt = NumberFormat.getIntegerInstance(Locale.getDefault())
    val email = state.cloudSync.userEmail ?: "Signed in"
    val goalSummary = "${numberFmt.format(state.profile.dailyGoal)} kcal/day"

    val hasKey = state.effectiveApiKey.isNotBlank()
    val geminiSubtitle = "${state.profile.geminiModel} • ${if (hasKey) "Key active" else "Key not set"}"

    val sync = state.cloudSync
    val syncSubtitle = when {
        !sync.isConfigured -> "Setup needed"
        sync.lastSyncedAtMillis != null -> {
            val formatted = DateTimeFormatter.ofPattern("MMM d, HH:mm")
                .withZone(ZoneId.systemDefault())
                .format(Instant.ofEpochMilli(sync.lastSyncedAtMillis))
            "Last synced $formatted"
        }
        sync.isSignedIn -> "Connected • Backup & export"
        else -> "Signed out"
    }

    SettingsMenuCard(
        icon = Icons.Rounded.Person,
        title = "Profile",
        subtitle = "$email • $goalSummary",
        onClick = { onSelectSection(SettingsSection.PROFILE) }
    )
    SettingsMenuCard(
        icon = Icons.Rounded.AutoAwesome,
        title = "Gemini AI",
        subtitle = geminiSubtitle,
        onClick = { onSelectSection(SettingsSection.GEMINI_AI) }
    )
    SettingsMenuCard(
        icon = Icons.Rounded.CloudDone,
        title = "Cloud Sync",
        subtitle = syncSubtitle,
        onClick = { onSelectSection(SettingsSection.CLOUD_SYNC) }
    )
    SettingsMenuCard(
        icon = Icons.Rounded.Lock,
        title = "Privacy & Sources",
        subtitle = "Local encryption, network & TDEE formula",
        onClick = { onSelectSection(SettingsSection.PRIVACY) }
    )
}

@Composable
private fun SettingsMenuCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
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
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ProfileSectionContent(
    state: CalTrackUiState,
    onUpdateGoal: (Int) -> Unit,
    onRecalculateTdee: () -> Unit,
    onSignOutCloud: () -> Unit,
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

    // Account Card
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Account", style = MaterialTheme.typography.titleMedium)
                StatusPill(
                    active = state.cloudSync.isSignedIn,
                    label = if (state.cloudSync.isSignedIn) "Signed in" else "Signed out"
                )
            }
            Text(
                text = state.cloudSync.userEmail ?: "No email linked",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            OutlinedButton(
                onClick = onSignOutCloud,
                enabled = !state.cloudSync.isSyncing,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Sign Out")
            }
        }
    }

    // Body Stats & Daily Calorie Goal
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Body Stats & Daily Goal", style = MaterialTheme.typography.titleMedium)

            ProfileStatRow("Biological Sex", profile.sex.label)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            ProfileStatRow("Age", "${profile.age} years")
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            ProfileStatRow("Height", heightDisplay)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            ProfileStatRow("Weight", weightDisplay)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            ProfileStatRow("Activity", profile.activityLevel.label)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            ProfileStatRow("Goal", profile.goalType.label)

            Spacer(modifier = Modifier.height(2.dp))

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
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GeminiAiSectionContent(
    state: CalTrackUiState,
    onUpdateApiKey: (String) -> Unit,
    onUpdateGeminiModel: (String) -> Unit,
    onSyncEncryptedApiKey: suspend (String, String) -> Result<String>,
    onRestoreEncryptedApiKey: suspend (String) -> Result<String>,
    onDeleteSyncedApiKey: suspend () -> Result<String>,
    onFeedback: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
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
    var modelDropdownExpanded by remember { mutableStateOf(false) }

    val hasKey = state.effectiveApiKey.isNotBlank()
    val keyStatus = when {
        state.profile.customApiKey.isNotBlank() -> "Custom key saved on device"
        state.hasBuildConfigKey -> "Loaded from local.properties"
        else -> "Add a Gemini API key to enable AI logging"
    }

    // Gemini Model (Dropdown + Manual Entry)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Gemini Model", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "Select a model from the list or type any Gemini API model ID.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            ExposedDropdownMenuBox(
                expanded = modelDropdownExpanded,
                onExpandedChange = { modelDropdownExpanded = it }
            ) {
                OutlinedTextField(
                    value = modelText,
                    onValueChange = {
                        modelText = it
                        modelError = null
                    },
                    label = { Text("Model ID") },
                    placeholder = { Text("e.g. gemini-3.5-flash-lite") },
                    isError = modelError != null,
                    supportingText = modelError?.let { err -> { Text(err) } },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = modelDropdownExpanded)
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(MenuAnchorType.PrimaryEditable, enabled = true)
                )
                ExposedDropdownMenu(
                    expanded = modelDropdownExpanded,
                    onDismissRequest = { modelDropdownExpanded = false }
                ) {
                    MODEL_PRESETS.forEach { (id, label) ->
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = id,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            },
                            onClick = {
                                modelText = id
                                modelError = null
                                modelDropdownExpanded = false
                                onUpdateGeminiModel(id)
                                onFeedback("Model set to $id.")
                            }
                        )
                    }
                }
            }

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

    // Gemini API Key
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Gemini API Key", style = MaterialTheme.typography.titleMedium)
                StatusPill(active = hasKey, label = if (hasKey) "Active" else "Not set")
            }
            Text(
                text = keyStatus,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedTextField(
                value = apiKeyText,
                onValueChange = { apiKeyText = it },
                label = { Text("API Key") },
                placeholder = { Text("AIza...") },
                singleLine = true,
                visualTransformation = if (showKey) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                trailingIcon = {
                    IconButton(onClick = { showKey = !showKey }) {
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
            Text(
                text = "Encrypted locally via Android Keystore (AES-256-GCM).",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    if (state.cloudSync.isSignedIn) {
        val sync = state.cloudSync
        val syncedLabel = sync.syncedApiKeyUpdatedAtMillis?.let { millis ->
            val formatted = DateTimeFormatter.ofPattern("MMM d, HH:mm")
                .withZone(ZoneId.systemDefault())
                .format(Instant.ofEpochMilli(millis))
            "Encrypted copy synced $formatted. Enter your passphrase to restore on any device."
        } ?: "Optionally encrypt your API key with a sync passphrase so you can restore it on another device. Only ciphertext is stored in Firestore."

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Encrypted Key Sync", style = MaterialTheme.typography.titleMedium)
                    StatusPill(
                        active = sync.hasSyncedApiKey,
                        label = if (sync.hasSyncedApiKey) "Synced" else "Local only"
                    )
                }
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
                    enabled = !syncKeyBusy,
                    isError = syncKeyError != null,
                    supportingText = syncKeyError?.let { err -> { Text(err) } },
                    visualTransformation = if (showPassphrase) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    trailingIcon = {
                        IconButton(onClick = { showPassphrase = !showPassphrase }) {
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
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Restore Key", maxLines = 1)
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
                            Text(if (sync.hasSyncedApiKey) "Update Cloud Key" else "Encrypt & Sync", maxLines = 1)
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
                Text(
                    text = "If you forget your sync passphrase, re-enter your Gemini key above and tap Update Cloud Key.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun CloudSyncSectionContent(
    state: CalTrackUiState,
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

    // Cloud Sync (Firestore)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Cloud Sync (Firestore)", style = MaterialTheme.typography.titleMedium)
                StatusPill(
                    active = sync.isSignedIn,
                    label = when {
                        !sync.isConfigured -> "Setup needed"
                        sync.isSignedIn -> "Connected"
                        else -> "Signed out"
                    }
                )
            }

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

    // Data Backup & Export
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Data Backup & Export", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "Export your diary and weight history as JSON (full backup) or CSV (food log). API keys are never included.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        exportJsonLauncher.launch("caltrack-backup-${LocalDate.now()}.json")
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
                        exportCsvLauncher.launch("caltrack-food-${LocalDate.now()}.csv")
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
}

@Composable
private fun PrivacySectionContent() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text("Privacy & Sources", style = MaterialTheme.typography.titleMedium)
            }
            PrivacyInfoRow(
                title = "Local-first storage",
                body = "Food logs, weight history, and preferences stay on this device. Your Gemini API key is encrypted with Android Keystore (AES-256-GCM), and optional cloud sync encrypts it client-side with your passphrase (PBKDF2 + AES-256-GCM)."
            )
            PrivacyInfoRow(
                title = "Network requests",
                body = "Contacts generativelanguage.googleapis.com when you submit a food prompt, and Firebase Firestore to sync your account data. No ads or analytics SDKs."
            )
            PrivacyInfoRow(
                title = "Calorie target formula",
                body = "Mifflin-St Jeor (1990) BMR equation with activity multipliers and a 1,200 kcal minimum safety floor."
            )
        }
    }
}

@Composable
private fun StatusPill(active: Boolean, label: String) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(
                if (active) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.secondaryContainer
                }
            )
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (active) Icons.Rounded.CheckCircle else Icons.Rounded.Info,
            contentDescription = null,
            tint = if (active) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onSecondaryContainer
            },
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (active) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onSecondaryContainer
            }
        )
    }
}

@Composable
private fun PrivacyInfoRow(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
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
