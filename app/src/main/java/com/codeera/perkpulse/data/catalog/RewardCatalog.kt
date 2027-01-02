package com.codeera.perkpulse.data.catalog

import com.codeera.perkpulse.data.model.RewardCategory
import com.codeera.perkpulse.data.model.RewardItem
import com.codeera.perkpulse.data.model.WalletType

object RewardCatalog {

    val items: List<RewardItem> = listOf(
        // ---------------------------------------------------------------------
        // IN-APP PERKS (Non-monetary, non-transferable — App Coins from ads OK)
        // ---------------------------------------------------------------------
        RewardItem(
            id = "perk_theme_emerald",
            title = "Emerald Pulse Theme",
            subtitle = "Unlocks the neon emerald accent inside PerkPulse",
            category = RewardCategory.IN_APP_PERK,
            walletType = WalletType.APP_COINS,
            cost = 50,
            badgeLabel = "Theme",
            accentHex = 0xFF22C55E
        ),
        RewardItem(
            id = "perk_frame_gold",
            title = "Golden Halo Avatar Frame",
            subtitle = "Premium non-transferable ring for your profile badge",
            category = RewardCategory.IN_APP_PERK,
            walletType = WalletType.APP_COINS,
            cost = 75,
            badgeLabel = "Frame",
            accentHex = 0xFFF59E0B
        ),
        RewardItem(
            id = "perk_badge_early",
            title = "Verified Pioneer Badge",
            subtitle = "Displays a founder emblem on your PerkPulse profile",
            category = RewardCategory.IN_APP_PERK,
            walletType = WalletType.APP_COINS,
            cost = 120,
            badgeLabel = "Badge",
            accentHex = 0xFF38BDF8
        ),
        RewardItem(
            id = "perk_streak_shield",
            title = "7-Day Streak Shield",
            subtitle = "Protects your daily in-app check-in streak once",
            category = RewardCategory.IN_APP_PERK,
            walletType = WalletType.APP_COINS,
            cost = 100,
            badgeLabel = "Boost",
            accentHex = 0xFFA855F7
        ),

        // ---------------------------------------------------------------------
        // DIGITAL RECHARGE CODES (NO BANK ACCOUNT NEEDED)
        // STRICTLY Voucher Points from SSV Offerwalls — NEVER AdMob/Unity ads!
        // Region-locked per Google Play Gift Card terms.
        // ---------------------------------------------------------------------
        RewardItem(
            id = "gplay_in_10",
            title = "₹10 Google Play Recharge Code",
            subtitle = "Digital email code (India) • No bank account needed • Use for eligible Play Store apps & games",
            category = RewardCategory.GOOGLE_PLAY_VOUCHER,
            walletType = WalletType.VOUCHER_POINTS,
            cost = 120,
            regionCode = "IN",
            badgeLabel = "IN • ₹10",
            accentHex = 0xFF10B981
        ),
        RewardItem(
            id = "gplay_in_50",
            title = "₹50 Google Play Recharge Code",
            subtitle = "Digital email code (India) • No bank account needed • Use for eligible Play Store purchases",
            category = RewardCategory.GOOGLE_PLAY_VOUCHER,
            walletType = WalletType.VOUCHER_POINTS,
            cost = 550,
            regionCode = "IN",
            badgeLabel = "IN • ₹50",
            accentHex = 0xFF0EA5E9
        ),
        RewardItem(
            id = "gplay_in_100",
            title = "₹100 Google Play Recharge Code",
            subtitle = "Digital email code (India) • No bank account needed • Verified server-side fulfillment",
            category = RewardCategory.GOOGLE_PLAY_VOUCHER,
            walletType = WalletType.VOUCHER_POINTS,
            cost = 1050,
            regionCode = "IN",
            badgeLabel = "IN • ₹100",
            accentHex = 0xFF6366F1
        ),
        RewardItem(
            id = "gplay_us_5",
            title = "\$5 Google Play Recharge Code",
            subtitle = "Digital email code (United States) • No bank account needed • Verified server-side fulfillment",
            category = RewardCategory.GOOGLE_PLAY_VOUCHER,
            walletType = WalletType.VOUCHER_POINTS,
            cost = 600,
            regionCode = "US",
            badgeLabel = "US • \$5",
            accentHex = 0xFF6366F1
        )
    )

    val avatarEmojis = listOf("gamepad", "shield", "bolt", "rocket", "star", "diamond", "trophy", "target")
    val avatarColors = listOf(
        0xFF4F46E5,
        0xFF059669,
        0xFF0284C7,
        0xFFD97706,
        0xFFDB2777,
        0xFF7C3AED
    )
    val supportedRegions = listOf(
        "IN" to "India (₹ INR)",
        "US" to "United States (\$ USD)",
        "GLOBAL" to "Other Region"
    )
}
