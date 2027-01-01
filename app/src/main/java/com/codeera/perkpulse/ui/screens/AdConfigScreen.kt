package com.codeera.perkpulse.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.codeera.perkpulse.data.model.AdConfig
import com.codeera.perkpulse.data.model.AdProviderType
import com.codeera.perkpulse.data.model.ProviderConfig
import com.codeera.perkpulse.ui.theme.PpAccentAmber
import com.codeera.perkpulse.ui.theme.PpBackground
import com.codeera.perkpulse.ui.theme.PpOutline
import com.codeera.perkpulse.ui.theme.PpSurface
import com.codeera.perkpulse.ui.theme.PpSurfaceVariant
import com.codeera.perkpulse.ui.theme.PpTextSecondary

/**
 * Developer/Admin screen (enabled only in debug/dev builds) allowing the owner to switch
 * between AdMob, Unity Ads, AppLovin MAX, and Demo mode, configure placement IDs, frequency caps,
 * or fetch a hosted HTTPS `ad_config.json` without rebuilding the APK.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdConfigScreen(
    currentConfig: AdConfig,
    remoteConfigUrl: String,
    isBusy: Boolean,
    onBack: () -> Unit,
    onSave: (
        activeProvider: AdProviderType,
        testMode: Boolean,
        dailyCap: Int,
        cooldownSec: Int,
        coinsPerAd: Int,
        providerOverrides: Map<String, ProviderConfig>,
        remoteUrl: String
    ) -> Unit,
    onFetchRemote: (String) -> Unit,
    onResetDefault: () -> Unit
) {
    var activeProvider by remember(currentConfig) { mutableStateOf(currentConfig.activeRewardedProvider) }
    var testMode by remember(currentConfig) { mutableStateOf(currentConfig.testMode) }
    var dailyCap by remember(currentConfig) { mutableStateOf(currentConfig.dailyRewardedAdCap.toString()) }
    var cooldownSec by remember(currentConfig) { mutableStateOf(currentConfig.cooldownSeconds.toString()) }
    var coinsPerAd by remember(currentConfig) { mutableStateOf(currentConfig.coinsPerRewardedAd.toString()) }
    var urlInput by remember(remoteConfigUrl) { mutableStateOf(remoteConfigUrl) }

    val admobCfg = currentConfig.providers[AdProviderType.ADMOB.name] ?: ProviderConfig()
    val unityCfg = currentConfig.providers[AdProviderType.UNITY_ADS.name] ?: ProviderConfig()
    val maxCfg = currentConfig.providers[AdProviderType.APPLOVIN_MAX.name] ?: ProviderConfig()
    val offerwallCfg = currentConfig.providers[AdProviderType.OFFERWALL.name] ?: ProviderConfig()

    var admobAppId by remember(currentConfig) { mutableStateOf(admobCfg.appId) }
    var admobPlacement by remember(currentConfig) { mutableStateOf(admobCfg.rewardedPlacementId) }
    var unityAppId by remember(currentConfig) { mutableStateOf(unityCfg.appId) }
    var unityPlacement by remember(currentConfig) { mutableStateOf(unityCfg.rewardedPlacementId) }
    var maxAppId by remember(currentConfig) { mutableStateOf(maxCfg.appId) }
    var maxPlacement by remember(currentConfig) { mutableStateOf(maxCfg.rewardedPlacementId) }
    var offerwallEndpoint by remember(currentConfig) { mutableStateOf(offerwallCfg.apiEndpoint) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PpBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = "Ad Source & Remote Config",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        Surface(
            color = PpSurfaceVariant.copy(alpha = 0.7f),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Owner/Dev panel (hidden automatically in release builds). Switch ad networks, test mode, and unit IDs safely. PolicyEnforcer always blocks AdMob/Unity ads from crediting Voucher Points.",
                style = MaterialTheme.typography.bodySmall,
                color = PpAccentAmber,
                modifier = Modifier.padding(12.dp)
            )
        }

        Text("Primary Rewarded Ad Source (App Coins only)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                AdProviderType.DEMO,
                AdProviderType.ADMOB,
                AdProviderType.UNITY_ADS,
                AdProviderType.APPLOVIN_MAX
            ).forEach { provider ->
                FilterChip(
                    selected = activeProvider == provider,
                    onClick = { activeProvider = provider },
                    label = { Text(provider.displayName) }
                )
            }
        }
        Text(
            text = activeProvider.policySummary,
            style = MaterialTheme.typography.bodySmall,
            color = PpTextSecondary
        )

        Surface(
            color = PpSurface,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, PpOutline, RoundedCornerShape(14.dp))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Test Mode", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text("Keep ON while developing to prevent invalid-traffic bans.", style = MaterialTheme.typography.bodySmall, color = PpTextSecondary)
                }
                Switch(checked = testMode, onCheckedChange = { testMode = it })
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = dailyCap,
                onValueChange = { dailyCap = it.filter(Char::isDigit) },
                label = { Text("Daily Cap") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = cooldownSec,
                onValueChange = { cooldownSec = it.filter(Char::isDigit) },
                label = { Text("Cooldown (s)") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = coinsPerAd,
                onValueChange = { coinsPerAd = it.filter(Char::isDigit) },
                label = { Text("Coins/Ad") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        Text("Provider Keys & Placement IDs", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        OutlinedTextField(
            value = admobAppId,
            onValueChange = { admobAppId = it },
            label = { Text("AdMob App ID") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = admobPlacement,
            onValueChange = { admobPlacement = it },
            label = { Text("AdMob Rewarded Unit ID") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = unityAppId,
            onValueChange = { unityAppId = it },
            label = { Text("Unity Game ID") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = unityPlacement,
            onValueChange = { unityPlacement = it },
            label = { Text("Unity Rewarded Placement") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = maxAppId,
            onValueChange = { maxAppId = it },
            label = { Text("AppLovin MAX SDK Key") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = maxPlacement,
            onValueChange = { maxPlacement = it },
            label = { Text("AppLovin MAX Rewarded Unit ID") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = offerwallEndpoint,
            onValueChange = { offerwallEndpoint = it },
            label = { Text("Offerwall SSV Postback Endpoint (HTTPS)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Text("Remote JSON Config URL (Optional)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        OutlinedTextField(
            value = urlInput,
            onValueChange = { urlInput = it },
            label = { Text("https://yourdomain.com/ad_config.json") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedButton(
            onClick = { onFetchRemote(urlInput) },
            enabled = !isBusy && urlInput.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Fetch Remote Config JSON")
        }

        Button(
            onClick = {
                val updatedProviders = currentConfig.providers.toMutableMap().apply {
                    put(
                        AdProviderType.ADMOB.name,
                        admobCfg.copy(appId = admobAppId.trim(), rewardedPlacementId = admobPlacement.trim(), allowsVoucherPoints = false)
                    )
                    put(
                        AdProviderType.UNITY_ADS.name,
                        unityCfg.copy(appId = unityAppId.trim(), rewardedPlacementId = unityPlacement.trim(), allowsVoucherPoints = false)
                    )
                    put(
                        AdProviderType.APPLOVIN_MAX.name,
                        maxCfg.copy(
                            enabled = maxAppId.isNotBlank() && !maxAppId.startsWith("YOUR_"),
                            appId = maxAppId.trim(),
                            rewardedPlacementId = maxPlacement.trim(),
                            allowsVoucherPoints = false
                        )
                    )
                    put(
                        AdProviderType.OFFERWALL.name,
                        offerwallCfg.copy(apiEndpoint = offerwallEndpoint.trim(), allowsVoucherPoints = true)
                    )
                }
                onSave(
                    activeProvider,
                    testMode,
                    dailyCap.toIntOrNull() ?: 15,
                    cooldownSec.toIntOrNull() ?: 30,
                    coinsPerAd.toIntOrNull() ?: 25,
                    updatedProviders,
                    urlInput
                )
            },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text("Save Ad Configuration", fontWeight = FontWeight.Bold)
        }

        OutlinedButton(
            onClick = onResetDefault,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Reset to Bundled ad_config.json")
        }
        Spacer(Modifier.height(12.dp))
    }
}
