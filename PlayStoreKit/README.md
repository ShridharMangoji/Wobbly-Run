# Wobbly Run — Google Play Store Submission Kit

## 1. Store Listing Copy (Policy-Compliant)

| Field | Value | Limit |
|---|---|---|
| **App Title** | `Wobbly Run: 3D Jelly Runner` | 27 / 30 chars |
| **Launcher Name** | `Wobbly Run` | 10 / 30 chars |
| **Package / Application ID** | `com.ShriTechKit.WobblyRun` | Exact match |
| **Developer Name** | `ShriTechKit` | — |
| **Short Description** | `Dash, jump, and slide across 6 vibrant 3D worlds as a bouncy jelly runner.` | 74 / 80 chars |
| **Primary Category** | Games → Arcade | — |
| **Tags** | Endless Runner, Action, Arcade, Offline, Single Player, Stylized, Casual | Up to 5 in Console |
| **Contains Ads** | Yes (Google AdMob — all 7 formats) | Declare in Console |
| **In-App Purchases** | Yes (Google Play Billing: Remove Ads, Starter Pack, Coin Packs) | See `MONETIZATION_AND_BILLING_GUIDE.md` |
| **Suggested Content Rating** | Everyone (ESRB E / PEGI 3 / IARC 3+) | — |

---

## 2. Full Description

> Ready to copy-paste directly into Google Play Console (also stored in `fastlane/metadata/android/en-US/full_description.txt`):

Get ready to bounce, dash, jump, and slide through colorful floating tracks in Wobbly Run, an offline 3D endless runner by ShriTechKit.

Take control of an adorable wobbly jelly character and race across six endlessly connected fantasy worlds filled with tricky obstacles, shiny coins, exciting power-ups, and playful surprises.

**EXPLORE SIX VIBRANT 3D WORLDS**
- **Sky World**: Race over floating cobblestone bridges, clouds, and distant fairy-tale castles.
- **Jungle World**: Dash through lush tropical trees, bright flowers, and mossy timber paths.
- **Candy World**: Sprint past giant lollipops, pastel bridges, and sweet gumdrop landscapes.
- **Snow World**: Glide across icy winter tracks lined with pine trees and falling snowflakes.
- **Lava World**: Leap over molten obsidian bridges surrounded by glowing crystals and rising embers.
- **Neon City**: Speed through glowing cyber roads and colorful futuristic skyscrapers.

**DODGE 15 UNIQUE OBSTACLES**
Swipe left or right to switch lanes, swipe up to jump, and swipe down to slide under hazards including wooden crates, rotating hammers, moving blocks, rolling balls, spinning bars, sliding gates, road gaps, falling platforms, giant fans, moving bridges, swinging pendulums, rotating barriers, jump hurdles, low ceiling beams, and pulsing laser gates.

**COLLECT FOUR EXCITING POWER-UPS**
- **Coin Magnet**: Pull nearby gold, silver, and special coins straight to your jelly.
- **Shield**: Surround yourself with a glowing energy bubble that absorbs a hit.
- **Speed Boost**: Blast forward at high speed and smash straight through obstacles.
- **Flying Wings**: Soar high above the track and collect bonus sky coin trails.

**UNLOCK CHARACTERS AND CUSTOM COSMETICS**
Choose from six colorful jelly characters—Pink, Blue, Green, Yellow, Purple, and Orange—and customize your look in the shop with hats (Royal Crown, Baseball Cap, Wizard Hat, Cowboy Hat, Party Hat, Golden Halo), sunglasses, colorful trails (Rainbow, Star, Fire), and special effects.

**DAILY REWARDS, ACHIEVEMENTS, AND OFFLINE PLAY**
- Claim coins and treasure chests across a 7-day reward streak.
- Complete milestones in the Trophy Room to earn extra coin rewards.
- Play completely offline anytime with local progress saving, cheerful music, sound effects, and haptic feedback.
- Share your high scores with friends right from the game-over screen.

---

## 3. Included Graphic Assets (Exact Play Console Dimensions)

| Asset Slot | File Path | Dimensions | Format |
|---|---|---|---|
| **App Icon** | `PlayStoreKit/icon/app_icon_512x512.png` | 512 × 512 px | 24-bit PNG |
| **Feature Graphic** | `PlayStoreKit/feature_graphic/feature_graphic_1024x500.png` | 1024 × 500 px | 24-bit PNG |
| **Phone Screenshots (6x)** | `PlayStoreKit/screenshots/phone_landscape/*.png` | 1920 × 1080 px (16:9) | 24-bit PNG |
| **7-Inch Tablet (4x)** | `PlayStoreKit/screenshots/tablet_7inch/*.png` | 1920 × 1080 px (16:9) | 24-bit PNG |
| **10-Inch Tablet (4x)** | `PlayStoreKit/screenshots/tablet_10inch/*.png` | 2560 × 1440 px (16:9) | 24-bit PNG |
| **Fastlane Supply Bundle** | `PlayStoreKit/fastlane/metadata/android/en-US/` | All sizes synced | Ready for CI/CD |

---

## 4. Data Safety Form Guide (Play Console)

- **Does your app collect or share any required user data types?**
  - **Yes** (only when online via the third-party Google Mobile Ads / AdMob SDK for advertising & diagnostics).
  - All game saves (high scores, coins, unlocked characters/cosmetics, 7-day rewards, achievements, and settings) are stored **exclusively on-device** via Android `SharedPreferences` and are never uploaded to ShriTechKit servers.
- **Data types potentially collected by Google AdMob SDK**:
  - Device or other IDs (Advertising ID) — Purpose: Advertising or marketing, Fraud prevention.
  - App activity / Diagnostics (Ad impressions, crash/performance telemetry) — Purpose: Analytics, Advertising.
- **Data encryption in transit**: Yes (HTTPS/TLS via Google Mobile Ads SDK).
- **Account creation**: None required.

---

## 5. Pre-Submission Checklist

1. Upload signed release `.aab` (`com.ShriTechKit.WobblyRun`).
2. Upload `icon/app_icon_512x512.png`, `feature_graphic/feature_graphic_1024x500.png`, and screenshots from `screenshots/`.
3. Paste `title.txt`, `short_description.txt`, and `full_description.txt`.
4. Host `PlayStoreKit/PRIVACY_POLICY.md` on your developer website and paste its URL into Google Play Console → App content → Privacy policy.
5. Publish your `app-ads.txt` file on your developer domain referencing publisher ID `pub-6160291948538914`.
