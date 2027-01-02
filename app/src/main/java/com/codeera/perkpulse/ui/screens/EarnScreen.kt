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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.codeera.perkpulse.data.model.AdConfig
import com.codeera.perkpulse.data.model.AdProviderType
import com.codeera.perkpulse.data.model.UserProfile
import com.codeera.perkpulse.data.model.WalletState
import com.codeera.perkpulse.ui.components.AvatarIcons
import com.codeera.perkpulse.ui.theme.PerkTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun EarnScreen(
    user: UserProfile,
    wallet: WalletState,
    adConfig: AdConfig,
    resolvedProvider: AdProviderType,
    cooldownRemainingSec: Int,
    isDarkMode: Boolean,
    onToggleDarkMode: () -> Unit,
    onOpenFaq: () -> Unit,
    onWatchRewardedAd: () -> Unit,
    onOpenOfferwallTask: () -> Unit
) {
    val c = PerkTheme.colors
    val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    val watchedToday = if (wallet.lastAdDateKey == todayKey) wallet.adsWatchedToday else 0
    val capProgress = (watchedToday.toFloat() / adConfig.dailyRewardedAdCap.coerceAtLeast(1)).coerceIn(0f, 1f)
    val canWatch = watchedToday < adConfig.dailyRewardedAdCap && cooldownRemainingSec == 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header with vector avatar, FAQ, and Light/Dark switch
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(Color(user.avatarColorHex))
                        .border(
                            width = if (wallet.equippedFrameId == "gold") 3.dp else 1.dp,
                            color = if (wallet.equippedFrameId == "gold") c.amber else c.outline,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = AvatarIcons.resolve(user.avatarEmoji),
                        contentDescription = "Avatar",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Column {
                    Text(
                        text = "Hi, ${user.displayName}",
                        style = MaterialTheme.typography.titleLarge,
                        color = c.textPrimary
                    )
                    Text(
                        text = "@${user.username} • ${user.regionCode} • Streak ${wallet.streakDays}d",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textSecondary
                    )
                }
            }
            Row {
                IconButton(onClick = onOpenFaq) {
                    Icon(Icons.AutoMirrored.Rounded.HelpOutline, contentDescription = "FAQ", tint = c.textPrimary)
                }
                IconButton(onClick = onToggleDarkMode) {
                    Icon(
                        imageVector = if (isDarkMode) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                        contentDescription = "Switch Theme",
                        tint = c.textPrimary
                    )
                }
            }
        }

        // Dual-Wallet Balance Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            WalletMetricCard(
                modifier = Modifier.weight(1f),
                title = "App Coins",
                value = wallet.appCoins.toString(),
                subtitle = "In-app perks only",
                icon = Icons.Rounded.Stars,
                accentColor = c.amber,
                gradientStart = c.cardGradientStart,
                gradientEnd = c.cardGradientEnd
            )
            WalletMetricCard(
                modifier = Modifier.weight(1f),
                title = "Voucher Pts",
                value = wallet.voucherPoints.toString(),
                subtitle = "Play codes (SSV)",
                icon = Icons.Rounded.CardGiftcard,
                accentColor = c.secondary,
                gradientStart = c.voucherGradientStart,
                gradientEnd = c.voucherGradientEnd
            )
        }

        // Rewarded Ad Card
        Surface(
            color = c.surface,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, c.outline, RoundedCornerShape(18.dp))
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.PlayCircle, contentDescription = null, tint = c.amber, modifier = Modifier.size(24.dp))
                        Text(
                            text = "Optional Rewarded Ad",
                            style = MaterialTheme.typography.titleMedium,
                            color = c.textPrimary
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(c.surfaceVariant)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = resolvedProvider.displayName,
                            style = MaterialTheme.typography.labelSmall,
                            color = c.cyan
                        )
                    }
                }
                Text(
                    text = "Earn +${adConfig.coinsPerRewardedAd} App Coins for themes, frames, and badges inside Rewardix. Clear opt-in required before every ad.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.textSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Daily progress: $watchedToday / ${adConfig.dailyRewardedAdCap}",
                        style = MaterialTheme.typography.labelMedium,
                        color = c.textPrimary
                    )
                    Text(
                        text = if (cooldownRemainingSec > 0) "Cooldown ${cooldownRemainingSec}s" else "Ready",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (canWatch) c.secondary else c.amber
                    )
                }
                LinearProgressIndicator(
                    progress = { capProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(999.dp))
                )
                Button(
                    onClick = onWatchRewardedAd,
                    enabled = canWatch,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = when {
                            watchedToday >= adConfig.dailyRewardedAdCap -> "Daily Limit Reached"
                            cooldownRemainingSec > 0 -> "Available in ${cooldownRemainingSec}s"
                            else -> "Watch Ad (+${adConfig.coinsPerRewardedAd} Coins)"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Offerwall Card
        Surface(
            color = c.surface,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, c.secondary.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.TaskAlt, contentDescription = null, tint = c.secondary, modifier = Modifier.size(24.dp))
                        Text(
                            text = "Verified Offerwall Tasks",
                            style = MaterialTheme.typography.titleMedium,
                            color = c.textPrimary
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(c.secondary.copy(alpha = 0.14f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "SSV Ready",
                            style = MaterialTheme.typography.labelSmall,
                            color = c.secondary
                        )
                    }
                }
                Text(
                    text = "Earn +${adConfig.voucherPointsPerOfferwallTask} Voucher Points (demo preview) through verified partners for digital Google Play recharge codes — no bank account needed.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.textSecondary
                )
                Button(
                    onClick = onOpenOfferwallTask,
                    colors = ButtonDefaults.buttonColors(containerColor = c.secondary, contentColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = "Preview Offerwall (+${adConfig.voucherPointsPerOfferwallTask} VP)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Policy Note
        Surface(
            color = c.surfaceVariant,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(Icons.Rounded.Security, contentDescription = null, tint = c.primary, modifier = Modifier.size(22.dp))
                Column {
                    Text("Why two separate wallets?", style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Google AdMob and Unity Ads prohibit cash or gift-card rewards for watching ads. Separating App Coins from Offerwall Voucher Points keeps the app compliant.",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textSecondary
                    )
                }
            }
        }

        com.codeera.perkpulse.ui.components.BannerAdCard(
            adUnitId = adConfig.bannerAdUnitId,
            enabled = adConfig.bannerEnabled
        )
    }
}

@Composable
private fun WalletMetricCard(
    modifier: Modifier,
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    gradientStart: Color,
    gradientEnd: Color
) {
    val c = PerkTheme.colors
    Surface(
        shape = RoundedCornerShape(18.dp),
        modifier = modifier.border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
    ) {
        Column(
            modifier = Modifier
                .background(Brush.linearGradient(listOf(gradientStart, gradientEnd)))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(24.dp))
            Text(value, style = MaterialTheme.typography.headlineMedium, color = c.textPrimary)
            Text(title, style = MaterialTheme.typography.labelLarge, color = c.textPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
        }
    }
}
