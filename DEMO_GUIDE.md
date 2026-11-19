# Nexus Demo — Demo Playbook

Use this guide to walk a customer through **Nexus Demo** (package `com.demobank.app`) on a real device or **BrowserStack App Live**.

Every domain now runs the **same BFSI-class flows**, then its own product screens.

| Capability | Where it shows up |
|---|---|
| **Onboarding** (all 4 domains) | Register → CameraX profile photo → Aadhaar PDF/DOC KYC → Phone OTP `1234` |
| **IP + language** | Home card on every domain. **Refresh IP & language** after a BrowserStack IP change. FR → French, ES → Spanish, anything else → English |
| **GPS** | Same home card + shipping / hospitals / ATM / attractions |
| **Biometrics** | Shop checkout, Health records, BFSI transfer, Travel booking |
| **Camera / image injection** | Profile photo, prescription, passport, barcode scanner |
| **Barcode scanning** | **E-commerce** (shop visual search) and **Standalone demo** only. Not on BFSI, Healthcare, or Travel. |
| **Network logs** | App trusts user CAs + system proxy. Login `POST https://reqres.in/api/login`; homes fire posts/users/comments/todos + ReqRes user. Standalone **Network test** has **Fire network requests**. |
| **Visual / self-heal toggles** | Domain picker: **Visual change** (magenta theme + banner) and **Self-heal locators** (Deposit / Capture IDs change). |
| **File upload** | Aadhaar KYC (PDF/DOC) on onboarding and from every home; health report upload |
| **File download** | Shop receipt, lab report, travel receipt, deposit receipt (saved to **Downloads**) |
| **Offline / 2G / Edge** | App-wide: blocking **No network found** popup, or **Low network** popup when **measured speed ≤ 250 kbps**. Restore connection → tap **OK** |
| **Standalone demo** | Domain picker → **Standalone demo** tile. Jump into any feature without registration |

---

## 1. Launch and shared onboarding

1. Install the latest APK (`NexusDemo-v2.9.11.apk` — proxy-aware Network Logs, standalone camera + barcode).
2. Open **Nexus Demo** → splash → **choose a domain** (or tap **Standalone demo** to skip onboarding).
3. Optional demo toggles on this screen:
   - **Visual change** — fuchsia/green theme and a **VISUAL MODE ON** banner on every screen.
   - **Self-heal locators** — Deposit becomes `btn_make_deposit`, Capture becomes `btn_shutter_primary` (off: `hook_deposit` / `hook_camera_capture`).
4. **Register** (name, email, password min 4, email must contain `@`).
5. **Profile photo** — CameraX (image injection) or gallery. Required.
6. **KYC** — upload Aadhaar / ID as **PDF / DOC**. Required.
7. **Phone + OTP** — SIM region auto-selects from the card (UK Vodafone, US/DE T-Mobile, AU, IN). Enter a matching number such as `447990475676`, **Send OTP**. Use **Resend OTP** or **Change phone number**. Code is always **`1234`**.
8. Domain home opens.

**Tip — IP / language (call this out):** On launch, geo-IP sets UI language. Mid-session, change BrowserStack IP, then tap **Refresh IP & language** on the home card. You should see:

- France → **French**
- Spain → **Spanish**
- US / India / other → **English**

Session data (domain, onboarding, GPS, last geo-IP) is **persisted**. If an IP/locale change restarts the app, splash restores you to the same domain home — you do not re-register.

Shared registration and onboarding apply to **E-commerce, Healthcare, BFSI, and Travel**.

---

## Standalone demo (skip onboarding)

On the domain picker, tap the full-width **Standalone demo** tile. No registration, photo, KYC, or OTP is required. Each row opens one feature so a customer can inject / simulate and come back.

