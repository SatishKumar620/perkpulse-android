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
import androidx.compose.ui.unit.sp
import com.codeera.perkpulse.data.catalog.RewardCatalog
import com.codeera.perkpulse.data.model.UserProfile
import com.codeera.perkpulse.ui.state.LegalDocType
import com.codeera.perkpulse.ui.theme.PpBackground
import com.codeera.perkpulse.ui.theme.PpTextSecondary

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
    var displayName by remember(existingProfile) { mutableStateOf(existingProfile.displayName) }
    var username by remember(existingProfile) { mutableStateOf(existingProfile.username) }
    var avatarEmoji by remember(existingProfile) { mutableStateOf(existingProfile.avatarEmoji) }
    var avatarColorHex by remember(existingProfile) { mutableLongStateOf(existingProfile.avatarColorHex) }
    var regionCode by remember(existingProfile) { mutableStateOf(existingProfile.regionCode) }
    var acceptedTerms by remember(existingProfile) { mutableStateOf(existingProfile.acceptedTerms) }
    var confirmedAge by remember(existingProfile) { mutableStateOf(existingProfile.confirmedMinAge) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PpBackground)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Spacer(Modifier.height(10.dp))
        Text(
            text = "Create Your Profile",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = "Signed in via ${existingProfile.provider.displayName} (${existingProfile.email})",
            style = MaterialTheme.typography.bodySmall,
            color = PpTextSecondary
        )

        // Avatar Preview
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(Color(avatarColorHex)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = avatarEmoji, fontSize = 34.sp)
            }
            Column {
                Text("Choose Avatar & Color", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text("No photo/storage permission required.", style = MaterialTheme.typography.bodySmall, color = PpTextSecondary)
            }
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            RewardCatalog.avatarEmojis.forEach { emoji ->
                val selected = emoji == avatarEmoji
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) Color(avatarColorHex).copy(alpha = 0.35f) else Color(0xFF1E2846))
                        .border(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) Color(avatarColorHex) else Color(0xFF2A3556),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { avatarEmoji = emoji },
                    contentAlignment = Alignment.Center
                ) {
                    Text(emoji, fontSize = 22.sp)
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            RewardCatalog.avatarColors.forEach { colorHex ->
                val selected = colorHex == avatarColorHex
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color(colorHex))
                        .border(
                            width = if (selected) 3.dp else 0.dp,
                            color = if (selected) Color.White else Color.Transparent,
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
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            RewardCatalog.supportedRegions.forEach { (code, label) ->
                FilterChip(
                    selected = regionCode == code,
                    onClick = { regionCode = code },
                    label = { Text(label) }
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = confirmedAge, onCheckedChange = { confirmedAge = it })
            Text(
                text = "I confirm I am at least 13 years old (or local minimum age).",
                style = MaterialTheme.typography.bodySmall
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = acceptedTerms, onCheckedChange = { acceptedTerms = it })
            Column {
                Text(
                    text = "I accept the Terms of Service & Privacy Policy.",
                    style = MaterialTheme.typography.bodySmall
                )
                Row {
                    TextButton(onClick = { onOpenLegal(LegalDocType.TERMS) }) {
                        Text("Terms", fontSize = 11.sp)
                    }
                    TextButton(onClick = { onOpenLegal(LegalDocType.PRIVACY) }) {
                        Text("Privacy Policy", fontSize = 11.sp)
                    }
                }
            }
        }

        if (!errorText.isNullOrBlank()) {
            Text(
                text = errorText,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Button(
            onClick = {
                onSave(displayName, username, avatarEmoji, avatarColorHex, regionCode, acceptedTerms, confirmedAge)
            },
            enabled = !isBusy,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            Text("Save Profile & Start", fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(16.dp))
    }
}
