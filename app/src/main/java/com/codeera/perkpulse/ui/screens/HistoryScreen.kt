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
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.codeera.perkpulse.data.model.LedgerDirection
import com.codeera.perkpulse.data.model.LedgerEntry
import com.codeera.perkpulse.data.model.RedemptionRecord
import com.codeera.perkpulse.data.model.WalletType
import com.codeera.perkpulse.ui.theme.PpAccentAmber
import com.codeera.perkpulse.ui.theme.PpBackground
import com.codeera.perkpulse.ui.theme.PpDanger
import com.codeera.perkpulse.ui.theme.PpOutline
import com.codeera.perkpulse.ui.theme.PpSecondary
import com.codeera.perkpulse.ui.theme.PpSurface
import com.codeera.perkpulse.ui.theme.PpSurfaceVariant
import com.codeera.perkpulse.ui.theme.PpTextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    ledger: List<LedgerEntry>,
    redemptions: List<RedemptionRecord>
) {
    var showRedemptionsOnly by remember { mutableStateOf(false) }
    val fmt = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.US) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PpBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Activity & Status",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FilterChip(
                selected = !showRedemptionsOnly,
                onClick = { showRedemptionsOnly = false },
                label = { Text("All Activity (${ledger.size})") }
            )
            FilterChip(
                selected = showRedemptionsOnly,
                onClick = { showRedemptionsOnly = true },
                label = { Text("Redemptions (${redemptions.size})") }
            )
        }

        if (!showRedemptionsOnly) {
            if (ledger.isEmpty()) {
                EmptyHistoryCard("No activity yet. Watch an optional rewarded ad or try a demo offerwall task on the Earn tab.")
            } else {
                ledger.forEach { entry ->
                    Surface(
                        color = PpSurface,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, PpOutline, RoundedCornerShape(14.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(entry.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text(entry.detail, style = MaterialTheme.typography.bodySmall, color = PpTextSecondary)
                                Text(
                                    text = "${fmt.format(Date(entry.timestampMs))} • ${entry.status}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PpTextSecondary
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            val prefix = if (entry.direction == LedgerDirection.EARN) "+" else "-"
                            val color = when {
                                entry.direction == LedgerDirection.SPEND -> PpDanger
                                entry.walletType == WalletType.VOUCHER_POINTS -> PpSecondary
                                else -> PpAccentAmber
                            }
                            val unit = if (entry.walletType == WalletType.APP_COINS) "Coins" else "VP"
                            Text(
                                text = "$prefix${entry.amount} $unit",
                                style = MaterialTheme.typography.labelLarge,
                                color = color,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        } else {
            if (redemptions.isEmpty()) {
                EmptyHistoryCard("No redemptions yet. Unlock in-app perks or request verified Google Play codes in the Redeem tab.")
            } else {
                redemptions.forEach { r ->
                    Surface(
                        color = PpSurface,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, PpOutline, RoundedCornerShape(14.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(r.rewardTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(PpSurfaceVariant)
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = r.status.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PpSecondary
                                    )
                                }
                            }
                            Text("Ref: ${r.id} • Region: ${r.regionCode} • Delivery: ${r.deliveryEmail}", style = MaterialTheme.typography.bodySmall, color = PpTextSecondary)
                            Text(r.maskedCodeNote, style = MaterialTheme.typography.bodySmall, color = PpAccentAmber)
                            Text(fmt.format(Date(r.createdAtMs)), style = MaterialTheme.typography.labelSmall, color = PpTextSecondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyHistoryCard(message: String) {
    Surface(
        color = PpSurface,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, PpOutline, RoundedCornerShape(14.dp))
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = PpTextSecondary,
            modifier = Modifier.padding(18.dp)
        )
    }
}
