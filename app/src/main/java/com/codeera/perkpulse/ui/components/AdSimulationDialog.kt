package com.codeera.perkpulse.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.codeera.perkpulse.data.ads.AdPreviewSession
import com.codeera.perkpulse.data.model.WalletType
import com.codeera.perkpulse.ui.theme.PpAccentAmber
import com.codeera.perkpulse.ui.theme.PpSecondary
import com.codeera.perkpulse.ui.theme.PpSurfaceVariant
import com.codeera.perkpulse.ui.theme.PpTextSecondary
import kotlinx.coroutines.delay

/**
 * Mandatory affirmative opt-in disclosure BEFORE showing any rewarded ad or offerwall task.
 * Required by Google AdMob Rewarded Ads policy and Unity Ads Rewarded Inventory policy.
 */
@Composable
fun PreAdDisclosureDialog(
    session: AdPreviewSession,
    onConfirmOptIn: () -> Unit,
    onDismiss: () -> Unit
) {
    val walletLabel = if (session.rewardWallet == WalletType.APP_COINS) {
        "App Coins (In-App Perks Only)"
    } else {
        "Voucher Points (Verified Offerwall Only)"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (session.rewardWallet == WalletType.APP_COINS) {
                    "Optional Rewarded Ad"
                } else {
                    "Optional Offerwall Task"
                },
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (session.rewardWallet == WalletType.APP_COINS) {
                        "Watch 1 optional ad from ${session.provider.displayName} to earn +${session.rewardAmount} $walletLabel."
                    } else {
                        "Complete 1 optional demo task via ${session.provider.displayName} to preview earning +${session.rewardAmount} $walletLabel."
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
                Surface(
                    color = PpSurfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Policy Disclosure",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (session.rewardWallet == WalletType.APP_COINS) PpAccentAmber else PpSecondary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (session.rewardWallet == WalletType.APP_COINS) {
                                "App Coins are non-monetary and can ONLY be used for themes, frames, and badges inside PerkPulse. They cannot be exchanged for cash or gift cards."
                            } else {
                                "In production, Voucher Points are credited strictly via Server-Side Verification (SSV) from an authorized Offerwall partner."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = PpTextSecondary
                        )
                    }
                }
                Text(
                    text = "You can skip or dismiss at any time. Rewards are not sponsored or endorsed by Google.",
                    style = MaterialTheme.typography.bodySmall,
                    color = PpTextSecondary
                )
            }
        },
        confirmButton = {
            Button(onClick = onConfirmOptIn) {
                Text("Yes, Continue")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("No Thanks")
            }
        }
    )
}

/**
 * Interactive simulated ad / offerwall preview with countdown timer and dismiss control.
 * Allows testing full earning UX without generating invalid clicks or traffic.
 */
@Composable
fun AdSimulationDialog(
    session: AdPreviewSession,
    onCompleted: () -> Unit,
    onSkip: () -> Unit
) {
    var secondsLeft by remember(session) { mutableIntStateOf(session.durationSeconds) }
    val progress = ((session.durationSeconds - secondsLeft).toFloat() / session.durationSeconds.coerceAtLeast(1)).coerceIn(0f, 1f)

    LaunchedEffect(session) {
        while (secondsLeft > 0) {
            delay(1_000L)
            secondsLeft -= 1
        }
    }

    AlertDialog(
        onDismissRequest = onSkip,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = session.provider.displayName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(PpSurfaceVariant)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (secondsLeft > 0) "${secondsLeft}s" else "Done",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (secondsLeft > 0) PpAccentAmber else PpSecondary
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = session.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = session.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = PpTextSecondary
                )
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(999.dp))
                )
                Surface(
                    color = PpSurfaceVariant,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = session.disclaimer,
                        style = MaterialTheme.typography.bodySmall,
                        color = PpTextSecondary,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onCompleted,
                enabled = secondsLeft == 0
            ) {
                Text(
                    if (secondsLeft == 0) {
                        "Claim +${session.rewardAmount}"
                    } else {
                        "Please wait (${secondsLeft}s)"
                    }
                )
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onSkip) {
                Text("Skip")
            }
        }
    )
}
