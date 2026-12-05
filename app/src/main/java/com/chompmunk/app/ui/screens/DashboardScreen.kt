package com.chompmunk.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.chompmunk.app.R
import com.chompmunk.app.data.CalorieEntry
import com.chompmunk.app.domain.ParsedFoodItem
import com.chompmunk.app.ui.ChompmunkUiState
import com.chompmunk.app.ui.components.AnimatedMascot
import com.chompmunk.app.ui.components.CalorieRingCard
import com.chompmunk.app.ui.components.InlineConfirmCard
import com.chompmunk.app.ui.components.IosGroupedBackdrop
import com.chompmunk.app.ui.components.IosGroupedSection
import com.chompmunk.app.ui.components.IosInsetDivider
import com.chompmunk.app.ui.components.IosSectionHeader
import com.chompmunk.app.ui.components.LiquidGlassIconButton
import com.chompmunk.app.ui.components.MascotMood
import com.chompmunk.app.ui.components.MascotSpeechBubble
import com.chompmunk.app.ui.components.TopFadeBlur
import com.chompmunk.app.ui.components.iosGroupedItemShape
import com.chompmunk.app.ui.components.iosLargeTitleTopPadding
import com.chompmunk.app.ui.components.liquidGlassSurface
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun DashboardScreen(
    state: ChompmunkUiState,
    onShiftDate: (Long) -> Unit,
    onJumpToToday: () -> Unit,
    onSubmitPrompt: (String) -> Unit,
    onUpdatePending: (ParsedFoodItem) -> Unit,
    onRemovePending: (Long) -> Unit,
    onConfirmPending: () -> Unit,
    onDismissPending: () -> Unit,
    onClearError: () -> Unit,
    onAddManual: (name: String, portion: String, calories: Int) -> Unit,
    onUpdateEntry: (CalorieEntry) -> Unit,
    onDeleteEntry: (CalorieEntry) -> Unit,
    hazeState: HazeState = remember { HazeState() },
    bottomTabBarClearance: Dp = 0.dp
) {
    var promptText by remember { mutableStateOf("") }
    var showManualSheet by remember { mutableStateOf(false) }
    var editingEntry by remember { mutableStateOf<CalorieEntry?>(null) }
    var pendingDeleteEntry by remember { mutableStateOf<CalorieEntry?>(null) }
    val focusManager = LocalFocusManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val listState = rememberLazyListState()
    val density = LocalDensity.current

    var topBarHeightPx by remember { mutableIntStateOf(0) }
    var bottomDockHeightPx by remember { mutableIntStateOf(0) }
    val topBarHeightDp = with(density) { topBarHeightPx.toDp() }
    val bottomDockHeightDp = with(density) { bottomDockHeightPx.toDp() }

    val isScrolled by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 28
        }
    }

    val today = LocalDate.now()
    val isToday = state.selectedDate == today
    val dateLabel = remember(state.selectedDate, today) {
        when (state.selectedDate) {
            today -> "Today"
            today.minusDays(1) -> "Yesterday"
            today.plusDays(1) -> "Tomorrow"
            else -> state.selectedDate.format(DateTimeFormatter.ofPattern("EEE, MMM d"))
        }
    }
    val dateSubLabel = remember(state.selectedDate, today) {
        if (state.selectedDate == today) {
            state.selectedDate.format(DateTimeFormatter.ofPattern("EEEE, MMM d"))
        } else {
            "Tap to return to Today"
        }
    }

    fun triggerDeleteWithUndo(entry: CalorieEntry) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        onDeleteEntry(entry)
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = "Deleted ${entry.name}",
                actionLabel = "Undo",
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                onAddManual(entry.name, entry.portion, entry.calories)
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
                bottom = bottomDockHeightDp + 16.dp
            )
        ) {
            item(key = "large_title") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_chompmunk_logo),
                        contentDescription = "Chompmunk",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = dateLabel,
                            style = MaterialTheme.typography.displayLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = dateSubLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isToday) {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            } else {
                                MaterialTheme.colorScheme.primary
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = if (!isToday) {
                                Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(onClick = onJumpToToday)
                                    .padding(vertical = 2.dp)
                            } else {
                                Modifier
                            }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            item(key = "ring") {
                CalorieRingCard(
                    consumed = state.totalCaloriesToday,
                    goal = state.profile.dailyGoal,
                    headerContent = {
                        DateStepperCapsule(
                            hazeState = null,
                            dateLabel = dateLabel,
                            isToday = isToday,
                            canGoNext = state.selectedDate < today,
                            onShiftDate = onShiftDate,
                            onJumpToToday = onJumpToToday
                        )
                    }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            item(key = "header") {
                IosSectionHeader(
                    title = if (state.entries.isEmpty()) "Meals" else "Meals · ${state.entries.size}",
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            if (state.entries.isEmpty()) {
                item(key = "empty") {
                    EmptyDaySection()
                }
            } else {
                itemsIndexed(state.entries, key = { _, item -> item.id }) { index, entry ->
                    FoodEntryRow(
                        entry = entry,
                        showTopDivider = index > 0,
                        shape = iosGroupedItemShape(index, state.entries.size),
                        onClick = { editingEntry = entry },
                        onRequestDelete = { pendingDeleteEntry = entry }
                    )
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
            DashboardTopBar(
                hazeState = hazeState,
                dateLabel = dateLabel,
                isToday = isToday,
                canGoNext = state.selectedDate < today,
                onShiftDate = onShiftDate,
                onJumpToToday = onJumpToToday,
                modifier = Modifier.onSizeChanged { topBarHeightPx = it.height }
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .onSizeChanged { bottomDockHeightPx = it.height }
                .padding(bottom = bottomTabBarClearance)
                .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime)),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            LiquidGlassComposerDock(
                hazeState = hazeState,
                promptText = promptText,
                onPromptChange = { promptText = it },
                isAiLoading = state.isAiLoading,
                aiError = state.aiError,
                pendingItems = state.pendingItems,
                onOpenManual = { showManualSheet = true },
                onSubmitPrompt = {
                    focusManager.clearFocus()
                    onSubmitPrompt(promptText)
                },
                onUpdatePending = onUpdatePending,
                onRemovePending = onRemovePending,
                onConfirmPending = {
                    onConfirmPending()
                    promptText = ""
                },
                onDismissPending = onDismissPending,
                onClearError = onClearError
            )
        }
    }

    if (showManualSheet) {
        FoodEntrySheet(
            title = "Add Meal",
            initialName = "",
            initialPortion = "",
            initialCalories = "",
            confirmLabel = "Add",
            onDismiss = { showManualSheet = false },
            onSave = { name, portion, kcal ->
                onAddManual(name, portion, kcal)
                showManualSheet = false
            }
        )
    }

    editingEntry?.let { entry ->
        FoodEntrySheet(
            title = "Edit Meal",
            initialName = entry.name,
            initialPortion = entry.portion,
            initialCalories = entry.calories.toString(),
            confirmLabel = "Save",
            onDismiss = { editingEntry = null },
            onSave = { name, portion, kcal ->
                onUpdateEntry(entry.copy(name = name, portion = portion, calories = kcal))
                editingEntry = null
            },
            onDelete = {
                editingEntry = null
                pendingDeleteEntry = entry
            }
        )
    }

    pendingDeleteEntry?.let { entry ->
        val numberFmt = remember { NumberFormat.getIntegerInstance(Locale.getDefault()) }
        AlertDialog(
            onDismissRequest = { pendingDeleteEntry = null },
            icon = {
                AnimatedMascot(
                    mood = MascotMood.OOPS,
                    size = 60.dp,
                    contentDescription = null
                )
            },
            title = { Text("Delete meal?") },
            text = {
                Text("Remove \"${entry.name}\" (${numberFmt.format(entry.calories)} kcal) from your log?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingDeleteEntry = null
                        triggerDeleteWithUndo(entry)
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Delete", fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteEntry = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun DashboardTopBar(
    hazeState: HazeState,
    dateLabel: String,
    isToday: Boolean,
    canGoNext: Boolean,
    onShiftDate: (Long) -> Unit,
    onJumpToToday: () -> Unit,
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
            text = dateLabel,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        DateStepperCapsule(
            hazeState = hazeState,
            dateLabel = dateLabel,
            isToday = isToday,
            canGoNext = canGoNext,
            onShiftDate = onShiftDate,
            onJumpToToday = onJumpToToday
        )
    }
}

@Composable
private fun DateStepperCapsule(
    hazeState: HazeState?,
    dateLabel: String,
    isToday: Boolean,
    canGoNext: Boolean,
    onShiftDate: (Long) -> Unit,
    onJumpToToday: () -> Unit,
    modifier: Modifier = Modifier
) {
    val capsuleShape = RoundedCornerShape(999.dp)
    val surfaceModifier = if (hazeState != null) {
        Modifier.liquidGlassSurface(
            hazeState = hazeState,
            shape = capsuleShape,
            elevated = true
        )
    } else {
        Modifier
            .clip(capsuleShape)
            .background(MaterialTheme.colorScheme.surfaceContainer)
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .width(216.dp)
            .height(44.dp)
            .then(surfaceModifier)
            .padding(horizontal = 2.dp)
    ) {
        IconButton(
            onClick = { onShiftDate(-1) },
            modifier = Modifier.size(44.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                contentDescription = "Previous day",
                tint = MaterialTheme.colorScheme.primary
            )
        }
        Text(
            text = dateLabel,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            color = if (isToday) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.primary
            },
            modifier = Modifier
                .weight(1f)
                .clip(capsuleShape)
                .clickable(enabled = !isToday, onClick = onJumpToToday)
                .padding(horizontal = 4.dp, vertical = 8.dp)
        )
        IconButton(
            onClick = { onShiftDate(1) },
            enabled = canGoNext,
            modifier = Modifier.size(44.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = "Next day",
                tint = if (canGoNext) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                }
            )
        }
    }
}

@Composable
private fun LiquidGlassComposerDock(
    hazeState: HazeState,
    promptText: String,
    onPromptChange: (String) -> Unit,
    isAiLoading: Boolean,
    aiError: String?,
    pendingItems: List<ParsedFoodItem>,
    onOpenManual: () -> Unit,
    onSubmitPrompt: () -> Unit,
    onUpdatePending: (ParsedFoodItem) -> Unit,
    onRemovePending: (Long) -> Unit,
    onConfirmPending: () -> Unit,
    onDismissPending: () -> Unit,
    onClearError: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AnimatedVisibility(
            visible = aiError != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            aiError?.let { errorMsg ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(MaterialTheme.colorScheme.errorContainer)
                        .padding(start = 10.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AnimatedMascot(
                        mood = MascotMood.OOPS,
                        size = 40.dp,
                        contentDescription = null
                    )
                    Text(
                        text = errorMsg,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onClearError,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Dismiss error",
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = isAiLoading,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlassSurface(
                        hazeState = hazeState,
                        shape = RoundedCornerShape(20.dp),
                        emphasized = true,
                        elevated = true
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AnimatedMascot(
                    mood = MascotMood.THINKING,
                    size = 46.dp,
                    contentDescription = null
                )
                Text(
                    text = "Chompmunk is estimating calories...",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        AnimatedVisibility(
            visible = pendingItems.isNotEmpty(),
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            InlineConfirmCard(
                items = pendingItems,
                onUpdateItem = onUpdatePending,
                onRemoveItem = onRemovePending,
                onConfirm = onConfirmPending,
                onCancel = onDismissPending,
                hazeState = hazeState
            )
        }

        val composerHeight = 60.dp
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LiquidGlassIconButton(
                hazeState = hazeState,
                onClick = onOpenManual,
                contentDescription = "Add meal manually",
                icon = Icons.Rounded.Add,
                size = composerHeight,
                iconSize = 24.dp
            )

            Row(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = composerHeight)
                    .liquidGlassSurface(
                        hazeState = hazeState,
                        shape = RoundedCornerShape(30.dp),
                        emphasized = promptText.isNotBlank() || isAiLoading,
                        elevated = true
                    )
                    .padding(start = 12.dp, end = 6.dp, top = 2.dp, bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_gemini_logo),
                    contentDescription = "Gemini AI",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )

                OutlinedTextField(
                    value = promptText,
                    onValueChange = onPromptChange,
                    enabled = !isAiLoading,
                    placeholder = {
                        Text(
                            text = if (isAiLoading) {
                                "Estimating calories..."
                            } else {
                                "e.g. 100g Rice"
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        disabledBorderColor = Color.Transparent,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            if (promptText.isNotBlank() && !isAiLoading) {
                                onSubmitPrompt()
                            }
                        }
                    ),
                    modifier = Modifier.weight(1f)
                )

                FilledIconButton(
                    onClick = onSubmitPrompt,
                    enabled = promptText.isNotBlank() && !isAiLoading,
                    shape = CircleShape,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.size(44.dp)
                ) {
                    if (isAiLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.ArrowUpward,
                            contentDescription = "Estimate calories with Gemini",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FoodEntryRow(
    entry: CalorieEntry,
    showTopDivider: Boolean,
    shape: RoundedCornerShape,
    onClick: () -> Unit,
    onRequestDelete: () -> Unit
) {
    val numberFmt = NumberFormat.getIntegerInstance(Locale.getDefault())
    val haptic = LocalHapticFeedback.current
    val currentOnRequestDelete by rememberUpdatedState(onRequestDelete)
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                currentOnRequestDelete()
            }
            false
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
                    contentDescription = "Delete ${entry.name}",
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
                        .heightIn(min = 58.dp)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = entry.name,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (entry.portion.isNotBlank()) {
                            Text(
                                text = entry.portion,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f))
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "${numberFmt.format(entry.calories)} kcal",
                            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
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

@Composable
private fun EmptyDaySection() {
    IosGroupedSection {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AnimatedMascot(
                mood = MascotMood.HUNGRY,
                size = 108.dp,
                contentDescription = "Chompmunk mascot"
            )
            MascotSpeechBubble(text = "Feed me your first meal!")
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "No meals logged",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Type a meal below or tap + to add manually.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FoodEntrySheet(
    title: String,
    initialName: String,
    initialPortion: String,
    initialCalories: String,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onSave: (name: String, portion: String, calories: Int) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    var name by remember { mutableStateOf(initialName) }
    var caloriesText by remember { mutableStateOf(initialCalories) }
    var portion by remember { mutableStateOf(initialPortion) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val calories = caloriesText.toIntOrNull()
    val canSave = name.isNotBlank() && calories != null && calories >= 0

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
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                TextButton(
                    enabled = canSave,
                    onClick = {
                        if (canSave) {
                            onSave(name.trim(), portion.trim(), calories)
                        }
                    }
                ) {
                    Text(confirmLabel, fontWeight = FontWeight.SemiBold)
                }
            }

            IosGroupedSection {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Food name") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = caloriesText,
                        onValueChange = { caloriesText = it.filter(Char::isDigit).take(5) },
                        label = { Text("Calories (kcal)") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = portion,
                        onValueChange = { portion = it },
                        label = { Text("Portion (optional)") },
                        placeholder = { Text("e.g. 300g, 1 bowl") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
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
