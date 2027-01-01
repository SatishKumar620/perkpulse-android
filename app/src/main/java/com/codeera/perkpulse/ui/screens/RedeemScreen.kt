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
import com.codeera.perkpulse.ui.theme.PpAccentAmber
import com.codeera.perkpulse.ui.theme.PpBackground
import com.codeera.perkpulse.ui.theme.PpOutline
import com.codeera.perkpulse.ui.theme.PpSecondary
import com.codeera.perkpulse.ui.theme.PpSurface
import com.codeera.perkpulse.ui.theme.PpSurfaceVariant
import com.codeera.perkpulse.ui.theme.PpTextSecondary

@Composable
fun RedeemScreen(
    user: UserProfile,
    wallet: WalletState,
    onRedeem: (RewardItem) -> Unit
) {
    var selectedCategory by remember { mutableStateOf(RewardCategory.GOOGLE_PLAY_VOUCHER) }
    val filteredItems = RewardCatalog.items.filter { it.category == selectedCategory }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PpBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Redeem Rewards",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = "App Coins: ${wallet.appCoins}  •  Voucher Points: ${wallet.voucherPoints}  •  Region: ${user.regionCode}",
            style = MaterialTheme.typography.bodySmall,
            color = PpTextSecondary
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FilterChip(
                selected = selectedCategory == RewardCategory.GOOGLE_PLAY_VOUCHER,
                onClick = { selectedCategory = RewardCategory.GOOGLE_PLAY_VOUCHER },
                label = { Text("Play Store Codes") }
            )
            FilterChip(
                selected = selectedCategory == RewardCategory.IN_APP_PERK,
                onClick = { selectedCategory = RewardCategory.IN_APP_PERK },
                label = { Text("In-App Perks") }
            )
        }

        Surface(
            color = PpSurfaceVariant.copy(alpha = 0.7f),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = if (selectedCategory == RewardCategory.GOOGLE_PLAY_VOUCHER) {
                    "Digital Google Play recharge codes require NO bank account. They can ONLY be redeemed with verified Offerwall Voucher Points and are delivered to ${user.email} after server verification. PerkPulse is not affiliated with Google Play or Garena / Free Fire."
                } else {
                    "In-app perks are non-monetary, non-transferable customizations unlocked using App Coins earned from optional rewarded ads."
                },
                style = MaterialTheme.typography.bodySmall,
                color = PpTextSecondary,
                modifier = Modifier.padding(12.dp)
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
                color = PpSurface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, PpOutline, RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color(item.accentHex).copy(alpha = 0.2f))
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
                    Text(
                        text = item.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = PpTextSecondary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${item.cost} $unitLabel",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (item.walletType == WalletType.APP_COINS) PpAccentAmber else PpSecondary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "$balance / ${item.cost}",
                            style = MaterialTheme.typography.labelSmall,
                            color = PpTextSecondary
                        )
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(999.dp))
                    )
                    Button(
                        onClick = { onRedeem(item) },
                        enabled = canAfford,
                        colors = if (item.category == RewardCategory.GOOGLE_PLAY_VOUCHER) {
                            ButtonDefaults.buttonColors(containerColor = PpSecondary, contentColor = Color(0xFF052E16))
                        } else {
                            ButtonDefaults.buttonColors()
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = when {
                                isUnlocked -> "Unlocked"
                                regionMismatch -> "Region Locked (${item.regionCode})"
                                balance < item.cost -> "Need ${item.cost - balance} More $unitLabel"
                                item.category == RewardCategory.GOOGLE_PLAY_VOUCHER -> "Request Code (Server Verified)"
                                else -> "Unlock Perk"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}
