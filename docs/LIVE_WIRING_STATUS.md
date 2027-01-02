# Live Wiring Status & Remaining External Steps

## Completed in Code & Deployed

| Layer | Status | Notes |
| :--- | :--- | :--- |
| **Brand & Identity** | Complete | **Rewardix** name + custom adaptive launcher logo (`com.codeera.perkpulse` / `.debug`), developer contact `satishverma62044@gmail.com` |
| **Android 16 / API 36** | Complete | `compileSdk = 36`, `targetSdk = 36`, edge-to-edge enabled, optional release signing config via gitignored `keystore.properties` or env vars |
| **Android UI / UX** | Complete | Light white default + Dark (night) mode + System Auto, light/night cold-start splash colors, zero emojis (vector icons), larger typography, 56dp buttons |
| **Starting Tour & FAQ** | Complete | 4-step `OnboardingTourScreen` on first launch (replayable), expandable `FaqScreen` with support email |
| **Firebase Auth & Google Sign-In** | Wired | `FirebaseAuthRepository.kt` auto-activates when `app/google-services.json` is present (`BuildConfig.FIREBASE_ENABLED = true` in CI via encrypted secrets) |
| **AdMob SDK + Banner + UMP Consent** | Wired (Test IDs) | `play-services-ads:23.5.0` + `user-messaging-platform:3.1.0` + `LiveAdSdkBridge` + `BannerAdCard` |
| **Unity Ads SDK** | Wired (Test IDs) | `com.unity3d.ads:unity-ads:4.12.5` + `LiveAdSdkBridge` + R8 ProGuard keep rules |
| **Dual-Wallet Policy Guardrails** | Enforced + Tested | `PolicyEnforcer` blocks AdMob/Unity from crediting Voucher Points; 9/9 unit tests pass |
| **Google Cloud Run Backend** | Live | `https://perkpulse-backend-307234191558.asia-southeast1.run.app` (`/privacy`, `/terms`, `/delete-account`, `/logo.png`, `/ad_config.json`, `/app-ads.txt`, `/api/v1/*`) |
| **Firestore DB & Rules** | Live (**5/5 Audited**) | `perkpulse-db` (`asia-southeast1`), server-authoritative wallets/ledgers/redemptions/SSV |
| **Remote Ad Config Auto-Sync** | Complete | App fetches `REMOTE_AD_CONFIG_URL` and `/api/v1/health` on launch with offline fallback |
| **Admin Fulfillment CLI** | Complete | `backend/scripts/review_redemptions.mjs` (`list` / `approve` / `reject` with refund) |
| **Adaptive Icons & CI** | Complete | `mipmap-anydpi-v26/ic_launcher*.xml` + GitHub Actions CI with fixed debug keystore secrets |

## Remaining Steps (After Purchasing Play Console License)

See [`docs/PLAY_STORE_PUBLISHING_GUIDE.md`](./PLAY_STORE_PUBLISHING_GUIDE.md) for exact step-by-step instructions.

1. **Purchase Google Play Console license** ($25 one-time) and finish identity verification.
2. **Generate private release keystore** (`.jks`) + `keystore.properties` locally and run `./gradlew bundleRelease`.
3. **Run mandatory closed test** (personal accounts: ≥ 12 real testers opted in for 14 consecutive days) → Production access → Production launch.
4. **Post-launch monetization & SHA-1:**
   - Add Play Console **App signing SHA-1 & SHA-256** to Firebase `com.codeera.perkpulse`.
   - Link the live Play Store URL in **AdMob** (and Unity Ads if desired), replace test IDs in `AndroidManifest.xml`, `ad_config.json`, and `/app-ads.txt`.
   - Register Meta / X developer apps only if you want Facebook / X sign-in live (Google + Email already work).
   - Upgrade GCP from Starter Tier when ready to mount `OFFERWALL_SSV_SECRET` via **Secret Manager** for live Offerwall gift-card payouts.
