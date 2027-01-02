package com.codeera.perkpulse.data.ads

import android.app.Activity
import android.content.Context
import com.codeera.perkpulse.data.model.AdConfig
import com.codeera.perkpulse.data.model.AdProviderType
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import com.unity3d.ads.IUnityAdsInitializationListener
import com.unity3d.ads.IUnityAdsLoadListener
import com.unity3d.ads.IUnityAdsShowListener
import com.unity3d.ads.UnityAds
import com.unity3d.ads.UnityAdsShowOptions

/**
 * Live SDK bridge for Google AdMob (with UMP consent) and Unity Ads.
 * Uses configured placement IDs from `ad_config.json` / remote config JSON.
 *
 * If offline, in DEMO mode, or no live ad fills, callers receive `onFallbackRequired`
 * so the app can degrade gracefully to the safe simulation preview without breaking UX.
 */
class LiveAdSdkBridge(context: Context) {

    private val appContext = context.applicationContext
    private var admobInitialized = false
    private var unityInitializedForGameId: String? = null
    private var cachedAdMobRewarded: RewardedAd? = null

    fun ensureAdMobReady(activity: Activity, onReady: () -> Unit) {
        val params = ConsentRequestParameters.Builder().build()
        val consentInfo = UserMessagingPlatform.getConsentInformation(activity)
        consentInfo.requestConsentInfoUpdate(
            activity,
            params,
            {
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) {
                    initMobileAdsIfAllowed(onReady)
                }
            },
            {
                // On network/offline errors during consent check, still attempt safe init if already allowed
                initMobileAdsIfAllowed(onReady)
            }
        )
    }

    private fun initMobileAdsIfAllowed(onReady: () -> Unit) {
        if (admobInitialized) {
            onReady()
            return
        }
        MobileAds.initialize(appContext) {
            admobInitialized = true
            onReady()
        }
    }

    fun showLiveRewardedAd(
        activity: Activity,
        config: AdConfig,
        provider: AdProviderType,
        onEarned: () -> Unit,
        onSkipped: () -> Unit,
        onFallbackRequired: (String) -> Unit
    ) {
        when (provider) {
            AdProviderType.ADMOB -> {
                val unitId = config.providers[AdProviderType.ADMOB.name]?.rewardedPlacementId
                    .orEmpty().ifBlank { TEST_ADMOB_REWARDED_UNIT }
                ensureAdMobReady(activity) {
                    loadAndShowAdMob(activity, unitId, onEarned, onSkipped, onFallbackRequired)
                }
            }

            AdProviderType.UNITY_ADS -> {
                val unityCfg = config.providers[AdProviderType.UNITY_ADS.name]
                val gameId = unityCfg?.appId.orEmpty().ifBlank { TEST_UNITY_GAME_ID }
                val placementId = unityCfg?.rewardedPlacementId.orEmpty().ifBlank { TEST_UNITY_PLACEMENT }
                initAndShowUnity(activity, gameId, placementId, config.testMode, onEarned, onSkipped, onFallbackRequired)
            }

            AdProviderType.APPLOVIN_MAX,
            AdProviderType.OFFERWALL,
            AdProviderType.DEMO -> {
                onFallbackRequired("${provider.displayName} uses preview adapter in this build.")
            }
        }
    }

    private fun loadAndShowAdMob(
        activity: Activity,
        unitId: String,
        onEarned: () -> Unit,
        onSkipped: () -> Unit,
        onFallbackRequired: (String) -> Unit
    ) {
        val existing = cachedAdMobRewarded
        if (existing != null) {
            cachedAdMobRewarded = null
            showAdMobInstance(activity, existing, onEarned, onSkipped)
            return
        }

        RewardedAd.load(
            activity,
            unitId,
            AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    showAdMobInstance(activity, ad, onEarned, onSkipped)
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    onFallbackRequired("AdMob no-fill (${error.code}) — showing safe preview.")
                }
            }
        )
    }

    private fun showAdMobInstance(
        activity: Activity,
        ad: RewardedAd,
        onEarned: () -> Unit,
        onSkipped: () -> Unit
    ) {
        var rewarded = false
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                if (!rewarded) onSkipped()
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                onSkipped()
            }
        }
        ad.show(activity) {
            rewarded = true
            onEarned()
        }
    }

    private fun initAndShowUnity(
        activity: Activity,
        gameId: String,
        placementId: String,
        testMode: Boolean,
        onEarned: () -> Unit,
        onSkipped: () -> Unit,
        onFallbackRequired: (String) -> Unit
    ) {
        val loadAndShow = {
            UnityAds.load(
                placementId,
                object : IUnityAdsLoadListener {
                    override fun onUnityAdsAdLoaded(id: String) {
                        UnityAds.show(
                            activity,
                            id,
                            UnityAdsShowOptions(),
                            object : IUnityAdsShowListener {
                                override fun onUnityAdsShowFailure(
                                    placement: String,
                                    error: UnityAds.UnityAdsShowError,
                                    message: String
                                ) {
                                    onFallbackRequired("Unity show failed — showing safe preview.")
                                }

                                override fun onUnityAdsShowStart(placement: String) {}
                                override fun onUnityAdsShowClick(placement: String) {}
                                override fun onUnityAdsShowComplete(
                                    placement: String,
                                    state: UnityAds.UnityAdsShowCompletionState
                                ) {
                                    if (state == UnityAds.UnityAdsShowCompletionState.COMPLETED) {
                                        onEarned()
                                    } else {
                                        onSkipped()
                                    }
                                }
                            }
                        )
                    }

                    override fun onUnityAdsFailedToLoad(
                        id: String,
                        error: UnityAds.UnityAdsLoadError,
                        message: String
                    ) {
                        onFallbackRequired("Unity no-fill ($error) — showing safe preview.")
                    }
                }
            )
        }

        if (unityInitializedForGameId == gameId && UnityAds.isInitialized) {
            loadAndShow()
            return
        }

        UnityAds.initialize(
            activity.applicationContext,
            gameId,
            testMode,
            object : IUnityAdsInitializationListener {
                override fun onInitializationComplete() {
                    unityInitializedForGameId = gameId
                    loadAndShow()
                }

                override fun onInitializationFailed(
                    error: UnityAds.UnityAdsInitializationError,
                    message: String
                ) {
                    onFallbackRequired("Unity init failed ($error) — showing safe preview.")
                }
            }
        )
    }

    companion object {
        const val TEST_ADMOB_REWARDED_UNIT = "ca-app-pub-3940256099942544/5224354917"
        const val TEST_UNITY_GAME_ID = "14851"
        const val TEST_UNITY_PLACEMENT = "Rewarded_Android"
    }
}
