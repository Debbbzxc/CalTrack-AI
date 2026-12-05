package com.chompmunk.app.data

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class CloudSyncState(
    val isConfigured: Boolean = false,
    val userEmail: String? = null,
    val pendingVerificationEmail: String? = null,
    val isSyncing: Boolean = false,
    val lastSyncedAtMillis: Long? = null,
    val error: String? = null,
    val hasSyncedApiKey: Boolean = false,
    val syncedApiKeyUpdatedAtMillis: Long? = null
) {
    val isSignedIn: Boolean get() = userEmail != null
    val isPendingVerification: Boolean get() = pendingVerificationEmail != null
}

class FirestoreSyncManager(
    context: Context,
    private val calorieDao: CalorieDao,
    private val weightDao: WeightDao,
    private val prefs: UserPrefs
) {
    private val appContext = context.applicationContext
    private val syncMutex = Mutex()
    private val configured: Boolean = initFirebaseIfAvailable()

    private val auth: FirebaseAuth? = if (configured) FirebaseAuth.getInstance() else null
    private val firestore: FirebaseFirestore? = if (configured) FirebaseFirestore.getInstance() else null

    private val _state = MutableStateFlow(
        CloudSyncState(
            isConfigured = configured,
            userEmail = auth?.currentUser?.takeIf { it.isEmailVerified }?.email,
            pendingVerificationEmail = auth?.currentUser?.takeIf { !it.isEmailVerified }?.email
        )
    )
    val state: StateFlow<CloudSyncState> = _state.asStateFlow()

    private fun initFirebaseIfAvailable(): Boolean {
        if (FirebaseApp.getApps(appContext).isNotEmpty()) return true
        return runCatching { FirebaseApp.initializeApp(appContext) != null }.getOrDefault(false)
    }

    suspend fun signIn(email: String, password: String): Result<String> {
        val firebaseAuth = auth ?: return Result.failure(IllegalStateException(NOT_CONFIGURED_MSG))
        val cleanEmail = email.trim()
        if (cleanEmail.isEmpty() || password.length < 6) {
            return Result.failure(IllegalArgumentException("Enter a valid email and a password of at least 6 characters."))
        }
        _state.update { it.copy(isSyncing = true, error = null) }
        return try {
            firebaseAuth.signInWithEmailAndPassword(cleanEmail, password).await()
            val user = firebaseAuth.currentUser
            if (user != null && !user.isEmailVerified) {
                _state.update {
                    it.copy(
                        userEmail = null,
                        pendingVerificationEmail = user.email,
                        isSyncing = false,
                        error = null
                    )
                }
                Result.success("Please verify your email address to continue.")
            } else {
                finishAuthAndSync()
            }
        } catch (cancelled: CancellationException) {
            _state.update { it.copy(isSyncing = false) }
            throw cancelled
        } catch (err: Exception) {
            _state.update { it.copy(isSyncing = false, error = err.message ?: "Sign-in failed.") }
            Result.failure(err)
        }
    }

    suspend fun signUp(email: String, password: String): Result<String> {
        val firebaseAuth = auth ?: return Result.failure(IllegalStateException(NOT_CONFIGURED_MSG))
        val cleanEmail = email.trim()
        if (cleanEmail.isEmpty() || password.length < 6) {
            return Result.failure(IllegalArgumentException("Enter a valid email and a password of at least 6 characters."))
        }
        _state.update { it.copy(isSyncing = true, error = null) }
        return try {
            firebaseAuth.createUserWithEmailAndPassword(cleanEmail, password).await()
            val user = firebaseAuth.currentUser
                ?: error("Account created, but user session is unavailable.")
            // Ensure a brand-new account never inherits leftover local data.
            syncMutex.withLock { clearLocalAccountData() }
            val sendErr = runCatching { user.sendEmailVerification().await() }.exceptionOrNull()
            if (sendErr is CancellationException) {
                _state.update { it.copy(isSyncing = false) }
                throw sendErr
            }
            _state.update {
                it.copy(
                    userEmail = null,
                    pendingVerificationEmail = user.email,
                    isSyncing = false,
                    error = sendErr?.message
                )
            }
            if (sendErr != null) {
                Result.failure(sendErr)
            } else {
                Result.success("Confirmation email sent to ${user.email}.")
            }
        } catch (cancelled: CancellationException) {
            _state.update { it.copy(isSyncing = false) }
            throw cancelled
        } catch (err: Exception) {
            _state.update { it.copy(isSyncing = false, error = err.message ?: "Account creation failed.") }
            Result.failure(err)
        }
    }

    suspend fun resendVerificationEmail(): Result<String> {
        val user = auth?.currentUser
            ?: return Result.failure(IllegalStateException("No account pending verification."))
        _state.update { it.copy(isSyncing = true, error = null) }
        return try {
            user.sendEmailVerification().await()
            _state.update { it.copy(isSyncing = false, error = null) }
            Result.success("Confirmation email resent to ${user.email}.")
        } catch (cancelled: CancellationException) {
            _state.update { it.copy(isSyncing = false) }
            throw cancelled
        } catch (err: Exception) {
            _state.update { it.copy(isSyncing = false, error = err.message ?: "Could not resend confirmation email.") }
            Result.failure(err)
        }
    }

    suspend fun checkEmailVerified(): Result<String> {
        val user = auth?.currentUser
            ?: return Result.failure(IllegalStateException("No account pending verification."))
        _state.update { it.copy(isSyncing = true, error = null) }
        return try {
            user.reload().await()
            if (user.isEmailVerified) {
                // Force-refresh ID token so Firestore rules see email_verified == true immediately.
                user.getIdToken(true).await()
                finishAuthAndSync()
            } else {
                val msg = "Email not verified yet. Open the link in your inbox (check spam too), then try again."
                _state.update { it.copy(isSyncing = false, error = msg) }
                Result.failure(IllegalStateException(msg))
            }
        } catch (cancelled: CancellationException) {
            _state.update { it.copy(isSyncing = false) }
            throw cancelled
        } catch (err: Exception) {
            _state.update { it.copy(isSyncing = false, error = err.message ?: "Could not verify email status.") }
            Result.failure(err)
        }
    }

    suspend fun signInWithGoogle(activityContext: Context): Result<String> {
        val firebaseAuth = auth ?: return Result.failure(IllegalStateException(NOT_CONFIGURED_MSG))
        val webClientId = resolveWebClientId()
            ?: return Result.failure(
                IllegalStateException(
                    "Google Sign-In is not configured. Enable Google in Firebase Authentication, add your SHA-1, and re-download app/google-services.json."
                )
            )
        _state.update { it.copy(isSyncing = true, error = null) }
        return try {
            val googleOption = GetSignInWithGoogleOption.Builder(webClientId).build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleOption)
                .build()
            val result = CredentialManager.create(activityContext).getCredential(activityContext, request)
            val cred = result.credential
            if (cred !is CustomCredential || cred.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                error("Unexpected credential type returned by Google Sign-In.")
            }
            val idToken = GoogleIdTokenCredential.createFrom(cred.data).idToken
            firebaseAuth.signInWithCredential(GoogleAuthProvider.getCredential(idToken, null)).await()
            finishAuthAndSync()
        } catch (cancelled: GetCredentialCancellationException) {
            _state.update { it.copy(isSyncing = false) }
            Result.failure(cancelled)
        } catch (cancelled: CancellationException) {
            _state.update { it.copy(isSyncing = false) }
            throw cancelled
        } catch (err: Exception) {
            _state.update { it.copy(isSyncing = false, error = err.message ?: "Google Sign-In failed.") }
            Result.failure(err)
        }
    }

    // Pull profile before exposing userEmail so reinstall sign-in doesn't jump to Onboarding mid-sync.
    private suspend fun finishAuthAndSync(): Result<String> {
        val email = auth?.currentUser?.email
        val syncResult = syncNow()
        _state.update {
            it.copy(
                userEmail = email,
                pendingVerificationEmail = null,
                isSyncing = false
            )
        }
        return syncResult
    }

    // Read dynamically so the project still compiles before google-services.json is added.
    private fun resolveWebClientId(): String? {
        val resId = appContext.resources.getIdentifier(
            "default_web_client_id",
            "string",
            appContext.packageName
        )
        if (resId == 0) return null
        return runCatching { appContext.getString(resId).trim() }.getOrNull()?.takeIf { it.isNotEmpty() }
    }

    private suspend fun clearLocalAccountData() = withContext(Dispatchers.IO) {
        calorieDao.deleteAll()
        weightDao.deleteAll()
        prefs.clearAll()
    }

    suspend fun signOut() {
        syncMutex.withLock {
            auth?.signOut()
            clearLocalAccountData()
            _state.update {
                it.copy(
                    userEmail = null,
                    pendingVerificationEmail = null,
                    isSyncing = false,
                    lastSyncedAtMillis = null,
                    error = null,
                    hasSyncedApiKey = false,
                    syncedApiKeyUpdatedAtMillis = null
                )
            }
        }
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }

    suspend fun syncNow(): Result<String> {
        val firebaseAuth = auth ?: return Result.failure(IllegalStateException(NOT_CONFIGURED_MSG))
        val db = firestore ?: return Result.failure(IllegalStateException(NOT_CONFIGURED_MSG))
        val currentUser = firebaseAuth.currentUser
            ?: return Result.failure(IllegalStateException("Sign in to sync with Firestore."))
        if (!currentUser.isEmailVerified) {
            return Result.failure(IllegalStateException("Verify your email before syncing."))
        }
        val uid = currentUser.uid

        return syncMutex.withLock {
            _state.update { it.copy(isSyncing = true, error = null) }
            withContext(Dispatchers.IO) {
                runCatching {
                    // Defense-in-depth: wipe local data if a different account was previously stored.
                    if (SyncMerge.shouldClearLocalOnSwitch(prefs.getLastSignedInUid(), uid)) {
                        clearLocalAccountData()
                    }
                    prefs.setLastSignedInUid(uid)

                    val userDoc = db.collection("users").document(uid)
                    val profileRef = userDoc.collection("meta").document("profile")
                    val secretRef = userDoc.collection("secrets").document("gemini")
                    val caloriesCol = userDoc.collection("calorieEntries")
                    val weightsCol = userDoc.collection("weightEntries")

                    // 1. Pull remote state
                    // shortcut: pulls full user collections each sync, switch to updatedAtMillis cursor query above ~2k entries
                    val remoteProfileSnap = profileRef.get().await()
                    val remoteProfile = remoteProfileSnap.data?.let { SyncMerge.profileFromMap(it) }
                    val remoteSecret = runCatching {
                        secretRef.get().await().data?.let { ApiKeySyncCipher.fromMap(it) }
                    }.getOrNull()

                    val remoteCalories = caloriesCol.get().await().documents.mapNotNull { doc ->
                        doc.data?.let { SyncMerge.calorieFromMap(doc.id, it) }
                    }
                    val remoteWeights = weightsCol.get().await().documents.mapNotNull { doc ->
                        doc.data?.let { SyncMerge.weightFromMap(it) }
                    }

                    // 2. Read local state (including soft-deleted tombstones)
                    val localProfile = prefs.profileFlow.first()
                    val localCalories = calorieDao.getAllIncludingDeleted()
                    val localWeights = weightDao.getAllIncludingDeleted()

                    // 3. Merge profile
                    val profileAction = SyncMerge.decideProfileMerge(localProfile, remoteProfile)
                    if (profileAction == ProfileMergeAction.APPLY_REMOTE && remoteProfile != null) {
                        prefs.saveProfile(
                            profile = remoteProfile.copy(customApiKey = localProfile.customApiKey),
                            updatedAtMillis = remoteProfile.profileUpdatedAtMillis
                        )
                    }

                    // 4. Merge calories & weights
                    val caloriePlan = SyncMerge.mergeCalories(localCalories, remoteCalories)
                    if (caloriePlan.toInsertLocal.isNotEmpty()) {
                        calorieDao.insertAll(caloriePlan.toInsertLocal)
                    }
                    caloriePlan.toUpdateLocal.forEach { calorieDao.update(it) }

                    val weightPlan = SyncMerge.mergeWeights(localWeights, remoteWeights)
                    if (weightPlan.toUpsertLocal.isNotEmpty()) {
                        weightDao.upsertAll(weightPlan.toUpsertLocal)
                    }

                    // 5. Push local-newer changes in Firestore batches (max 500 ops per batch)
                    val pendingWrites = buildList<Pair<com.google.firebase.firestore.DocumentReference, Map<String, Any?>>> {
                        if (profileAction == ProfileMergeAction.PUSH_LOCAL) {
                            add(profileRef to SyncMerge.profileToMap(localProfile))
                        }
                        caloriePlan.toPushRemote.forEach { entry ->
                            add(caloriesCol.document(entry.syncId) to SyncMerge.calorieToMap(entry))
                        }
                        weightPlan.toPushRemote.forEach { entry ->
                            add(weightsCol.document(entry.dateEpochDay.toString()) to SyncMerge.weightToMap(entry))
                        }
                    }
                    pendingWrites.chunked(450).forEach { chunk ->
                        val batch = db.batch()
                        chunk.forEach { (ref, data) -> batch.set(ref, data) }
                        batch.commit().await()
                    }

                    val now = System.currentTimeMillis()
                    _state.update {
                        it.copy(
                            isSyncing = false,
                            lastSyncedAtMillis = now,
                            error = null,
                            hasSyncedApiKey = remoteSecret != null,
                            syncedApiKeyUpdatedAtMillis = remoteSecret?.updatedAtMillis
                        )
                    }

                    val pulled = caloriePlan.toInsertLocal.size + caloriePlan.toUpdateLocal.size + weightPlan.toUpsertLocal.size
                    val pushed = pendingWrites.size
                    when {
                        pulled == 0 && pushed == 0 -> "Already up to date."
                        else -> "Synced ($pulled pulled, $pushed pushed)."
                    }
                }.onFailure { err ->
                    if (err is CancellationException) {
                        _state.update { it.copy(isSyncing = false) }
                        throw err
                    }
                    _state.update { it.copy(isSyncing = false, error = err.message ?: "Cloud sync failed.") }
                }
            }
        }
    }

    suspend fun uploadEncryptedApiKey(apiKey: String, passphrase: String): Result<String> {
        val firebaseAuth = auth ?: return Result.failure(IllegalStateException(NOT_CONFIGURED_MSG))
        val db = firestore ?: return Result.failure(IllegalStateException(NOT_CONFIGURED_MSG))
        val user = firebaseAuth.currentUser
            ?: return Result.failure(IllegalStateException("Sign in to sync your API key."))
        if (!user.isEmailVerified) {
            return Result.failure(IllegalStateException("Verify your email address before syncing your API key."))
        }
        val uid = user.uid

        return runCatching {
            val envelope = withContext(Dispatchers.Default) {
                ApiKeySyncCipher.encrypt(apiKey = apiKey, passphrase = passphrase)
            }
            withContext(Dispatchers.IO) {
                db.collection("users").document(uid)
                    .collection("secrets").document("gemini")
                    .set(ApiKeySyncCipher.toMap(envelope))
                    .await()
            }
            _state.update {
                it.copy(
                    hasSyncedApiKey = true,
                    syncedApiKeyUpdatedAtMillis = envelope.updatedAtMillis
                )
            }
            "API key encrypted and synced to your account."
        }.onFailure { err ->
            if (err is CancellationException) throw err
        }
    }

    suspend fun restoreEncryptedApiKey(passphrase: String): Result<String> {
        val firebaseAuth = auth ?: return Result.failure(IllegalStateException(NOT_CONFIGURED_MSG))
        val db = firestore ?: return Result.failure(IllegalStateException(NOT_CONFIGURED_MSG))
        val user = firebaseAuth.currentUser
            ?: return Result.failure(IllegalStateException("Sign in to restore your API key."))
        if (!user.isEmailVerified) {
            return Result.failure(IllegalStateException("Verify your email address before restoring your API key."))
        }
        val uid = user.uid

        return runCatching {
            val snap = withContext(Dispatchers.IO) {
                db.collection("users").document(uid)
                    .collection("secrets").document("gemini")
                    .get()
                    .await()
            }
            val envelope = snap.data?.let { ApiKeySyncCipher.fromMap(it) }
                ?: error("No synced API key found for this account.")
            val plaintext = withContext(Dispatchers.Default) {
                ApiKeySyncCipher.decrypt(envelope, passphrase).getOrThrow()
            }
            prefs.updateApiKey(plaintext)
            _state.update {
                it.copy(
                    hasSyncedApiKey = true,
                    syncedApiKeyUpdatedAtMillis = envelope.updatedAtMillis
                )
            }
            "Gemini API key restored to this device."
        }.onFailure { err ->
            if (err is CancellationException) throw err
        }
    }

    suspend fun deleteSyncedApiKey(): Result<String> {
        val firebaseAuth = auth ?: return Result.failure(IllegalStateException(NOT_CONFIGURED_MSG))
        val db = firestore ?: return Result.failure(IllegalStateException(NOT_CONFIGURED_MSG))
        val user = firebaseAuth.currentUser
            ?: return Result.failure(IllegalStateException("Sign in to manage synced API keys."))
        if (!user.isEmailVerified) {
            return Result.failure(IllegalStateException("Verify your email address before managing synced API keys."))
        }
        val uid = user.uid

        return runCatching {
            withContext(Dispatchers.IO) {
                db.collection("users").document(uid)
                    .collection("secrets").document("gemini")
                    .delete()
                    .await()
            }
            _state.update {
                it.copy(hasSyncedApiKey = false, syncedApiKeyUpdatedAtMillis = null)
            }
            "Synced API key deleted from cloud."
        }.onFailure { err ->
            if (err is CancellationException) throw err
        }
    }

    companion object {
        private const val NOT_CONFIGURED_MSG =
            "Firebase is not configured yet. Add app/google-services.json and rebuild."
    }
}
