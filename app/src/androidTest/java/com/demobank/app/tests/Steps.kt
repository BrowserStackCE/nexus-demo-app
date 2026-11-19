package com.demobank.app.tests

import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import com.demobank.app.R
import com.demobank.app.ui.testing.TestTags
import java.util.regex.Pattern

/*
 * Reusable steps of the app's flows. Each is a few taps on one screen.
 * Tests call them as compose.registerAccount(...), compose.verifyPhone(...), etc.
 */

/** How the profile photo is added on the "Profile Photo" screen. */
enum class PhotoSource { CAMERA, GALLERY }

/** "Choose a domain" screen → tap the E-commerce card. */
fun ComposeTestRule.openShop() {
    waitFor(hasTestTag(TestTags.DOMAIN_SELECTOR_ROOT)) // shown after the splash screen
    tap(hasTestTag(TestTags.DOMAIN_CARD_ECOMMERCE))
}

/** "Create account" screen → fill name, email, password → Continue. */
fun ComposeTestRule.registerAccount(name: String, email: String, password: String) {
    type(hasTestTag(TestTags.REGISTER_NAME), name)
    type(hasTestTag(TestTags.REGISTER_EMAIL), email)
    type(hasTestTag(TestTags.REGISTER_PASSWORD), password)
    tap(hasTestTag(TestTags.REGISTER_SUBMIT))
    waitFor(hasText(str(R.string.profile_setup_subtitle))) // the "Profile Photo" screen
}

/** "Profile Photo" screen → add a photo from the camera or the gallery. */
fun ComposeTestRule.addProfilePhoto(source: PhotoSource) {
    when (source) {
        PhotoSource.CAMERA -> {
            tap(button(str(R.string.capture_image)))
            takePhotoWithInAppCamera()
        }
        // Opens the phone's gallery; BaseTest answers it with a sample image.
        PhotoSource.GALLERY -> tap(button(str(R.string.upload_gallery)))
    }
    waitFor(hasContentDescription("Profile photo")) // the round picture now shows the photo
}

/** The app's camera screen: wait for the "Capture" button, take the photo, screen closes. */
fun ComposeTestRule.takePhotoWithInAppCamera() {
    tap(button("Capture")) // reads "Waiting for camera…" until the camera is ready
    waitUntilGone(textMatches(Regex("Capture|Capturing…|Waiting for camera…")) and hasClickAction())
}

/** "KYC Verification" screen → upload the sample PDF (BaseTest answers the file picker). */
fun ComposeTestRule.uploadKycDocument() {
    tap(button(str(R.string.upload_aadhaar_file)))
    waitFor(hasText(BaseTest.SAMPLE_PDF)) // the screen shows the picked file's name
}

/**
 * "Verify Phone" screen → enter the number → Send OTP (the app sends a real SMS) →
 * a wrong code is rejected → the right code (1234) is accepted.
 */
fun ComposeTestRule.verifyPhone() {
    // The number can be changed in browserstack/espresso-build.json → "otpPhone".
    val phone = InstrumentationRegistry.getArguments().getString("otpPhone") ?: "1234567890"

    type(hasSetTextAction(), phone)
    tap(button(str(R.string.send_otp)))
    waitFor(hasText(str(R.string.otp_hint))) // "Enter the 4-digit code"

    type(hasSetTextAction(), "0000")
    tap(button(str(R.string.verify_otp)))
    waitFor(hasText(str(R.string.invalid_otp)))

    type(hasSetTextAction(), "1234")
    tap(button(str(R.string.verify_otp)))
}

/**
 * Taps a button that asks for fingerprint / face ID, then waits for [nextScreen].
 * On BrowserStack ("enableBiometric") a popup with Pass / Fail / Cancel appears — we tap Pass.
 */
fun ComposeTestRule.confirmWithBiometrics(trigger: SemanticsMatcher, nextScreen: SemanticsMatcher) {
    tap(trigger)
    waitUntil("biometrics accepted and ${nextScreen.description} shown", TIMEOUT_MS) {
        tapBrowserStackBiometricPass()
        exists(nextScreen)
    }
}

/** The BrowserStack popup isn't part of our app's UI, so UiAutomator finds and taps "Pass". */
private fun tapBrowserStackBiometricPass() {
    val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
    runCatching { device.findObject(By.text(Pattern.compile("(?i)\\s*pass\\s*")))?.click() }
}
