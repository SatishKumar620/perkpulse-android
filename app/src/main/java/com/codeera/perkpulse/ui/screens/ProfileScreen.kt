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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.PlayLesson
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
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
import com.codeera.perkpulse.BuildConfig
import com.codeera.perkpulse.data.model.ThemeMode
import com.codeera.perkpulse.data.model.UserProfile
import com.codeera.perkpulse.data.model.WalletState
import com.codeera.perkpulse.ui.components.AvatarIcons
import com.codeera.perkpulse.ui.state.LegalDocType
import com.codeera.perkpulse.ui.theme.PerkTheme

@Composable
fun ProfileScreen(
    user: UserProfile,
    wallet: WalletState,
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    backendStatusLabel: String,
    remoteConfigSyncLabel: String,
    onRefreshBackend: () -> Unit,
    onEditProfile: () -> Unit,
    onToggleEmeraldTheme: (Boolean) -> Unit,
    onOpenAdConfig: () -> Unit,
    onOpenFaq: () -> Unit,
    onReplayTour: () -> Unit,
    onOpenLegal: (LegalDocType) -> Unit,
    onSignOut: () -> Unit,
    onDeleteAccount: () -> Unit
) {
    val c = PerkTheme.colors
    var confirmDeleteDialog by remember { mutableStateOf(false) }
    val emeraldUnlocked = wallet.unlockedPerkIds.contains("perk_theme_emerald")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Profile & Settings", style = MaterialTheme.typography.headlineMedium, color = c.textPrimary)

        // Profile Summary Card
        Surface(
            color = c.surface,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, c.outline, RoundedCornerShape(18.dp))
        ) {
            Row(
                modifier = Modifier.padding(18.dp),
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
                            color = if (wallet.equippedFrameId == "gold") c.amber else c.outline,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = AvatarIcons.resolve(user.avatarEmoji),
                        contentDescription = "Avatar",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(user.displayName, style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
                    Text("@${user.username} • ${user.regionCode}", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                    Text("${user.provider.displayName} • ${user.email}", style = MaterialTheme.typography.labelSmall, color = c.secondary)
                }
                TextButton(onClick = onEditProfile) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Edit", modifier = Modifier.size(20.dp))
                }
            }
        }

        // Appearance (Light default, Dark for night, System Auto)
        Surface(
            color = c.surface,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, c.outline, RoundedCornerShape(16.dp))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Appearance", style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = themeMode == mode,
                            onClick = { onThemeModeChange(mode) },
                            label = { Text(mode.label, style = MaterialTheme.typography.labelLarge) }
                        )
                    }
                }
            }
        }

        // Cloud Backend Status
        Surface(
            color = c.surface,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, c.outline, RoundedCornerShape(16.dp))
                .clickable(onClick = onRefreshBackend)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Cloud Backend: $backendStatusLabel", style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                Text("Ad Config: $remoteConfigSyncLabel • Tap to refresh", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
            }
        }

        if (emeraldUnlocked) {
            Surface(
                color = c.surface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, c.outline, RoundedCornerShape(16.dp))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Emerald Accent Theme", style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                        Text("Unlocked with App Coins", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                    }
                    Switch(
                        checked = wallet.equippedThemeId == "emerald",
                        onCheckedChange = onToggleEmeraldTheme
                    )
                }
            }
        }

        MenuRowCard(
            icon = Icons.AutoMirrored.Rounded.HelpOutline,
            iconTint = c.primary,
            title = "Help & FAQ",
            subtitle = "Answers about earning, recharge codes & privacy",
            onClick = onOpenFaq
        )
        MenuRowCard(
            icon = Icons.Rounded.PlayLesson,
            iconTint = c.cyan,
            title = "Replay Starting Tour",
            subtitle = "Quick 4-step walkthrough of Rewardix",
            onClick = onReplayTour
        )

        if (BuildConfig.ALLOW_LOCAL_AD_CONFIG_UI) {
            MenuRowCard(
                icon = Icons.Rounded.Tune,
                iconTint = c.amber,
                title = "Ad Source & Remote Config (Dev)",
                subtitle = "Switch AdMob, Unity Ads, AppLovin MAX, caps & JSON URL",
                onClick = onOpenAdConfig
            )
        }

        MenuRowCard(
            icon = Icons.Rounded.PrivacyTip,
            iconTint = c.secondary,
            title = "Privacy Policy",
            subtitle = "How data, AD_ID, and consent are handled",
            onClick = { onOpenLegal(LegalDocType.PRIVACY) }
        )
        MenuRowCard(
            icon = Icons.Rounded.Description,
            iconTint = c.cyan,
            title = "Terms of Service",
            subtitle = "Dual-wallet rules, region locks & verification",
            onClick = { onOpenLegal(LegalDocType.TERMS) }
        )
        MenuRowCard(
            icon = Icons.Rounded.Policy,
            iconTint = c.primary,
            title = "Policy & Trademark Disclaimer",
            subtitle = "Independent app — no Google or Free Fire affiliation",
            onClick = { onOpenLegal(LegalDocType.DISCLAIMER) }
        )

        Spacer(Modifier.height(4.dp))
        OutlinedButton(
            onClick = onSignOut,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text("Sign Out", style = MaterialTheme.typography.labelLarge)
        }

        Button(
            onClick = { confirmDeleteDialog = true },
            colors = ButtonDefaults.buttonColors(
                containerColor = c.danger.copy(alpha = 0.12f),
                contentColor = c.danger
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .border(1.dp, c.danger.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
        ) {
            Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text("Delete Account & Data", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        }
        Text(
            text = "Web deletion URL: ${BuildConfig.DELETE_ACCOUNT_URL}\nRewardix v${BuildConfig.VERSION_NAME} • Support: ${BuildConfig.SUPPORT_EMAIL}",
            style = MaterialTheme.typography.labelSmall,
            color = c.textSecondary
        )
    }

    if (confirmDeleteDialog) {
        AlertDialog(
            onDismissRequest = { confirmDeleteDialog = false },
            title = { Text("Delete Account Permanently?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "This permanently deletes your Rewardix profile, App Coins, Voucher Points, and activity history from this device (and triggers backend deletion when Firebase is connected). This cannot be undone."
                )
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = c.danger),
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
    val c = PerkTheme.colors
    Surface(
        color = c.surface,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, c.outline, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(24.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
            }
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = c.textSecondary)
        }
    }
}
