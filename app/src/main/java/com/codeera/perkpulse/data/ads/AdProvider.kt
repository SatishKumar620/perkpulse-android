package com.codeera.perkpulse.data.ads

import com.codeera.perkpulse.data.model.AdConfig
import com.codeera.perkpulse.data.model.AdProviderType
import com.codeera.perkpulse.data.model.ProviderConfig
import com.codeera.perkpulse.data.model.WalletType

/**
 * Contract for any pluggable ad or offerwall provider (AdMob, Unity Ads, AppLovin MAX, Offerwall, Demo).
 *
 * To activate real SDKs, uncomment the desired dependency in `app/build.gradle.kts` and implement
 * SDK initialization / `load()` / `show()` inside the matching adapter below.
 * See `docs/SETUP.md` and `docs/AD_NETWORKS_NEW_APPS.md`.
 */
interface AdProviderAdapter {
    val providerType: AdProviderType
    val targetWallet: WalletType
    fun isConfigured(config: ProviderConfig): Boolean
    fun buildPreviewSession(config: AdConfig, isOfferwall: Boolean): AdPreviewSession
}

data class AdPreviewSession(
    val provider: AdProviderType,
    val placementId: String,
    val title: String,
    val subtitle: String,
    val rewardWallet: WalletType,
    val rewardAmount: Int,
    val durationSeconds: Int,
    val isLiveSdkWired: Boolean,
    val disclaimer: String
)

class AdMobRewardedAdapter : AdProviderAdapter {
    override val providerType: AdProviderType = AdProviderType.ADMOB
    override val targetWallet: WalletType = WalletType.APP_COINS

    override fun isConfigured(config: ProviderConfig): Boolean =
        config.enabled && config.appId.isNotBlank() && config.rewardedPlacementId.isNotBlank()

    override fun buildPreviewSession(config: AdConfig, isOfferwall: Boolean): AdPreviewSession {
        val placement = config.providers[providerType.name]?.rewardedPlacementId
            .orEmpty().ifBlank { "ca-app-pub-3940256099942544/5224354917" }
        return AdPreviewSession(
            provider = providerType,
            placementId = placement,
            title = "Google AdMob Rewarded Ad",
            subtitle = "Live AdMob SDK (UMP consent enabled) using unit $placement",
            rewardWallet = WalletType.APP_COINS,
            rewardAmount = config.coinsPerRewardedAd,
            durationSeconds = 5,
            isLiveSdkWired = true,
            disclaimer = "Live AdMob SDK uses official test IDs until you replace them in ad_config.json and AndroidManifest.xml. Credits non-monetary App Coins only."
        )
    }
}

class UnityAdsRewardedAdapter : AdProviderAdapter {
    override val providerType: AdProviderType = AdProviderType.UNITY_ADS
    override val targetWallet: WalletType = WalletType.APP_COINS

    override fun isConfigured(config: ProviderConfig): Boolean =
        config.enabled && config.appId.isNotBlank() && config.rewardedPlacementId.isNotBlank()

    override fun buildPreviewSession(config: AdConfig, isOfferwall: Boolean): AdPreviewSession {
        val placement = config.providers[providerType.name]?.rewardedPlacementId
            .orEmpty().ifBlank { "Rewarded_Android" }
        return AdPreviewSession(
            provider = providerType,
            placementId = placement,
            title = "Unity Ads Rewarded Video",
            subtitle = "Live Unity Ads SDK using placement $placement",
            rewardWallet = WalletType.APP_COINS,
            rewardAmount = config.coinsPerRewardedAd,
            durationSeconds = 5,
            isLiveSdkWired = true,
            disclaimer = "Live Unity Ads SDK runs with testMode while developing. Real-world gift card rewards require written approval from Unity."
        )
    }
}

class AppLovinMaxAdapter : AdProviderAdapter {
    override val providerType: AdProviderType = AdProviderType.APPLOVIN_MAX
    override val targetWallet: WalletType = WalletType.APP_COINS

    override fun isConfigured(config: ProviderConfig): Boolean =
        config.enabled &&
            config.appId.isNotBlank() &&
            !config.appId.startsWith("YOUR_") &&
            config.rewardedPlacementId.isNotBlank()

