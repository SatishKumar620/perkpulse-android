package com.codeera.perkpulse.ui

import android.app.Activity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import com.codeera.perkpulse.ui.components.AdSimulationDialog
import com.codeera.perkpulse.ui.components.PreAdDisclosureDialog
import com.codeera.perkpulse.ui.screens.AdConfigScreen
import com.codeera.perkpulse.ui.screens.AuthScreen
import com.codeera.perkpulse.ui.screens.EarnScreen
import com.codeera.perkpulse.ui.screens.FaqScreen
import com.codeera.perkpulse.ui.screens.HistoryScreen
import com.codeera.perkpulse.ui.screens.LegalScreen
import com.codeera.perkpulse.ui.screens.OnboardingTourScreen
import com.codeera.perkpulse.ui.screens.ProfileScreen
import com.codeera.perkpulse.ui.screens.ProfileSetupScreen
import com.codeera.perkpulse.ui.screens.RedeemScreen
import com.codeera.perkpulse.ui.state.MainViewModel
import com.codeera.perkpulse.ui.theme.PerkPulseTheme
import com.codeera.perkpulse.ui.theme.PerkTheme

enum class MainTab(val label: String, val icon: ImageVector) {
    EARN("Earn", Icons.Rounded.Home),
    REDEEM("Redeem", Icons.Rounded.CardGiftcard),
    HISTORY("History", Icons.Rounded.History),
    PROFILE("Profile", Icons.Rounded.Person)
}