| # | Tile | What to do |
|---|---|---|
| 1 | **Image injection** | Enable BS image injection + camera preview → inject still → **Open camera** → **Capture** |
| 2 | **Biometric test** | **Run biometric prompt** → BrowserStack fingerprint / face / PIN |
| 3 | **Video injection** | Enable BS video injection + preview → inject MP4 → record → **Play** |
| 4 | **File upload & download** | Upload PDF/DOC, then **Download sample PDF** into Downloads |
| 5 | **Audio injection test** | **Record** → inject audio → **Play recording** |
| 6 | **Barcode scanner** | Same ML Kit scanner as shop (no cart). Ecommerce + standalone only. |
| 7 | **IP geo location test** | Change BrowserStack IP, then refresh (FR → French, ES → Spanish) |
| 8 | **Network test** | Tap **Fire network requests**, then set Offline / 2G / Edge in BrowserStack |
| 9 | **GPS test** | Allow location, **Refresh GPS**, confirm lat/lng and address |
| 10 | **OTP test** | Enter phone → **Send OTP** (SMS body `here is otp to verify device 1234`) → enter **`1234`** |

**Automation IDs:** `domain_card_standalone`, `standalone_hub_root`, `standalone_item_image`, `standalone_item_biometric`, `standalone_item_video`, `standalone_item_files`, `standalone_item_audio`, `standalone_item_barcode`, `standalone_item_geo`, `standalone_item_network`, `standalone_item_gps`, `standalone_item_otp`.

---

## 2. E-commerce demo (shop, barcode, GPS, pay)

**Goal:** Scan a real barcode, show what was read, map to mock product, ship by GPS, pay with biometrics, download receipt.

### 2.1 After onboarding
1. Shop home shows the **IP / language / GPS** card and product grid.
2. Tapping a product starts **one-tap checkout** (biometrics).

### 2.2 Barcode scanner
1. Tap **Visual search / barcode** (or **Scan barcode** under Shared demo tools).
2. Tap **Open barcode scanner**. Allow camera.
3. Point at **any** barcode or QR (or inject a barcode image in BrowserStack).
4. When decoded, the next screen has **separate sections**:
   - **Barcode scanned** — the **actual raw value** (large text) and format.
   - **What's in this barcode** — real payload: web URL, Play/App Store listing, or app deep link. **Open link / Open in app** uses the system browser or target app (not mocked).
   - **Mapped mock product** — always *Nexus Sample Barcode Pack* ($19.99), clearly labeled as demo mapping only.
5. **Add mock product to cart** → biometric checkout → cart → **Checkout & download receipt**.

**Automation IDs:** `hook_camera_preview`, `hook_barcode_value`, `hook_barcode_format`, `hook_barcode_payload`, `hook_barcode_open`.

### 2.3 Shipping (GPS)
1. From shop home tap **Calculate shipping**.
2. Allow location.
3. **Ship to (GPS)** is read-only and auto-filled from device GPS admin/state (IP region is fallback).
4. Refresh GPS if the customer changes BrowserStack location.

### 2.4 Checkout + receipt download
1. Biometrics authorize add-to-cart.
2. Cart shows item, SKU (scanned value if from barcode), GPS region.
3. **Checkout & download receipt** writes a PDF into device **Downloads**.

---

## 3. Healthcare demo (location, camera, files, biometrics)

1. Select **Healthcare** → full onboarding (photo, KYC, OTP `1234`).
2. Patient home: IP/language card, appointment, vitals, network feed.

| Button | What to demo |
|---|---|
| **Find hospitals near me** | List changes with GPS city/state/country (Australia, India, USA catalogs; refresh after a location change) |
| **Upload prescription (camera)** | CameraX preview — inject an Rx/insurance image |
| **View medical records** | Biometric gate, then labs |
| **Download sample report** | PDF saved to **Downloads** |
| **Upload report (PDF / DOC)** | System file picker |
| **Capture image / Upload PDF** | Same camera + KYC tools as other domains (no barcode) |
| **Refresh IP & language** | Mid-session geo-IP + locale switch |

---

## 4. BFSI demo (banking)

1. Select **BFSI** → register → photo → KYC → OTP `1234`.
2. Dashboard:
   - Greeting + **DemoBank (State)** from GPS
   - **Language from IP** + public IP + GPS + **Refresh IP & language**
   - Balance, **Deposit** / **Withdraw**
   - Recent transactions from JSONPlaceholder (check **Network Logs**)
   - **ATM / Branch** — locator from GPS
   - **Transfer** — biometric authorize debit
   - Shared tools: profile camera, Aadhaar upload, change domain (no barcode / QR)
3. Deposit generates a PDF receipt (share sheet).

