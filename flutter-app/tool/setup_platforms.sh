#!/usr/bin/env bash
# Generates the android/ and ios/ folders with `flutter create`, then adds the
# permissions the app needs (camera, photos, location, Face ID / fingerprint).
# Safe to re-run: existing lib/ code is never touched, and each edit checks first.
set -euo pipefail
cd "$(dirname "$0")/.."

flutter create --platforms=android,ios --org com.demobank --project-name nexus_demo_flutter .
rm -f test/widget_test.dart # template counter-app test; not used here

# ── iOS: usage descriptions (Info.plist) ─────────────────────────────────────
PLIST=ios/Runner/Info.plist
set_plist() { /usr/libexec/PlistBuddy -c "Delete :$1" "$PLIST" 2>/dev/null || true; /usr/libexec/PlistBuddy -c "Add :$1 string $2" "$PLIST"; }
set_plist NSCameraUsageDescription "Nexus Demo uses the camera for profile photos, document scans and barcodes."
set_plist NSPhotoLibraryUsageDescription "Nexus Demo lets you pick a profile photo from your library."
set_plist NSLocationWhenInUseUsageDescription "Nexus Demo uses your location for shipping region, branches and nearby hospitals."
set_plist NSFaceIDUsageDescription "Nexus Demo uses Face ID to confirm purchases and transfers."

# ── Android: permissions (AndroidManifest.xml) ───────────────────────────────
MANIFEST=android/app/src/main/AndroidManifest.xml
for perm in CAMERA INTERNET ACCESS_FINE_LOCATION ACCESS_COARSE_LOCATION USE_BIOMETRIC; do
  if ! grep -q "android.permission.$perm\"" "$MANIFEST"; then
    sed -i '' "s#<application#<uses-permission android:name=\"android.permission.$perm\"/>\\
    <application#" "$MANIFEST"
  fi
done

# local_auth needs a FragmentActivity on Android.
MAIN=$(find android/app/src/main -name 'MainActivity.kt' | head -1)
if [ -n "$MAIN" ] && ! grep -q FlutterFragmentActivity "$MAIN"; then
  sed -i '' 's/io.flutter.embedding.android.FlutterActivity/io.flutter.embedding.android.FlutterFragmentActivity/; s/: FlutterActivity()/: FlutterFragmentActivity()/' "$MAIN"
fi

# Release lint can crash on JDK 17 (it needs Java 21 APIs); skip it for release builds.
GRADLE=android/app/build.gradle.kts
if ! grep -q checkReleaseBuilds "$GRADLE"; then
  sed -i '' '/^android {/a\
    lint { checkReleaseBuilds = false }
' "$GRADLE"
fi

flutter pub get
echo "Done. Run: flutter run   (or: flutter build apk / flutter build ios)"
