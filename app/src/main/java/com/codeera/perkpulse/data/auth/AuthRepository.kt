package com.codeera.perkpulse.data.auth

import android.app.Activity
import com.codeera.perkpulse.data.model.AuthProviderType
import com.codeera.perkpulse.data.model.UserProfile
import java.util.UUID

interface AuthRepository {
    val isLiveFirebase: Boolean
        get() = false

    suspend fun signInWithProvider(
        provider: AuthProviderType,
        emailInput: String? = null,
        passwordInput: String? = null,
        isSignUp: Boolean = false
    ): Result<UserProfile>

    suspend fun signInWithGoogleActivity(activity: Activity): Result<UserProfile> =
        signInWithProvider(AuthProviderType.GOOGLE)

    suspend fun completeOrUpdateProfile(
        existing: UserProfile,
        displayName: String,
        username: String,
        avatarEmoji: String,
        avatarColorHex: Long,
        regionCode: String,
        acceptedTerms: Boolean,
        confirmedMinAge: Boolean
    ): Result<UserProfile>

    suspend fun signOut()

    suspend fun deleteAccount(userId: String): Result<Unit>
}

/**
 * Local demo implementation so PerkPulse works out-of-the-box without requiring
 * private Firebase, Meta, or X OAuth credentials in the repository.
 * Replace with FirebaseAuthRepository following docs/SETUP.md for production launch.
 */
class DemoAuthRepository : AuthRepository {

    override suspend fun signInWithProvider(
        provider: AuthProviderType,
        emailInput: String?,
        passwordInput: String?,
        isSignUp: Boolean
    ): Result<UserProfile> {
        val cleanEmail = when (provider) {
            AuthProviderType.EMAIL -> {
                val trimmed = emailInput?.trim().orEmpty()
                if (!trimmed.contains("@") || !trimmed.contains(".")) {
                    return Result.failure(IllegalArgumentException("Enter a valid email address."))
                }
                if ((passwordInput?.length ?: 0) < 6) {
                    return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
                }
                trimmed
            }
            AuthProviderType.GOOGLE -> emailInput?.ifBlank { null } ?: "player.google@example.com"
            AuthProviderType.FACEBOOK -> emailInput?.ifBlank { null } ?: "player.meta@example.com"
            AuthProviderType.X_TWITTER -> emailInput?.ifBlank { null } ?: "player.x@example.com"
        }

        val defaultName = when (provider) {
            AuthProviderType.GOOGLE -> "Google Player"
            AuthProviderType.FACEBOOK -> "Facebook Player"
            AuthProviderType.X_TWITTER -> "X Player"
            AuthProviderType.EMAIL -> cleanEmail.substringBefore("@").replaceFirstChar { it.uppercase() }
        }

        val profile = UserProfile(
            userId = "demo_${UUID.randomUUID().toString().take(12)}",
            provider = provider,
            email = cleanEmail,
            displayName = defaultName,
            username = defaultName.lowercase().replace(" ", "_") + (10..99).random(),
            avatarEmoji = "gamepad",
            avatarColorHex = 0xFF4F46E5,
            regionCode = "IN",
            acceptedTerms = false,
            confirmedMinAge = false,
            profileCompleted = false,
            createdAtEpochMs = System.currentTimeMillis()
        )
        return Result.success(profile)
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
    ): Result<UserProfile> {
        val trimmedName = displayName.trim()
        val trimmedHandle = username.trim().lowercase().removePrefix("@")

        if (trimmedName.length < 2) {
            return Result.failure(IllegalArgumentException("Display name must be at least 2 characters."))
        }
        if (!trimmedHandle.matches(Regex("^[a-z0-9_]{3,20}$"))) {
            return Result.failure(
                IllegalArgumentException("Username must be 3–20 characters (letters, numbers, underscore).")
            )
        }
        if (!acceptedTerms) {
            return Result.failure(IllegalArgumentException("Please accept the Terms & Privacy Policy."))
        }
        if (!confirmedMinAge) {
            return Result.failure(IllegalArgumentException("Please confirm you meet the minimum age requirement (13+)."))
        }

        return Result.success(
            existing.copy(
                displayName = trimmedName,
                username = trimmedHandle,
                avatarEmoji = avatarEmoji,
                avatarColorHex = avatarColorHex,
                regionCode = regionCode,
                acceptedTerms = true,
                confirmedMinAge = true,
                profileCompleted = true
            )
        )
    }

    override suspend fun signOut() {
        // Production FirebaseAuthRepository calls FirebaseAuth.getInstance().signOut()
    }

    override suspend fun deleteAccount(userId: String): Result<Unit> {
        // Production FirebaseAuthRepository deletes Firestore user docs + calls user.delete()
        return Result.success(Unit)
    }
}
