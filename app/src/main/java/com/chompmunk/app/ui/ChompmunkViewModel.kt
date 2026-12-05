package com.chompmunk.app.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.chompmunk.app.BuildConfig
import com.chompmunk.app.data.CalorieDao
import com.chompmunk.app.data.CalorieEntry
import com.chompmunk.app.data.CloudSyncState
import com.chompmunk.app.data.FirestoreSyncManager
import com.chompmunk.app.data.ThemeMode
import com.chompmunk.app.data.UserPrefs
import com.chompmunk.app.data.UserProfile
import com.chompmunk.app.data.WeightDao
import com.chompmunk.app.data.WeightEntry
import com.chompmunk.app.domain.DataBackupCodec
import com.chompmunk.app.domain.GeminiCalorieClient
import com.chompmunk.app.domain.ParsedFoodItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

data class DayCalorieSummary(
    val date: LocalDate,
    val totalCalories: Int
)

data class ChompmunkUiState(
    val isProfileLoaded: Boolean = false,
    val profile: UserProfile = UserProfile(),
    val selectedDate: LocalDate = LocalDate.now(),
    val entries: List<CalorieEntry> = emptyList(),
    val last7Days: List<DayCalorieSummary> = emptyList(),
    val weightEntries: List<WeightEntry> = emptyList(),
    val pendingItems: List<ParsedFoodItem> = emptyList(),
    val isAiLoading: Boolean = false,
    val aiError: String? = null,
    val cloudSync: CloudSyncState = CloudSyncState()
) {
    val totalCaloriesToday: Int get() = entries.sumOf { it.calories }
    val effectiveApiKey: String
        get() = profile.customApiKey.ifBlank { BuildConfig.GEMINI_API_KEY }
    val hasBuildConfigKey: Boolean
        get() = BuildConfig.GEMINI_API_KEY.isNotBlank()
}

