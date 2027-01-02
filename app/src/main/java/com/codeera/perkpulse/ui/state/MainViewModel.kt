package com.codeera.perkpulse.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.codeera.perkpulse.BuildConfig
import com.codeera.perkpulse.PerkPulseApp
import com.codeera.perkpulse.data.ads.AdPreviewSession
import com.codeera.perkpulse.data.model.AdConfig
import com.codeera.perkpulse.data.model.AdProviderType
import com.codeera.perkpulse.data.model.AuthProviderType
import com.codeera.perkpulse.data.model.LedgerDirection
import com.codeera.perkpulse.data.model.LedgerEntry
import com.codeera.perkpulse.data.model.PersistedAppData
import com.codeera.perkpulse.data.model.ProviderConfig
import com.codeera.perkpulse.data.model.RedemptionRecord
import com.codeera.perkpulse.data.model.RedemptionStatus
import com.codeera.perkpulse.data.model.RewardCategory
import com.codeera.perkpulse.data.model.RewardItem
import com.codeera.perkpulse.data.model.ThemeMode
import com.codeera.perkpulse.data.model.UserProfile
import com.codeera.perkpulse.data.model.WalletState
import com.codeera.perkpulse.data.model.WalletType
import com.codeera.perkpulse.data.policy.PolicyDecision
import com.codeera.perkpulse.data.policy.PolicyEnforcer
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

enum class LegalDocType(val title: String) {
    PRIVACY("Privacy Policy"),
    TERMS("Terms of Service"),
    DISCLAIMER("Policy & Trademark Disclaimer")
}

