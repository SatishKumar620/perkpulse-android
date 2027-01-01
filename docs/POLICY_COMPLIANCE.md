# Policy Compliance Checklist

PerkPulse is engineered to avoid the #1 reason rewards apps get **permanently banned** from Google AdMob, Unity Ads, and Google Play.

## 1. Google AdMob Rewarded Ads Policy
Reference: `https://support.google.com/admob/answer/7313578`
- **No Direct Monetary Items:** AdMob strictly prohibits offering cash, cryptocurrency, or **gift cards** as rewards for watching rewarded ads.
- **In-App & Non-Transferable Only:** Rewarded ad coins must only unlock items/services usable inside the app (`perk_theme_emerald`, `perk_frame_gold`, `perk_badge_early`, `perk_streak_shield`).
- **Clear Pre-Ad Disclosure & Opt-In:** Every rewarded ad in PerkPulse opens [`PreAdDisclosureDialog`](../app/src/main/java/com/codeera/perkpulse/ui/components/AdSimulationDialog.kt) stating exact action + reward before launching, with **Yes, Continue** and **No Thanks** buttons.
- **User May Dismiss/Skip:** No forced ad clicks or trapped UI.
- **No Google Endorsement Claims:** Explicitly disclosed that Google does not sponsor or endorse PerkPulse rewards.
- **Enforced in Code:** `PolicyEnforcer.checkAdCreditAllowed()` blocks `ADMOB` from crediting `VOUCHER_POINTS` even if JSON config is misconfigured.

## 2. Unity Ads Rewarded Inventory Policy
Reference: `https://unity.com/legal/rewarded-inventory-policy`
- Prohibits offering real-world rewards (cash, gift cards, vouchers, anything of value) unless you obtain **written approval / additional terms** from Unity.
- `PolicyEnforcer` restricts `UNITY_ADS` to `APP_COINS` (non-monetary in-app perks) by default.

## 3. Google Play User Data & Account Deletion Policy
Reference: `https://support.google.com/googleplay/android-developer/answer/13327111`
Because PerkPulse lets users create an account, Play Console **requires**:
1. **In-app deletion path:** Implemented in **Profile → Delete Account & Data** (permanent erase + confirmation dialog).
2. **Web deletion URL:** Host [`DELETE_ACCOUNT_PAGE.html`](DELETE_ACCOUNT_PAGE.html) on HTTPS (e.g., GitHub Pages or Firebase Hosting), update `DELETE_ACCOUNT_URL` in `app/build.gradle.kts`, and submit that URL in Play Console's **Data Safety** form.

## 4. Brand & Trademark Impersonation Policy (Free Fire / Google Play)
- Do **NOT** put "Free Fire", "Garena", "Diamonds Hack", or "Free Google Play" in your app name, package ID, icon, or screenshots.
- Do **NOT** claim guaranteed/free game diamonds. Users redeem digital Google Play balance codes (where eligible) and spend their Play balance however they choose.
- Include the independent-app disclaimer (already inside `LegalScreen.kt` and `strings.xml`).

## 5. Invalid Traffic & Anti-Fraud Protection
- Keep **`testMode = true`** and use **official test Ad Unit IDs** during development — NEVER click your own live ads!
- Enforce **daily rewarded-ad caps** and **cooldown timers** (`ad_config.json`).
- **Never trust client-only balances for gift cards.** Use Server-Side Verification (SSV) webhooks — see [`BACKEND_SSV.md`](BACKEND_SSV.md).

## 6. Consent & Privacy (UMP / GDPR / AD_ID)
- `AndroidManifest.xml` declares `com.google.android.gms.permission.AD_ID`. Declare Advertising ID usage accurately in Google Play Console (**Advertising or marketing**, **Fraud prevention**).
- When enabling real AdMob/Unity SDKs for users in the EEA/UK/Switzerland, integrate **Google User Messaging Platform (UMP)** before initializing ads.

## 7. Google Play Billing Policy Note
- Do NOT sell digital in-app perks for real money outside Google Play Billing. In PerkPulse, all perks are unlocked free using non-monetary `App Coins`.
