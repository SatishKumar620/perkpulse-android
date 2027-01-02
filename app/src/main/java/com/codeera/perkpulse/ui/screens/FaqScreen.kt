package com.codeera.perkpulse.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.codeera.perkpulse.ui.theme.PerkTheme

private data class FaqItem(val question: String, val answer: String)

private val faqItems = listOf(
    FaqItem(
        "How do I earn App Coins and Voucher Points?",
        "Tap Earn to watch optional rewarded ads for App Coins (used for in-app themes, frames, and badges). Complete verified Offerwall tasks or surveys to earn Voucher Points (used for digital Google Play recharge codes)."
    ),
    FaqItem(
        "Why are App Coins and Voucher Points kept separate?",
        "Google AdMob and Unity Ads policies strictly prohibit giving cash or gift cards directly for watching standard rewarded ads. Separating in-app perks (App Coins) from Server-Side Verified Offerwall rewards (Voucher Points) keeps the app compliant."
    ),
    FaqItem(
        "Do I need a bank account to redeem Google Play recharge codes?",
        "No. Digital Google Play recharge codes are delivered to your verified email address once server-side checks pass. You can redeem them directly inside the Google Play Store without linking a bank account."
    ),
    FaqItem(
        "Can I use my Google Play balance for in-game purchases?",
        "Yes, eligible Google Play balance can be spent on supported apps, games, and in-app items on Google Play in your country. Rewardix is an independent app and is not affiliated with Google, Garena, or Free Fire."
    ),
    FaqItem(
        "Why does my recharge code show Pending Server Verification?",
        "To protect against fraud, bots, and invalid claims, every digital recharge code request goes through server-side verification before a legitimate code is sent to your email."
    ),
    FaqItem(
        "Why are Google Play codes region-locked?",
        "Google Play gift cards only work in the country where they are issued (for example, an INR code works only on Indian Google Play accounts). Choose your correct region during profile setup."
    ),
    FaqItem(
        "How do I switch between Light and Dark mode?",
        "Rewardix starts in clean Light mode by default. Open Profile and tap Light, Dark, or Auto under Appearance to switch anytime — including a comfortable Dark theme for night use."
    ),
    FaqItem(
        "How do I delete my account and personal data?",
        "Open Profile and tap Delete Account & Data to permanently erase your profile, balances, and history. You can also submit a deletion request using the hosted Delete Account web link listed in Profile."
    ),
    FaqItem(
        "How do I contact developer support?",
        "Email our support team at ${com.codeera.perkpulse.BuildConfig.SUPPORT_EMAIL} with your registered account email and a short description of your issue."
    )
)

@Composable
fun FaqScreen(
    onBack: () -> Unit,
    onReplayTour: () -> Unit
) {
    val c = PerkTheme.colors
    var expandedIndex by remember { mutableStateOf<Int?>(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = c.textPrimary
                )
            }
            Text(
                text = "Help & FAQ",
                style = MaterialTheme.typography.headlineMedium,
                color = c.textPrimary
            )
        }

        Text(
            text = "Clear answers about earning, dual wallets, privacy, and digital recharge codes.",
            style = MaterialTheme.typography.bodyMedium,
            color = c.textSecondary
        )

        faqItems.forEachIndexed { idx, item ->
            val isExpanded = expandedIndex == idx
            Surface(
                color = c.surface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, if (isExpanded) c.primary.copy(alpha = 0.5f) else c.outline, RoundedCornerShape(16.dp))
                    .clickable { expandedIndex = if (isExpanded) null else idx }
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.question,
                            style = MaterialTheme.typography.titleSmall,
                            color = c.textPrimary,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            tint = c.textSecondary
                        )
                    }
                    AnimatedVisibility(visible = isExpanded) {
                        Text(
                            text = item.answer,
                            style = MaterialTheme.typography.bodyMedium,
                            color = c.textSecondary,
                            modifier = Modifier.padding(top = 10.dp)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(6.dp))
        Button(
            onClick = onReplayTour,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text("Replay Starting Tour", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(12.dp))
    }
}
