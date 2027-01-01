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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.unit.sp
import com.codeera.perkpulse.data.model.AuthProviderType
import com.codeera.perkpulse.ui.state.LegalDocType
import com.codeera.perkpulse.ui.theme.PpBackground
import com.codeera.perkpulse.ui.theme.PpOutline
import com.codeera.perkpulse.ui.theme.PpPrimary
import com.codeera.perkpulse.ui.theme.PpSecondary
import com.codeera.perkpulse.ui.theme.PpSurface
import com.codeera.perkpulse.ui.theme.PpSurfaceVariant
import com.codeera.perkpulse.ui.theme.PpTextSecondary

@Composable
fun AuthScreen(
    isBusy: Boolean,
    authError: String?,
    onProviderClick: (AuthProviderType, String?, String?, Boolean) -> Unit,
    onOpenLegal: (LegalDocType) -> Unit
) {
    var showEmailForm by remember { mutableStateOf(false) }
    var isSignUpMode by remember { mutableStateOf(true) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PpBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(18.dp))
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(listOf(PpPrimary, PpSecondary))
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = "PerkPulse Logo",
                tint = Color.White,
                modifier = Modifier.size(36.dp)
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = "PerkPulse",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Earn in-app perks from optional ads and verified voucher points from compliant offerwalls — zero bank account needed.",
            style = MaterialTheme.typography.bodyMedium,
            color = PpTextSecondary,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(22.dp))

        // Compliance badge
        Surface(
            color = PpSurface,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, PpOutline, RoundedCornerShape(14.dp))
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.VerifiedUser,
                    contentDescription = null,
                    tint = PpSecondary,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = "Demo Auth Mode active. Wire Firebase Auth in docs/SETUP.md for live Google, Facebook & X sign-in.",
                    style = MaterialTheme.typography.bodySmall,
                    color = PpTextSecondary
                )
            }
        }

        Spacer(Modifier.height(22.dp))

        SocialAuthButton(
            label = "Continue with Google",
            badgeText = "G",
            badgeColor = Color(0xFF4285F4),
            enabled = !isBusy,
            onClick = { onProviderClick(AuthProviderType.GOOGLE, null, null, false) }
        )
        Spacer(Modifier.height(10.dp))
        SocialAuthButton(
            label = "Continue with Facebook",
            badgeText = "f",
            badgeColor = Color(0xFF1877F2),
            enabled = !isBusy,
            onClick = { onProviderClick(AuthProviderType.FACEBOOK, null, null, false) }
        )
        Spacer(Modifier.height(10.dp))
        SocialAuthButton(
            label = "Continue with X (Twitter)",
            badgeText = "𝕏",
            badgeColor = Color(0xFF1E293B),
            enabled = !isBusy,
            onClick = { onProviderClick(AuthProviderType.X_TWITTER, null, null, false) }
        )

        Spacer(Modifier.height(18.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HorizontalDivider(modifier = Modifier.weight(1f), color = PpOutline)
            Text(
                text = "  OR  ",
                style = MaterialTheme.typography.labelSmall,
                color = PpTextSecondary
            )
            HorizontalDivider(modifier = Modifier.weight(1f), color = PpOutline)
        }
        Spacer(Modifier.height(14.dp))

        if (!showEmailForm) {
            OutlinedButton(
                onClick = { showEmailForm = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.Email, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(8.dp))
                Text("Sign up or Sign in with Email")
            }
        } else {
            Surface(
                color = PpSurface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, PpOutline, RoundedCornerShape(16.dp))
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
                        Text(
                            text = if (isSignUpMode) "Create Account" else "Sign In",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        TextButton(onClick = { isSignUpMode = !isSignUpMode }) {
                            Text(if (isSignUpMode) "Have an account?" else "Need an account?")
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
                        label = { Text("Password (min 6 chars)") },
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
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (isSignUpMode) "Sign Up with Email" else "Sign In with Email")
                    }
                }
            }
        }

        if (!authError.isNullOrBlank()) {
            Spacer(Modifier.height(12.dp))
            Text(
                text = authError,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center
            )
        }

        Spacer(Modifier.height(22.dp))
        Text(
            text = "By continuing, you agree to our policies. PerkPulse is independent and not affiliated with Google Play or Garena / Free Fire.",
            style = MaterialTheme.typography.bodySmall,
            color = PpTextSecondary,
            textAlign = TextAlign.Center
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = { onOpenLegal(LegalDocType.PRIVACY) }) {
                Text("Privacy", fontSize = 12.sp)
            }
            TextButton(onClick = { onOpenLegal(LegalDocType.TERMS) }) {
                Text("Terms", fontSize = 12.sp)
            }
            TextButton(onClick = { onOpenLegal(LegalDocType.DISCLAIMER) }) {
                Text("Disclaimer", fontSize = 12.sp)
            }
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
    Button(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = PpSurfaceVariant,
            contentColor = Color.White
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .border(1.dp, PpOutline, RoundedCornerShape(14.dp))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(badgeColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = badgeText,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp
                )
            }
            Spacer(Modifier.size(14.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