**Network log checkpoints**
- Register + showcase: `POST https://reqres.in/api/login`, `GET https://reqres.in/api/users/2`
- Homes: `GET https://jsonplaceholder.typicode.com/posts|users|comments|todos/1`, `POST …/posts`

---

## 5. Travel demo (KYC, GPS, camera, pay + receipt)

1. Select **Travel** → full onboarding (photo, KYC, OTP).
2. Home: IP/language card, flight NXS 482 + Gion House, network feed.
3. **Local attractions & weather** — GPS city/state + IP.
4. **Scan passport** — CameraX image injection.
5. **Checkout booking** — biometrics → **Download booking receipt** to Downloads.
6. Shared tools re-run profile photo and Aadhaar upload (barcode is shop / standalone only).

---

## 6. Suggested 8-minute customer script

1. **0:00** Splash + domain cards. Optionally set BrowserStack IP to France **before** launch.
2. **0:30** Pick any domain. Walk **photo → KYC PDF → OTP 1234**.
3. **2:00** On home, show **Language from IP**. Switch IP (e.g. France → US) and tap **Refresh IP & language**. UI should flip French ↔ English.
4. **3:00** **Scan barcode** — show raw value vs mock product.
5. **4:00** Domain-specific: shop receipt, health download/upload, BFSI transfer, or travel booking.
6. **6:30** Change domain from Shared demo tools and repeat a second domain quickly (same onboarding).

---

## 7. Test tags (Appium / BrowserStack)

| Tag | Screen |
|---|---|
| `domain_card_ecommerce` / `_healthcare` / `_bfsi` / `_travel` | Domain selector |
| `register_input_name` / `_email` / `_password` / `register_btn_submit` | Registration |
| `hook_camera_preview` | Camera preview |
| `hook_deposit` / `btn_make_deposit` | BFSI Deposit (self-heal on → second ID) |
| `hook_camera_capture` / `btn_shutter_primary` | Capture (self-heal on → second ID) |
| `toggle_visual_diff` / `toggle_self_heal` | Domain picker toggles |
| `hook_barcode_value` / `hook_barcode_format` | Scanned barcode result |
| `hook_location_fetch` / `hook_geo_ip_status` | GPS / IP / language card |
| `hook_biometric_authorize` | Biometric actions |
| `hook_file_download` / `hook_file_upload` | Reports, KYC & receipts |
| `hook_network_low_banner` / `hook_network_low_ok` | Low-network popup when measured speed ≤ 250 kbps |
| `hook_network_offline_dialog` / `hook_network_offline_ok` | Offline popup + OK |

OTP for demos: **`1234`**.

---

## 8. Network simulation (offline / 2G / Edge)

Works on **every screen** (splash, register, all domains). Use BrowserStack App Live **Device → Network** (or **Throttling**) — or Android airplane mode / Wi‑Fi off.

| Profile | What you should see |
|---|---|
| **Offline** / airplane / Wi‑Fi off | Blocking popup **No network found**. Cannot dismiss. Shows *Waiting for network…* |
| **2G** (50 kbps) or **Edge** (250 kbps) | Popup **Low network** with measured kbps. Tap **OK** to continue using the app. |
| **3G / 4G / LTE / Wi‑Fi** (faster than 250 kbps) | No low-network popup. If you were offline, popup changes to **Network restored** — tap **OK** to close it. |

Rule: the app **downloads a small payload** and measures real speed. Advertised Wi‑Fi/SIM link speed is ignored. **≤ 250 kbps** → popup. Faster → no popup. Wait a few seconds after switching 2G/Edge for the first measurement.

**Suggested live demo**
1. Open any domain home.
2. Set network to **Offline** → popup appears and stays.
3. Set network back to **4G / Wi‑Fi** → popup title becomes **Network restored**. Tap **OK**.
4. Set network to **2G** or **Edge** → **Low network** popup (speed ≤ 250 kbps). Switch back to 4G → popup closes.

**Automation IDs:** `hook_network_offline_dialog`, `hook_network_offline_ok`, `hook_network_low_banner`.

---

## 9. Build / install (no Android Studio required)

```bash
export ANDROID_HOME=/opt/homebrew/share/android-commandlinetools
cd android-app
./gradlew assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Upload the same APK to BrowserStack App Live.
