# Wobbly Run — Ads (AdMob) & Google Play Billing Implementation Guide

**Application ID:** `com.ShriTechKit.WobblyRun`  
**Developer:** `ShriTechKit`  
**SDK Versions Configured:**
- Google Mobile Ads SDK: `com.google.android.gms:play-services-ads:23.6.0`
- Google Play Billing Library: `com.android.billingclient:billing-ktx:8.3.0`

---

## 1. Google AdMob Configuration (All 7 Ad Formats Active)

### 1.1 Manifest Setup (`app/src/main/AndroidManifest.xml`)
- **AdMob App ID**: `ca-app-pub-6160291948538914~9365227731`
- Background initialization & ad-loading optimization flags (`OPTIMIZE_INITIALIZATION`, `OPTIMIZE_AD_LOADING`) are enabled.
- `INTERNET` and `ACCESS_NETWORK_STATE` permissions are declared; the game checks connectivity gracefully and stays 100% playable offline.

### 1.2 Debug vs. Release Safety (`AdManager.kt`)
- **Debug builds (`BuildConfig.DEBUG == true`)** automatically use Google's official test ad unit IDs so emulators and QA devices never generate invalid live ad traffic against your AdMob account.
- **Release builds (`BuildConfig.DEBUG == false`)** automatically switch to all 7 of your production Ad Unit IDs:

| Ad Format | Production Ad Unit ID | Active Placement in Wobbly Run | Respects `remove_ads`? |
|---|---|---|---|
| **App Open** | `ca-app-pub-6160291948538914/7860574375` | Cold launch after Splash finishes (`WobblyViewModel.onSplashDone`) | Yes (Disabled) |
| **Adaptive Banner** | `ca-app-pub-6160291948538914/2099760047` | Bottom of Main Menu (`AdMobBannerBar`) with lifecycle pause/resume/destroy | Yes (Hidden) |
| **Interstitial 1** | `ca-app-pub-6160291948538914/5133117490` | Alternates with Interstitial 2 every 2nd run retry | Yes (Disabled) |
| **Interstitial 2** | `ca-app-pub-6160291948538914/4931158709` | Alternates with Interstitial 1 every 2nd run retry | Yes (Disabled) |
| **Native Advanced** | `ca-app-pub-6160291948538914/7174178663` | Compact compliant `NativeAdView` card on Game Over (`AdMobNativeAdCard`) | Yes (Hidden) |
| **Rewarded** | `ca-app-pub-6160291948538914/7567709141` | **REVIVE** on Game Over & **Free +250 Coins** in Coin Store | Optional (User-initiated) |
| **Rewarded Interstitial** | `ca-app-pub-6160291948538914/5338352816` | **2× COINS** button on Game Over (and backup for Rewarded) | Optional (User-initiated) |

### 1.3 AdMob Publisher Console Checklist
1. Link `com.ShriTechKit.WobblyRun` in **AdMob → Apps → App settings** once published to Google Play.
2. Upload `PlayStoreKit/app-ads.txt` to the root of your developer website (`https://yourdomain.com/app-ads.txt`) containing:
   ```text
   google.com, pub-6160291948538914, DIRECT, f08c47fec0942fa0
   ```
3. If targeting the EEA/UK or US states, configure a GDPR/CCPA consent message inside **AdMob → Privacy & messaging** (UMP).

---

## 2. Google Play Billing Configuration (In-App Purchases)

### 2.1 Architecture (`app/src/main/java/com/example/billing/BillingManager.kt`)
- Connects automatically on app launch with exponential-style reconnect handling.
- Queries localized prices from Google Play (`queryProductDetailsAsync` with `ProductType.INAPP`).
- Handles **pending purchases** (`enablePendingPurchases` for one-time products) without granting entitlements early.
- **Deduplicates purchase tokens** in local storage (`processedPurchaseTokens`) so coins are never double-granted across retries or restores.
- **Consumes** coin packs (`consumeAsync`) so players can buy them repeatedly.
- **Acknowledges** non-consumables (`acknowledgePurchase`) within seconds so Google Play never auto-refunds after 3 days.
- **Restores purchases** automatically on app resume and manually via the **RESTORE** button in both the **Coin & VIP Store** and **Settings**.

