#!/usr/bin/env bash
#
# Builds the app and its Espresso tests, runs them on BrowserStack, and waits for the result.
# Used by the GitHub Actions workflow, and can also be run on a Mac (see README.md).
#
#   TEST=both    browserstack/run_espresso.sh   # camera + gallery tests (default)
#   TEST=camera  browserstack/run_espresso.sh   # only the camera test
#   TEST=gallery browserstack/run_espresso.sh   # only the gallery test
#
# Needs BROWSERSTACK_USERNAME and BROWSERSTACK_ACCESS_KEY, from the environment or from .env.
# Devices, GPS location, OTP phone number, logs… are set in browserstack/espresso-build.json.
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
API="https://api-cloud.browserstack.com/app-automate/espresso/v2"
TEST="${TEST:-both}"

# ── Credentials: read .env (if it exists) for anything not already set ──────
if [ -f "$ROOT/.env" ]; then
  while IFS='=' read -r key value || [ -n "$key" ]; do
    case "$key" in ''|\#*) continue ;; esac   # skip empty lines and comments
    if [ -z "${!key:-}" ]; then export "$key=${value%$'\r'}"; fi
  done < "$ROOT/.env"
fi
: "${BROWSERSTACK_USERNAME:?Missing BROWSERSTACK_USERNAME — add it to .env (see README.md)}"
: "${BROWSERSTACK_ACCESS_KEY:?Missing BROWSERSTACK_ACCESS_KEY — add it to .env (see README.md)}"

# Calls the BrowserStack API; stops with BrowserStack's error message if the call fails.
browserstack() {
  local body
  if ! body="$(curl -sS --fail-with-body -u "$BROWSERSTACK_USERNAME:$BROWSERSTACK_ACCESS_KEY" "$@")"; then
    echo "BrowserStack API error: $body" >&2
    return 1
  fi
  printf '%s' "$body"
}

# ── 1. Build the app APK and the test APK ───────────────────────────────────
# This Gradle version needs Java 17. On a Mac, use the installed JDK 17 automatically.
if [ -z "${JAVA_HOME:-}" ] && [ -x /usr/libexec/java_home ]; then
  export JAVA_HOME="$(/usr/libexec/java_home -v 17)"
fi
# Android SDK: Android Studio installs it here on a Mac.
if [ -z "${ANDROID_HOME:-}" ] && [ ! -f "$ROOT/local.properties" ] && [ -d "$HOME/Library/Android/sdk" ]; then
  export ANDROID_HOME="$HOME/Library/Android/sdk"
fi
echo "▶ Building APKs"
(cd "$ROOT" && ./gradlew --console=plain --quiet assembleDebug assembleDebugAndroidTest)

# ── 2. Upload both APKs to BrowserStack ─────────────────────────────────────
echo "▶ Uploading app"
APP_URL="$(browserstack -X POST "$API/app" \
  -F "file=@$ROOT/app/build/outputs/apk/debug/app-debug.apk" | jq -r '.app_url')"

echo "▶ Uploading tests"
TEST_URL="$(browserstack -X POST "$API/test-suite" \
  -F "file=@$ROOT/app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk" | jq -r '.test_suite_url')"

# ── 3. Start the run ────────────────────────────────────────────────────────
# Settings from espresso-build.json + the uploaded APKs + which test(s) to run.
case "$TEST" in
  camera)  FILTER='{"annotation": ["com.demobank.app.tests.CameraPhotoTest"]}' ;;
  gallery) FILTER='{"annotation": ["com.demobank.app.tests.GalleryPhotoTest"]}' ;;
  both)    FILTER='{}' ;;
  *) echo "TEST must be both, camera or gallery (got '$TEST')"; exit 1 ;;
esac
PAYLOAD="$(jq --arg app "$APP_URL" --arg tests "$TEST_URL" --argjson filter "$FILTER" \
  '. + {app: $app, testSuite: $tests} + $filter' "$ROOT/browserstack/espresso-build.json")"
if [ -n "${BUILD_NAME:-}" ]; then
  PAYLOAD="$(jq --arg name "$BUILD_NAME" '.customBuildName = $name' <<<"$PAYLOAD")"
fi

echo "▶ Starting tests on BrowserStack (TEST=$TEST)"
BUILD_ID="$(browserstack -X POST "$API/build" -H "Content-Type: application/json" -d "$PAYLOAD" | jq -r '.build_id')"
echo "  Watch live: https://app-automate.browserstack.com/dashboard/v2/builds/$BUILD_ID"

# ── 4. Wait for the result ──────────────────────────────────────────────────
STATUS="running"
while [ "$STATUS" = "running" ] || [ "$STATUS" = "queued" ]; do
  sleep 30
  RESULT="$(browserstack "$API/builds/$BUILD_ID")"
  STATUS="$(jq -r '.status' <<<"$RESULT")"
  echo "  $(date +%H:%M:%S)  $STATUS"
done

# ── 5. Save a JUnit XML report per device in browserstack/reports/ ──────────
mkdir -p "$ROOT/browserstack/reports"
jq -r '.devices[] | .device as $device | .sessions[] | "\(.id) \($device | gsub(" "; "_"))"' <<<"$RESULT" |
  while read -r SESSION DEVICE; do
    browserstack "$API/builds/$BUILD_ID/sessions/$SESSION/report" > "$ROOT/browserstack/reports/$DEVICE.xml" || true
    echo "  Report: browserstack/reports/$DEVICE.xml"
  done

echo "Result: $STATUS"
[ "$STATUS" = "passed" ] # exit with an error if the tests did not pass
