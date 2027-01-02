package com.codeera.perkpulse.data.model

import kotlinx.serialization.Serializable

@Serializable
enum class AuthProviderType(val displayName: String) {
    GOOGLE("Google"),
    FACEBOOK("Facebook"),
    X_TWITTER("X (Twitter)"),
    EMAIL("Email")
}

@Serializable
enum class WalletType {
    APP_COINS,
    VOUCHER_POINTS
}

@Serializable
enum class AdProviderType(
    val displayName: String,
    val supportsVoucherPointsByDefault: Boolean,
    val policySummary: String
) {
    ADMOB(
        displayName = "Google AdMob",
        supportsVoucherPointsByDefault = false,
        policySummary = "Non-monetary in-app perks ONLY. Gift cards/cash prohibited by AdMob policy."
    ),
    UNITY_ADS(
        displayName = "Unity Ads",
        supportsVoucherPointsByDefault = false,
        policySummary = "In-app rewards ONLY unless written approval is obtained from Unity."
    ),
    APPLOVIN_MAX(
        displayName = "AppLovin MAX",
        supportsVoucherPointsByDefault = false,
        policySummary = "Mediation layer; keep voucher payouts separated unless partner approves."
    ),
    OFFERWALL(
        displayName = "Offerwall Partner",
        supportsVoucherPointsByDefault = true,
        policySummary = "Authorized for verified voucher points via Server-Side Verification (SSV)."
    ),
    DEMO(
        displayName = "Demo Simulator",
        supportsVoucherPointsByDefault = false,
        policySummary = "Safe local test mode. Zero real ads or invalid traffic."
    )
}

@Serializable
data class UserProfile(
    val userId: String,
    val provider: AuthProviderType,
    val email: String,
    val displayName: String,
    val username: String,
    val avatarEmoji: String,
    val avatarColorHex: Long,
    val regionCode: String = "IN",
    val acceptedTerms: Boolean = false,
    val confirmedMinAge: Boolean = false,
    val profileCompleted: Boolean = false,
    val createdAtEpochMs: Long
)

@Serializable
data class WalletState(
    val appCoins: Int = 0,
    val voucherPoints: Int = 0,
    val adsWatchedToday: Int = 0,
    val lastAdDateKey: String = "",
    val lastAdTimestampMs: Long = 0L,
    val streakDays: Int = 0,
    val unlockedPerkIds: Set<String> = emptySet(),
    val equippedThemeId: String = "default_indigo",
    val equippedFrameId: String = "frame_none"
)

@Serializable
enum class LedgerDirection {
    EARN,
    SPEND
}

@Serializable
data class LedgerEntry(
    val id: String,
    val walletType: WalletType,
    val direction: LedgerDirection,
    val amount: Int,
    val title: String,
    val detail: String,
    val providerName: String,
    val status: String,
    val timestampMs: Long
)

@Serializable
enum class RewardCategory {
    IN_APP_PERK,
    GOOGLE_PLAY_VOUCHER
}

@Serializable
data class RewardItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: RewardCategory,
    val walletType: WalletType,
    val cost: Int,
    val regionCode: String? = null,
    val badgeLabel: String = "",
    val accentHex: Long = 0xFF6C63FF
)

@Serializable
enum class RedemptionStatus(val label: String) {
    DELIVERED_IN_APP("Unlocked in App"),
    PENDING_VERIFICATION("Pending Server Verification"),
    VERIFIED("Verified"),
    REJECTED("Rejected")
}

@Serializable
data class RedemptionRecord(
    val id: String,
    val rewardId: String,
    val rewardTitle: String,
    val category: RewardCategory,
    val cost: Int,
    val walletType: WalletType,
    val status: RedemptionStatus,
    val deliveryEmail: String,
    val regionCode: String,
    val maskedCodeNote: String,
    val createdAtMs: Long
)

@Serializable
data class ProviderConfig(
    val enabled: Boolean = true,
    val appId: String = "",
    val rewardedPlacementId: String = "",
    val apiEndpoint: String = "",
    val allowsVoucherPoints: Boolean = false,
    val notes: String = ""
)

@Serializable
data class AdConfig(
    val configVersion: Int = 2,
    val activeRewardedProvider: AdProviderType = AdProviderType.ADMOB,
    val waterfallOrder: List<AdProviderType> = listOf(
        AdProviderType.ADMOB,
        AdProviderType.UNITY_ADS,
        AdProviderType.APPLOVIN_MAX,
        AdProviderType.DEMO
    ),
    val activeOfferwallProvider: AdProviderType = AdProviderType.OFFERWALL,
    val bannerEnabled: Boolean = true,
    val bannerAdUnitId: String = "ca-app-pub-3940256099942544/6300978111",
    val testMode: Boolean = true,
    val dailyRewardedAdCap: Int = 15,
    val cooldownSeconds: Int = 30,
    val coinsPerRewardedAd: Int = 25,
    val voucherPointsPerOfferwallTask: Int = 60,
    val providers: Map<String, ProviderConfig> = emptyMap()
)

@Serializable
enum class ThemeMode(val label: String) {
    LIGHT("Light"),
    DARK("Dark"),
    SYSTEM("Auto")
}

@Serializable
data class PersistedAppData(
    val userProfile: UserProfile? = null,
    val wallet: WalletState = WalletState(),
    val ledger: List<LedgerEntry> = emptyList(),
    val redemptions: List<RedemptionRecord> = emptyList(),
    val customAdConfig: AdConfig? = null,
    val remoteConfigUrl: String = "",
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val tourCompleted: Boolean = false
)
