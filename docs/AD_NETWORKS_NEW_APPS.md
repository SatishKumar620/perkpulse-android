# Ad Networks for New Apps (Low Downloads) & Switching Guide

You asked to **choose/switch ad networks** (AdMob, Unity Ads, etc.) and monetize even when your app is **brand new with few users/downloads**.

## 1. Networks That Accept New / Small Apps

| Network | Min Downloads? | Policy for Gift Cards / Real-World Value | Best Use in PerkPulse |
| :--- | :--- | :--- | :--- |
| **Google AdMob** | No strict min (requires app review + Play Store link + `app-ads.txt`) | **Strictly Prohibited** for rewarded ads | `APP_COINS` (in-app perks) & standard banners |
| **Unity Ads** | No strict min (just create a project & Game ID) | **Prohibited** without written approval | `APP_COINS` (in-app perks) |
| **Unity LevelPlay (ironSource)** | Very low barrier | Follow each mediated network's rules | Mediation waterfall for `APP_COINS` |
| **AppLovin MAX** | Low barrier (account review applies) | Follow network terms + written approval if offering real value | Mediation bidding across multiple networks |
| **Offerwall Partners** (e.g., Tapjoy, Adjoe, Ayet-Studios, AdGate, Lootably) | Varies (most require a live Play Store app, working backend SSV & privacy policy; some require small traffic) | **Designed for rewards/GPT apps** with SSV callbacks | `VOUCHER_POINTS` (Google Play recharge codes) |

> **Realistic revenue note for new apps:** Even with no minimum download gate, ad networks pay per **1,000 impressions (eCPM)** — typically low in India/Tier-3 regions for brand-new apps until you build retention and real daily active users. Focus first on a clean, genuinely useful app experience (e.g., quizzes, mini-games, daily utilities) so users keep coming back organically!

## 2. How to Switch Ad Sources Without Rebuilding the App

PerkPulse supports **dynamic JSON configuration** via [`app/src/main/assets/ad_config.json`](../app/src/main/assets/ad_config.json) or any **HTTPS URL** you host (e.g., GitHub Gist/Pages, Firebase Hosting, Cloudflare R2):

```json
{
  "configVersion": 2,
  "activeRewardedProvider": "UNITY_ADS",
  "waterfallOrder": ["UNITY_ADS", "ADMOB", "APPLOVIN_MAX", "DEMO"],
  "testMode": false,
  "dailyRewardedAdCap": 15,
  "cooldownSeconds": 30,
  "coinsPerRewardedAd": 25
}
```

### Ways to Update:
1. **Local Dev Panel (Debug builds only):** Profile → **Ad Source & Remote Config (Dev)**
2. **Bundled JSON:** Edit `app/src/main/assets/ad_config.json` before building
3. **Remote Config URL:** Set `REMOTE_AD_CONFIG_URL` in `app/build.gradle.kts` (must be `https://`). The app validates, clamps caps/cooldowns, and falls back safely to `DEMO` if unreachable.

## 3. Official Test IDs (Never Click Live Ads!)

- **AdMob App ID:** `ca-app-pub-3940256099942544~3347511713`
- **AdMob Rewarded Unit:** `ca-app-pub-3940256099942544/5224354917`
- **Unity Ads Demo Game ID (Android):** `14851` (placement `Rewarded_Android`, test mode ON)
