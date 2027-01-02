package com.codeera.perkpulse

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.codeera.perkpulse.ui.PerkPulseRoot
import com.codeera.perkpulse.ui.state.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Warm up AdMob + UMP consent flow so rewarded & banner ads load promptly.
        (application as PerkPulseApp).liveAdSdkBridge.ensureAdMobReady(this) {}
        setContent {
            val vm: MainViewModel = viewModel()
            PerkPulseRoot(viewModel = vm)
        }
    }
}
