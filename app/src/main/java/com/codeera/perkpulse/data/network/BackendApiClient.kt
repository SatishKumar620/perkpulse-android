package com.codeera.perkpulse.data.network

import com.codeera.perkpulse.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.net.HttpURLConnection
import java.net.URL

@Serializable
data class BackendHealth(
    val status: String = "unknown",
    val service: String = "",
    val database: String = "",
    val region: String = "",
    val ssvConfigured: Boolean = false,
    val mode: String = "unknown"
)

@Serializable
data class ProfileSyncPayload(
    val displayName: String,
    val username: String,
    val avatarEmoji: String,
    val avatarColorHex: Long,
    val regionCode: String,
    val acceptedTerms: Boolean,
    val confirmedMinAge: Boolean
)

@Serializable
data class RedemptionRequestPayload(
    val rewardId: String
)

/**
 * Lightweight HTTPS client for the PerkPulse Cloud Run backend (`BuildConfig.BACKEND_API_URL`).
 * Uses only JDK HttpURLConnection + kotlinx.serialization to keep APK size minimal.
 *
 * All authenticated calls pass a Firebase Auth ID token (`Authorization: Bearer <idToken>`).
 * No custom JWTs or plaintext secrets are ever stored or sent from the Android client.
 */
class BackendApiClient(
    private val baseUrl: String = BuildConfig.BACKEND_API_URL
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    suspend fun checkHealth(): Result<BackendHealth> = withContext(Dispatchers.IO) {
        requestJson(
            method = "GET",
            path = "/api/v1/health",
            idToken = null,
            bodyJson = null
        ).mapCatching { body ->
            json.decodeFromString(BackendHealth.serializer(), body)
        }
    }

    suspend fun syncProfile(
        idToken: String,
        payload: ProfileSyncPayload
    ): Result<String> = withContext(Dispatchers.IO) {
        requestJson(
            method = "POST",
            path = "/api/v1/profile",
            idToken = idToken,
            bodyJson = json.encodeToString(ProfileSyncPayload.serializer(), payload)
        )
    }

    suspend fun fetchMe(idToken: String): Result<String> = withContext(Dispatchers.IO) {
        requestJson(method = "GET", path = "/api/v1/me", idToken = idToken, bodyJson = null)
    }

    suspend fun fetchHistory(idToken: String): Result<String> = withContext(Dispatchers.IO) {
        requestJson(method = "GET", path = "/api/v1/history", idToken = idToken, bodyJson = null)
    }

    suspend fun requestVoucherRedemption(
        idToken: String,
        rewardId: String
    ): Result<String> = withContext(Dispatchers.IO) {
        requestJson(
            method = "POST",
            path = "/api/v1/redemptions",
            idToken = idToken,
            bodyJson = json.encodeToString(
                RedemptionRequestPayload.serializer(),
                RedemptionRequestPayload(rewardId)
            )
        )
    }

    suspend fun deleteAccount(idToken: String): Result<String> = withContext(Dispatchers.IO) {
        requestJson(method = "DELETE", path = "/api/v1/me", idToken = idToken, bodyJson = null)
    }

    private fun requestJson(
        method: String,
        path: String,
        idToken: String?,
        bodyJson: String?
    ): Result<String> {
        val cleanBase = baseUrl.trim().trimEnd('/')
        if (!cleanBase.startsWith("https://")) {
            return Result.failure(IllegalArgumentException("Backend API URL must use HTTPS."))
        }

        var conn: HttpURLConnection? = null
        return try {
            conn = (URL("$cleanBase$path").openConnection() as HttpURLConnection).apply {
                requestMethod = method
                connectTimeout = 7_000
                readTimeout = 7_000
                setRequestProperty("Accept", "application/json")
                if (!idToken.isNullOrBlank()) {
                    setRequestProperty("Authorization", "Bearer $idToken")
                }
                if (bodyJson != null) {
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=utf-8")
                    outputStream.bufferedWriter().use { it.write(bodyJson) }
                }
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (code in 200..299) {
                Result.success(text)
            } else {
                Result.failure(IllegalStateException("HTTP $code: ${text.ifBlank { "Request failed" }}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            conn?.disconnect()
        }
    }
}
