plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

val hasGoogleServicesJson = file("google-services.json").exists()
if (hasGoogleServicesJson) {
    apply(plugin = "com.google.gms.google-services")
}

android {
    namespace = "com.codeera.perkpulse"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.codeera.perkpulse"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }

        // Automatically activates live Firebase Auth when app/google-services.json is present.
        buildConfigField("boolean", "FIREBASE_ENABLED", hasGoogleServicesJson.toString())

        // Live HTTPS backend & policy pages hosted on Google Cloud Run (Starter Tier).
        buildConfigField("String", "BACKEND_API_URL", "\"https://perkpulse-backend-307234191558.asia-southeast1.run.app\"")
        buildConfigField("String", "PRIVACY_POLICY_URL", "\"https://perkpulse-backend-307234191558.asia-southeast1.run.app/privacy\"")
        buildConfigField("String", "DELETE_ACCOUNT_URL", "\"https://perkpulse-backend-307234191558.asia-southeast1.run.app/delete-account\"")
        buildConfigField("String", "TERMS_URL", "\"https://perkpulse-backend-307234191558.asia-southeast1.run.app/terms\"")
        // Live remote JSON endpoint to dynamically switch ad networks/unit IDs without app updates.
        buildConfigField("String", "REMOTE_AD_CONFIG_URL", "\"https://perkpulse-backend-307234191558.asia-southeast1.run.app/ad_config.json\"")
        // Keep false in production builds to hide the local Developer Ad Config panel from end users.
        buildConfigField("boolean", "ALLOW_LOCAL_AD_CONFIG_UI", "true")
    }

    // Use a fixed debug keystore in CI (via env vars from GitHub Secrets) so SHA-1 stays constant.
    val debugKeystorePath = System.getenv("DEBUG_KEYSTORE_PATH")
    if (!debugKeystorePath.isNullOrBlank() && file(debugKeystorePath).exists()) {
        signingConfigs {
            getByName("debug") {
                storeFile = file(debugKeystorePath)
                storePassword = System.getenv("DEBUG_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("DEBUG_KEY_ALIAS")
                keyPassword = System.getenv("DEBUG_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            buildConfigField("boolean", "ALLOW_LOCAL_AD_CONFIG_UI", "false")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            isMinifyEnabled = false
            applicationIdSuffix = ".debug"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.coroutines.play.services)
    implementation(libs.kotlinx.serialization.json)

    // Live Firebase Auth + Google Credential Manager (auto-activates when google-services.json exists)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services.auth)
    implementation(libs.google.identity.googleid)

    // Live Ad SDKs wired with official test IDs by default (App Coins ONLY — never gift cards!)
    implementation(libs.google.play.services.ads)
    implementation(libs.google.ump)
    implementation(libs.unity.ads)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}
