package com.chompmunk.app.ui

import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.chompmunk.app.data.CalorieEntry
import com.chompmunk.app.data.CloudSyncState
import com.chompmunk.app.data.UserProfile
import com.chompmunk.app.data.WeightEntry
import com.chompmunk.app.ui.components.BottomTab
import com.chompmunk.app.ui.components.LiquidGlassTabBar
import com.chompmunk.app.ui.screens.AuthScreen
import com.chompmunk.app.ui.screens.DashboardScreen
import com.chompmunk.app.ui.screens.HistoryScreen
import com.chompmunk.app.ui.screens.OnboardingScreen
import com.chompmunk.app.ui.screens.SettingsScreen
import com.chompmunk.app.ui.theme.ChompmunkTheme
import dev.chrisbanes.haze.HazeState
import java.time.LocalDate

private fun sampleUiState(): ChompmunkUiState {
    val today = LocalDate.now()
    val epoch = today.toEpochDay()
    return ChompmunkUiState(
        isProfileLoaded = true,
        profile = UserProfile(
            onboardingCompleted = true,
            dailyGoal = 2150,
            weightKg = 73.4
        ),
        selectedDate = today,
        entries = listOf(
            CalorieEntry(id = 1, dateEpochDay = epoch, name = "Greek Yogurt & Berries", portion = "250g bowl", calories = 290),
            CalorieEntry(id = 2, dateEpochDay = epoch, name = "Grilled Chicken Salad", portion = "1 large plate", calories = 540),
            CalorieEntry(id = 3, dateEpochDay = epoch, name = "Flat White", portion = "240ml", calories = 130)
        ),
        last7Days = (6 downTo 0).map { offset ->
            DayCalorieSummary(
                date = today.minusDays(offset.toLong()),
                totalCalories = listOf(1920, 2110, 2290, 1840, 2050, 1980, 960)[6 - offset]
            )
        },
        weightEntries = (4 downTo 0).map { offset ->
            WeightEntry(
                dateEpochDay = epoch - offset * 3L,
                weightKg = 74.6 - (4 - offset) * 0.3
            )
        },
        cloudSync = CloudSyncState(
            isConfigured = true,
            userEmail = "alex@example.com",
            lastSyncedAtMillis = 1_764_660_000_000L
        )
    )
}

@Preview(name = "Dashboard Light", showSystemUi = true)
@Preview(name = "Dashboard Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showSystemUi = true)
@Composable
fun DashboardPreview() {
    ChompmunkTheme {
        val hazeState = remember { HazeState() }
        Box(modifier = Modifier.fillMaxSize()) {
            DashboardScreen(
                state = sampleUiState(),
                hazeState = hazeState,
                bottomTabBarClearance = 88.dp,
                onShiftDate = {},
                onJumpToToday = {},
                onSubmitPrompt = {},
                onUpdatePending = {},
                onRemovePending = {},
                onConfirmPending = {},
                onDismissPending = {},
                onClearError = {},
                onAddManual = { _, _, _ -> },
                onUpdateEntry = {},
                onDeleteEntry = {}
            )
            LiquidGlassTabBar(
                hazeState = hazeState,
                selectedTab = BottomTab.TODAY,
                onSelectTab = {},
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

@Preview(name = "History Calories", showSystemUi = true)
@Preview(name = "History Calories Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showSystemUi = true)
@Composable
fun HistoryPreview() {
    ChompmunkTheme {
        val hazeState = remember { HazeState() }
        val state = sampleUiState()
        Box(modifier = Modifier.fillMaxSize()) {
            HistoryScreen(
                last7Days = state.last7Days,
                dailyGoal = state.profile.dailyGoal,
                selectedDate = state.selectedDate,
                weightEntries = state.weightEntries,
                unitSystem = state.profile.unitSystem,
                defaultWeightKg = state.profile.weightKg,
                hazeState = hazeState,
                bottomTabBarClearance = 88.dp,
                onSelectDate = {},
                onLogWeight = { _, _ -> },
                onDeleteWeight = {}
            )
            LiquidGlassTabBar(
                hazeState = hazeState,
                selectedTab = BottomTab.HISTORY,
                onSelectTab = {},
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

@Preview(name = "History Weight", showSystemUi = true)
@Preview(name = "History Weight Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showSystemUi = true)
@Composable
fun HistoryWeightPreview() {
    ChompmunkTheme {
        val hazeState = remember { HazeState() }
        val state = sampleUiState()
        Box(modifier = Modifier.fillMaxSize()) {
            HistoryScreen(
                last7Days = state.last7Days,
                dailyGoal = state.profile.dailyGoal,
                selectedDate = state.selectedDate,
                weightEntries = state.weightEntries,
                unitSystem = state.profile.unitSystem,
                defaultWeightKg = state.profile.weightKg,
                hazeState = hazeState,
                bottomTabBarClearance = 88.dp,
                initialShowWeight = true,
                onSelectDate = {},
                onLogWeight = { _, _ -> },
                onDeleteWeight = {}
            )
            LiquidGlassTabBar(
                hazeState = hazeState,
                selectedTab = BottomTab.HISTORY,
                onSelectTab = {},
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

@Preview(name = "Settings Light", showSystemUi = true)
@Preview(name = "Settings Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showSystemUi = true)
@Composable
fun SettingsPreview() {
    ChompmunkTheme {
        val hazeState = remember { HazeState() }
        Box(modifier = Modifier.fillMaxSize()) {
            SettingsScreen(
                state = sampleUiState(),
                hazeState = hazeState,
                bottomTabBarClearance = 88.dp,
                onUpdateGoal = {},
                onUpdateThemeMode = {},
                onUpdateApiKey = {},
                onUpdateGeminiModel = {},
                onSyncEncryptedApiKey = { _, _ -> Result.success("") },
                onRestoreEncryptedApiKey = { Result.success("") },
                onDeleteSyncedApiKey = { Result.success("") },
                onRecalculateTdee = {},
                onSignOutCloud = {},
                onSyncCloudNow = { Result.success("") },
                onBuildJsonExport = { "" },
                onBuildCsvExport = { "" },
                onImportBackup = { Result.success("") }
            )
            LiquidGlassTabBar(
                hazeState = hazeState,
                selectedTab = BottomTab.SETTINGS,
                onSelectTab = {},
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

@Preview(name = "Onboarding Light", showSystemUi = true)
@Preview(name = "Onboarding Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showSystemUi = true)
@Composable
fun OnboardingPreview() {
    ChompmunkTheme {
        OnboardingScreen(
            initialProfile = UserProfile(),
            isEditingFromSettings = false,
            onComplete = {}
        )
    }
}

@Preview(name = "Auth", showSystemUi = true)
@Composable
fun AuthPreview() {
    ChompmunkTheme {
        AuthScreen(
            cloudSync = CloudSyncState(isConfigured = true),
            onSignUp = { _, _ -> Result.success("") },
            onSignIn = { _, _ -> Result.success("") },
            onSignInGoogle = { Result.success("") },
            onCheckEmailVerified = { Result.success("") },
            onResendVerificationEmail = { Result.success("") },
            onSignOut = {}
        )
    }
}
