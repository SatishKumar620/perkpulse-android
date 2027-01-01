package com.codeera.perkpulse.data.policy

import com.codeera.perkpulse.data.model.AdConfig
import com.codeera.perkpulse.data.model.AdProviderType
import com.codeera.perkpulse.data.model.RewardCategory
import com.codeera.perkpulse.data.model.RewardItem
import com.codeera.perkpulse.data.model.UserProfile
import com.codeera.perkpulse.data.model.WalletState
import com.codeera.perkpulse.data.model.WalletType

sealed interface PolicyDecision {
    data object Allowed : PolicyDecision
    data class Denied(val reason: String, val policyRef: String) : PolicyDecision
}

/**
 * Enforces Google Play, Google AdMob, and Unity Ads compliance rules inside app code.
 * Even if remote config or developer settings are misconfigured, these guardrails prevent
 * prohibited reward conversions (e.g., crediting gift-card voucher points from AdMob/Unity ads).
 */
object PolicyEnforcer {

    fun checkAdCreditAllowed(
        provider: AdProviderType,
        targetWallet: WalletType,
        adConfig: AdConfig
    ): PolicyDecision {
        if (targetWallet == WalletType.VOUCHER_POINTS) {
            val providerCfg = adConfig.providers[provider.name]
            val isExplicitlyAllowed = provider.supportsVoucherPointsByDefault &&
                (providerCfg?.allowsVoucherPoints == true)

            if (!isExplicitlyAllowed) {
                return PolicyDecision.Denied(
                    reason = "${provider.displayName} rewarded video cannot credit Voucher Points " +
                        "for gift cards. Use an SSV-verified Offerwall partner instead.",
                    policyRef = "AdMob Rewarded Ads Policy / Unity Rewarded Inventory Policy"
                )
            }
        }
        return PolicyDecision.Allowed
    }

    fun checkCanWatchRewardedAd(
        wallet: WalletState,
        adConfig: AdConfig,
        todayKey: String,
        nowMs: Long
    ): PolicyDecision {
        val watchedToday = if (wallet.lastAdDateKey == todayKey) wallet.adsWatchedToday else 0
        if (watchedToday >= adConfig.dailyRewardedAdCap) {
            return PolicyDecision.Denied(
                reason = "Daily limit reached (${adConfig.dailyRewardedAdCap} ads/day). " +
                    "Come back tomorrow to protect your account from invalid-traffic flags.",
                policyRef = "Ad Invalid Traffic Protection"
            )
        }

        val elapsedMs = nowMs - wallet.lastAdTimestampMs
        val cooldownMs = adConfig.cooldownSeconds * 1000L
        if (wallet.lastAdTimestampMs > 0L && elapsedMs < cooldownMs) {
            val remainingSec = ((cooldownMs - elapsedMs) + 999L) / 1000L
            return PolicyDecision.Denied(
                reason = "Please wait ${remainingSec}s before watching the next optional ad.",
                policyRef = "Ad Frequency Cap"
            )
        }

        return PolicyDecision.Allowed
    }

    fun remainingCooldownSeconds(
        wallet: WalletState,
        adConfig: AdConfig,
        nowMs: Long
    ): Int {
        if (wallet.lastAdTimestampMs <= 0L) return 0
        val cooldownMs = adConfig.cooldownSeconds * 1000L
        val elapsedMs = nowMs - wallet.lastAdTimestampMs
        return if (elapsedMs >= cooldownMs) 0 else (((cooldownMs - elapsedMs) + 999L) / 1000L).toInt()
    }

    fun checkCanRedeem(
        user: UserProfile?,
        wallet: WalletState,
        item: RewardItem
    ): PolicyDecision {
        if (user == null || !user.profileCompleted) {
            return PolicyDecision.Denied(
                reason = "Please sign in and complete your profile before redeeming rewards.",
                policyRef = "Account Verification"
            )
        }
        if (!user.acceptedTerms || !user.confirmedMinAge) {
            return PolicyDecision.Denied(
                reason = "Please confirm Terms of Service and minimum age in your profile.",
                policyRef = "Google Play User Data & Age Policy"
            )
        }

        when (item.category) {
            RewardCategory.IN_APP_PERK -> {
                if (item.walletType != WalletType.APP_COINS) {
                    return PolicyDecision.Denied(
                        reason = "In-app perks must be redeemed using App Coins.",
                        policyRef = "Dual-Wallet Separation Policy"
                    )
                }
                if (wallet.unlockedPerkIds.contains(item.id)) {
                    return PolicyDecision.Denied(
                        reason = "You already unlocked this in-app perk.",
                        policyRef = "Non-Transferable Perk"
                    )
                }
                if (wallet.appCoins < item.cost) {
                    return PolicyDecision.Denied(
                        reason = "Need ${item.cost - wallet.appCoins} more App Coins.",
                        policyRef = "Insufficient Balance"
                    )
                }
            }

            RewardCategory.GOOGLE_PLAY_VOUCHER -> {
                if (item.walletType != WalletType.VOUCHER_POINTS) {
                    return PolicyDecision.Denied(
                        reason = "Google Play recharge codes can ONLY be redeemed with verified Voucher Points from Offerwalls — never App Coins earned from AdMob/Unity ads.",
                        policyRef = "AdMob Rewarded Ads Policy (Direct Monetary Items Prohibited)"
                    )
                }
                if (item.regionCode != null && item.regionCode != user.regionCode) {
                    return PolicyDecision.Denied(
                        reason = "This recharge code is locked to region ${item.regionCode}, but your profile is set to ${user.regionCode}.",
                        policyRef = "Google Play Gift Card Region Lock"
                    )
                }
                if (wallet.voucherPoints < item.cost) {
                    return PolicyDecision.Denied(
                        reason = "Need ${item.cost - wallet.voucherPoints} more verified Voucher Points.",
                        policyRef = "Insufficient Balance"
                    )
                }
            }
        }
        return PolicyDecision.Allowed
    }
}