@Composable
fun PerkPulseRoot(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var currentTab by remember { mutableStateOf(MainTab.EARN) }
    val activity = LocalContext.current as? Activity

    LaunchedEffect(state.snackbarMessage) {
        state.snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    // Trigger live AdMob / Unity SDK when user affirmatively opted in
    LaunchedEffect(state.liveAdPendingSession) {
        val pending = state.liveAdPendingSession ?: return@LaunchedEffect
        viewModel.consumeLiveAdPendingSession()
        if (activity == null) {
            viewModel.fallbackLiveAdToSimulation(pending, "Preview mode (no Activity context).")
            return@LaunchedEffect
        }
        viewModel.liveAdBridge.showLiveRewardedAd(
            activity = activity,
            config = state.adConfig,
            provider = pending.provider,
            onEarned = { viewModel.completeExternalAdSession(pending) },
            onSkipped = { viewModel.cancelActiveAdSession() },
            onFallbackRequired = { reason -> viewModel.fallbackLiveAdToSimulation(pending, reason) }
        )
    }

    val emeraldActive = state.wallet.equippedThemeId == "emerald" &&
        state.wallet.unlockedPerkIds.contains("perk_theme_emerald")

    PerkPulseTheme(
        themeMode = state.themeMode,
        emeraldThemeUnlockedAndEquipped = emeraldActive
    ) {
        val c = PerkTheme.colors
        Scaffold(
            containerColor = c.background,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                val showTabs = !state.showTour &&
                    !state.showFaq &&
                    state.userProfile != null &&
                    state.userProfile!!.profileCompleted &&
                    state.activeLegalDoc == null &&
                    !state.showAdConfigScreen &&
                    !state.showEditProfileDialog
                if (showTabs) {
                    NavigationBar(containerColor = c.surface) {
                        MainTab.entries.forEach { tab ->
                            NavigationBarItem(
                                selected = currentTab == tab,
                                onClick = { currentTab = tab },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label) }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when {
                    state.showTour -> {
                        OnboardingTourScreen(onFinish = viewModel::completeTour)
                    }

                    state.showFaq -> {
                        FaqScreen(
                            onBack = viewModel::closeFaq,
                            onReplayTour = viewModel::replayTour
                        )
                    }

                    state.activeLegalDoc != null -> {
                        LegalScreen(
                            docType = state.activeLegalDoc!!,
                            onBack = viewModel::closeLegalDoc
                        )
                    }

                    state.showAdConfigScreen -> {
                        AdConfigScreen(
                            currentConfig = state.adConfig,
                            remoteConfigUrl = state.remoteConfigUrl,
                            isBusy = state.isBusy,
                            onBack = { viewModel.setShowAdConfigScreen(false) },
                            onSave = viewModel::updateAdConfig,
                            onFetchRemote = viewModel::fetchRemoteAdConfig,
                            onResetDefault = viewModel::resetAdConfigToDefault
                        )
                    }

                    state.userProfile == null -> {
                        AuthScreen(
                            isBusy = state.isBusy,
                            authError = state.authError,
                            isDarkMode = c.isDark,
                            onToggleDarkMode = viewModel::toggleQuickDarkMode,
                            onOpenFaq = viewModel::openFaq,
                            onReplayTour = viewModel::replayTour,
                            onProviderClick = { provider, email, password, isSignUp ->
                                if (provider == com.codeera.perkpulse.data.model.AuthProviderType.GOOGLE && activity != null) {
                                    viewModel.signInWithGoogleActivity(activity)
                                } else {
                                    viewModel.signInWithProvider(provider, email, password, isSignUp)
                                }
                            },
                            onOpenLegal = viewModel::openLegalDoc
                        )
                    }

                    !state.userProfile!!.profileCompleted || state.showEditProfileDialog -> {
                        ProfileSetupScreen(
                            existingProfile = state.userProfile!!,
                            isBusy = state.isBusy,
                            errorText = state.profileError,
                            onSave = viewModel::completeOrUpdateProfile,
                            onOpenLegal = viewModel::openLegalDoc
                        )
                    }

                    else -> {
                        when (currentTab) {
                            MainTab.EARN -> EarnScreen(
                                user = state.userProfile!!,
                                wallet = state.wallet,
                                adConfig = state.adConfig,
                                resolvedProvider = state.resolvedRewardedProvider,
                                cooldownRemainingSec = state.cooldownRemainingSec,
                                isDarkMode = c.isDark,
                                onToggleDarkMode = viewModel::toggleQuickDarkMode,
                                onOpenFaq = viewModel::openFaq,
                                onWatchRewardedAd = viewModel::requestRewardedAdDisclosure,
                                onOpenOfferwallTask = viewModel::requestOfferwallDisclosure
                            )
                            MainTab.REDEEM -> RedeemScreen(
                                user = state.userProfile!!,
                                wallet = state.wallet,
                                bannerEnabled = state.adConfig.bannerEnabled,
                                bannerAdUnitId = state.adConfig.bannerAdUnitId,
                                onRedeem = viewModel::redeemItem
                            )
                            MainTab.HISTORY -> HistoryScreen(
                                ledger = state.ledger,
                                redemptions = state.redemptions
                            )
                            MainTab.PROFILE -> ProfileScreen(
                                user = state.userProfile!!,
                                wallet = state.wallet,
                                themeMode = state.themeMode,
                                onThemeModeChange = viewModel::setThemeMode,
                                backendStatusLabel = state.backendStatusLabel,
                                remoteConfigSyncLabel = state.remoteConfigSyncLabel,
                                onRefreshBackend = { viewModel.syncBackendAndRemoteConfig(silent = false) },
                                onEditProfile = { viewModel.setShowEditProfileDialog(true) },
                                onToggleEmeraldTheme = viewModel::toggleEquipTheme,
                                onOpenAdConfig = { viewModel.setShowAdConfigScreen(true) },
                                onOpenFaq = viewModel::openFaq,
                                onReplayTour = viewModel::replayTour,
                                onOpenLegal = viewModel::openLegalDoc,
                                onSignOut = viewModel::signOut,
                                onDeleteAccount = viewModel::deleteAccount
                            )
                        }
                    }
                }
            }
        }

        state.pendingDisclosureSession?.let { pending ->
            PreAdDisclosureDialog(
                session = pending,
                onConfirmOptIn = viewModel::acceptDisclosureAndLaunchAd,
                onDismiss = viewModel::dismissDisclosure
            )
        }

        state.activeAdSession?.let { active ->
            AdSimulationDialog(
                session = active,
                onCompleted = viewModel::completeActiveAdSession,
                onSkip = viewModel::cancelActiveAdSession
            )
        }
    }
}
