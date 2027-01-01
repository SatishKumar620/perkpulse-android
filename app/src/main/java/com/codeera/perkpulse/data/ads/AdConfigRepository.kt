package com.codeera.perkpulse.data.ads

import android.content.Context
import com.codeera.perkpulse.data.model.AdConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.net.HttpURLConnection
import java.net.URL

class AdConfigRepository(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = true
    }

    fun loadDefaultFromAssets(): AdConfig {
        return runCatching {
            val raw = context.assets.open("ad_config.json").bufferedReader().use { it.readText() }
            json.decodeFromString<AdConfig>(raw)
        }.getOrDefault(AdConfig())
    }

    /**
     * Optional HTTPS Remote Config fetch so the app owner can switch ad networks,
     * placement IDs, caps, or waterfall order without publishing a new APK.
     * Falls back safely on any error or non-HTTPS URL.
     */
    suspend fun fetchRemoteConfig(remoteUrl: String): Result<AdConfig> = withContext(Dispatchers.IO) {
        val cleanUrl = remoteUrl.trim()
        if (!cleanUrl.startsWith("https://")) {
            return@withContext Result.failure(
                IllegalArgumentException("Remote ad config URL must use HTTPS.")
            )
        }

        var connection: HttpURLConnection? = null
        try {
            connection = (URL(cleanUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 6_000
                readTimeout = 6_000
                requestMethod = "GET"
                setRequestProperty("Accept", "application/json")
            }
            val code = connection.responseCode
            if (code !in 200..299) {
                return@withContext Result.failure(
                    IllegalStateException("Remote config server returned HTTP $code.")
                )
            }
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val parsed = json.decodeFromString<AdConfig>(body)
            val sanitized = parsed.copy(
                dailyRewardedAdCap = parsed.dailyRewardedAdCap.coerceIn(1, 50),
                cooldownSeconds = parsed.cooldownSeconds.coerceIn(5, 600),
                coinsPerRewardedAd = parsed.coinsPerRewardedAd.coerceIn(1, 500),
                voucherPointsPerOfferwallTask = parsed.voucherPointsPerOfferwallTask.coerceIn(1, 1000)
            )
            Result.success(sanitized)
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            connection?.disconnect()
        }
    }
}
