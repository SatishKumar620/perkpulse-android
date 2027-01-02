package com.codeera.perkpulse.data.auth

import android.app.Activity
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.codeera.perkpulse.data.model.AuthProviderType
import com.codeera.perkpulse.data.model.UserProfile
import com.codeera.perkpulse.data.network.BackendApiClient
import com.codeera.perkpulse.data.network.ProfileSyncPayload
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.tasks.await

/**
 * Production Firebase Authentication repository wired to the PerkPulse Cloud Run API.
 * Auto-activated in PerkPulseApp whenever `app/google-services.json` is present (`BuildConfig.FIREBASE_ENABLED`).
 *
 * - Email/Password: live Firebase Auth + sends verification email on sign-up.
 * - Google Sign-In: Android Credential Manager + GoogleIdTokenCredential -> FirebaseAuth.
 * - Facebook / X (Twitter): require separate Meta / X Developer app credentials in Firebase Console.
 */
class FirebaseAuthRepository(
    context: Context,
    private val apiClient: BackendApiClient
) : AuthRepository {

    private val appContext = context.applicationContext
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val credentialManager by lazy { CredentialManager.create(appContext) }

    override val isLiveFirebase: Boolean = true

    suspend fun currentIdToken(forceRefresh: Boolean = false): String? =
        auth.currentUser?.getIdToken(forceRefresh)?.await()?.token

    override suspend fun signInWithProvider(
        provider: AuthProviderType,
        emailInput: String?,
        passwordInput: String?,
        isSignUp: Boolean
    ): Result<UserProfile> = runCatching {
        when (provider) {
            AuthProviderType.EMAIL -> {
                val email = emailInput?.trim().orEmpty()
                val pass = passwordInput.orEmpty()
                require(email.contains("@") && email.contains(".")) { "Enter a valid email address." }
                require(pass.length >= 6) { "Password must be at least 6 characters." }

                val res = if (isSignUp) {
                    auth.createUserWithEmailAndPassword(email, pass).await()
                } else {
                    auth.signInWithEmailAndPassword(email, pass).await()
                }
                val user = requireNotNull(res.user) { "Authentication succeeded without a user." }
                if (isSignUp && !user.isEmailVerified) {
                    runCatching { user.sendEmailVerification().await() }
                }
                toUserProfile(user.uid, user.email.orEmpty(), user.displayName, provider)
            }

            AuthProviderType.GOOGLE -> {
                error("Google Sign-In requires an Activity context.")
            }

            AuthProviderType.FACEBOOK -> {
                error("Facebook Login requires a Meta Developer App ID configured in Firebase Console.")
            }

            AuthProviderType.X_TWITTER -> {
                error("X (Twitter) Login requires an X Developer OAuth key configured in Firebase Console.")
            }
        }
    }

    override suspend fun signInWithGoogleActivity(activity: Activity): Result<UserProfile> = runCatching {
        val webClientIdRes = appContext.resources.getIdentifier(
            "default_web_client_id",
            "string",
            appContext.packageName
        )
        require(webClientIdRes != 0) {
            "Missing default_web_client_id. Add your SHA-1 fingerprint in Firebase Console and refresh google-services.json."
        }
        val webClientId = appContext.getString(webClientIdRes)
        require(webClientId.isNotBlank()) { "Web Client ID is empty." }

        val googleOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(webClientId)
            .setAutoSelectEnabled(false)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleOption)
            .build()

        val result = credentialManager.getCredential(activity, request)
        val credential = result.credential
        require(
            credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            "Unexpected credential type returned by Credential Manager."
        }

        val googleCred = GoogleIdTokenCredential.createFrom(credential.data)
        val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
        val authResult = auth.signInWithCredential(firebaseCred).await()
        val user = requireNotNull(authResult.user) { "Firebase Google Sign-In returned no user." }
        toUserProfile(user.uid, user.email.orEmpty(), user.displayName, AuthProviderType.GOOGLE)
    }

    override suspend fun completeOrUpdateProfile(
        existing: UserProfile,
        displayName: String,
        username: String,
        avatarEmoji: String,
        avatarColorHex: Long,
        regionCode: String,
        acceptedTerms: Boolean,
        confirmedMinAge: Boolean
    ): Result<UserProfile> = runCatching {
        val cleanName = displayName.trim()
        val cleanHandle = username.trim().lowercase().removePrefix("@")
        require(cleanName.length >= 2) { "Display name must be at least 2 characters." }
        require(cleanHandle.matches(Regex("^[a-z0-9_]{3,20}$"))) {
            "Username must be 3–20 characters (letters, numbers, underscore)."
        }
        require(acceptedTerms) { "Please accept the Terms & Privacy Policy." }
        require(confirmedMinAge) { "Please confirm you meet the minimum age requirement (13+)." }

        val effectiveRegion = if (existing.profileCompleted) existing.regionCode else regionCode
        val token = currentIdToken()
        if (!token.isNullOrBlank()) {
            // Best-effort sync to live Cloud Run + Firestore backend (non-blocking if offline)
            apiClient.syncProfile(
                idToken = token,
                payload = ProfileSyncPayload(
                    displayName = cleanName,
                    username = cleanHandle,
                    avatarEmoji = avatarEmoji,
                    avatarColorHex = avatarColorHex,
                    regionCode = effectiveRegion,
                    acceptedTerms = true,
                    confirmedMinAge = true
                )
            )
        }

        existing.copy(
            displayName = cleanName,
            username = cleanHandle,
            avatarEmoji = avatarEmoji,
            avatarColorHex = avatarColorHex,
            regionCode = effectiveRegion,
            acceptedTerms = true,
            confirmedMinAge = true,
            profileCompleted = true
        )
    }

    override suspend fun signOut() {
        runCatching { auth.signOut() }
    }

    override suspend fun deleteAccount(userId: String): Result<Unit> = runCatching {
        val token = currentIdToken(forceRefresh = true)
        if (!token.isNullOrBlank()) {
            apiClient.deleteAccount(token).getOrThrow()
        }
        auth.currentUser?.delete()?.await()
    }

    private fun toUserProfile(
        uid: String,
        email: String,
        displayName: String?,
        provider: AuthProviderType
    ): UserProfile {
        val safeName = displayName?.trim().orEmpty().ifBlank {
            email.substringBefore("@").ifBlank { "Player" }
        }
        val handle = safeName.lowercase().replace(Regex("[^a-z0-9_]"), "_").take(16).ifBlank { "player" }
        return UserProfile(
            userId = uid,
            provider = provider,
            email = email,
            displayName = safeName,
            username = if (handle.length < 3) "${handle}123" else handle,
            avatarEmoji = "gamepad",
            avatarColorHex = 0xFF4F46E5,
            regionCode = "IN",
            acceptedTerms = false,
            confirmedMinAge = false,
            profileCompleted = false,
            createdAtEpochMs = System.currentTimeMillis()
        )
    }
}
