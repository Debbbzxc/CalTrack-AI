package com.chompmunk.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.chompmunk.app.domain.ActivityLevel
import com.chompmunk.app.domain.GoalType
import com.chompmunk.app.domain.Sex
import com.chompmunk.app.domain.UnitSystem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "chompmunk_prefs")

const val DEFAULT_GEMINI_MODEL = "gemini-3.5-flash-lite"

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

data class UserProfile(
    val onboardingCompleted: Boolean = false,
    val dailyGoal: Int = 2000,
    val unitSystem: UnitSystem = UnitSystem.METRIC,
    val sex: Sex = Sex.MALE,
    val age: Int = 28,
    val heightCm: Double = 175.0,
    val weightKg: Double = 72.0,
    val activityLevel: ActivityLevel = ActivityLevel.MODERATE,
    val goalType: GoalType = GoalType.MAINTAIN,
    val customApiKey: String = "",
    val geminiModel: String = DEFAULT_GEMINI_MODEL,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val profileUpdatedAtMillis: Long = 0L
)

class UserPrefs(private val context: Context) {

    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val DAILY_GOAL = intPreferencesKey("daily_goal")
        val UNIT_SYSTEM = stringPreferencesKey("unit_system")
        val SEX = stringPreferencesKey("sex")
        val AGE = intPreferencesKey("age")
        val HEIGHT_CM = doublePreferencesKey("height_cm")
        val WEIGHT_KG = doublePreferencesKey("weight_kg")
        val ACTIVITY_LEVEL = stringPreferencesKey("activity_level")
        val GOAL_TYPE = stringPreferencesKey("goal_type")
        val CUSTOM_API_KEY = stringPreferencesKey("custom_api_key")
        val GEMINI_MODEL = stringPreferencesKey("gemini_model")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val PROFILE_UPDATED_AT = longPreferencesKey("profile_updated_at")
        val LAST_SIGNED_IN_UID = stringPreferencesKey("last_signed_in_uid")
    }

    val profileFlow: Flow<UserProfile> = context.dataStore.data.map { prefs ->
        UserProfile(
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            dailyGoal = prefs[Keys.DAILY_GOAL] ?: 2000,
            unitSystem = prefs[Keys.UNIT_SYSTEM]?.let { runCatching { UnitSystem.valueOf(it) }.getOrNull() }
                ?: UnitSystem.METRIC,
            sex = prefs[Keys.SEX]?.let { runCatching { Sex.valueOf(it) }.getOrNull() }
                ?: Sex.MALE,
            age = prefs[Keys.AGE] ?: 28,
            heightCm = prefs[Keys.HEIGHT_CM] ?: 175.0,
            weightKg = prefs[Keys.WEIGHT_KG] ?: 72.0,
            activityLevel = prefs[Keys.ACTIVITY_LEVEL]?.let { runCatching { ActivityLevel.valueOf(it) }.getOrNull() }
                ?: ActivityLevel.MODERATE,
            goalType = prefs[Keys.GOAL_TYPE]?.let { runCatching { GoalType.valueOf(it) }.getOrNull() }
                ?: GoalType.MAINTAIN,
            customApiKey = ApiKeyCipher.decrypt(prefs[Keys.CUSTOM_API_KEY] ?: ""),
            geminiModel = prefs[Keys.GEMINI_MODEL]?.takeIf { it.isNotBlank() } ?: DEFAULT_GEMINI_MODEL,
            themeMode = prefs[Keys.THEME_MODE]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                ?: ThemeMode.SYSTEM,
            profileUpdatedAtMillis = prefs[Keys.PROFILE_UPDATED_AT] ?: 0L
        )
    }

    suspend fun saveProfile(profile: UserProfile, updatedAtMillis: Long = System.currentTimeMillis()) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_COMPLETED] = profile.onboardingCompleted
            prefs[Keys.DAILY_GOAL] = profile.dailyGoal
            prefs[Keys.UNIT_SYSTEM] = profile.unitSystem.name
            prefs[Keys.SEX] = profile.sex.name
            prefs[Keys.AGE] = profile.age
            prefs[Keys.HEIGHT_CM] = profile.heightCm
            prefs[Keys.WEIGHT_KG] = profile.weightKg
            prefs[Keys.ACTIVITY_LEVEL] = profile.activityLevel.name
            prefs[Keys.GOAL_TYPE] = profile.goalType.name
            prefs[Keys.GEMINI_MODEL] = profile.geminiModel.trim().removePrefix("models/").ifEmpty { DEFAULT_GEMINI_MODEL }
            prefs[Keys.PROFILE_UPDATED_AT] = updatedAtMillis
        }
    }

    suspend fun updateDailyGoal(goal: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DAILY_GOAL] = goal.coerceIn(800, 10000)
            prefs[Keys.PROFILE_UPDATED_AT] = System.currentTimeMillis()
        }
    }

    suspend fun updateWeightKg(weightKg: Double) {
        if (weightKg <= 0.0) return
        context.dataStore.edit { prefs ->
            prefs[Keys.WEIGHT_KG] = weightKg
            prefs[Keys.PROFILE_UPDATED_AT] = System.currentTimeMillis()
        }
    }

    suspend fun updateApiKey(key: String) {
        val trimmed = key.trim()
        val stored = if (trimmed.isEmpty()) "" else ApiKeyCipher.encrypt(trimmed)
        context.dataStore.edit { prefs ->
            prefs[Keys.CUSTOM_API_KEY] = stored
        }
    }

    suspend fun migratePlaintextApiKeyIfNeeded() {
        context.dataStore.edit { prefs ->
            val raw = prefs[Keys.CUSTOM_API_KEY] ?: return@edit
            if (raw.isNotBlank() && !ApiKeyCipher.isEncrypted(raw)) {
                prefs[Keys.CUSTOM_API_KEY] = ApiKeyCipher.encrypt(raw.trim())
            }
        }
    }

    suspend fun updateGeminiModel(model: String) {
        val cleaned = model.trim().removePrefix("models/")
        context.dataStore.edit { prefs ->
            prefs[Keys.GEMINI_MODEL] = cleaned.ifEmpty { DEFAULT_GEMINI_MODEL }
            prefs[Keys.PROFILE_UPDATED_AT] = System.currentTimeMillis()
        }
    }

    suspend fun updateThemeMode(mode: ThemeMode) {
        context.dataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }

    suspend fun getLastSignedInUid(): String? =
        context.dataStore.data.map { it[Keys.LAST_SIGNED_IN_UID] }.first()

    suspend fun setLastSignedInUid(uid: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LAST_SIGNED_IN_UID] = uid
        }
    }

    suspend fun clearAll() {
        context.dataStore.edit { it.clear() }
    }
}
