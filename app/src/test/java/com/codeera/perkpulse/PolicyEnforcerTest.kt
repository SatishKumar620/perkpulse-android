package com.codeera.perkpulse

import com.codeera.perkpulse.data.ads.AdManager
import com.codeera.perkpulse.data.model.AdConfig
import com.codeera.perkpulse.data.model.AdProviderType
import com.codeera.perkpulse.data.model.AuthProviderType
import com.codeera.perkpulse.data.model.ProviderConfig
import com.codeera.perkpulse.data.model.RewardCategory
import com.codeera.perkpulse.data.model.RewardItem
import com.codeera.perkpulse.data.model.UserProfile
import com.codeera.perkpulse.data.model.WalletState
import com.codeera.perkpulse.data.model.WalletType
import com.codeera.perkpulse.data.policy.PolicyDecision
import com.codeera.perkpulse.data.policy.PolicyEnforcer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PolicyEnforcerTest {

    private val defaultConfig = AdConfig(
        activeRewardedProvider = AdProviderType.ADMOB,
        dailyRewardedAdCap = 5,
        cooldownSeconds = 30,
        providers = mapOf(
            AdProviderType.ADMOB.name to ProviderConfig(
                enabled = true,
                appId = "test-app",
                rewardedPlacementId = "test-unit",
                allowsVoucherPoints = true // Even if misconfigured, must be DENIED!
            ),
            AdProviderType.UNITY_ADS.name to ProviderConfig(
                enabled = true,
                appId = "14851",
                rewardedPlacementId = "Rewarded_Android",
                allowsVoucherPoints = true // Even if misconfigured, must be DENIED!
            ),
            AdProviderType.OFFERWALL.name to ProviderConfig(
                enabled = true,
                appId = "offer-app",
                apiEndpoint = "https://example.com/ssv",
                allowsVoucherPoints = true
            )
        )
    )

    private val verifiedUser = UserProfile(
        userId = "u1",
        provider = AuthProviderType.GOOGLE,
        email = "user@example.com",
        displayName = "Test User",
        username = "test_user",
        avatarEmoji = "gamepad",
        avatarColorHex = 0xFF4F46E5,
        regionCode = "IN",
        acceptedTerms = true,
        confirmedMinAge = true,
        profileCompleted = true,
        createdAtEpochMs = 1000L
    )

    @Test
    fun admobCannotCreditVoucherPointsEvenIfMisconfigured() {
        val decision = PolicyEnforcer.checkAdCreditAllowed(
            provider = AdProviderType.ADMOB,
            targetWallet = WalletType.VOUCHER_POINTS,
            adConfig = defaultConfig
        )
        assertTrue(decision is PolicyDecision.Denied)
    }

    @Test
    fun unityAdsCannotCreditVoucherPointsEvenIfMisconfigured() {
        val decision = PolicyEnforcer.checkAdCreditAllowed(
            provider = AdProviderType.UNITY_ADS,
            targetWallet = WalletType.VOUCHER_POINTS,
            adConfig = defaultConfig
        )
        assertTrue(decision is PolicyDecision.Denied)
    }

    @Test
    fun admobCanCreditAppCoins() {
        val decision = PolicyEnforcer.checkAdCreditAllowed(
            provider = AdProviderType.ADMOB,
            targetWallet = WalletType.APP_COINS,
            adConfig = defaultConfig
        )
        assertEquals(PolicyDecision.Allowed, decision)
    }

    @Test
    fun offerwallCanCreditVoucherPointsWhenEnabled() {
        val decision = PolicyEnforcer.checkAdCreditAllowed(
            provider = AdProviderType.OFFERWALL,
            targetWallet = WalletType.VOUCHER_POINTS,
            adConfig = defaultConfig
        )
        assertEquals(PolicyDecision.Allowed, decision)
    }

    @Test
    fun dailyCapBlocksAdditionalAds() {
        val wallet = WalletState(adsWatchedToday = 5, lastAdDateKey = "2027-01-01", lastAdTimestampMs = 1_000L)
        val decision = PolicyEnforcer.checkCanWatchRewardedAd(
            wallet = wallet,
            adConfig = defaultConfig,
            todayKey = "2027-01-01",
            nowMs = 600_000L
        )
        assertTrue(decision is PolicyDecision.Denied)
    }

    @Test
    fun cooldownBlocksRapidAdWatches() {
        val wallet = WalletState(adsWatchedToday = 1, lastAdDateKey = "2027-01-01", lastAdTimestampMs = 100_000L)
        val decision = PolicyEnforcer.checkCanWatchRewardedAd(
            wallet = wallet,
            adConfig = defaultConfig,
            todayKey = "2027-01-01",
            nowMs = 115_000L
        )
        assertTrue(decision is PolicyDecision.Denied)
    }

    @Test
    fun giftCardRejectsAppCoinsWallet() {
        val badItem = RewardItem(
            id = "bad_voucher",
            title = "Voucher",
            subtitle = "Invalid wallet",
            category = RewardCategory.GOOGLE_PLAY_VOUCHER,
            walletType = WalletType.APP_COINS,
            cost = 100,
            regionCode = "IN"
        )
        val wallet = WalletState(appCoins = 500, voucherPoints = 500)
        val decision = PolicyEnforcer.checkCanRedeem(verifiedUser, wallet, badItem)
        assertTrue(decision is PolicyDecision.Denied)
    }

    @Test
    fun giftCardRejectsRegionMismatch() {
        val usVoucher = RewardItem(
            id = "gplay_us_5",
            title = "$5 US Code",
            subtitle = "US only",
            category = RewardCategory.GOOGLE_PLAY_VOUCHER,
            walletType = WalletType.VOUCHER_POINTS,
            cost = 100,
            regionCode = "US"
        )
        val wallet = WalletState(voucherPoints = 500)
        val decision = PolicyEnforcer.checkCanRedeem(verifiedUser, wallet, usVoucher)
        assertTrue(decision is PolicyDecision.Denied)
    }

    @Test
    fun adManagerFallsBackSafelyWhenPrimaryDisabled() {
        val cfg = AdConfig(
            activeRewardedProvider = AdProviderType.APPLOVIN_MAX,
            waterfallOrder = listOf(AdProviderType.ADMOB, AdProviderType.DEMO),
            providers = mapOf(
                AdProviderType.APPLOVIN_MAX.name to ProviderConfig(enabled = false, appId = "YOUR_KEY"),
                AdProviderType.ADMOB.name to ProviderConfig(enabled = true, appId = "app", rewardedPlacementId = "unit")
            )
        )
        assertEquals(AdProviderType.ADMOB, AdManager().resolveRewardedProvider(cfg))
    }
}
