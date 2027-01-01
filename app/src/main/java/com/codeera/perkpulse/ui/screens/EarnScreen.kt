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
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.codeera.perkpulse.data.model.AdConfig
import com.codeera.perkpulse.data.model.AdProviderType
import com.codeera.perkpulse.data.model.UserProfile
import com.codeera.perkpulse.data.model.WalletState
import com.codeera.perkpulse.ui.theme.PpAccentAmber
import com.codeera.perkpulse.ui.theme.PpAccentCyan
import com.codeera.perkpulse.ui.theme.PpBackground
import com.codeera.perkpulse.ui.theme.PpOutline
import com.codeera.perkpulse.ui.theme.PpPrimary
import com.codeera.perkpulse.ui.theme.PpSecondary
import com.codeera.perkpulse.ui.theme.PpSurface
import com.codeera.perkpulse.ui.theme.PpSurfaceVariant
import com.codeera.perkpulse.ui.theme.PpTextSecondary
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
    onWatchRewardedAd: () -> Unit,
    onOpenOfferwallTask: () -> Unit
) {
    val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    val watchedToday = if (wallet.lastAdDateKey == todayKey) wallet.adsWatchedToday else 0
    val capProgress = (watchedToday.toFloat() / adConfig.dailyRewardedAdCap.coerceAtLeast(1)).coerceIn(0f, 1f)
    val canWatch = watchedToday < adConfig.dailyRewardedAdCap && cooldownRemainingSec == 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PpBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color(user.avatarColorHex))
                        .border(
                            width = if (wallet.equippedFrameId == "gold") 3.dp else 1.dp,
                            color = if (wallet.equippedFrameId == "gold") PpAccentAmber else Color.White.copy(alpha = 0.25f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(user.avatarEmoji, fontSize = 24.sp)
                }
                Column {
                    Text(
                        text = "Hi, ${user.displayName}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "@${user.username} • ${user.regionCode} • Streak ${wallet.streakDays}d",
                        style = MaterialTheme.typography.bodySmall,
                        color = PpTextSecondary
                    )
                }
            }
        }

        // Dual-Wallet Balance Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            WalletMetricCard(
                modifier = Modifier.weight(1f),
                title = "App Coins",
                value = wallet.appCoins.toString(),
                subtitle = "In-app perks only",
                icon = Icons.Rounded.Stars,
                accentColor = PpAccentAmber,
                gradientStart = Color(0xFF282047),
                gradientEnd = Color(0xFF1A223B)
            )
            WalletMetricCard(
                modifier = Modifier.weight(1f),
                title = "Voucher Pts",
                value = wallet.voucherPoints.toString(),
                subtitle = "Play codes (SSV)",
                icon = Icons.Rounded.CardGiftcard,
                accentColor = PpSecondary,
                gradientStart = Color(0xFF132E2A),
                gradientEnd = Color(0xFF152036)
            )
        }

        // Rewarded Ad Card (STRICTLY App Coins)
        Surface(
            color = PpSurface,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, PpOutline, RoundedCornerShape(18.dp))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.PlayCircle, contentDescription = null, tint = PpAccentAmber)
                        Text(
                            text = "Optional Rewarded Ad",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(PpSurfaceVariant)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = resolvedProvider.displayName,
                            style = MaterialTheme.typography.labelSmall,
                            color = PpAccentCyan
                        )
                    }
                }
                Text(
                    text = "Earn +${adConfig.coinsPerRewardedAd} App Coins for themes, frames & badges inside PerkPulse. Affirmative opt-in required before every ad.",
                    style = MaterialTheme.typography.bodySmall,
                    color = PpTextSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Daily progress: $watchedToday / ${adConfig.dailyRewardedAdCap}",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Text(
                        text = if (cooldownRemainingSec > 0) "Cooldown ${cooldownRemainingSec}s" else "Ready",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (canWatch) PpSecondary else PpAccentAmber
                    )
                }
                LinearProgressIndicator(
                    progress = { capProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(999.dp))
                )
                Button(
                    onClick = onWatchRewardedAd,
                    enabled = canWatch,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = when {
                            watchedToday >= adConfig.dailyRewardedAdCap -> "Daily Limit Reached"
                            cooldownRemainingSec > 0 -> "Available in ${cooldownRemainingSec}s"
                            else -> "Watch Ad (+${adConfig.coinsPerRewardedAd} App Coins)"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Offerwall Card (Voucher Points for Google Play Recharge Codes)
        Surface(
            color = PpSurface,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, PpSecondary.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.TaskAlt, contentDescription = null, tint = PpSecondary)
                        Text(
                            text = "Verified Offerwall Tasks",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(PpSecondary.copy(alpha = 0.18f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "SSV Ready",
                            style = MaterialTheme.typography.labelSmall,
                            color = PpSecondary
                        )
                    }
                }
                Text(
                    text = "Earn +${adConfig.voucherPointsPerOfferwallTask} Voucher Points (demo preview) via compliant survey/offerwall partners. Voucher Points unlock digital Google Play recharge codes with no bank account needed.",
                    style = MaterialTheme.typography.bodySmall,
                    color = PpTextSecondary
                )
                Button(
                    onClick = onOpenOfferwallTask,
                    colors = ButtonDefaults.buttonColors(containerColor = PpSecondary, contentColor = Color(0xFF052E16)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Preview Offerwall Task (+${adConfig.voucherPointsPerOfferwallTask} Voucher Pts)",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Policy Separation Info Card
        Surface(
            color = PpSurfaceVariant.copy(alpha = 0.7f),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(Icons.Rounded.Security, contentDescription = null, tint = PpPrimary, modifier = Modifier.size(20.dp))
                Column {
                    Text(
                        text = "Why two wallets?",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Google AdMob and Unity Ads prohibit giving cash or gift cards for watching rewarded ads. Keeping App Coins (in-app perks) separate from SSV-verified Offerwall Voucher Points keeps your account compliant.",
                        style = MaterialTheme.typography.bodySmall,
                        color = PpTextSecondary
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun WalletMetricCard(
    modifier: Modifier,
    title: String,
    value: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color,
    gradientStart: Color,
    gradientEnd: Color
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
    ) {
        Column(
            modifier = Modifier
                .background(Brush.linearGradient(listOf(gradientStart, gradientEnd)))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(22.dp))
            Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
            Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = PpTextSecondary)
        }
    }
}
