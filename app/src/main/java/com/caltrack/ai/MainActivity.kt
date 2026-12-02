package com.caltrack.ai

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.caltrack.ai.data.CalTrackDatabase
import com.caltrack.ai.data.FirestoreSyncManager
import com.caltrack.ai.data.ThemeMode
import com.caltrack.ai.data.UserPrefs
import com.caltrack.ai.ui.CalTrackUiState
import com.caltrack.ai.ui.CalTrackViewModel
import com.caltrack.ai.ui.components.BottomTab
import com.caltrack.ai.ui.components.IosGroupedBackdrop
import com.caltrack.ai.ui.components.LiquidGlassTabBar
import com.caltrack.ai.ui.components.rememberReduceMotion
import com.caltrack.ai.ui.screens.AuthScreen
import com.caltrack.ai.ui.screens.DashboardScreen
import com.caltrack.ai.ui.screens.HistoryScreen
import com.caltrack.ai.ui.screens.OnboardingScreen
import com.caltrack.ai.ui.screens.SettingsScreen
import com.caltrack.ai.ui.theme.CalTrackTheme
import dev.chrisbanes.haze.HazeState
import java.time.LocalDate

private enum class RootStage { LOADING, AUTH, ONBOARDING, APP }
private enum class AppScreen { DASHBOARD, HISTORY, SETTINGS, RECALCULATE }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = CalTrackDatabase.getInstance(applicationContext)
        val prefs = UserPrefs(applicationContext)
        val syncManager = FirestoreSyncManager(applicationContext, db.calorieDao(), db.weightDao(), prefs)
        val factory = CalTrackViewModel.Factory(db.calorieDao(), db.weightDao(), prefs, syncManager)

        setContent {
            val vm: CalTrackViewModel = viewModel(factory = factory)
            val state by vm.uiState.collectAsStateWithLifecycle()
            val darkTheme = when (state.profile.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            DisposableEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = if (darkTheme) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    },
                    navigationBarStyle = if (darkTheme) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    }
                )
                onDispose {}
            }

            CalTrackTheme(darkTheme = darkTheme) {
                CalTrackApp(state = state, vm = vm)
            }
        }
    }
}

