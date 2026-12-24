# FoodRhythm Mobile

## Architecture & Companion Repositories

FoodRhythm Mobile packages the [FoodRhythm web application](https://github.com/VamsiKrishna-Minnakanti/foodrhythm) for Android and iOS using Capacitor 8, with native platform extensions where health-data integrity and device capabilities matter:

- **Android (`android/`):** Kotlin host (`MainActivity.kt`) with a custom Capacitor plugin (`VeriSyncPlugin.kt`) bridging [`verisync-kt`](https://github.com/VamsiKrishna-Minnakanti/verisync-kt) (`verisync-core` and `verisync-health-adapter` `0.2.0`) into the mobile runtime.
- **iOS (`ios/`):** Swift/Xcode Capacitor shell (`AppDelegate.swift`, `SceneDelegate.swift`, Swift Package Manager setup).
- **Web Origin:** Loads the published HTTPS app (`https://foodrhythm.lovable.app`) with `cleartext: false` and `allowMixedContent: false`.

### Native VeriSync Bridge (Android)

`VeriSyncPlugin` exposes three native methods to the app layer:
- `evaluateMealExport` — runs `MealEpistemicAdapter.evaluateForHealthExport` to compute calorie uncertainty intervals, identify unverified AI axes, and return a deterministic gate decision (`ALLOW_VERIFIED`, `ALLOW_WITH_TAG`, or `QUARANTINE` with reasons).
- `recordAiCorrection` — logs user corrections between before/after `MealRecord` states for calibration tracking.
- `getTelemetrySnapshot` — returns zero-PII aggregate counters (allowed/quarantined clinical exports, quarantine rate, AI correction deltas, offline mutation sync/fencing metrics).

> **Platform note:** The native `VeriSync` bridge is currently implemented on Android. iOS currently runs the Capacitor shell; iOS native bridge parity is not yet implemented.

FoodRhythm has one Android app and one iOS app. Both use Capacitor to load the same [published FoodRhythm app](https://foodrhythm.lovable.app/), including accounts, food search, meal logging, reports, and SaviAI. Web updates arrive through that URL. An internet connection is required.

The Android application ID and iOS bundle ID are both `app.fittrack.mobile`. Mobile configuration lives in `capacitor.config.json`. The files in `www/` are a setup fallback. The live FoodRhythm UI and backend are managed in Lovable.

## Set up the projects

Install Node.js 22 or newer and a Bun version that supports the checked-in lockfile.

```sh
bun install --frozen-lockfile
npm run sync
```

To switch to another published HTTPS origin, run `npm run configure -- https://your-published-host` and then `npm run sync`.

## Android

Open `android/` in Android Studio or run `npm run android`. The current project uses Android SDK 36 and JDK 21.

```sh
cd android
./gradlew assembleDebug
```

The debug APK is generated at `android/app/build/outputs/apk/debug/app-debug.apk`. Use Android Studio to generate a release-signed APK or AAB for distribution.

## iOS

Open `ios/App/App.xcodeproj` in Xcode or run `npm run ios`. Select a signing team under **App → Signing & Capabilities**, choose your iPhone, and run the app. To export a distributable build, use **Product → Archive** and select the appropriate signing and distribution method in Organizer.

The local unsigned IPA is intended for package inspection. Installing on an iPhone requires a signed and trusted build.

## Device validation

Check email sign-in, food search, camera permissions, barcode scanning, meal sync, and SaviAI on both platforms. Google sign-in in an embedded WebView still needs real-device validation. Existing logs stored only in a web browser are available in the mobile app after they have synced to the signed-in account.

## Status

Active development. Android debug builds and native VeriSync integration are in place; real-device Google sign-in validation in embedded WebView and store distribution are still in progress.
