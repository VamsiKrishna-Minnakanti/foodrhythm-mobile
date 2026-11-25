# FoodRhythm Mobile

FoodRhythm has one Android app and one iOS app. Both use Capacitor to load the same [published FoodRhythm app](https://app-improvement-garden.lovable.app/), including accounts, food search, meal logging, reports, and SaviAI. Web updates arrive through that URL. An internet connection is required.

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
