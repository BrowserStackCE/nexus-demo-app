# Nexus Demo — Espresso tests on BrowserStack

Automated tests for the Nexus Demo Android app. They always run on **BrowserStack real devices**:
a Samsung Galaxy S23 and a Google Pixel 8.

There are two tests. Both go through the whole **E-commerce flow**: sign up, profile photo, KYC
document, OTP, shipping (GPS), buying with biometrics, receipt, barcode scanner. They differ only
in how the profile photo is added:

| Test | Profile photo comes from |
|---|---|
| `shopWithCameraPhoto` | **Capture Image** (the phone camera) |
| `shopWithGalleryPhoto` | **Upload from Gallery** |

### Other versions of the app

The same app also exists for iOS + Android in two cross-platform frameworks, with the same
screen text and test IDs:

| Folder | Framework | Test with |
|---|---|---|
| [`react-native-app/`](react-native-app/README.md) | React Native (Expo) | Detox, Appium |
| [`flutter-app/`](flutter-app/README.md) | Flutter | `integration_test`, Appium |

---

## Run from GitHub (recommended, no Android Studio needed)

**One-time setup:** add your BrowserStack keys to the GitHub repo.

1. Get your keys from <https://www.browserstack.com/accounts/profile/details>.
2. In the repo, go to **Settings → Secrets and variables → Actions → New repository secret**.
3. Add two secrets:
   - `BROWSERSTACK_USERNAME`
   - `BROWSERSTACK_ACCESS_KEY`

**Every run:**

1. Open the **Actions** tab, then **BrowserStack Espresso tests**.
2. Click **Run workflow**.
3. Choose which test to run (`both`, `camera` or `gallery`), then click **Run workflow** again.
4. Open the run. The log shows a **Watch live** link to the BrowserStack dashboard, with the video, logs and result of each test.

The run takes about 5–8 minutes. It ends green if the tests passed and red if not. The test reports are attached to the run under **test-reports**.

---

## Run from your Mac (optional)

This needs **Android Studio** (for the Android SDK), **JDK 17** and **jq**:

```bash
brew install --cask android-studio temurin@17
```

```bash
brew install jq
```

Open Android Studio once so it downloads the Android SDK.

Then put your BrowserStack keys in a `.env` file in the project folder:

```bash
cp browserstack/env.template .env
```

Open `.env` and fill in `BROWSERSTACK_USERNAME` and `BROWSERSTACK_ACCESS_KEY`. `.env` is never committed.

Run from the project folder. Both tests:

```bash
browserstack/run_espresso.sh
```

Only the camera test:

```bash
TEST=camera browserstack/run_espresso.sh
```

Only the gallery test:

```bash
TEST=gallery browserstack/run_espresso.sh
```

Results are saved in `browserstack/reports/`.

---

## What's where

| File | What it is |
|---|---|
| `app/src/androidTest/java/com/demobank/app/tests/EcommerceFlowTest.kt` | **The tests**, written as numbered steps. Start reading here. |
| `…/tests/Steps.kt` | Reusable steps: sign up, add photo, upload KYC, verify phone, biometrics |
| `…/tests/Helpers.kt` | Small helpers: `tap`, `waitFor`, `type`, `button("Next")` |
| `…/tests/BaseTest.kt` | Runs before each test: grants permissions, clears app data, opens the app |
| `browserstack/espresso-build.json` | BrowserStack settings: devices, GPS location, OTP phone number, logs, biometrics |
| `browserstack/run_espresso.sh` | Builds the app, uploads it to BrowserStack, runs the tests, waits for the result |
| `.github/workflows/browserstack-espresso.yml` | The GitHub Actions workflow behind the **Run workflow** button |

---

## Good to know

- **Biometrics:** BrowserStack shows its own fingerprint popup (Pass / Fail / Cancel), and the test taps **Pass**.
- **Files and gallery:** the test hands the app a sample PDF and a sample image when it opens the file picker or the gallery.
- **OTP:** the app sends a real SMS to the number in `espresso-build.json` (`otpPhone`). The code is always `1234`.
- **Change devices:** edit `"devices"` in `browserstack/espresso-build.json`. Device names are listed at <https://www.browserstack.com/list-of-browsers-and-platforms/app_automate>.

## If something goes wrong

| Message | Fix |
|---|---|
| `Missing BROWSERSTACK_USERNAME` | GitHub: add the two repository secrets. Mac: fill in `.env`. |
| `What went wrong: 26.0.2.1` (or another Java version) | Install JDK 17: `brew install --cask temurin@17` |
| `SDK location not found` | Open Android Studio once so it installs the Android SDK. |
| `BrowserStack API error: …` | The message is from BrowserStack, for example a wrong key or an unknown device name. |
| A test fails | Open the **Watch live** link and look at the test's video and logs. |
