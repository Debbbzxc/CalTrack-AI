package com.chompmunk.app.data

import com.chompmunk.app.domain.ActivityLevel
import com.chompmunk.app.domain.GoalType
import com.chompmunk.app.domain.Sex
import com.chompmunk.app.domain.UnitSystem

data class CalorieMergePlan(
    val toInsertLocal: List<CalorieEntry>,
    val toUpdateLocal: List<CalorieEntry>,
    val toPushRemote: List<CalorieEntry>
)

data class WeightMergePlan(
    val toUpsertLocal: List<WeightEntry>,
    val toPushRemote: List<WeightEntry>
)

enum class ProfileMergeAction { NONE, APPLY_REMOTE, PUSH_LOCAL }

object SyncMerge {

    fun shouldClearLocalOnSwitch(lastSignedInUid: String?, currentUid: String): Boolean =
        lastSignedInUid != null && lastSignedInUid != currentUid

    fun mergeCalories(
        local: List<CalorieEntry>,
        remote: List<CalorieEntry>
    ): CalorieMergePlan {
        val localBySyncId = local.associateBy { it.syncId }
        val remoteBySyncId = remote.associateBy { it.syncId }

        val toInsertLocal = mutableListOf<CalorieEntry>()
        val toUpdateLocal = mutableListOf<CalorieEntry>()
        val toPushRemote = mutableListOf<CalorieEntry>()

        for ((syncId, r) in remoteBySyncId) {
            val l = localBySyncId[syncId]
            when {
                l == null -> toInsertLocal.add(r.copy(id = 0))
                r.updatedAtMillis > l.updatedAtMillis -> toUpdateLocal.add(r.copy(id = l.id))
                l.updatedAtMillis > r.updatedAtMillis -> toPushRemote.add(l)
            }
        }
        for ((syncId, l) in localBySyncId) {
            if (syncId !in remoteBySyncId) {
                toPushRemote.add(l)
            }
        }
        return CalorieMergePlan(toInsertLocal, toUpdateLocal, toPushRemote)
    }

    fun mergeWeights(
        local: List<WeightEntry>,
        remote: List<WeightEntry>
    ): WeightMergePlan {
        val localByDay = local.associateBy { it.dateEpochDay }
        val remoteByDay = remote.associateBy { it.dateEpochDay }

        val toUpsertLocal = mutableListOf<WeightEntry>()
        val toPushRemote = mutableListOf<WeightEntry>()

        for ((day, r) in remoteByDay) {
            val l = localByDay[day]
            when {
                l == null || r.updatedAtMillis > l.updatedAtMillis -> toUpsertLocal.add(r)
                l.updatedAtMillis > r.updatedAtMillis -> toPushRemote.add(l)
            }
        }
        for ((day, l) in localByDay) {
            if (day !in remoteByDay) {
                toPushRemote.add(l)
            }
        }
        return WeightMergePlan(toUpsertLocal, toPushRemote)
    }

    fun decideProfileMerge(local: UserProfile, remote: UserProfile?): ProfileMergeAction {
        if (remote == null) {
            return if (local.onboardingCompleted) ProfileMergeAction.PUSH_LOCAL else ProfileMergeAction.NONE
        }
        return when {
            remote.profileUpdatedAtMillis > local.profileUpdatedAtMillis -> ProfileMergeAction.APPLY_REMOTE
            local.profileUpdatedAtMillis > remote.profileUpdatedAtMillis -> ProfileMergeAction.PUSH_LOCAL
            else -> ProfileMergeAction.NONE
        }
    }

    fun calorieToMap(entry: CalorieEntry): Map<String, Any?> = mapOf(
        "syncId" to entry.syncId,
        "dateEpochDay" to entry.dateEpochDay,
        "name" to entry.name,
        "portion" to entry.portion,
        "calories" to entry.calories,
        "createdAtMillis" to entry.createdAtMillis,
        "updatedAtMillis" to entry.updatedAtMillis,
        "deletedAtMillis" to entry.deletedAtMillis
    )

