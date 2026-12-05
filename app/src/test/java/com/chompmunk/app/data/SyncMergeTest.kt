package com.chompmunk.app.data

import com.chompmunk.app.domain.ActivityLevel
import com.chompmunk.app.domain.GoalType
import com.chompmunk.app.domain.Sex
import com.chompmunk.app.domain.UnitSystem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SyncMergeTest {

    @Test
    fun mergeCaloriesUsesLastWriteWinsAndPreservesLocalId() {
        val localOnly = CalorieEntry(
            id = 1, dateEpochDay = 20000, name = "Oats", portion = "1 bowl",
            calories = 300, createdAtMillis = 100, syncId = "s-local", updatedAtMillis = 100
        )
        val localOlder = CalorieEntry(
            id = 2, dateEpochDay = 20000, name = "Apple", portion = "1",
            calories = 95, createdAtMillis = 100, syncId = "s-shared", updatedAtMillis = 100
        )
        val remoteNewerDeleted = CalorieEntry(
            id = 0, dateEpochDay = 20000, name = "Apple", portion = "1",
            calories = 95, createdAtMillis = 100, syncId = "s-shared", updatedAtMillis = 250, deletedAtMillis = 250
        )
        val remoteOnly = CalorieEntry(
            id = 0, dateEpochDay = 20001, name = "Coffee", portion = "1 cup",
            calories = 5, createdAtMillis = 200, syncId = "s-remote", updatedAtMillis = 200
        )

        val plan = SyncMerge.mergeCalories(
            local = listOf(localOnly, localOlder),
            remote = listOf(remoteNewerDeleted, remoteOnly)
        )

        assertEquals(listOf("s-remote"), plan.toInsertLocal.map { it.syncId })
        assertEquals(1, plan.toUpdateLocal.size)
        assertEquals(2L, plan.toUpdateLocal.first().id)
        assertEquals(250L, plan.toUpdateLocal.first().deletedAtMillis)
        assertEquals(listOf("s-local"), plan.toPushRemote.map { it.syncId })
    }

    @Test
    fun mergeWeightsUsesLastWriteWins() {
        val local = listOf(
            WeightEntry(dateEpochDay = 20000, weightKg = 72.0, updatedAtMillis = 100),
            WeightEntry(dateEpochDay = 20001, weightKg = 71.8, updatedAtMillis = 300)
        )
        val remote = listOf(
            WeightEntry(dateEpochDay = 20000, weightKg = 71.5, updatedAtMillis = 200),
            WeightEntry(dateEpochDay = 20001, weightKg = 71.9, updatedAtMillis = 150)
        )

        val plan = SyncMerge.mergeWeights(local, remote)

        assertEquals(1, plan.toUpsertLocal.size)
        assertEquals(71.5, plan.toUpsertLocal.first().weightKg, 0.001)
        assertEquals(1, plan.toPushRemote.size)
        assertEquals(71.8, plan.toPushRemote.first().weightKg, 0.001)
    }

    @Test
    fun profileSerializationExcludesApiKeyAndMergesByTimestamp() {
        val local = UserProfile(
            onboardingCompleted = true,
            dailyGoal = 2100,
            unitSystem = UnitSystem.METRIC,
            sex = Sex.MALE,
            age = 30,
            heightCm = 178.0,
            weightKg = 74.0,
            activityLevel = ActivityLevel.MODERATE,
            goalType = GoalType.LOSE,
            customApiKey = "AIza-secret",
            profileUpdatedAtMillis = 100
        )
        val map = SyncMerge.profileToMap(local)
        assertFalse("API key must never be synced", map.containsKey("customApiKey"))

        val remote = SyncMerge.profileFromMap(map + ("dailyGoal" to 1900) + ("updatedAtMillis" to 200L))
        assertNotNull(remote)
        assertEquals(ProfileMergeAction.APPLY_REMOTE, SyncMerge.decideProfileMerge(local, remote))
        assertEquals(1900, remote!!.dailyGoal)
    }

    @Test
    fun calorieSerializationPreservesBlankOptionalPortion() {
        val entry = CalorieEntry(
            id = 5, dateEpochDay = 20002, name = "Protein shake", portion = "",
            calories = 180, createdAtMillis = 500, syncId = "s-blank", updatedAtMillis = 500
        )
        val roundTripped = SyncMerge.calorieFromMap(entry.syncId, SyncMerge.calorieToMap(entry))
        assertNotNull(roundTripped)
        assertEquals("", roundTripped!!.portion)
    }

    @Test
    fun freshInstallAppliesRemoteProfileAndSkipsOnboarding() {
        val freshLocal = UserProfile()
        val remote = SyncMerge.profileFromMap(
            SyncMerge.profileToMap(
                UserProfile(onboardingCompleted = true, dailyGoal = 1850, age = 31, profileUpdatedAtMillis = 500L)
            )
        )
        assertNotNull(remote)
        assertEquals(ProfileMergeAction.APPLY_REMOTE, SyncMerge.decideProfileMerge(freshLocal, remote))
        assertEquals(true, remote!!.onboardingCompleted)
        assertEquals(1850, remote.dailyGoal)
    }

    @Test
    fun accountSwitchClearsLocalOnlyWhenUidChanges() {
        assertFalse(SyncMerge.shouldClearLocalOnSwitch(null, "uid-a"))
        assertFalse(SyncMerge.shouldClearLocalOnSwitch("uid-a", "uid-a"))
        assertTrue(SyncMerge.shouldClearLocalOnSwitch("uid-a", "uid-b"))
    }

    @Test
    fun pendingEmailVerificationBlocksSignedInState() {
        val pending = CloudSyncState(
            isConfigured = true,
            userEmail = null,
            pendingVerificationEmail = "new@example.com"
        )
        assertFalse(pending.isSignedIn)
        assertTrue(pending.isPendingVerification)
    }
}
