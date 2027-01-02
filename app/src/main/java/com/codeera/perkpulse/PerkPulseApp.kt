package com.codeera.perkpulse

import android.app.Application
import com.codeera.perkpulse.data.ads.AdConfigRepository
import com.codeera.perkpulse.data.ads.AdManager
import com.codeera.perkpulse.data.ads.LiveAdSdkBridge
import com.codeera.perkpulse.data.auth.AuthRepository
import com.codeera.perkpulse.data.auth.DemoAuthRepository
import com.codeera.perkpulse.data.auth.FirebaseAuthRepository
import com.codeera.perkpulse.data.network.BackendApiClient
import com.codeera.perkpulse.data.storage.LocalStore

class PerkPulseApp : Application() {
    lateinit var localStore: LocalStore
        private set
    lateinit var authRepository: AuthRepository
        private set
    lateinit var adConfigRepository: AdConfigRepository
        private set
    lateinit var adManager: AdManager
        private set
    lateinit var backendApiClient: BackendApiClient
        private set
    lateinit var liveAdSdkBridge: LiveAdSdkBridge
        private set

    override fun onCreate() {
        super.onCreate()
        localStore = LocalStore(this)
        adConfigRepository = AdConfigRepository(this)
        adManager = AdManager()
        backendApiClient = BackendApiClient()
        liveAdSdkBridge = LiveAdSdkBridge(this)
        authRepository = if (BuildConfig.FIREBASE_ENABLED) {
            FirebaseAuthRepository(this, backendApiClient)
        } else {
            DemoAuthRepository()
        }
    }
}
