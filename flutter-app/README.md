# Nexus Demo — Flutter (iOS + Android)

Flutter version of the native Android app in the repo root. Same onboarding, same core flows,
same automation IDs and screen text as the Android and React Native apps.

## What's in it

| Area | Screens |
|---|---|
| Onboarding | Splash → Choose a domain → Create account → Profile photo (in-app camera or gallery) → KYC document upload → Phone + OTP (`1234`) |
| E-commerce | Shop home, product grid, barcode scanner, GPS shipping region, biometric checkout, cart + PDF receipt |
| BFSI | Dashboard (balance + transactions from jsonplaceholder), deposit, withdraw, ATM/branch locator (GPS), biometric transfer |
| Healthcare | Patient home, hospitals near me (GPS), prescription scan (camera), records unlocked by biometrics |
| Travel | Travel home, local weather (GPS), passport scan (camera), biometric booking + PDF receipt |
| Standalone | Biometrics, GPS, barcode and camera without onboarding |

## First-time setup

Needs Flutter 3.44+ (Dart 3.12+), plus Xcode + CocoaPods for iOS or the Android SDK for Android.

```bash
cd flutter-app
./tool/setup_platforms.sh   # creates android/ + ios/ and adds camera/location/biometric permissions
flutter run                 # pick a device or simulator
```

Builds for BrowserStack:

```bash
flutter build apk --release                 # build/app/outputs/flutter-apk/app-release.apk
flutter build ipa --export-method development
```

## Automation IDs

IDs are in [`lib/test_ids.dart`](lib/test_ids.dart) and match `TestTags.kt` (Android) and
`src/testIDs.ts` (React Native). Each is set twice:

- as a widget `ValueKey` → `find.byKey(const ValueKey('register_input_name'))` in `integration_test`
- as a semantics `identifier` → resource-id on Android / accessibilityIdentifier on iOS, for Appium
  and BrowserStack App Automate.

The back arrow is `nav_back` (tooltip "Back").