### 2.2 Required In-App Products to Create in Google Play Console

Go to **Google Play Console → Wobbly Run → Monetize with Play → Products → In-app products → Create product** and create these **5 exact Product IDs**:

| Exact Product ID | Type in Code | Suggested Name | Suggested Price | Entitlement Granted |
|---|---|---|---|---|
| `remove_ads` | Non-Consumable (Acknowledged) | Remove Ads | $2.99 | Permanently disables App Open, Banner, Interstitial 1 & 2, and Native Ads |
| `starter_bundle` | Non-Consumable (Acknowledged) | Jelly Starter Pack | $4.99 | Unlocks all 6 Jelly Characters + Royal Crown + 2,500 Coins |
| `coins_pack_small` | Consumable (Consumed) | 1,000 Coins | $0.99 | Adds 1,000 Coins |
| `coins_pack_medium` | Consumable (Consumed) | 3,500 Coins | $2.99 | Adds 3,500 Coins |
| `coins_pack_mega` | Consumable (Consumed) | 10,000 Coins | $6.99 | Adds 10,000 Coins |

> **Important:** Every product must be set to **Active** in Google Play Console before Google Play returns live prices and allows test or real checkout.

---

## 3. Step-by-Step Testing & Launch Workflow

### Step 1: Upload Signed Release AAB to Internal Testing
1. Export/build a signed `.aab` for `com.ShriTechKit.WobblyRun` (`versionCode >= 1`).
2. Upload it to **Google Play Console → Testing → Internal testing** (Play Console requires at least one uploaded AAB containing the Billing library before you can create In-App Products).

### Step 2: Create & Activate the 5 Products
1. Open **Monetize with Play → Products → In-app products**.
2. Create all 5 Product IDs listed in Section 2.2 with exact lowercase spelling and click **Activate** on each.

### Step 3: Configure License Testers (Free Test Purchases)
1. In **Google Play Console → Setup → License testing**, add your Gmail test account(s) (e.g., `shridhar.mangoji@gmail.com`).
2. Set License response to `RESPOND_NORMALLY`.
3. Install the app from the **Internal testing** opt-in link on a real Android device signed into that test Gmail account.
4. Open the **Coin & VIP Store** (`+` button next to coins or **Settings → REMOVE ADS**):
   - Verify localized prices load from Google Play.
   - Complete a test purchase using Google Play's **Test card, always approves** and confirm immediate coin/Remove-Ads delivery.
   - Verify **Test card, slow approval** displays the pending message without prematurely granting coins.
   - Reinstall the app and tap **RESTORE** to verify `remove_ads` and `starter_bundle` restore automatically.

### Step 4: Verify AdMob Release Behavior
1. Install the signed **release** build on a physical device registered as an AdMob test device (or verify test fill first in debug).
2. Confirm:
   - App Open shows once on launch (and stops after buying `remove_ads`).
   - Adaptive Banner renders cleanly below the Main Menu dock (and disappears immediately after buying `remove_ads`).
   - Interstitial 1 & 2 alternate every 2nd Game Over retry (and stop after buying `remove_ads`).
   - Native Advanced card renders on Game Over with the yellow `Ad` badge (and disappears after buying `remove_ads`).
   - Rewarded Ad grants **Revive** and **+250 Coins**; Rewarded Interstitial grants **2× Coins** on Game Over.

### Step 5: Play Console Declarations
- **App Content → Ads:** Select **Yes, my app contains ads**.
- **Store Listing / Pricing:** App is free to download with **In-app purchases** enabled.
- **Data Safety:** Declare Advertising ID & Diagnostics (Google AdMob) and Purchase History (Google Play Billing). Local game progress stays strictly on-device.