    fun calorieFromMap(docId: String, map: Map<String, Any?>): CalorieEntry? {
        val dateEpochDay = (map["dateEpochDay"] as? Number)?.toLong() ?: return null
        val name = (map["name"] as? String)?.trim().orEmpty()
        val calories = (map["calories"] as? Number)?.toInt() ?: return null
        if (name.isEmpty() || calories < 0) return null
        val portion = (map["portion"] as? String)?.trim().orEmpty()
        val createdAt = (map["createdAtMillis"] as? Number)?.toLong() ?: System.currentTimeMillis()
        val updatedAt = (map["updatedAtMillis"] as? Number)?.toLong() ?: createdAt
        val deletedAt = (map["deletedAtMillis"] as? Number)?.toLong()
        val syncId = (map["syncId"] as? String)?.takeIf { it.isNotBlank() } ?: docId
        return CalorieEntry(
            id = 0,
            dateEpochDay = dateEpochDay,
            name = name,
            portion = portion,
            calories = calories,
            createdAtMillis = createdAt,
            syncId = syncId,
            updatedAtMillis = updatedAt,
            deletedAtMillis = deletedAt
        )
    }

    fun weightToMap(entry: WeightEntry): Map<String, Any?> = mapOf(
        "dateEpochDay" to entry.dateEpochDay,
        "weightKg" to entry.weightKg,
        "updatedAtMillis" to entry.updatedAtMillis,
        "deletedAtMillis" to entry.deletedAtMillis
    )

    fun weightFromMap(map: Map<String, Any?>): WeightEntry? {
        val dateEpochDay = (map["dateEpochDay"] as? Number)?.toLong() ?: return null
        val weightKg = (map["weightKg"] as? Number)?.toDouble() ?: return null
        if (weightKg !in 20.0..400.0) return null
        val updatedAt = (map["updatedAtMillis"] as? Number)?.toLong() ?: 0L
        val deletedAt = (map["deletedAtMillis"] as? Number)?.toLong()
        return WeightEntry(
            dateEpochDay = dateEpochDay,
            weightKg = weightKg,
            updatedAtMillis = updatedAt,
            deletedAtMillis = deletedAt
        )
    }

    // customApiKey is intentionally excluded so secrets never leave the device.
    fun profileToMap(profile: UserProfile): Map<String, Any> = mapOf(
        "dailyGoal" to profile.dailyGoal,
        "unitSystem" to profile.unitSystem.name,
        "sex" to profile.sex.name,
        "age" to profile.age,
        "heightCm" to profile.heightCm,
        "weightKg" to profile.weightKg,
        "activityLevel" to profile.activityLevel.name,
        "goalType" to profile.goalType.name,
        "geminiModel" to profile.geminiModel,
        "updatedAtMillis" to profile.profileUpdatedAtMillis
    )

    fun profileFromMap(map: Map<String, Any?>): UserProfile? {
        if (map.isEmpty()) return null
        val updatedAt = (map["updatedAtMillis"] as? Number)?.toLong() ?: 0L
        return UserProfile(
            onboardingCompleted = true,
            dailyGoal = ((map["dailyGoal"] as? Number)?.toInt() ?: 2000).coerceIn(800, 10000),
            unitSystem = enumOrDefault(map["unitSystem"] as? String, UnitSystem.METRIC),
            sex = enumOrDefault(map["sex"] as? String, Sex.MALE),
            age = ((map["age"] as? Number)?.toInt() ?: 28).coerceIn(10, 120),
            heightCm = ((map["heightCm"] as? Number)?.toDouble() ?: 175.0)
                .takeIf { it in 50.0..280.0 } ?: 175.0,
            weightKg = ((map["weightKg"] as? Number)?.toDouble() ?: 72.0)
                .takeIf { it in 20.0..400.0 } ?: 72.0,
            activityLevel = enumOrDefault(map["activityLevel"] as? String, ActivityLevel.MODERATE),
            goalType = enumOrDefault(map["goalType"] as? String, GoalType.MAINTAIN),
            geminiModel = (map["geminiModel"] as? String)?.takeIf { it.isNotBlank() }
                ?: DEFAULT_GEMINI_MODEL,
            profileUpdatedAtMillis = updatedAt
        )
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(raw: String?, fallback: T): T =
        if (raw == null) fallback else runCatching { enumValueOf<T>(raw) }.getOrDefault(fallback)
}
