package com.caltrack.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.caltrack.ai.data.CalTrackDatabase
import com.caltrack.ai.data.FirestoreSyncManager
import com.caltrack.ai.data.UserPrefs
import com.caltrack.ai.ui.CalTrackViewModel
import com.caltrack.ai.ui.screens.AuthScreen
import com.caltrack.ai.ui.screens.DashboardScreen
import com.caltrack.ai.ui.screens.HistoryScreen
import com.caltrack.ai.ui.screens.OnboardingScreen
import com.caltrack.ai.ui.screens.SettingsScreen
import com.caltrack.ai.ui.theme.CalTrackTheme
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
            CalTrackTheme {
                val vm: CalTrackViewModel = viewModel(factory = factory)
                CalTrackApp(vm)
            }
        }
    }
}

@Composable
private fun CalTrackApp(vm: CalTrackViewModel) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    var screen by rememberSaveable { mutableStateOf(AppScreen.DASHBOARD) }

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
                fadeIn(tween(200)) togetherWith fadeOut(tween(150))
            },
            label = "rootStageTransition"
        ) { stage ->
            when (stage) {
                RootStage.LOADING -> Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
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
                    BackHandler(enabled = screen != AppScreen.DASHBOARD) {
                        screen = when (screen) {
                            AppScreen.RECALCULATE -> AppScreen.SETTINGS
                            AppScreen.HISTORY, AppScreen.SETTINGS -> AppScreen.DASHBOARD
                            AppScreen.DASHBOARD -> AppScreen.DASHBOARD
                        }
                    }

                    AnimatedContent(
                        targetState = screen,
                        transitionSpec = {
                            fadeIn(tween(200)) togetherWith fadeOut(tween(150))
                        },
                        label = "screenTransition"
                    ) { activeScreen ->
                        when (activeScreen) {
                            AppScreen.DASHBOARD -> DashboardScreen(
                                state = state,
                                onShiftDate = vm::shiftDate,
                                onJumpToToday = { vm.selectDate(LocalDate.now()) },
                                onOpenHistory = { screen = AppScreen.HISTORY },
                                onOpenSettings = { screen = AppScreen.SETTINGS },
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
                                onSelectDate = { date ->
                                    vm.selectDate(date)
                                    screen = AppScreen.DASHBOARD
                                },
                                onLogWeight = vm::logWeight,
                                onDeleteWeight = vm::deleteWeight,
                                onBack = { screen = AppScreen.DASHBOARD }
                            )

                            AppScreen.SETTINGS -> SettingsScreen(
                                state = state,
                                onUpdateGoal = vm::updateDailyGoal,
                                onUpdateApiKey = vm::updateApiKey,
                                onUpdateGeminiModel = vm::updateGeminiModel,
                                onSyncEncryptedApiKey = vm::syncEncryptedApiKey,
                                onRestoreEncryptedApiKey = vm::restoreEncryptedApiKey,
                                onDeleteSyncedApiKey = vm::deleteSyncedApiKey,
                                onRecalculateTdee = { screen = AppScreen.RECALCULATE },
                                onSignOutCloud = {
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
                                onBack = { screen = AppScreen.SETTINGS },
                                onComplete = { profile ->
                                    vm.saveOnboarding(profile)
                                    screen = AppScreen.DASHBOARD
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
