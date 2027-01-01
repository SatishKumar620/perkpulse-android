package com.codeera.perkpulse.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.codeera.perkpulse.BuildConfig
import com.codeera.perkpulse.ui.state.LegalDocType
import com.codeera.perkpulse.ui.theme.PpBackground
import com.codeera.perkpulse.ui.theme.PpTextSecondary

@Composable
fun LegalScreen(
    docType: LegalDocType,
    onBack: () -> Unit
) {
    val body = when (docType) {
        LegalDocType.PRIVACY -> """
            PerkPulse Privacy Policy (Template — host at ${BuildConfig.PRIVACY_POLICY_URL})

            1. Data We Collect
            • Account info from your chosen sign-in provider (Google, Facebook, X, or email).
            • Profile details you create inside PerkPulse (display name, username, emoji avatar, region).
            • Wallet balances, optional ad-view counts, offerwall task status, and redemption history.
            • When real ad SDKs are enabled in production, Google Play Advertising ID (AD_ID) may be processed for ad delivery, frequency capping, and fraud prevention subject to your consent.

            2. How We Use Data
            • To manage your account, enforce daily caps and anti-fraud checks, and process verified reward redemptions.
            • We never sell your personal email or require bank account credentials for digital recharge codes.

            3. Data Deletion (Google Play Account Deletion Policy)
            • In-app: Open Profile → Delete Account & Data to permanently erase your account and associated records.
            • Web: Users may also request deletion anytime at ${BuildConfig.DELETE_ACCOUNT_URL}.

            4. Children's Privacy
            • PerkPulse is intended for users aged 13+ (or the applicable minimum age in your country).
        """.trimIndent()

        LegalDocType.TERMS -> """
            PerkPulse Terms of Service (Template — host at ${BuildConfig.TERMS_URL})

            1. Two Separate Wallets
            • App Coins: Earned from optional rewarded ads. Non-monetary, non-transferable, and redeemable ONLY for in-app PerkPulse perks (themes, frames, badges). Cannot be converted to cash or gift cards.
            • Voucher Points: Earned ONLY through authorized Offerwall / survey partners verified via Server-Side Verification (SSV). Redeemable for eligible region-locked digital Google Play recharge codes where available.

            2. No Fraud or Automation
            • Using emulators, VPNs/proxies to bypass region locks, bots, multiple accounts, or clicking ads fraudulently will result in account suspension and forfeiture of unredeemed points.

            3. Verification & Delivery
            • Digital recharge code requests enter Pending Server Verification status. Codes are issued only after server-side fraud and SSV checks pass.

            4. Region Lock
            • Google Play recharge codes are locked to the issuing country (e.g., INR ₹ codes only work on Indian Google Play accounts).
        """.trimIndent()

        LegalDocType.DISCLAIMER -> """
            Policy & Trademark Disclaimer

            • PerkPulse is an independent application created with CodeEra.
            • PerkPulse is NOT affiliated with, endorsed by, sponsored by, or officially connected with Google LLC, Google Play, Meta Platforms (Facebook), X Corp. (Twitter), or Garena / Free Fire.
            • All trademarks, logos, and brand names belong to their respective owners and are referenced solely for descriptive clarity.
            • Google AdMob rewarded ads and Unity Ads rewarded video inventory strictly prohibit awarding cash or gift cards; PerkPulse enforces dual-wallet separation in code via PolicyEnforcer.
            • Users are responsible for complying with their local laws, minimum age rules, and third-party store/game terms when using digital recharge codes.
        """.trimIndent()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PpBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = docType.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = PpTextSecondary
        )
    }
}
