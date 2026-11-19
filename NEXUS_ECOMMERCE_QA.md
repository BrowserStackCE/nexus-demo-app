# Nexus Demo — Ecommerce requirements

**Product:** Nexus Demo  
**Package:** `com.demobank.app`  
**Scope:** E-commerce domain, happy path only

---

## Goal

A new user shall complete onboarding, buy a product with biometrics, and receive a receipt PDF.

---

## Functional requirements

### FR-1 Domain selection
The app shall show an **E-commerce** domain on launch.  
Selecting it shall start the shop onboarding flow.

### FR-2 Registration
The user shall register with:

- name (required)
- email containing `@` (required)
- password, minimum 4 characters (required)

Invalid input shall block continue.

### FR-3 Profile photo
The user shall add a profile photo from the in-app camera (or gallery).  
Camera permission shall be requested.  
Photo is required before KYC.

### FR-4 KYC document
The user shall upload an Aadhaar / ID file as **PDF or DOC**.  
Upload is required before OTP.

### FR-5 Phone OTP
The user shall enter a phone number and request OTP.  
The app shall accept OTP **`1234` only**.  
A valid OTP shall open shop home.

### FR-6 Shop home
After onboarding, shop home shall show:

- IP / language / GPS card
- product grid
- **Calculate shipping**

### FR-7 Product checkout
Tapping a product shall start one-tap checkout.  
Checkout shall require biometrics (fingerprint / face / device PIN).  
Success shall open the cart.

### FR-8 Receipt
The user shall complete checkout.  
The app shall save a PDF receipt to device **Downloads**.

---

## Rules

| Item | Requirement |
|---|---|
| OTP | Always `1234` |
| Email | Must contain `@` |
| Password | Min 4 characters |
| KYC file | PDF or DOC |
| Receipt location | Device Downloads |

---

## Sample values (for automation)

- Name: `qa user`
- Email: `qa@nexus.test`
- Password: `test`
- Phone: `447990475676`
- OTP: `1234`

---

## Acceptance

- [ ] E-commerce can be selected from the domain screen
- [ ] Registration rejects bad email / short password
- [ ] Photo and KYC are required
- [ ] OTP `1234` opens shop home
- [ ] Tapping a product starts checkout
- [ ] Biometrics gate add-to-cart
- [ ] Receipt PDF exists in Downloads

---

## Automation ids

`domain_card_ecommerce`  
`register_input_name` `register_input_email` `register_input_password` `register_btn_submit`  
`hook_camera_preview` `hook_camera_capture`  
`hook_biometric_authorize`  
`hook_file_download`
