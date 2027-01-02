# Live Wiring Status & Remaining External Steps

## Completed in Code & Deployed

| Layer | Status | Notes |
| :--- | :--- | :--- |
| **Android UI / UX** | Complete | Light white default + Dark (night) mode + System Auto, zero emojis (vector icons), larger professional typography, 56dp buttons |
| **Starting Tour & FAQ** | Complete | 4-step `OnboardingTourScreen` on first launch (replayable), expandable `FaqScreen` |
| **AdMob SDK + UMP Consent** | Wired (Test IDs) | `play-services-ads:23.5.0` + `user-messaging-platform:3.1.0` + `LiveAdSdkBridge` |
| **Unity Ads SDK** | Wired (Test IDs) | `com.unity3d.ads:unity-ads:4.12.5` + `LiveAdSdkBridge` (graceful preview fallback on no-fill) |
| **Dual-Wallet Policy Guardrails** | Enforced + Tested | `PolicyEnforcer` blocks AdMob/Unity from crediting Voucher Points; 9/9 unit tests pass |
| **Google Cloud Run Backend** | Live | `https://perkpulse-backend-307234191558.asia-southeast1.run.app` (`/privacy`, `/terms`, `/delete-account`, `/ad_config.json`, `/app-ads.txt`, `/api/v1/*`) |
| **Firestore DB & Rules** | Live (**5/5 Audited**) | `perkpulse-db` (`asia-southeast1`), server-authoritative wallets/ledgers/redemptions/SSV |
| **Remote Ad Config Auto-Sync** | Complete | App fetches `REMOTE_AD_CONFIG_URL` and `/api/v1/health` on launch with offline fallback |
| **Admin Fulfillment CLI** | Complete | `backend/scripts/review_redemptions.mjs` (`list` / `approve` / `reject` with refund) |
| **Adaptive Icons & CI** | Complete | `mipmap-anydpi-v26/ic_launcher*.xml` + GitHub Actions APK build workflow |

## Remaining Steps Requiring Your Own External Accounts / Keys

1. **Firebase Auth Live Login** (Google, Facebook, X/Twitter, Email):
   - Register `com.codeera.perkpulse` (+ `.debug`) with SHA-1/SHA-256 in Firebase Console
   - Place `app/google-services.json` locally (gitignored)
   - Register Meta & X Developer apps for Facebook / X login credentials
   - Swap `DemoAuthRepository` for `docs/FIREBASE_AUTH_REPOSITORY_EXAMPLE.kt`
2. **Real Ad Publisher IDs** (App Coins wallet ONLY):
   - Replace Google test App ID (`AndroidManifest.xml`) and rewarded unit ID (`ad_config.json`)
   - Replace Unity test Game ID (`14851`) in `ad_config.json`
   - Update `/app-ads.txt` on your Cloud Run backend
3. **Live Gift-Card Payouts (Offerwall SSV)**:
   - Register with a compliant Offerwall partner (e.g., Tapjoy, Adjoe, Ayet-Studios, AdGate)
   - Upgrade GCP project from Starter Tier to mount `OFFERWALL_SSV_SECRET` via **Secret Manager**
   - Connect an authorized gift-card distributor API (or use `review_redemptions.mjs` manually)
4. **Google Play Store Launch**:
   - Play Console account ($25 one-time), local release signing keystore, `bundleRelease`, Data Safety form, closed testing, and `SUPPORT_EMAIL` update
