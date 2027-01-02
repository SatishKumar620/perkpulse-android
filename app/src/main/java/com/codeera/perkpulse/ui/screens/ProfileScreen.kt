package com.codeera.perkpulse.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.codeera.perkpulse.BuildConfig
import com.codeera.perkpulse.data.model.UserProfile
import com.codeera.perkpulse.data.model.WalletState
import com.codeera.perkpulse.ui.state.LegalDocType
import com.codeera.perkpulse.ui.theme.PpAccentAmber
import com.codeera.perkpulse.ui.theme.PpBackground
import com.codeera.perkpulse.ui.theme.PpDanger
import com.codeera.perkpulse.ui.theme.PpOutline
import com.codeera.perkpulse.ui.theme.PpSecondary
import com.codeera.perkpulse.ui.theme.PpSurface
import com.codeera.perkpulse.ui.theme.PpTextSecondary

@Composable
fun ProfileScreen(
    user: UserProfile,
    wallet: WalletState,
    backendStatusLabel: String,
    remoteConfigSyncLabel: String,
    onRefreshBackend: () -> Unit,
    onEditProfile: () -> Unit,
    onToggleEmeraldTheme: (Boolean) -> Unit,
    onOpenAdConfig: () -> Unit,
    onOpenLegal: (LegalDocType) -> Unit,
    onSignOut: () -> Unit,
    onDeleteAccount: () -> Unit
) {
    var confirmDeleteDialog by remember { mutableStateOf(false) }
    val emeraldUnlocked = wallet.unlockedPerkIds.contains("perk_theme_emerald")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PpBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Profile & Safety",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold
        )

        // Profile Summary Card
        Surface(
            color = PpSurface,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, PpOutline, RoundedCornerShape(18.dp))
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color(user.avatarColorHex))
                        .border(
                            width = if (wallet.equippedFrameId == "gold") 3.dp else 1.dp,
                            color = if (wallet.equippedFrameId == "gold") PpAccentAmber else Color.White.copy(alpha = 0.25f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(user.avatarEmoji, fontSize = 30.sp)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(user.displayName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("@${user.username} • ${user.regionCode}", style = MaterialTheme.typography.bodySmall, color = PpTextSecondary)
                    Text("${user.provider.displayName} • ${user.email}", style = MaterialTheme.typography.labelSmall, color = PpSecondary)
                }
                TextButton(onClick = onEditProfile) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Edit", modifier = Modifier.size(18.dp))
                }
            }
        }

        // Live Backend & Remote Config Status
        Surface(
            color = PpSurface,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, PpOutline, RoundedCornerShape(14.dp))
                .clickable(onClick = onRefreshBackend)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Cloud Backend: $backendStatusLabel", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    Text("Ad Config: $remoteConfigSyncLabel • Tap to refresh", style = MaterialTheme.typography.bodySmall, color = PpTextSecondary)
                }
            }
        }

        if (emeraldUnlocked) {
            Surface(
                color = PpSurface,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, PpOutline, RoundedCornerShape(14.dp))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Emerald Pulse Theme", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text("Unlocked with App Coins", style = MaterialTheme.typography.bodySmall, color = PpTextSecondary)
                    }
                    Switch(
                        checked = wallet.equippedThemeId == "emerald",
                        onCheckedChange = onToggleEmeraldTheme
                    )
                }
            }
        }

        // Developer / Owner Ad Source Config (hidden in production release builds)
        if (BuildConfig.ALLOW_LOCAL_AD_CONFIG_UI) {
            MenuRowCard(
                icon = Icons.Rounded.Tune,
                iconTint = PpAccentAmber,
                title = "Ad Source & Remote Config (Dev)",
                subtitle = "Switch AdMob, Unity Ads, AppLovin MAX, Offerwall, caps & JSON URL",
                onClick = onOpenAdConfig
            )
        }

        MenuRowCard(
            icon = Icons.Rounded.PrivacyTip,
            iconTint = PpSecondary,
            title = "Privacy Policy",
            subtitle = "How data, AD_ID, and consent are handled",
            onClick = { onOpenLegal(LegalDocType.PRIVACY) }
        )
        MenuRowCard(
            icon = Icons.Rounded.Description,
            iconTint = Color(0xFF38BDF8),
            title = "Terms of Service",
            subtitle = "Dual-wallet rules, region locks & verification",
            onClick = { onOpenLegal(LegalDocType.TERMS) }
        )
        MenuRowCard(
            icon = Icons.Rounded.Policy,
            iconTint = Color(0xFFA855F7),
            title = "Policy & Trademark Disclaimer",
            subtitle = "Independent app — no Google or Free Fire affiliation",
            onClick = { onOpenLegal(LegalDocType.DISCLAIMER) }
        )

        Spacer(Modifier.height(6.dp))
        OutlinedButton(
            onClick = onSignOut,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(8.dp))
            Text("Sign Out")
        }

        // Mandatory Google Play In-App Account Deletion Flow
        Button(
            onClick = { confirmDeleteDialog = true },
            colors = ButtonDefaults.buttonColors(
                containerColor = PpDanger.copy(alpha = 0.16f),
                contentColor = PpDanger
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .border(1.dp, PpDanger.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
        ) {
            Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(8.dp))
            Text("Delete Account & Data", fontWeight = FontWeight.Bold)
        }
        Text(
            text = "Web deletion request URL (for Play Store listing): ${BuildConfig.DELETE_ACCOUNT_URL}",
            style = MaterialTheme.typography.labelSmall,
            color = PpTextSecondary
        )
    }

    if (confirmDeleteDialog) {
        AlertDialog(
            onDismissRequest = { confirmDeleteDialog = false },
            title = { Text("Delete Account Permanently?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "This permanently deletes your PerkPulse profile, App Coins, Voucher Points, and activity history from this device (and triggers backend deletion when Firebase is connected). This cannot be undone."
                )
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = PpDanger),
                    onClick = {
                        confirmDeleteDialog = false
                        onDeleteAccount()
                    }
                ) {
                    Text("Delete Permanently")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun MenuRowCard(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        color = PpSurface,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, PpOutline, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = PpTextSecondary)
            }
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = PpTextSecondary)
        }
    }
}
