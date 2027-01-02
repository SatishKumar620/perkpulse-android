package com.codeera.perkpulse.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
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
import com.codeera.perkpulse.data.model.UserProfile
import com.codeera.perkpulse.ui.components.AvatarIcons
import com.codeera.perkpulse.ui.state.LegalDocType
import com.codeera.perkpulse.ui.theme.PerkTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileSetupScreen(
    existingProfile: UserProfile,
    isBusy: Boolean,
    errorText: String?,
    onSave: (
        displayName: String,
        username: String,
        avatarEmoji: String,
        avatarColorHex: Long,
        regionCode: String,
        acceptedTerms: Boolean,
        confirmedMinAge: Boolean
    ) -> Unit,
    onOpenLegal: (LegalDocType) -> Unit
) {
    val c = PerkTheme.colors
    var displayName by remember(existingProfile) { mutableStateOf(existingProfile.displayName) }
    var username by remember(existingProfile) { mutableStateOf(existingProfile.username) }
    var avatarKey by remember(existingProfile) { mutableStateOf(existingProfile.avatarEmoji) }
    var avatarColorHex by remember(existingProfile) { mutableLongStateOf(existingProfile.avatarColorHex) }
    var regionCode by remember(existingProfile) { mutableStateOf(existingProfile.regionCode) }
    var acceptedTerms by remember(existingProfile) { mutableStateOf(existingProfile.acceptedTerms) }
    var confirmedAge by remember(existingProfile) { mutableStateOf(existingProfile.confirmedMinAge) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.background)
            .verticalScroll(rememberScrollState())
            .padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(Modifier.height(6.dp))
        Text(
            text = if (existingProfile.profileCompleted) "Edit Profile" else "Create Your Profile",
            style = MaterialTheme.typography.headlineLarge,
            color = c.textPrimary
        )
        Text(
            text = "Signed in via ${existingProfile.provider.displayName} (${existingProfile.email})",
            style = MaterialTheme.typography.bodyMedium,
            color = c.textSecondary
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(CircleShape)
                    .background(Color(avatarColorHex)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = AvatarIcons.resolve(avatarKey),
                    contentDescription = "Selected avatar",
                    tint = Color.White,
                    modifier = Modifier.size(38.dp)
                )
            }
            Column {
                Text("Choose Avatar Icon & Color", style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
                Text("No storage or photo permission required.", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
            }
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AvatarIcons.options.forEach { option ->
                val selected = option.key == avatarKey
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) Color(avatarColorHex) else c.surface)
                        .border(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) Color(avatarColorHex) else c.outline,
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable { avatarKey = option.key },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = option.icon,
                        contentDescription = option.label,
                        tint = if (selected) Color.White else c.textPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            RewardCatalog.avatarColors.forEach { colorHex ->
                val selected = colorHex == avatarColorHex
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(colorHex))
                        .border(
                            width = if (selected) 3.dp else 1.dp,
                            color = if (selected) c.textPrimary else Color.Transparent,
                            shape = CircleShape
                        )
                        .clickable { avatarColorHex = colorHex }
                )
            }
        }

        OutlinedTextField(
            value = displayName,
            onValueChange = { displayName = it },
            label = { Text("Display Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Username (letters, numbers, _)") },
            prefix = { Text("@") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = "Country / Store Region (Google Play codes are region-locked)",
            style = MaterialTheme.typography.titleSmall,
            color = c.textPrimary
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            RewardCatalog.supportedRegions.forEach { (code, label) ->
                FilterChip(
                    selected = regionCode == code,
                    onClick = { if (!existingProfile.profileCompleted) regionCode = code },
                    label = { Text(label, style = MaterialTheme.typography.labelLarge) }
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = confirmedAge, onCheckedChange = { confirmedAge = it })
            Text(
                text = "I confirm I am at least 13 years old (or local minimum age).",
                style = MaterialTheme.typography.bodyMedium,
                color = c.textPrimary
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = acceptedTerms, onCheckedChange = { acceptedTerms = it })
            Column {
                Text(
                    text = "I accept the Terms of Service & Privacy Policy.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.textPrimary
                )
                Row {
                    TextButton(onClick = { onOpenLegal(LegalDocType.TERMS) }) { Text("Terms") }
                    TextButton(onClick = { onOpenLegal(LegalDocType.PRIVACY) }) { Text("Privacy Policy") }
                }
            }
        }

        if (!errorText.isNullOrBlank()) {
            Text(text = errorText, color = c.danger, style = MaterialTheme.typography.bodyMedium)
        }

        Button(
            onClick = {
                onSave(displayName, username, avatarKey, avatarColorHex, regionCode, acceptedTerms, confirmedAge)
            },
            enabled = !isBusy,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text(
                text = if (existingProfile.profileCompleted) "Save Changes" else "Save Profile & Start",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(14.dp))
    }
}