    override fun buildPreviewSession(config: AdConfig, isOfferwall: Boolean): AdPreviewSession {
        val placement = config.providers[providerType.name]?.rewardedPlacementId
            .orEmpty().ifBlank { "max_rewarded_unit" }
        return AdPreviewSession(
            provider = providerType,
            placementId = placement,
            title = "AppLovin MAX Mediation (Adapter Ready)",
            subtitle = "Simulated mediation slot using unit $placement",
            rewardWallet = WalletType.APP_COINS,
            rewardAmount = config.coinsPerRewardedAd,
            durationSeconds = 5,
            isLiveSdkWired = false,
            disclaimer = "Connect real AppLovin SDK keys & mediation networks before production."
        )
    }
}

class OfferwallPartnerAdapter : AdProviderAdapter {
    override val providerType: AdProviderType = AdProviderType.OFFERWALL
    override val targetWallet: WalletType = WalletType.VOUCHER_POINTS

    override fun isConfigured(config: ProviderConfig): Boolean =
        config.enabled && config.apiEndpoint.isNotBlank()

    override fun buildPreviewSession(config: AdConfig, isOfferwall: Boolean): AdPreviewSession {
        val placement = config.providers[providerType.name]?.rewardedPlacementId
            .orEmpty().ifBlank { "default_offerwall" }
        return AdPreviewSession(
            provider = providerType,
            placementId = placement,
            title = "Compliant Offerwall / Survey Task",
            subtitle = "Demo SSV-backed task (e.g., Tapjoy / Adjoe / Ayet-Studios / AdGate)",
            rewardWallet = WalletType.VOUCHER_POINTS,
            rewardAmount = config.voucherPointsPerOfferwallTask,
            durationSeconds = 5,
            isLiveSdkWired = false,
            disclaimer = "Production apps MUST credit Voucher Points ONLY from a verified backend Server-Side Verification (SSV) postback."
        )
    }
}

class DemoAdAdapter : AdProviderAdapter {
    override val providerType: AdProviderType = AdProviderType.DEMO
    override val targetWallet: WalletType = WalletType.APP_COINS

    override fun isConfigured(config: ProviderConfig): Boolean = true

    override fun buildPreviewSession(config: AdConfig, isOfferwall: Boolean): AdPreviewSession {
        return AdPreviewSession(
            provider = providerType,
            placementId = "demo-rewarded",
            title = "Safe Demo Rewarded Ad",
            subtitle = "Local test mode — zero invalid traffic risk",
            rewardWallet = WalletType.APP_COINS,
            rewardAmount = config.coinsPerRewardedAd,
            durationSeconds = 4,
            isLiveSdkWired = false,
            disclaimer = "Simulated opt-in ad for testing UI, cooldowns, caps, and dual-wallet separation."
        )
    }
}

class AdManager {
    private val adapters: Map<AdProviderType, AdProviderAdapter> = mapOf(
        AdProviderType.ADMOB to AdMobRewardedAdapter(),
        AdProviderType.UNITY_ADS to UnityAdsRewardedAdapter(),
        AdProviderType.APPLOVIN_MAX to AppLovinMaxAdapter(),
        AdProviderType.OFFERWALL to OfferwallPartnerAdapter(),
        AdProviderType.DEMO to DemoAdAdapter()
    )

    /**
     * Resolves the active rewarded-ad provider using configured primary choice first,
     * then waterfall order, guaranteeing a safe fallback to DEMO if none are configured.
     */
    fun resolveRewardedProvider(config: AdConfig): AdProviderType {
        val primary = config.activeRewardedProvider
        val primaryCfg = config.providers[primary.name] ?: ProviderConfig()
        val primaryAdapter = adapters[primary]
        if (primary != AdProviderType.OFFERWALL &&
            primaryAdapter != null &&
            primaryAdapter.isConfigured(primaryCfg)
        ) {
            return primary
        }

        for (candidate in config.waterfallOrder) {
            if (candidate == AdProviderType.OFFERWALL) continue
            val cfg = config.providers[candidate.name] ?: ProviderConfig()
            if (adapters[candidate]?.isConfigured(cfg) == true) {
                return candidate
            }
        }
        return AdProviderType.DEMO
    }

    fun prepareRewardedSession(config: AdConfig): AdPreviewSession {
        val chosen = resolveRewardedProvider(config)
        val adapter = adapters[chosen] ?: DemoAdAdapter()
        return adapter.buildPreviewSession(config, isOfferwall = false)
    }

    fun prepareOfferwallSession(config: AdConfig): AdPreviewSession {
        val adapter = adapters[AdProviderType.OFFERWALL] ?: OfferwallPartnerAdapter()
        return adapter.buildPreviewSession(config, isOfferwall = true)
    }
}