data class MainUiState(
    val userProfile: UserProfile? = null,
    val wallet: WalletState = WalletState(),
    val ledger: List<LedgerEntry> = emptyList(),
    val redemptions: List<RedemptionRecord> = emptyList(),
    val adConfig: AdConfig = AdConfig(),
    val resolvedRewardedProvider: AdProviderType = AdProviderType.DEMO,
    val remoteConfigUrl: String = BuildConfig.REMOTE_AD_CONFIG_URL,
    val pendingDisclosureSession: AdPreviewSession? = null,
    val activeAdSession: AdPreviewSession? = null,
    val liveAdPendingSession: AdPreviewSession? = null,
    val cooldownRemainingSec: Int = 0,
    val isBusy: Boolean = false,
    val snackbarMessage: String? = null,
    val authError: String? = null,
    val profileError: String? = null,
    val activeLegalDoc: LegalDocType? = null,
    val showAdConfigScreen: Boolean = false,
    val showEditProfileDialog: Boolean = false,
    val showTour: Boolean = true,
    val tourCompleted: Boolean = false,
    val showFaq: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val backendStatusLabel: String = "Checking backend...",
    val backendSsvActive: Boolean = false,
    val remoteConfigSyncLabel: String = "Bundled default"
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as PerkPulseApp
    private val localStore = app.localStore
    private val authRepo = app.authRepository
    private val adConfigRepo = app.adConfigRepository
    private val adManager = app.adManager
    private val backendApi = app.backendApiClient
    val liveAdBridge = app.liveAdSdkBridge

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        val persisted = localStore.load()
        val defaultConfig = adConfigRepo.loadDefaultFromAssets()
        val activeConfig = persisted.customAdConfig ?: defaultConfig
        val remoteUrl = persisted.remoteConfigUrl.ifBlank { BuildConfig.REMOTE_AD_CONFIG_URL }
        _uiState.value = MainUiState(
            userProfile = persisted.userProfile,
            wallet = persisted.wallet,
            ledger = persisted.ledger,
            redemptions = persisted.redemptions,
            adConfig = activeConfig,
            resolvedRewardedProvider = adManager.resolveRewardedProvider(activeConfig),
            remoteConfigUrl = remoteUrl,
            themeMode = persisted.themeMode,
            tourCompleted = persisted.tourCompleted,
            showTour = !persisted.tourCompleted && persisted.userProfile == null
        )
        startCooldownTicker()
        syncBackendAndRemoteConfig(silent = true)
    }

    fun syncBackendAndRemoteConfig(silent: Boolean = false) {
        viewModelScope.launch {
            backendApi.checkHealth().fold(
                onSuccess = { health ->
                    _uiState.update {
                        it.copy(
                            backendStatusLabel = "Online (${health.region.ifBlank { "cloud" }} • ${health.mode})",
                            backendSsvActive = health.ssvConfigured
                        )
                    }
                },
                onFailure = {
                    _uiState.update {
                        it.copy(
                            backendStatusLabel = "Offline (local fallback active)",
                            backendSsvActive = false
                        )
                    }
                }
            )

            val url = _uiState.value.remoteConfigUrl
            if (url.startsWith("https://")) {
                adConfigRepo.fetchRemoteConfig(url).fold(
                    onSuccess = { fetched ->
                        _uiState.update {
                            it.copy(
                                adConfig = fetched,
                                resolvedRewardedProvider = adManager.resolveRewardedProvider(fetched),
                                remoteConfigSyncLabel = "Synced remote v${fetched.configVersion}",
                                snackbarMessage = if (!silent) {
                                    "Synced remote config v${fetched.configVersion} from backend."
                                } else {
                                    it.snackbarMessage
                                }
                            )
                        }
                        persistCurrentState()
                    },
                    onFailure = {
                        _uiState.update {
                            it.copy(
                                remoteConfigSyncLabel = "Cached/offline fallback",
                                snackbarMessage = if (!silent) {
                                    "Using cached config (remote unreachable)."
                                } else {
                                    it.snackbarMessage
                                }
                            )
                        }
                    }
                )
            }
        }
    }

    private fun startCooldownTicker() {
        viewModelScope.launch {
            while (true) {
                val state = _uiState.value
                val remaining = PolicyEnforcer.remainingCooldownSeconds(
                    wallet = state.wallet,
                    adConfig = state.adConfig,
                    nowMs = System.currentTimeMillis()
                )
                if (remaining != state.cooldownRemainingSec) {
                    _uiState.update { it.copy(cooldownRemainingSec = remaining) }
                }
                delay(1_000L)
            }
        }
    }

    private fun todayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun persistCurrentState() {
        val s = _uiState.value
        localStore.save(
            PersistedAppData(
                userProfile = s.userProfile,
                wallet = s.wallet,
                ledger = s.ledger,
                redemptions = s.redemptions,
                customAdConfig = s.adConfig,
                remoteConfigUrl = s.remoteConfigUrl,
                themeMode = s.themeMode,
                tourCompleted = s.tourCompleted
            )
        )
    }

    fun setThemeMode(mode: ThemeMode) {
        _uiState.update { it.copy(themeMode = mode) }
        persistCurrentState()
    }

    fun toggleQuickDarkMode() {
        val next = if (_uiState.value.themeMode == ThemeMode.DARK) ThemeMode.LIGHT else ThemeMode.DARK
        setThemeMode(next)
    }

    fun completeTour() {
        _uiState.update { it.copy(showTour = false, tourCompleted = true) }
        persistCurrentState()
    }

    fun replayTour() {
        _uiState.update { it.copy(showTour = true, showFaq = false, activeLegalDoc = null) }
    }

    fun openFaq() {
        _uiState.update { it.copy(showFaq = true, activeLegalDoc = null, showAdConfigScreen = false) }
    }

    fun closeFaq() {
        _uiState.update { it.copy(showFaq = false) }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun clearAuthError() {
        _uiState.update { it.copy(authError = null) }
    }

    fun clearProfileError() {
        _uiState.update { it.copy(profileError = null) }
    }

    fun signInWithGoogleActivity(activity: android.app.Activity) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, authError = null) }
            val result = authRepo.signInWithGoogleActivity(activity)
            result.fold(
                onSuccess = { profile ->
                    _uiState.update {
                        it.copy(
                            userProfile = profile,
                            isBusy = false,
                            snackbarMessage = if (authRepo.isLiveFirebase) {
                                "Signed in with Google."
                            } else {
                                "Signed in with Google (Demo Mode)."
                            }
                        )
                    }
                    persistCurrentState()
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isBusy = false,
                            authError = error.message ?: "Google Sign-In failed."
                        )
                    }
                }
            )
        }
    }

    fun signInWithProvider(
        provider: AuthProviderType,
        emailInput: String? = null,
        passwordInput: String? = null,
        isSignUp: Boolean = false
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, authError = null) }
            val result = authRepo.signInWithProvider(provider, emailInput, passwordInput, isSignUp)
            result.fold(
                onSuccess = { profile ->
                    _uiState.update {
                        it.copy(
                            userProfile = profile,
                            isBusy = false,
                            snackbarMessage = if (authRepo.isLiveFirebase) {
                                "Signed in with ${provider.displayName}."
                            } else {
                                "Signed in with ${provider.displayName} (Demo Mode)."
                            }
                        )
                    }
                    persistCurrentState()
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isBusy = false,
                            authError = error.message ?: "Sign-in failed."
                        )
                    }
                }
            )
        }
    }

    fun completeOrUpdateProfile(
        displayName: String,
        username: String,
        avatarEmoji: String,
        avatarColorHex: Long,
        regionCode: String,
        acceptedTerms: Boolean,
        confirmedMinAge: Boolean
    ) {
        val current = _uiState.value.userProfile ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, profileError = null) }
            val result = authRepo.completeOrUpdateProfile(
                existing = current,
                displayName = displayName,
                username = username,
                avatarEmoji = avatarEmoji,
                avatarColorHex = avatarColorHex,
                regionCode = regionCode,
                acceptedTerms = acceptedTerms,
                confirmedMinAge = confirmedMinAge
            )
            result.fold(
                onSuccess = { updated ->
                    _uiState.update {
                        it.copy(
                            userProfile = updated,
                            isBusy = false,
                            showEditProfileDialog = false,
                            snackbarMessage = if (current.profileCompleted) {
                                "Profile updated."
                            } else {
                                "Welcome, ${updated.displayName}! Your profile is ready."
                            }
                        )
                    }
                    persistCurrentState()
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isBusy = false,
                            profileError = err.message ?: "Could not save profile."
                        )
                    }
                }
            )
        }
    }

    fun signOut() {
        viewModelScope.launch {
            authRepo.signOut()
            _uiState.update {
                it.copy(
                    userProfile = null,
                    showAdConfigScreen = false,
                    activeLegalDoc = null,
                    showEditProfileDialog = false,
                    snackbarMessage = "Signed out safely."
                )
            }
            persistCurrentState()
        }
    }

    fun deleteAccount() {
        val uid = _uiState.value.userProfile?.userId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            authRepo.deleteAccount(uid)
            localStore.deleteAllUserData()
            val refreshed = localStore.load()
            val defaultConfig = adConfigRepo.loadDefaultFromAssets()
            _uiState.value = MainUiState(
                userProfile = null,
                wallet = WalletState(),
                ledger = emptyList(),
                redemptions = emptyList(),
                adConfig = refreshed.customAdConfig ?: defaultConfig,
                resolvedRewardedProvider = adManager.resolveRewardedProvider(
                    refreshed.customAdConfig ?: defaultConfig
                ),
                remoteConfigUrl = refreshed.remoteConfigUrl,
                snackbarMessage = "Your account and all local data have been permanently deleted."
            )
        }
    }

    /**
     * Step 1 of rewarded-ad flow: enforce daily cap/cooldown and show mandatory
     * pre-ad opt-in disclosure dialog (AdMob & Unity Ads policy compliance).
     */
    fun requestRewardedAdDisclosure() {
        val state = _uiState.value
        val decision = PolicyEnforcer.checkCanWatchRewardedAd(
            wallet = state.wallet,
            adConfig = state.adConfig,
            todayKey = todayKey(),
            nowMs = System.currentTimeMillis()
        )
        when (decision) {
            is PolicyDecision.Denied -> {
                _uiState.update { it.copy(snackbarMessage = decision.reason) }
            }
            PolicyDecision.Allowed -> {
                val session = adManager.prepareRewardedSession(state.adConfig)
                _uiState.update { it.copy(pendingDisclosureSession = session) }
            }
        }
    }

    fun requestOfferwallDisclosure() {
        val session = adManager.prepareOfferwallSession(_uiState.value.adConfig)
        _uiState.update { it.copy(pendingDisclosureSession = session) }
    }

    fun dismissDisclosure() {
        _uiState.update { it.copy(pendingDisclosureSession = null) }
    }

    /**
     * Step 2: User affirmatively opted in — launch live AdMob/Unity SDK if wired,
     * otherwise launch safe simulation preview.
     */
    fun acceptDisclosureAndLaunchAd() {
        val session = _uiState.value.pendingDisclosureSession ?: return
        if (session.isLiveSdkWired &&
            (session.provider == AdProviderType.ADMOB || session.provider == AdProviderType.UNITY_ADS)
        ) {
            _uiState.update {
                it.copy(
                    pendingDisclosureSession = null,
                    liveAdPendingSession = session
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    pendingDisclosureSession = null,
                    activeAdSession = session
                )
            }
        }
    }

    fun consumeLiveAdPendingSession() {
        _uiState.update { it.copy(liveAdPendingSession = null) }
    }

    fun fallbackLiveAdToSimulation(session: AdPreviewSession, note: String) {
        _uiState.update {
            it.copy(
                liveAdPendingSession = null,
                activeAdSession = session,
                snackbarMessage = note
            )
        }
    }

    fun completeExternalAdSession(session: AdPreviewSession) {
        _uiState.update { it.copy(activeAdSession = session, liveAdPendingSession = null) }
        completeActiveAdSession()
    }

    fun cancelActiveAdSession() {
        _uiState.update {
            it.copy(
                activeAdSession = null,
                liveAdPendingSession = null,
                snackbarMessage = "Ad skipped — no reward credited."
            )
        }
    }

    /**
     * Step 3: Ad/task completed — enforce PolicyEnforcer BEFORE crediting any wallet!
     */
    fun completeActiveAdSession() {
        val session = _uiState.value.activeAdSession ?: return
        val state = _uiState.value
        val decision = PolicyEnforcer.checkAdCreditAllowed(
            provider = session.provider,
            targetWallet = session.rewardWallet,
            adConfig = state.adConfig
        )

        if (decision is PolicyDecision.Denied) {
            _uiState.update {
                it.copy(
                    activeAdSession = null,
                    snackbarMessage = "Blocked by PolicyEnforcer: ${decision.reason}"
                )
            }
            return
        }

        val now = System.currentTimeMillis()
        val today = todayKey()
        val currentWallet = state.wallet
        val updatedWallet = if (session.rewardWallet == WalletType.APP_COINS) {
            val watchedToday = if (currentWallet.lastAdDateKey == today) {
                currentWallet.adsWatchedToday + 1
            } else {
                1
            }
            val nextStreak = if (currentWallet.lastAdDateKey == today) {
                currentWallet.streakDays.coerceAtLeast(1)
            } else {
                currentWallet.streakDays + 1
            }
            currentWallet.copy(
                appCoins = currentWallet.appCoins + session.rewardAmount,
                adsWatchedToday = watchedToday,
                lastAdDateKey = today,
                lastAdTimestampMs = now,
                streakDays = nextStreak
            )
        } else {
            currentWallet.copy(
                voucherPoints = currentWallet.voucherPoints + session.rewardAmount
            )
        }

        val walletLabel = if (session.rewardWallet == WalletType.APP_COINS) {
            "App Coins"
        } else {
            "Voucher Points (Demo SSV)"
        }
        val entry = LedgerEntry(
            id = "ldg_${UUID.randomUUID().toString().take(8)}",
            walletType = session.rewardWallet,
            direction = LedgerDirection.EARN,
            amount = session.rewardAmount,
            title = if (session.rewardWallet == WalletType.APP_COINS) {
                "Watched Optional Rewarded Ad"
            } else {
                "Completed Offerwall Task (Demo)"
            },
            detail = "${session.provider.displayName} • ${session.placementId}",
            providerName = session.provider.displayName,
            status = if (session.rewardWallet == WalletType.APP_COINS) "Credited" else "Demo SSV Verified",
            timestampMs = now
        )

        _uiState.update {
            it.copy(
                activeAdSession = null,
                wallet = updatedWallet,
                ledger = listOf(entry) + it.ledger,
                cooldownRemainingSec = if (session.rewardWallet == WalletType.APP_COINS) {
                    it.adConfig.cooldownSeconds
                } else {
                    it.cooldownRemainingSec
                },
                snackbarMessage = "+${session.rewardAmount} $walletLabel earned!"
            )
        }
        persistCurrentState()
    }

    fun redeemItem(item: RewardItem) {
        val state = _uiState.value
        val decision = PolicyEnforcer.checkCanRedeem(state.userProfile, state.wallet, item)
        if (decision is PolicyDecision.Denied) {
            _uiState.update { it.copy(snackbarMessage = decision.reason) }
            return
        }

        val user = state.userProfile ?: return
        val now = System.currentTimeMillis()
        val updatedWallet = when (item.category) {
            RewardCategory.IN_APP_PERK -> state.wallet.copy(
                appCoins = state.wallet.appCoins - item.cost,
                unlockedPerkIds = state.wallet.unlockedPerkIds + item.id,
                equippedThemeId = if (item.id == "perk_theme_emerald") {
                    "emerald"
                } else {
                    state.wallet.equippedThemeId
                },
                equippedFrameId = if (item.id == "perk_frame_gold") {
                    "gold"
                } else {
                    state.wallet.equippedFrameId
                }
            )
            RewardCategory.GOOGLE_PLAY_VOUCHER -> state.wallet.copy(
                voucherPoints = state.wallet.voucherPoints - item.cost
            )
        }

        val status = if (item.category == RewardCategory.IN_APP_PERK) {
            RedemptionStatus.DELIVERED_IN_APP
        } else {
            RedemptionStatus.PENDING_VERIFICATION
        }

        val redemption = RedemptionRecord(
            id = "rdm_${UUID.randomUUID().toString().take(8).uppercase()}",
            rewardId = item.id,
            rewardTitle = item.title,
            category = item.category,
            cost = item.cost,
            walletType = item.walletType,
            status = status,
            deliveryEmail = user.email,
            regionCode = item.regionCode ?: user.regionCode,
            maskedCodeNote = if (item.category == RewardCategory.IN_APP_PERK) {
                "Activated on your Rewardix profile"
            } else {
                "Queued for backend SSV check. Real gift-card codes are emailed only after server verification."
            },
            createdAtMs = now
        )

        val entry = LedgerEntry(
            id = "ldg_${UUID.randomUUID().toString().take(8)}",
            walletType = item.walletType,
            direction = LedgerDirection.SPEND,
            amount = item.cost,
            title = "Redeemed: ${item.title}",
            detail = "Ref ${redemption.id}",
            providerName = "Rewardix Catalog",
            status = status.label,
            timestampMs = now
        )

        _uiState.update {
            it.copy(
                wallet = updatedWallet,
                redemptions = listOf(redemption) + it.redemptions,
                ledger = listOf(entry) + it.ledger,
                snackbarMessage = if (item.category == RewardCategory.IN_APP_PERK) {
                    "Unlocked ${item.title}!"
                } else {
                    "Request ${redemption.id} queued for server verification."
                }
            )
        }
        persistCurrentState()
    }

    fun toggleEquipTheme(useEmerald: Boolean) {
        if (useEmerald && !_uiState.value.wallet.unlockedPerkIds.contains("perk_theme_emerald")) return
        _uiState.update {
            it.copy(wallet = it.wallet.copy(equippedThemeId = if (useEmerald) "emerald" else "default_indigo"))
        }
        persistCurrentState()
    }

    fun openLegalDoc(type: LegalDocType) {
        _uiState.update { it.copy(activeLegalDoc = type) }
    }

    fun closeLegalDoc() {
        _uiState.update { it.copy(activeLegalDoc = null) }
    }

    fun setShowAdConfigScreen(show: Boolean) {
        _uiState.update { it.copy(showAdConfigScreen = show) }
    }

    fun setShowEditProfileDialog(show: Boolean) {
        _uiState.update { it.copy(showEditProfileDialog = show, profileError = null) }
    }

    fun updateAdConfig(
        activeProvider: AdProviderType,
        testMode: Boolean,
        bannerEnabled: Boolean,
        bannerAdUnitId: String,
        dailyCap: Int,
        cooldownSec: Int,
        coinsPerAd: Int,
        providerOverrides: Map<String, ProviderConfig>,
        remoteUrl: String
    ) {
        val sanitized = _uiState.value.adConfig.copy(
            activeRewardedProvider = if (activeProvider == AdProviderType.OFFERWALL) {
                AdProviderType.DEMO
            } else {
                activeProvider
            },
            testMode = testMode,
            bannerEnabled = bannerEnabled,
            bannerAdUnitId = bannerAdUnitId.trim(),
            dailyRewardedAdCap = dailyCap.coerceIn(1, 50),
            cooldownSeconds = cooldownSec.coerceIn(5, 600),
            coinsPerRewardedAd = coinsPerAd.coerceIn(1, 500),
            providers = providerOverrides
        )
        _uiState.update {
            it.copy(
                adConfig = sanitized,
                resolvedRewardedProvider = adManager.resolveRewardedProvider(sanitized),
                remoteConfigUrl = remoteUrl.trim(),
                snackbarMessage = "Ad config saved. Active source: ${adManager.resolveRewardedProvider(sanitized).displayName}."
            )
        }
        persistCurrentState()
    }

    fun fetchRemoteAdConfig(url: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            val result = adConfigRepo.fetchRemoteConfig(url)
            result.fold(
                onSuccess = { fetched ->
                    _uiState.update {
                        it.copy(
                            isBusy = false,
                            adConfig = fetched,
                            remoteConfigUrl = url.trim(),
                            resolvedRewardedProvider = adManager.resolveRewardedProvider(fetched),
                            snackbarMessage = "Fetched remote ad config v${fetched.configVersion}!"
                        )
                    }
                    persistCurrentState()
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isBusy = false,
                            snackbarMessage = "Remote fetch failed: ${err.message}"
                        )
                    }
                }
            )
        }
    }

    fun resetAdConfigToDefault() {
        val defaultCfg = adConfigRepo.loadDefaultFromAssets()
        _uiState.update {
            it.copy(
                adConfig = defaultCfg,
                resolvedRewardedProvider = adManager.resolveRewardedProvider(defaultCfg),
                remoteConfigUrl = BuildConfig.REMOTE_AD_CONFIG_URL,
                snackbarMessage = "Reset ad config to bundled ad_config.json."
            )
        }
        persistCurrentState()
    }
}
