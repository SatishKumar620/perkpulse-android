# Rewardix — Google Play Store Publishing Guide

Everything in the app and backend is prepared for Google Play submission targeting **API 36 (Android 16)** with developer/support contact **`satishverma62044@gmail.com`**.

## 1. Ready-to-Use App & Backend URLs

| Field | Value |
| :--- | :--- |
| **App Name** | `Rewardix` |
| **Package ID** | `com.codeera.perkpulse` |
| **Version** | `1.0.0` (`versionCode = 1`) |
| **Target / Compile SDK** | `36` (Android 16) — meets Play Store 2026 requirement |
| **Min SDK** | `24` (Android 7.0) |
| **Developer / Support Email** | `satishverma62044@gmail.com` |
| **Developer Website / Portal** | `https://perkpulse-backend-307234191558.asia-southeast1.run.app` |
| **Privacy Policy URL** | `https://perkpulse-backend-307234191558.asia-southeast1.run.app/privacy` |
| **Terms of Service URL** | `https://perkpulse-backend-307234191558.asia-southeast1.run.app/terms` |
| **Delete Account URL** | `https://perkpulse-backend-307234191558.asia-southeast1.run.app/delete-account` |
| **app-ads.txt URL** | `https://perkpulse-backend-307234191558.asia-southeast1.run.app/app-ads.txt` |
| **Remote Ad Config URL** | `https://perkpulse-backend-307234191558.asia-southeast1.run.app/ad_config.json` |

---

## 2. Store Listing Copy (Trademark-Safe)

> Do **not** mention "Free Fire", "Garena", or "Free Diamonds" in the Play Store title, short description, icon, or screenshots.

- **Title (≤ 30 chars):** `Rewardix: Earn & Play Perks`
- **Short description (≤ 80 chars):** `Earn in-app perks and verified reward points with transparent dual wallets.`
- **Full description:**
  > Rewardix is a clean, transparent rewards companion built around two clearly separated wallets:
  >
  > • **App Coins** — Earned from optional rewarded video ads and redeemed solely for in-app Rewardix perks such as themes, avatar frames, and badges.
  > • **Voucher Points** — Earned exclusively from authorized, server-side verified (SSV) offerwall tasks and eligible for region-locked digital Google Play recharge codes where available.
  >
  > Key highlights:
  > - Fast sign-in with email or social providers and easy profile setup.
  > - Light mode by default with comfortable Dark mode for night use.
  > - Interactive 4-step starting tour and expandable Help & FAQ.
  > - Clear pre-ad opt-in disclosures, daily caps, and anti-fraud protections.
  > - Full account & data deletion right inside the app and on the web.
  >
  > Disclaimer: Rewardix is an independent app and is not affiliated with, endorsed by, or sponsored by Google LLC, Google Play, Meta, X Corp., or any third-party game publisher. Digital recharge codes are region-locked to the issuing country.

---

## 3. Generate Your Private Release Keystore & Signed `.aab`

Run this **locally on your computer** (never commit `.jks` or `keystore.properties` to GitHub!):

```bash
keytool -genkeypair -v \
  -keystore rewardix-upload.jks \
  -alias rewardix_upload \
  -keyalg RSA -keysize 2048 -validity 10000
```

Create `keystore.properties` in the repo root (already gitignored):

```properties
storeFile=rewardix-upload.jks
storePassword=YOUR_STORE_PASSWORD
keyAlias=rewardix_upload
keyPassword=YOUR_KEY_PASSWORD
```

Ensure your real `app/google-services.json` is in place, then build the signed Play Store bundle:

```bash
./gradlew bundleRelease
```

Upload output: `app/build/outputs/bundle/release/app-release.aab`

*(Note: `release` automatically sets `ALLOW_LOCAL_AD_CONFIG_UI = false`, enables R8 minification & resource shrinking, and keeps `targetSdk = 36`.)*

---

## 4. Play Console Form Answers

- **Ads:** `Yes, my app contains ads`
- **App Access:** Provide a test email/password account if login is required for reviewers (you can create a dedicated reviewer account in Firebase Auth).
- **Content Rating / Target Audience:** `13+` (Not designed for children under 13).
- **Data Safety:**
  - Data encrypted in transit? **Yes** (HTTPS only, `usesCleartextTraffic="false"`).
  - Can users request data deletion? **Yes** — paste `https://perkpulse-backend-307234191558.asia-southeast1.run.app/delete-account`.
  - Data types collected:
    - Personal info: Name, Email address, User IDs (account management, fraud prevention).
    - App activity / other: In-app wallet & redemption history (app functionality, fraud prevention).
    - Device or other IDs: Advertising ID (`AD_ID`) — ads/marketing & fraud prevention (with consent).
- **Government / Financial / Health / News apps:** `No`.

---

## 5. Closed Testing → Production → Live AdMob

1. Upload `app-release.aab` to **Closed testing** *(not Internal testing)*.
2. Invite **16–20 real testers** (so you stay safely above the **12-tester minimum** for **14 consecutive days** on new personal accounts).
3. After day 14, submit the **Production access** form (review usually ≤ 7 days), then publish to Production (first review ~3–7 days).
4. Once **live on Google Play**:
   - Copy **App signing SHA-1 & SHA-256** from Play Console → add them to Firebase project `circular-ember-x3zd3` under **`com.codeera.perkpulse`**.
   - Link the live Play Store listing in **Google AdMob** (and verify identity early in parallel).
   - Replace the official **test IDs** in `app/src/main/AndroidManifest.xml`, `app/src/main/assets/ad_config.json`, `backend/public/ad_config.json`, and `/app-ads.txt` on Cloud Run with your real publisher IDs.
   - To enable live gift-card payouts from Offerwall SSV, upgrade GCP from Starter Tier to mount `OFFERWALL_SSV_SECRET` via Secret Manager and configure your Offerwall partner.
