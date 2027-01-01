# Production Setup Guide

PerkPulse ships ready to compile and run in **safe Demo Mode**. Follow these steps to wire live social login, real ad SDKs, and Play Store publishing.

## 1. Firebase Authentication (Google, Facebook, X/Twitter, Email)

1. Create a project in the [Firebase Console](https://console.firebase.google.com/).
2. Register Android app package ID **`com.codeera.perkpulse`** (and `.debug` for debug builds).
3. Add your **SHA-1** and **SHA-256** signing fingerprints (required for Google Sign-In!).
4. Download `google-services.json` and place it at `app/google-services.json` (already in `.gitignore` — **never commit it!**).
5. Enable sign-in providers in Firebase Auth:
   - **Email/Password**
   - **Google** (uses Android Credential Manager)
   - **Facebook** (register app in Meta for Developers, add App ID + Client Token to `strings.xml`)
   - **Twitter / X** (register OAuth 2.0 / 1.0a app in X Developer Portal, configure Firebase callback URL)
6. Uncomment Firebase & Credential Manager dependencies in `app/build.gradle.kts` and implement `FirebaseAuthRepository` conforming to `AuthRepository`.

## 2. Enable Real Ad SDKs (App Coins Wallet ONLY)

1. **Google AdMob**:
   - Create an AdMob account, link your published Play Store app, and deploy `app-ads.txt` on your developer website.
   - Uncomment `play-services-ads` and `user-messaging-platform` in `app/build.gradle.kts`.
   - Uncomment the `<meta-data android:name="com.google.android.gms.ads.APPLICATION_ID" .../>` block in `AndroidManifest.xml` (use test App ID during dev!).
   - Wire `RewardedAd.load()` / `show()` inside `AdMobRewardedAdapter`.
2. **Unity Ads**:
   - Create a project in Unity Dashboard (Grow / Monetization) and enable Android.
   - Uncomment `com.unity3d.ads:unity-ads` in `app/build.gradle.kts`.
   - Wire `UnityAds.initialize()` / `load()` / `show()` inside `UnityAdsRewardedAdapter`.
3. **Offerwall Partner (Voucher Points Wallet)**:
   - Register with a policy-compliant offerwall provider and point its **SSV Postback URL** to your backend (see [`BACKEND_SSV.md`](BACKEND_SSV.md)).

## 3. Host Legal & Account Deletion URLs

1. Host [`DELETE_ACCOUNT_PAGE.html`](DELETE_ACCOUNT_PAGE.html), Privacy Policy, and Terms of Service on HTTPS (GitHub Pages works great!).
2. Update `PRIVACY_POLICY_URL`, `DELETE_ACCOUNT_URL`, and `TERMS_URL` in `app/build.gradle.kts`.
3. Submit the `DELETE_ACCOUNT_URL` in **Google Play Console → App content → Data safety → Delete account**.

## 4. Release Signing (Never Commit Keystores!)

Generate an upload keystore locally:
```bash
keytool -genkey -v -keystore perkpulse-upload.jks -keyalg RSA -keysize 2048 -validity 10000 -alias upload
```
Build an Android App Bundle (`.aab`) for Play Console:
```bash
./gradlew bundleRelease
```
Note: `release` automatically sets `ALLOW_LOCAL_AD_CONFIG_UI = false` so end users cannot see the developer ad-config screen!
