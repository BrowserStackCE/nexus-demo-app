# Nexus Demo — React Native (iOS + Android)

React Native (Expo SDK 58) version of the native Android app in the repo root. Same onboarding,
same core flows, same test IDs, so the app is ready for **Detox** (or Appium) tests.

## What's in it

| Area | Screens |
|---|---|
| Onboarding | Splash → Choose a domain → Create account → Profile photo (in-app camera or gallery) → KYC document upload → Phone + OTP (`1234`) |
| E-commerce | Shop home, product grid, barcode scanner, GPS shipping region, biometric checkout, cart + PDF receipt |
| BFSI | Dashboard (balance + transactions from jsonplaceholder), deposit, withdraw, ATM/branch locator (GPS), biometric transfer |
| Healthcare | Patient home, hospitals near me (GPS), prescription scan (camera), records unlocked by biometrics |
| Travel | Travel home, local weather (GPS), passport scan (camera), biometric booking + PDF receipt |
| Standalone | Biometrics, GPS, barcode and camera without onboarding |

Not ported (native-Android only): SMS sending, IP-based language switching, network-speed overlay,
video recording, self-heal / visual-diff toggles, the full debug hub.

## Run it

Needs Node 20+, plus Xcode + CocoaPods for iOS, or the Android SDK + JDK 17 for Android.

```bash
cd react-native-app
npm install
npx expo run:android      # or: npx expo run:ios
```

`android/` and `ios/` are generated (`npx expo prebuild`) and are git-ignored. Change native
settings (permissions, bundle id) in `app.json`, not in those folders.

Release APK for BrowserStack:

```bash
npx expo prebuild --platform android
cd android && ./gradlew assembleRelease
# → android/app/build/outputs/apk/release/app-release.apk
```

## Writing Detox tests

All IDs live in [`src/testIDs.ts`](src/testIDs.ts) and match `TestTags.kt` in the Android app
(`register_input_name`, `hook_biometric_authorize`, `hook_file_download`, …). Use them as
`element(by.id('register_input_name'))`. Text matches `res/values/strings.xml`.

| Step | IDs |
|---|---|
| Pick a domain | `domain_selector_root`, `domain_card_ecommerce` / `_healthcare` / `_bfsi` / `_travel` |
| Register | `register_input_name`, `register_input_email`, `register_input_password`, `register_btn_submit` |
| Profile photo | `hook_camera_capture` (opens camera), `camera_btn_shutter`, `camera_btn_cancel`, `profile_btn_gallery`, `profile_photo`, `btn_next` |
| KYC | `hook_file_upload`, `kyc_file_name`, `btn_next` |
| OTP | `phone_input`, `otp_btn_send`, `otp_input`, `otp_btn_verify`, `otp_error` |
| Shop | `product_NX-LAMP-03`, `hook_barcode_open`, `barcode_btn_open_scanner`, `hook_location_fetch`, `gps_status`, `hook_geo_ip_status` |
| Checkout | `hook_biometric_authorize`, `cart_total`, `hook_file_download`, `receipt_status` |
| Bank | `dashboard_balance`, `hook_deposit`, `deposit_input_amount`, `hook_confirm_deposit`, `hook_withdraw` |
| Navigation | `nav_back` (top-bar back arrow, label "Back"), `btn_change_domain` |

Tips:
- `device.launchApp({ delete: true, permissions: { camera: 'YES', location: 'always', photos: 'YES' } })`
  starts fresh and skips permission popups.
- Biometrics on the iOS simulator: `device.setBiometricEnrollment(true)` then `device.matchFace()`.
- The splash screen waits 1.2 s; use `waitFor(element(by.id('domain_selector_root'))).toBeVisible().withTimeout(10000)`.
