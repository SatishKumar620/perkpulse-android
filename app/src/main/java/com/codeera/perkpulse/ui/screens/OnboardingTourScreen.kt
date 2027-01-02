package com.codeera.perkpulse.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.codeera.perkpulse.ui.theme.PerkTheme

private data class TourSlide(
    val stepLabel: String,
    val title: String,
    val description: String,
    val highlight: String,
    val icon: ImageVector,
    val accentProvider: @Composable () -> Color
)

@Composable
fun OnboardingTourScreen(
    onFinish: () -> Unit
) {
    val c = PerkTheme.colors
    val slides = remember {
        listOf(
            TourSlide(
                stepLabel = "Step 1 of 4",
                title = "Welcome to Rewardix",
                description = "Sign in quickly using Google, Facebook, X, or Email. Create your profile in under a minute with zero bank details required.",
                highlight = "Fast onboarding with minimal permissions.",
                icon = Icons.Rounded.VerifiedUser,
                accentProvider = { PerkTheme.colors.primary }
            ),
            TourSlide(
                stepLabel = "Step 2 of 4",
                title = "Two Separate Wallets",
                description = "App Coins come from optional rewarded ads and unlock in-app themes, frames, and badges. Voucher Points come from verified Offerwall tasks for digital Google Play recharge codes.",
                highlight = "Built to follow AdMob, Unity Ads, and Google Play policies.",
                icon = Icons.Rounded.AccountBalanceWallet,
                accentProvider = { PerkTheme.colors.secondary }
            ),
            TourSlide(
                stepLabel = "Step 3 of 4",
                title = "Full Control Over Ads",
                description = "Ads never interrupt you unexpectedly. Every optional rewarded ad shows a clear disclosure first, enforces daily caps and cooldowns, and can always be skipped.",
                highlight = "Switch between Light and Dark mode anytime.",
                icon = Icons.Rounded.PlayCircle,
                accentProvider = { PerkTheme.colors.amber }
            ),
            TourSlide(
                stepLabel = "Step 4 of 4",
                title = "Privacy & Account Safety",
                description = "Your email and account settings are protected. You can review our Privacy Policy, Terms, FAQ, or permanently delete your account and data anytime from Profile.",
                highlight = "Independent app — not affiliated with Google or Garena.",
                icon = Icons.Rounded.Shield,
                accentProvider = { PerkTheme.colors.cyan }
            )
        )
    }

    var index by remember { mutableIntStateOf(0) }
    val slide = slides[index]
    val accent = slide.accentProvider()
    val isLast = index == slides.lastIndex

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.background)
            .padding(horizontal = 24.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Skip Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = slide.stepLabel,
                style = MaterialTheme.typography.labelLarge,
                color = c.textSecondary
            )
            TextButton(onClick = onFinish) {
                Text("Skip Tour", style = MaterialTheme.typography.labelLarge)
            }
        }

        // Center Hero Content
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (index == 0) {
                androidx.compose.foundation.Image(
                    painter = androidx.compose.ui.res.painterResource(id = com.codeera.perkpulse.R.drawable.rewardix_logo),
                    contentDescription = "Rewardix Logo",
                    modifier = Modifier
                        .size(116.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(Color.White)
                        .border(1.5.dp, c.outline, RoundedCornerShape(28.dp))
                        .padding(10.dp)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(104.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(accent.copy(alpha = 0.14f))
                        .border(1.5.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(28.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = slide.icon,
                        contentDescription = slide.title,
                        tint = accent,
                        modifier = Modifier.size(52.dp)
                    )
                }
            }
            Spacer(Modifier.height(28.dp))
            Text(
                text = slide.title,
                style = MaterialTheme.typography.headlineLarge,
                color = c.textPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(14.dp))
            Text(
                text = slide.description,
                style = MaterialTheme.typography.bodyLarge,
                color = c.textSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(20.dp))
            Surface(
                color = c.surface,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, c.outline, RoundedCornerShape(14.dp))
            ) {
                Text(
                    text = slide.highlight,
                    style = MaterialTheme.typography.labelLarge,
                    color = accent,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                )
            }
        }

        // Bottom Indicators & Large Controls
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                slides.indices.forEach { i ->
                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .width(if (i == index) 28.dp else 8.dp)
                            .clip(CircleShape)
                            .background(if (i == index) c.primary else c.outline)
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (index > 0) {
                    OutlinedButton(
                        onClick = { index -= 1 },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                    ) {
                        Text("Back", style = MaterialTheme.typography.labelLarge)
                    }
                }
                Button(
                    onClick = {
                        if (isLast) onFinish() else index += 1
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(if (index > 0) 1.6f else 1f)
                        .height(56.dp)
                ) {
                    Text(
                        text = if (isLast) "Get Started" else "Next",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    if (!isLast) {
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
