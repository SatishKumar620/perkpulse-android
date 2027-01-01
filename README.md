# PerkPulse (`perkpulse-android`)

A clean, modern, **policy-compliant Android app** built with **Kotlin + Jetpack Compose + Material 3**.

Users can sign in/up using **Google, Facebook, X (Twitter), or Email**, create their profile, earn rewards using a **compliant dual-wallet system**, and request **digital Google Play recharge codes (no bank account required)** strictly through **Server-Side Verified (SSV) Offerwall points** — while keeping **Google AdMob / Unity Ads** rewarded video strictly for **non-monetary in-app perks**.

> **Important Policy Notice:** Google AdMob and Unity Ads explicitly **prohibit** rewarding users with cash, gift cards, or real-world monetary items for watching standard rewarded ads. PerkPulse enforces this rule in code via [`PolicyEnforcer.kt`](app/src/main/java/com/codeera/perkpulse/data/policy/PolicyEnforcer.kt). Read [`docs/POLICY_COMPLIANCE.md`](docs/POLICY_COMPLIANCE.md) before launching!

---

## Features

- **Multi-provider Sign-Up / Sign-In** (`AuthRepository`):
  - Google, Facebook, X (Twitter), and Email/Password UI ready for **Firebase Auth**
  - Ships with safe `DemoAuthRepository` so the app builds and runs immediately without private secrets
- **Simple Profile Onboarding**:
  - Emoji avatar + color picker (zero storage permission needed)
  - Display name, `@username`, region lock (`IN`, `US`, `GLOBAL`)
  - Explicit age (13+) & Terms/Privacy consent
- **Google Play Mandatory Account Deletion**:
  - In-app **Profile → Delete Account & Data** flow (permanently wipes local profile, wallets & history, and hooks backend deletion)
  - Ready-to-host external web deletion HTML page at [`docs/DELETE_ACCOUNT_PAGE.html`](docs/DELETE_ACCOUNT_PAGE.html)
- **Compliant Dual-Wallet Architecture**:
  - **App Coins** (Rewarded Ads via AdMob, Unity Ads, AppLovin MAX, or Demo): Non-monetary, non-transferable in-app perks only (themes, avatar frames, badges, streak shield)
  - **Voucher Points** (Offerwall / Survey Partners via SSV): Digital Google Play recharge codes (`₹10`, `₹50`, `₹100` IN, `$5` US) — no bank account needed, region-locked, queued as `PENDING_VERIFICATION` until backend SSV passes
- **Pluggable Ad Source & Remote Config Manager**:
  - Switch between **AdMob**, **Unity Ads**, **AppLovin MAX**, **Offerwall**, and **Demo Mode** via [`ad_config.json`](app/src/main/assets/ad_config.json) or an optional **HTTPS Remote Config URL** without rebuilding the APK
  - Includes a built-in **Dev Ad Config** panel (automatically **hidden** in release builds via `BuildConfig.ALLOW_LOCAL_AD_CONFIG_UI = false`)
  - Enforces **daily caps**, **cooldowns**, **affirmative pre-ad opt-in disclosure**, and **skip/dismiss controls**

---

## Project Structure

```text
app/src/main/
├── assets/ad_config.json            # Default ad providers, test IDs, caps, waterfall
├── java/com/codeera/perkpulse/
│   ├── data/
│   │   ├── ads/                     # AdConfigRepository, AdProvider adapters, AdManager
│   │   ├── auth/                    # AuthRepository & DemoAuthRepository
│   │   ├── catalog/                 # Dual-wallet RewardCatalog
│   │   ├── model/                   # Serializable models
│   │   ├── policy/                  # PolicyEnforcer compliance guardrails
│   │   └── storage/                 # LocalStore (JSON persistence + full delete)
│   └── ui/
│       ├── components/              # PreAdDisclosureDialog & AdSimulationDialog
│       ├── screens/                 # Auth, ProfileSetup, Earn, Redeem, History, Profile, AdConfig, Legal
│       ├── state/                   # MainViewModel
│       ├── theme/                   # Material 3 dark theme
│       └── PerkPulseRoot.kt         # Navigation & scaffold
docs/
├── POLICY_COMPLIANCE.md             # AdMob, Unity Ads, Google Play & trademark rules
├── AD_NETWORKS_NEW_APPS.md          # Which ad sites work for new/low-download apps
├── SETUP.md                         # Firebase Auth, AdMob, Unity Ads & signing setup
├── BACKEND_SSV.md                   # Server-Side Verification (SSV) Node.js reference
└── DELETE_ACCOUNT_PAGE.html         # Ready-to-host Google Play web deletion page
```

---

## Build & Test

Requires **JDK 17+** (or JDK 21) and **Android SDK 35**.

```bash
./gradlew testDebugUnitTest assembleDebug
```

Debug APK output: `app/build/outputs/apk/debug/app-debug.apk`

---

## Disclaimer

PerkPulse is an independent sample/starter project. It is **not affiliated with, endorsed by, or sponsored by Google LLC, Google Play, Meta Platforms (Facebook), X Corp. (Twitter), or Garena / Free Fire**. All trademarks belong to their respective owners.
