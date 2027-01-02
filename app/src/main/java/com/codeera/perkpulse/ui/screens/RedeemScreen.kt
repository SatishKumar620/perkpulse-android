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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.codeera.perkpulse.data.catalog.RewardCatalog
import com.codeera.perkpulse.data.model.RewardCategory
import com.codeera.perkpulse.data.model.RewardItem
import com.codeera.perkpulse.data.model.UserProfile
import com.codeera.perkpulse.data.model.WalletState
import com.codeera.perkpulse.data.model.WalletType
import com.codeera.perkpulse.ui.theme.PerkTheme

@Composable
fun RedeemScreen(
    user: UserProfile,
    wallet: WalletState,
    bannerEnabled: Boolean = true,
    bannerAdUnitId: String = "ca-app-pub-3940256099942544/6300978111",
    onRedeem: (RewardItem) -> Unit
) {
    val c = PerkTheme.colors
    var selectedCategory by remember { mutableStateOf(RewardCategory.GOOGLE_PLAY_VOUCHER) }
    val filteredItems = RewardCatalog.items.filter { it.category == selectedCategory }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Redeem Rewards", style = MaterialTheme.typography.headlineMedium, color = c.textPrimary)
        Text(
            text = "App Coins: ${wallet.appCoins}  •  Voucher Points: ${wallet.voucherPoints}  •  Region: ${user.regionCode}",
            style = MaterialTheme.typography.bodyMedium,
            color = c.textSecondary
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FilterChip(
                selected = selectedCategory == RewardCategory.GOOGLE_PLAY_VOUCHER,
                onClick = { selectedCategory = RewardCategory.GOOGLE_PLAY_VOUCHER },
                label = { Text("Play Store Codes", style = MaterialTheme.typography.labelLarge) }
            )
            FilterChip(
                selected = selectedCategory == RewardCategory.IN_APP_PERK,
                onClick = { selectedCategory = RewardCategory.IN_APP_PERK },
                label = { Text("In-App Perks", style = MaterialTheme.typography.labelLarge) }
            )
        }

        Surface(
            color = c.surfaceVariant,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = if (selectedCategory == RewardCategory.GOOGLE_PLAY_VOUCHER) {
                    "Digital Google Play recharge codes require no bank account. They can only be redeemed with verified Offerwall Voucher Points and are emailed to ${user.email} after server checks. Not affiliated with Google Play or Garena / Free Fire."
                } else {
                    "In-app perks are non-monetary, non-transferable customizations unlocked using App Coins earned from optional rewarded ads."
                },
                style = MaterialTheme.typography.bodySmall,
                color = c.textSecondary,
                modifier = Modifier.padding(14.dp)
            )
        }

        filteredItems.forEach { item ->
            val balance = if (item.walletType == WalletType.APP_COINS) wallet.appCoins else wallet.voucherPoints
            val isUnlocked = item.category == RewardCategory.IN_APP_PERK && wallet.unlockedPerkIds.contains(item.id)
            val regionMismatch = item.regionCode != null && item.regionCode != user.regionCode
            val progress = (balance.toFloat() / item.cost.coerceAtLeast(1)).coerceIn(0f, 1f)
            val canAfford = balance >= item.cost && !isUnlocked && !regionMismatch
            val unitLabel = if (item.walletType == WalletType.APP_COINS) "Coins" else "Voucher Pts"

            Surface(
                color = c.surface,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, c.outline, RoundedCornerShape(18.dp))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = c.textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color(item.accentHex).copy(alpha = 0.14f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = item.badgeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(item.accentHex),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    Text(item.subtitle, style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${item.cost} $unitLabel",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (item.walletType == WalletType.APP_COINS) c.amber else c.secondary
                        )
                        Text(
                            text = "$balance / ${item.cost}",
                            style = MaterialTheme.typography.labelMedium,
                            color = c.textSecondary
                        )
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(999.dp))
                    )
                    Button(
                        onClick = { onRedeem(item) },
                        enabled = canAfford,
                        colors = if (item.category == RewardCategory.GOOGLE_PLAY_VOUCHER) {
                            ButtonDefaults.buttonColors(containerColor = c.secondary, contentColor = Color.White)
                        } else {
                            ButtonDefaults.buttonColors()
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                    ) {
                        Text(
                            text = when {
                                isUnlocked -> "Unlocked"
                                regionMismatch -> "Region Locked (${item.regionCode})"
                                balance < item.cost -> "Need ${item.cost - balance} More $unitLabel"
                                item.category == RewardCategory.GOOGLE_PLAY_VOUCHER -> "Request Code (Server Verified)"
                                else -> "Unlock Perk"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        com.codeera.perkpulse.ui.components.BannerAdCard(
            adUnitId = bannerAdUnitId,
            enabled = bannerEnabled
        )
        Spacer(Modifier.height(8.dp))
    }
}
