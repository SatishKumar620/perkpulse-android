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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.codeera.perkpulse.data.model.AuthProviderType
import com.codeera.perkpulse.ui.state.LegalDocType
import com.codeera.perkpulse.ui.theme.PerkTheme

@Composable
fun AuthScreen(
    isBusy: Boolean,
    authError: String?,
    isDarkMode: Boolean,
    onToggleDarkMode: () -> Unit,
    onOpenFaq: () -> Unit,
    onReplayTour: () -> Unit,
    onProviderClick: (AuthProviderType, String?, String?, Boolean) -> Unit,
    onOpenLegal: (LegalDocType) -> Unit
) {
    val c = PerkTheme.colors
    var showEmailForm by remember { mutableStateOf(false) }
    var isSignUpMode by remember { mutableStateOf(true) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top utility bar (Tour, FAQ, Light/Dark mode)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onReplayTour) {
                Text("View Tour", style = MaterialTheme.typography.labelLarge)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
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

        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .size(76.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(Brush.linearGradient(listOf(c.primary, c.secondary))),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.AccountBalanceWallet,
                contentDescription = "PerkPulse",
                tint = Color.White,
                modifier = Modifier.size(38.dp)
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = "PerkPulse",
            style = MaterialTheme.typography.headlineLarge,
            color = c.textPrimary
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Earn in-app perks from optional ads and verified voucher points from compliant offerwalls — no bank account required.",
            style = MaterialTheme.typography.bodyLarge,
            color = c.textSecondary,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(20.dp))

        Surface(
            color = c.surface,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, c.outline, RoundedCornerShape(14.dp))
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.VerifiedUser,
                    contentDescription = null,
                    tint = c.secondary,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = if (com.codeera.perkpulse.BuildConfig.FIREBASE_ENABLED) {
                        "Live Firebase Auth active (Email & Google ready; Facebook/X require Meta/X app keys). All policy guardrails enabled."
                    } else {
                        "Demo Auth active while google-services.json is absent. All policy guardrails are enabled."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textSecondary
                )
            }
        }

        Spacer(Modifier.height(22.dp))

        SocialAuthButton(
            label = "Continue with Google",
            badgeText = "G",
            badgeColor = Color(0xFF2563EB),
            enabled = !isBusy,
            onClick = { onProviderClick(AuthProviderType.GOOGLE, null, null, false) }
        )
        Spacer(Modifier.height(12.dp))
        SocialAuthButton(
            label = "Continue with Facebook",
            badgeText = "f",
            badgeColor = Color(0xFF1877F2),
            enabled = !isBusy,
            onClick = { onProviderClick(AuthProviderType.FACEBOOK, null, null, false) }
        )
        Spacer(Modifier.height(12.dp))
        SocialAuthButton(
            label = "Continue with X (Twitter)",
            badgeText = "X",
            badgeColor = Color(0xFF0F172A),
            enabled = !isBusy,
            onClick = { onProviderClick(AuthProviderType.X_TWITTER, null, null, false) }
        )

        Spacer(Modifier.height(18.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HorizontalDivider(modifier = Modifier.weight(1f), color = c.outline)
            Text(
                text = "  OR  ",
                style = MaterialTheme.typography.labelMedium,
                color = c.textSecondary
            )
            HorizontalDivider(modifier = Modifier.weight(1f), color = c.outline)
        }
        Spacer(Modifier.height(16.dp))

        if (!showEmailForm) {
            OutlinedButton(
                onClick = { showEmailForm = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.Email, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(10.dp))
                Text("Sign up or Sign in with Email", style = MaterialTheme.typography.labelLarge)
            }
        } else {
            Surface(
                color = c.surface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, c.outline, RoundedCornerShape(16.dp))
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
                        Text(
                            text = if (isSignUpMode) "Create Account" else "Sign In",
                            style = MaterialTheme.typography.titleMedium,
                            color = c.textPrimary
                        )
                        TextButton(onClick = { isSignUpMode = !isSignUpMode }) {
                            Text(
                                text = if (isSignUpMode) "Have an account?" else "Need an account?",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email address") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password (min 6 characters)") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            onProviderClick(AuthProviderType.EMAIL, email, password, isSignUpMode)
                        },
                        enabled = !isBusy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = if (isSignUpMode) "Sign Up with Email" else "Sign In with Email",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        if (!authError.isNullOrBlank()) {
            Spacer(Modifier.height(12.dp))
            Text(
                text = authError,
                color = c.danger,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center
            )
        }

        Spacer(Modifier.height(20.dp))
        Text(
            text = "Independent app — not affiliated with Google Play, Meta, X Corp., or Garena / Free Fire.",
            style = MaterialTheme.typography.bodySmall,
            color = c.textSecondary,
            textAlign = TextAlign.Center
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = { onOpenLegal(LegalDocType.PRIVACY) }) { Text("Privacy") }
            TextButton(onClick = { onOpenLegal(LegalDocType.TERMS) }) { Text("Terms") }
            TextButton(onClick = { onOpenLegal(LegalDocType.DISCLAIMER) }) { Text("Disclaimer") }
        }
    }
}

@Composable
private fun SocialAuthButton(
    label: String,
    badgeText: String,
    badgeColor: Color,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val c = PerkTheme.colors
    Button(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = c.surface,
            contentColor = c.textPrimary
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = if (c.isDark) 0.dp else 1.dp),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .border(1.dp, c.outline, RoundedCornerShape(14.dp))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(badgeColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = badgeText,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Spacer(Modifier.width(14.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = c.textPrimary
            )
        }
    }
}
