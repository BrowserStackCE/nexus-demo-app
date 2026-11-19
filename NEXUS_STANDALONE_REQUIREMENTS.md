# Nexus Demo — Standalone requirements

**Product:** Nexus Demo  
**Package:** `com.demobank.app`  
**Scope:** Standalone demo hub (no onboarding)

Use this spec to generate test cases. Each feature is independent. User can open one test, run it, and go back.

---

## Goal

A tester shall open **Standalone demo** from the domain picker and run any single feature without register, photo, KYC, or OTP.

---

## Entry

### FR-0 Hub
The app shall show a **Standalone demo** tile on the domain picker.  
Selecting it shall open a hub of 11 tests.  
Back from any test shall return to the hub.  
Hub shall not require login.

Hub tiles, in order:

1. Image injection  
2. Biometric test  
3. Video injection  
4. File upload & download  
5. Audio injection test  
6. Barcode scanner  
7. IP geo location test  
8. Network test  
9. GPS test  
10. OTP test  
11. Deep link test  

---

## Functional requirements

### FR-1 Image injection
The user shall open an in-app camera preview.  
Camera permission shall be requested.  
User shall capture a still photo.  
Captured photo shall be shown after save.  
Cancel shall return without a photo.

### FR-2 Biometric test
The user shall tap **Run biometric prompt**.  
The app shall show fingerprint / face / device PIN.  
Success and failure/cancel shall be shown as status text.  
If no biometric is enrolled, the prompt may fall back to device PIN, or show that biometrics are not available.

### FR-3 Video injection
The user shall open an in-app video camera.  
Camera and microphone permission shall be requested.  
User shall start recording, stop, and save.  
Saved clip shall be playable on the same screen (Play / Pause / Restart).  
Cancel shall return without a clip.

### FR-4 File upload & download
The user shall upload a **PDF or DOC**.  
Uploaded file name shall be shown.  
The user shall download a sample PDF.  
Downloaded file shall be saved to device **Downloads**.

### FR-5 Audio injection
The user shall record from the microphone.  
Microphone permission shall be requested.  
While recording, a mic level shall be shown.  
User shall stop recording, then play the recording back.

### FR-6 Barcode scanner
The user shall open the camera barcode scanner.  
Any barcode or QR shall be decoded.  
The screen shall show:

1. raw scanned value and format  
2. real payload (URL / app / store link if present)  
3. mapped mock product: **Nexus Sample Barcode Pack** — **$19.99** (demo mapping only)

Standalone barcode shall **not** add to cart or open shop checkout.

### FR-7 IP geo location
The app shall read public IP and country.  
Language shall follow:

- France (FR) → French  
- Spain (ES) → Spanish  
- any other country → English  

User shall refresh IP & language after an IP change.  
IP, country, and language shall be visible on screen.

### FR-8 Network test
The user shall tap **Fire network requests**.  
App shall call demo HTTPS APIs (visible in network logs).  

Network popups:

- Offline / no internet → blocking **No network found** dialog. Restore network → **Network restored** → tap OK.  
- Measured download ≤ **250 kbps** (2G / Edge) → **Low network** popup. User can dismiss with OK.

### FR-9 GPS test
The user shall allow location.  
The app shall read GPS and show latitude, longitude, city, state, country.  
**Refresh GPS** shall update values after a location change.

### FR-10 OTP test
The user shall enter a phone number and tap **Send OTP**.  
SMS permission may be requested.  
SMS body shall be: `here is otp to verify device 1234`  
OTP **`1234`** shall succeed.  
Any other OTP shall fail.  
Success shall not complete domain onboarding.

### FR-11 Deep link test
The user shall open any in-app page without onboarding.

URI formats:

- `nexusdemo://ecommerce/home`
- `nexusdemo://debug/biometric`
- `nexusdemo://open?page=bfsi/deposit`
- `https://nexusdemo.app/ecommerce/home`

Cold start with a valid URI shall skip splash and open that page.  
A second URI while the app is open shall replace the current page.  
Unknown pages shall not crash; status shall show unknown.

Standalone hub shall include a **Deep link test** screen with:

- a path/URI field  
- **Open deep link**  
- a list of all known pages to tap  

Opening a listed page shall use the same `nexusdemo://` URI as an external tester would.

---

## Rules

| Item | Requirement |
|---|---|
| Onboarding | Not required |
| OTP | Always `1234` |
| OTP SMS | `here is otp to verify device 1234` |
| KYC / files | PDF or DOC |
| Receipt / sample PDF | Device Downloads |
| Low network | ≤ 250 kbps |
| Language | FR → French, ES → Spanish, else English |
| Barcode cart | Disabled in standalone |
| Deep link scheme | `nexusdemo://` |
| Deep link HTTPS | `https://nexusdemo.app/{path}` |

---

## Sample values (for automation)

- Phone: `447990475676`  
- OTP: `1234`  
- Image: any still (or BrowserStack image inject)  
- Video: any MP4 (or BrowserStack video inject)  
- Audio: any mic / injected audio  
- File: any PDF or DOC  
- Barcode: any barcode or QR  
- Deep link: `nexusdemo://ecommerce/home` or `nexusdemo://debug/otp` 

---

## Acceptance

- [ ] Standalone opens from domain picker with no login  
- [ ] All 11 tiles are listed and open  
- [ ] Back from a test returns to the hub  
- [ ] Image capture shows a photo  
- [ ] Biometric prompt appears  
- [ ] Video can record and play  
- [ ] PDF/DOC upload works; sample PDF lands in Downloads  
- [ ] Audio can record and play  
- [ ] Barcode shows scanned value; no cart  
- [ ] FR IP → French, ES IP → Spanish  
- [ ] Offline shows blocking popup; 2G/Edge shows low-network popup  
- [ ] GPS shows coordinates and address  
- [ ] OTP `1234` succeeds; other codes fail  
- [ ] `nexusdemo://ecommerce/home` opens shop home  
- [ ] Deep link test can open any listed page 

---

## Automation ids

Hub  
`domain_card_standalone` `standalone_hub_root`  
`standalone_item_image` `standalone_item_biometric` `standalone_item_video`  
`standalone_item_files` `standalone_item_audio` `standalone_item_barcode`  
`standalone_item_geo` `standalone_item_network` `standalone_item_gps` `standalone_item_otp`  
`standalone_item_deeplink`

Features  
`hook_camera_preview` `hook_camera_capture`  
`hook_biometric_authorize` `hook_biometric_prompt`  
`hook_file_upload` `hook_file_download`  
`hook_barcode_open` `hook_barcode_value` `hook_barcode_format` `hook_barcode_payload`  
`hook_geo_ip_status` `hook_location_fetch`  
`hook_network_offline_dialog` `hook_network_offline_ok`  
`hook_network_low_banner` `hook_network_low_ok`  
`hook_deeplink_open` `hook_deeplink_input` `hook_deeplink_status`
