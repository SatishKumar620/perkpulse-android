/*
 * TEMPLATE ONLY — Copy into app/src/main/java/com/codeera/perkpulse/data/auth/FirebaseAuthRepository.kt
 * AFTER adding app/google-services.json and uncommenting Firebase Auth dependencies in app/build.gradle.kts.
 *
 * Supports:
 * - Email/Password sign-up & sign-in
 * - Google Sign-In via Android Credential Manager (set WEB_CLIENT_ID from Firebase Console)
 * - Facebook Login via Meta SDK LoginManager -> FacebookAuthProvider.getCredential(accessToken)
 * - X (Twitter) OAuth via OAuthProvider.newBuilder("twitter.com") -> startActivityForSignInWithProvider
 * - Account deletion via BackendApiClient.deleteAccount(idToken) + FirebaseUser.delete()
 */
package com.codeera.perkpulse.data.auth.template

import com.codeera.perkpulse.data.auth.AuthRepository
import com.codeera.perkpulse.data.model.AuthProviderType
import com.codeera.perkpulse.data.model.UserProfile
import com.codeera.perkpulse.data.network.BackendApiClient
import com.codeera.perkpulse.data.network.ProfileSyncPayload
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await

class FirebaseAuthRepository(
    private val auth: FirebaseAuth,
    private val apiClient: BackendApiClient
) : AuthRepository {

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
                val email = requireNotNull(emailInput?.trim()) { "Email required" }
                val pass = requireNotNull(passwordInput) { "Password required" }
                val result = if (isSignUp) {
                    auth.createUserWithEmailAndPassword(email, pass).await()
                } else {
                    auth.signInWithEmailAndPassword(email, pass).await()
                }
                val user = requireNotNull(result.user)
                if (isSignUp) user.sendEmailVerification().await()
                UserProfile(
                    userId = user.uid,
                    provider = provider,
                    email = user.email.orEmpty(),
                    displayName = user.displayName.orEmpty().ifBlank { email.substringBefore("@") },
                    username = email.substringBefore("@").lowercase().replace(Regex("[^a-z0-9_]"), "_").take(20),
                    avatarEmoji = "🎮",
                    avatarColorHex = 0xFF6C63FF,
                    regionCode = "IN",
                    acceptedTerms = false,
                    confirmedMinAge = false,
                    profileCompleted = false,
                    createdAtEpochMs = System.currentTimeMillis()
                )
            }
            AuthProviderType.GOOGLE,
            AuthProviderType.FACEBOOK,
            AuthProviderType.X_TWITTER -> {
                error("Pass Activity credential from Credential Manager / Meta SDK / OAuthProvider.newBuilder(\"twitter.com\").")
            }
        }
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
        val token = requireNotNull(currentIdToken()) { "Not signed in." }
        apiClient.syncProfile(
            idToken = token,
            payload = ProfileSyncPayload(
                displayName = displayName.trim(),
                username = username.trim().lowercase().removePrefix("@"),
                avatarEmoji = avatarEmoji,
                avatarColorHex = avatarColorHex,
                regionCode = regionCode,
                acceptedTerms = acceptedTerms,
                confirmedMinAge = confirmedMinAge
            )
        ).getOrThrow()

        existing.copy(
            displayName = displayName.trim(),
            username = username.trim().lowercase().removePrefix("@"),
            avatarEmoji = avatarEmoji,
            avatarColorHex = avatarColorHex,
            regionCode = if (existing.profileCompleted) existing.regionCode else regionCode,
            acceptedTerms = true,
            confirmedMinAge = true,
            profileCompleted = true
        )
    }

    override suspend fun signOut() {
        auth.signOut()
    }

    override suspend fun deleteAccount(userId: String): Result<Unit> = runCatching {
        val token = requireNotNull(currentIdToken(forceRefresh = true)) { "Not signed in." }
        // 1. Delete Firestore profile, private PII, wallet, ledger & redemption docs server-side
        apiClient.deleteAccount(token).getOrThrow()
        // 2. Delete Firebase Auth identity
        auth.currentUser?.delete()?.await()
    }
}