@OptIn(ExperimentalCoroutinesApi::class)
class ChompmunkViewModel(
    private val dao: CalorieDao,
    private val weightDao: WeightDao,
    private val prefs: UserPrefs,
    private val syncManager: FirestoreSyncManager? = null,
    private val geminiClient: GeminiCalorieClient = GeminiCalorieClient()
) : ViewModel() {

    private var pendingSyncJob: Job? = null

    init {
        viewModelScope.launch {
            prefs.migratePlaintextApiKeyIfNeeded()
            if (syncManager?.state?.value?.isSignedIn == true) {
                syncManager.syncNow()
            }
        }
    }

    private val selectedDateFlow = MutableStateFlow(LocalDate.now())
    private val pendingItemsFlow = MutableStateFlow<List<ParsedFoodItem>>(emptyList())
    private val isAiLoadingFlow = MutableStateFlow(false)
    private val aiErrorFlow = MutableStateFlow<String?>(null)
    private val cloudSyncFlow: StateFlow<CloudSyncState> =
        syncManager?.state ?: MutableStateFlow(CloudSyncState())

    private val entriesFlow = selectedDateFlow.flatMapLatest { date ->
        dao.observeEntriesForDay(date.toEpochDay())
    }

    private val last7DaysFlow = selectedDateFlow.flatMapLatest {
        val today = LocalDate.now()
        val start = today.minusDays(6)
        dao.observeDailyTotals(start.toEpochDay(), today.toEpochDay()).map { totals ->
            val byDay = totals.associateBy { it.dateEpochDay }
            (0L..6L).map { offset ->
                val day = start.plusDays(offset)
                DayCalorieSummary(
                    date = day,
                    totalCalories = byDay[day.toEpochDay()]?.totalCalories ?: 0
                )
            }
        }
    }

    private val profileWithLoadedFlow = prefs.profileFlow.map { it to true }

    private val historyDataFlow = combine(
        last7DaysFlow,
        weightDao.observeAll()
    ) { week, weights -> week to weights }

    private val auxStateFlow = combine(
        pendingItemsFlow,
        isAiLoadingFlow,
        aiErrorFlow,
        cloudSyncFlow
    ) { pending, loading, err, sync ->
        AuxUiState(pending, loading, err, sync)
    }

    val uiState: StateFlow<ChompmunkUiState> = combine(
        profileWithLoadedFlow,
        selectedDateFlow,
        entriesFlow,
        historyDataFlow,
        auxStateFlow
    ) { (profile, loaded), date, entries, (week, weights), aux ->
        ChompmunkUiState(
            isProfileLoaded = loaded,
            profile = profile,
            selectedDate = date,
            entries = entries,
            last7Days = week,
            weightEntries = weights,
            pendingItems = aux.pendingItems,
            isAiLoading = aux.isAiLoading,
            aiError = aux.aiError,
            cloudSync = aux.cloudSync
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ChompmunkUiState()
    )

    private fun scheduleCloudSync() {
        val manager = syncManager ?: return
        if (!manager.state.value.isSignedIn) return
        pendingSyncJob?.cancel()
        pendingSyncJob = viewModelScope.launch {
            delay(1_500L)
            manager.syncNow()
        }
    }

    fun selectDate(date: LocalDate) {
        selectedDateFlow.value = date
    }

    fun shiftDate(days: Long) {
        selectedDateFlow.value = selectedDateFlow.value.plusDays(days)
    }

    fun submitAiPrompt(prompt: String) {
        val trimmed = prompt.trim()
        if (trimmed.isEmpty() || isAiLoadingFlow.value) return
        val current = uiState.value
        val apiKey = current.effectiveApiKey
        val model = current.profile.geminiModel
        viewModelScope.launch {
            isAiLoadingFlow.value = true
            aiErrorFlow.value = null
            val result = geminiClient.estimateCalories(trimmed, apiKey, model)
            isAiLoadingFlow.value = false
            result.onSuccess { items ->
                pendingItemsFlow.value = items
            }.onFailure { err ->
                aiErrorFlow.value = err.message ?: "Failed to estimate calories."
            }
        }
    }

    fun updatePendingItem(updated: ParsedFoodItem) {
        pendingItemsFlow.value = pendingItemsFlow.value.map {
            if (it.id == updated.id) updated else it
        }
    }

    fun removePendingItem(id: Long) {
        pendingItemsFlow.value = pendingItemsFlow.value.filterNot { it.id == id }
    }

    fun dismissPending() {
        pendingItemsFlow.value = emptyList()
        aiErrorFlow.value = null
    }

    fun clearAiError() {
        aiErrorFlow.value = null
    }

    fun confirmPendingItems() {
        val items = pendingItemsFlow.value
        if (items.isEmpty()) return
        val epochDay = selectedDateFlow.value.toEpochDay()
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            dao.insertAll(
                items.mapIndexed { idx, item ->
                    CalorieEntry(
                        dateEpochDay = epochDay,
                        name = item.name.trim().take(300),
                        portion = item.portion.trim().ifEmpty { "1 serving" }.take(200),
                        calories = item.calories.coerceIn(0, 100_000),
                        createdAtMillis = now + idx
                    )
                }
            )
            pendingItemsFlow.value = emptyList()
            aiErrorFlow.value = null
            scheduleCloudSync()
        }
    }

    fun addManualEntry(name: String, portion: String, calories: Int) {
        val cleanName = name.trim().take(300)
        if (cleanName.isEmpty()) return
        val epochDay = selectedDateFlow.value.toEpochDay()
        viewModelScope.launch {
            dao.insert(
                CalorieEntry(
                    dateEpochDay = epochDay,
                    name = cleanName,
                    portion = portion.trim().take(200),
                    calories = calories.coerceIn(0, 100_000)
                )
            )
            scheduleCloudSync()
        }
    }

    fun updateEntry(entry: CalorieEntry) {
        val cleanName = entry.name.trim().take(300)
        if (cleanName.isEmpty()) return
        viewModelScope.launch {
            dao.update(
                entry.copy(
                    name = cleanName,
                    portion = entry.portion.trim().take(200),
                    calories = entry.calories.coerceIn(0, 100_000),
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
            scheduleCloudSync()
        }
    }

    fun deleteEntry(entry: CalorieEntry) {
        viewModelScope.launch {
            dao.softDelete(entry.id)
            scheduleCloudSync()
        }
    }

    fun saveOnboarding(profile: UserProfile) {
        viewModelScope.launch {
            prefs.saveProfile(profile.copy(onboardingCompleted = true))
            if (profile.weightKg > 0.0) {
                weightDao.upsert(
                    WeightEntry(
                        dateEpochDay = LocalDate.now().toEpochDay(),
                        weightKg = profile.weightKg
                    )
                )
            }
            pendingSyncJob?.cancel()
            if (syncManager?.state?.value?.isSignedIn == true) {
                syncManager.syncNow()
            }
        }
    }

    fun logWeight(date: LocalDate, weightKg: Double) {
        if (weightKg !in 20.0..400.0) return
        val epochDay = date.toEpochDay()
        viewModelScope.launch {
            weightDao.upsert(
                WeightEntry(
                    dateEpochDay = epochDay,
                    weightKg = weightKg,
                    updatedAtMillis = System.currentTimeMillis(),
                    deletedAtMillis = null
                )
            )
            val latestDay = uiState.value.weightEntries.maxOfOrNull { it.dateEpochDay }
            if (latestDay == null || epochDay >= latestDay) {
                prefs.updateWeightKg(weightKg)
            }
            scheduleCloudSync()
        }
    }

    fun deleteWeight(entry: WeightEntry) {
        viewModelScope.launch {
            weightDao.softDelete(entry.dateEpochDay)
            scheduleCloudSync()
        }
    }

    suspend fun buildJsonExport(): String = withContext(Dispatchers.IO) {
        DataBackupCodec.exportJson(
            profile = uiState.value.profile,
            calorieEntries = dao.getAll(),
            weightEntries = weightDao.getAll()
        )
    }

    suspend fun buildCsvExport(): String = withContext(Dispatchers.IO) {
        DataBackupCodec.exportCsv(dao.getAll())
    }

    suspend fun importBackup(rawText: String): Result<String> = withContext(Dispatchers.IO) {
        DataBackupCodec.importAuto(rawText).map { payload ->
            val existingKeys = dao.getAll().mapTo(HashSet()) { e ->
                "${e.dateEpochDay}|${e.name}|${e.portion}|${e.calories}|${e.createdAtMillis}"
            }
            val newCalories = payload.calorieEntries.filter { e ->
                existingKeys.add("${e.dateEpochDay}|${e.name}|${e.portion}|${e.calories}|${e.createdAtMillis}")
            }
            if (newCalories.isNotEmpty()) {
                dao.insertAll(newCalories)
            }
            if (payload.weightEntries.isNotEmpty()) {
                weightDao.upsertAll(payload.weightEntries)
            }
            payload.profile?.let { importedProfile ->
                val current = uiState.value.profile
                prefs.saveProfile(
                    importedProfile.copy(
                        onboardingCompleted = true,
                        customApiKey = current.customApiKey,
                        geminiModel = current.geminiModel
                    )
                )
            }
            val parts = buildList {
                if (newCalories.isNotEmpty()) add("${newCalories.size} food entries")
                if (payload.weightEntries.isNotEmpty()) add("${payload.weightEntries.size} weight logs")
                if (payload.profile != null) add("profile settings")
            }
            if (parts.isEmpty()) {
                "Backup already up to date (no new entries)."
            } else {
                scheduleCloudSync()
                "Imported ${parts.joinToString(", ")}."
            }
        }
    }

    fun updateDailyGoal(goal: Int) {
        viewModelScope.launch {
            prefs.updateDailyGoal(goal)
            scheduleCloudSync()
        }
    }

    fun updateApiKey(key: String) {
        viewModelScope.launch {
            prefs.updateApiKey(key)
        }
    }

    fun updateGeminiModel(model: String) {
        viewModelScope.launch {
            prefs.updateGeminiModel(model)
            scheduleCloudSync()
        }
    }

    fun updateThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            prefs.updateThemeMode(mode)
        }
    }

    suspend fun signInCloud(email: String, password: String): Result<String> {
        val manager = syncManager ?: return Result.failure(IllegalStateException("Cloud sync unavailable."))
        return viewModelScope.async { manager.signIn(email, password) }.await()
    }

    suspend fun signUpCloud(email: String, password: String): Result<String> {
        val manager = syncManager ?: return Result.failure(IllegalStateException("Cloud sync unavailable."))
        return viewModelScope.async { manager.signUp(email, password) }.await()
    }

    suspend fun signInWithGoogle(activityContext: Context): Result<String> {
        val manager = syncManager ?: return Result.failure(IllegalStateException("Cloud sync unavailable."))
        return viewModelScope.async { manager.signInWithGoogle(activityContext) }.await()
    }

    suspend fun checkEmailVerified(): Result<String> {
        val manager = syncManager ?: return Result.failure(IllegalStateException("Cloud sync unavailable."))
        return viewModelScope.async { manager.checkEmailVerified() }.await()
    }

    suspend fun resendVerificationEmail(): Result<String> {
        val manager = syncManager ?: return Result.failure(IllegalStateException("Cloud sync unavailable."))
        return viewModelScope.async { manager.resendVerificationEmail() }.await()
    }

    fun signOutCloud() {
        pendingSyncJob?.cancel()
        pendingItemsFlow.value = emptyList()
        aiErrorFlow.value = null
        viewModelScope.launch {
            syncManager?.signOut()
        }
    }

    suspend fun syncCloudNow(): Result<String> {
        val manager = syncManager ?: return Result.failure(IllegalStateException("Cloud sync unavailable."))
        return manager.syncNow()
    }

    suspend fun syncEncryptedApiKey(apiKey: String, passphrase: String): Result<String> {
        val manager = syncManager ?: return Result.failure(IllegalStateException("Cloud sync unavailable."))
        val trimmed = apiKey.trim()
        if (trimmed.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter a Gemini API key first."))
        }
        prefs.updateApiKey(trimmed)
        return manager.uploadEncryptedApiKey(trimmed, passphrase)
    }

    suspend fun restoreEncryptedApiKey(passphrase: String): Result<String> {
        val manager = syncManager ?: return Result.failure(IllegalStateException("Cloud sync unavailable."))
        return manager.restoreEncryptedApiKey(passphrase)
    }

    suspend fun deleteSyncedApiKey(): Result<String> {
        val manager = syncManager ?: return Result.failure(IllegalStateException("Cloud sync unavailable."))
        return manager.deleteSyncedApiKey()
    }

    private data class AuxUiState(
        val pendingItems: List<ParsedFoodItem>,
        val isAiLoading: Boolean,
        val aiError: String?,
        val cloudSync: CloudSyncState
    )

    class Factory(
        private val dao: CalorieDao,
        private val weightDao: WeightDao,
        private val prefs: UserPrefs,
        private val syncManager: FirestoreSyncManager? = null
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ChompmunkViewModel(dao, weightDao, prefs, syncManager) as T
        }
    }
}