@Composable
private fun CalTrackApp(
    state: CalTrackUiState,
    vm: CalTrackViewModel
) {
    var screen by rememberSaveable { mutableStateOf(AppScreen.DASHBOARD) }
    var settingsInSubScreen by rememberSaveable { mutableStateOf(false) }
    val reduceMotion = rememberReduceMotion()

    val rootStage = when {
        !state.isProfileLoaded -> RootStage.LOADING
        !state.cloudSync.isSignedIn -> RootStage.AUTH
        !state.profile.onboardingCompleted && state.cloudSync.isSyncing -> RootStage.LOADING
        !state.profile.onboardingCompleted -> RootStage.ONBOARDING
        else -> RootStage.APP
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        AnimatedContent(
            targetState = rootStage,
            transitionSpec = {
                fadeIn(tween(if (reduceMotion) 0 else 180)) togetherWith
                    fadeOut(tween(if (reduceMotion) 0 else 130))
            },
            label = "rootStageTransition"
        ) { stage ->
            when (stage) {
                RootStage.LOADING -> IosGroupedBackdrop {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                RootStage.AUTH -> AuthScreen(
                    cloudSync = state.cloudSync,
                    onSignUp = vm::signUpCloud,
                    onSignIn = vm::signInCloud,
                    onSignInGoogle = vm::signInWithGoogle,
                    onCheckEmailVerified = vm::checkEmailVerified,
                    onResendVerificationEmail = vm::resendVerificationEmail,
                    onSignOut = vm::signOutCloud
                )

                RootStage.ONBOARDING -> OnboardingScreen(
                    initialProfile = state.profile,
                    isEditingFromSettings = false,
                    onComplete = { profile -> vm.saveOnboarding(profile) }
                )

                RootStage.APP -> {
                    val appHazeState = remember { HazeState() }
                    val isImeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
                    val showTabBar = screen != AppScreen.RECALCULATE &&
                        !(screen == AppScreen.SETTINGS && settingsInSubScreen) &&
                        !isImeVisible
                    val bottomTabBarClearance = if (showTabBar) 88.dp else 0.dp

                    BackHandler(enabled = screen != AppScreen.DASHBOARD) {
                        screen = when (screen) {
                            AppScreen.RECALCULATE -> AppScreen.SETTINGS
                            AppScreen.HISTORY, AppScreen.SETTINGS -> AppScreen.DASHBOARD
                            AppScreen.DASHBOARD -> AppScreen.DASHBOARD
                        }
                    }

                    Box(modifier = Modifier.fillMaxSize()) {
                        AnimatedContent(
                            targetState = screen,
                            transitionSpec = {
                                val duration = if (reduceMotion) 0 else 240
                                when {
                                    !reduceMotion && targetState == AppScreen.RECALCULATE ->
                                        (slideInHorizontally(tween(duration)) { it } + fadeIn(tween(duration))) togetherWith
                                            (slideOutHorizontally(tween(duration)) { -it / 4 } + fadeOut(tween(150)))
                                    !reduceMotion && initialState == AppScreen.RECALCULATE ->
                                        (slideInHorizontally(tween(duration)) { -it / 4 } + fadeIn(tween(duration))) togetherWith
                                            (slideOutHorizontally(tween(duration)) { it } + fadeOut(tween(150)))
                                    else ->
                                        fadeIn(tween(if (reduceMotion) 0 else 160)) togetherWith
                                            fadeOut(tween(if (reduceMotion) 0 else 120))
                                }
                            },
                            label = "screenTransition"
                        ) { activeScreen ->
                            when (activeScreen) {
                                AppScreen.DASHBOARD -> DashboardScreen(
                                    state = state,
                                    hazeState = appHazeState,
                                    bottomTabBarClearance = bottomTabBarClearance,
                                    onShiftDate = vm::shiftDate,
                                    onJumpToToday = { vm.selectDate(LocalDate.now()) },
                                    onSubmitPrompt = vm::submitAiPrompt,
                                    onUpdatePending = vm::updatePendingItem,
                                    onRemovePending = vm::removePendingItem,
                                    onConfirmPending = vm::confirmPendingItems,
                                    onDismissPending = vm::dismissPending,
                                    onClearError = vm::clearAiError,
                                    onAddManual = vm::addManualEntry,
                                    onUpdateEntry = vm::updateEntry,
                                    onDeleteEntry = vm::deleteEntry
                                )

                                AppScreen.HISTORY -> HistoryScreen(
                                    last7Days = state.last7Days,
                                    dailyGoal = state.profile.dailyGoal,
                                    selectedDate = state.selectedDate,
                                    weightEntries = state.weightEntries,
                                    unitSystem = state.profile.unitSystem,
                                    defaultWeightKg = state.profile.weightKg,
                                    hazeState = appHazeState,
                                    bottomTabBarClearance = bottomTabBarClearance,
                                    onSelectDate = { date ->
                                        vm.selectDate(date)
                                        screen = AppScreen.DASHBOARD
                                    },
                                    onLogWeight = vm::logWeight,
                                    onDeleteWeight = vm::deleteWeight
                                )

                                AppScreen.SETTINGS -> SettingsScreen(
                                    state = state,
                                    hazeState = appHazeState,
                                    bottomTabBarClearance = bottomTabBarClearance,
                                    onSubSectionChanged = { inSub -> settingsInSubScreen = inSub },
                                    onUpdateGoal = vm::updateDailyGoal,
                                    onUpdateThemeMode = vm::updateThemeMode,
                                    onUpdateApiKey = vm::updateApiKey,
                                    onUpdateGeminiModel = vm::updateGeminiModel,
                                    onSyncEncryptedApiKey = vm::syncEncryptedApiKey,
                                    onRestoreEncryptedApiKey = vm::restoreEncryptedApiKey,
                                    onDeleteSyncedApiKey = vm::deleteSyncedApiKey,
                                    onRecalculateTdee = { screen = AppScreen.RECALCULATE },
                                    onSignOutCloud = {
                                        settingsInSubScreen = false
                                        screen = AppScreen.DASHBOARD
                                        vm.signOutCloud()
                                    },
                                    onSyncCloudNow = vm::syncCloudNow,
                                    onBuildJsonExport = vm::buildJsonExport,
                                    onBuildCsvExport = vm::buildCsvExport,
                                    onImportBackup = vm::importBackup,
                                    onBack = { screen = AppScreen.DASHBOARD }
                                )

                                AppScreen.RECALCULATE -> OnboardingScreen(
                                    initialProfile = state.profile,
                                    isEditingFromSettings = true,
                                    hazeState = appHazeState,
                                    onBack = { screen = AppScreen.SETTINGS },
                                    onComplete = { profile ->
                                        vm.saveOnboarding(profile)
                                        settingsInSubScreen = false
                                        screen = AppScreen.DASHBOARD
                                    }
                                )
                            }
                        }

                        AnimatedVisibility(
                            visible = showTabBar,
                            enter = fadeIn(tween(if (reduceMotion) 0 else 180)),
                            exit = fadeOut(tween(if (reduceMotion) 0 else 120)),
                            modifier = Modifier.align(Alignment.BottomCenter)
                        ) {
                            val selectedTab = when (screen) {
                                AppScreen.DASHBOARD -> BottomTab.TODAY
                                AppScreen.HISTORY -> BottomTab.HISTORY
                                AppScreen.SETTINGS, AppScreen.RECALCULATE -> BottomTab.SETTINGS
                            }
                            LiquidGlassTabBar(
                                hazeState = appHazeState,
                                selectedTab = selectedTab,
                                onSelectTab = { tab ->
                                    if (tab != BottomTab.SETTINGS) {
                                        settingsInSubScreen = false
                                    }
                                    screen = when (tab) {
                                        BottomTab.TODAY -> AppScreen.DASHBOARD
                                        BottomTab.HISTORY -> AppScreen.HISTORY
                                        BottomTab.SETTINGS -> AppScreen.SETTINGS
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
