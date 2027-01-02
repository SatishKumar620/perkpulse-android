plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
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
    implementation(libs.kotlinx.serialization.json)

    // -------------------------------------------------------------------------
    // OPTIONAL REAL SDK DEPENDENCIES (See docs/SETUP.md for full instructions)
    // Uncomment once you register your app IDs & add google-services.json:
    //
    //   Firebase Auth (Google, Facebook, X/Twitter, Email):
    //   implementation(platform("com.google.firebase:firebase-bom:33.5.1"))
    //   implementation("com.google.firebase:firebase-auth")
    //   implementation("androidx.credentials:credentials:1.3.0")
    //   implementation("androidx.credentials:credentials-play-services-auth:1.3.0")
    //   implementation("com.google.android.libraries.identity.googleid:googleid:1.1.1")
    //   implementation("com.facebook.android:facebook-login:17.0.2")
    //
    //   Google AdMob (In-App Coins ONLY — never gift cards!):
    //   implementation("com.google.android.gms:play-services-ads:23.5.0")
    //   implementation("com.google.android.ump:user-messaging-platform:3.1.0")
    //
    //   Unity Ads (In-App Coins ONLY — unless written approval for real-world rewards):
    //   implementation("com.unity3d.ads:unity-ads:4.12.5")
    //
    //   AppLovin MAX / Offerwall SDKs:
    //   Add per partner docs in docs/AD_NETWORKS_NEW_APPS.md
    // -------------------------------------------------------------------------

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}
