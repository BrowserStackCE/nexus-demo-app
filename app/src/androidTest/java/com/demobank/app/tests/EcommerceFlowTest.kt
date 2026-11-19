package com.demobank.app.tests

import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.demobank.app.R
import org.junit.Test
import org.junit.runner.RunWith

/** Tag for the camera test, so it can be run on its own. */
annotation class CameraPhotoTest

/** Tag for the gallery test, so it can be run on its own. */
annotation class GalleryPhotoTest

/**
 * E-commerce flow of the Nexus Demo app, run on BrowserStack real devices.
 *
 * The same shopping journey runs twice; only the way the profile photo is added changes:
 *   - shopWithCameraPhoto:  "Capture Image" (the app's camera)
 *   - shopWithGalleryPhoto: "Upload from Gallery"
 */
@RunWith(AndroidJUnit4::class)
class EcommerceFlowTest : BaseTest() {

    @Test
    @CameraPhotoTest
    fun shopWithCameraPhoto() = shoppingJourney(PhotoSource.CAMERA)

    @Test
    @GalleryPhotoTest
    fun shopWithGalleryPhoto() = shoppingJourney(PhotoSource.GALLERY)

    private fun shoppingJourney(photo: PhotoSource) {
        // Step 1: Open the shop and create an account
        compose.openShop()
        compose.registerAccount("Nexus Shopper", "shopper@browserstack.com", "Nexus@1234")

        // Step 2: Add a profile photo (camera or gallery)
        compose.addProfilePhoto(photo)
        compose.tap(button(str(R.string.next)))

        // Step 3: Upload the KYC document (a sample PDF)
        compose.uploadKycDocument()
        compose.tap(button(str(R.string.next)))

        // Step 4: Verify the phone number with the OTP code
        compose.verifyPhone()
        compose.waitFor(hasText(str(R.string.shop_featured_sub))) // the shop's home screen

        // Step 5: Shipping — the delivery region comes from the device GPS
        compose.tap(button(str(R.string.calculate_shipping)))
        compose.waitFor(textMatches(Regex("GPS (On|Off).*"))) // e.g. "GPS On · Bengaluru, …"
        compose.tapBack()

        // Step 6: Buy a product — confirm with biometrics, then download the receipt PDF
        compose.tap(hasText("Lumen Desk Lamp") and hasClickAction())
        compose.waitFor(hasText(money(64.0) + " · NX-LAMP-03"))
        compose.confirmWithBiometrics(
            trigger = button(str(R.string.authorize_biometrics)),
            nextScreen = hasText(str(R.string.cart_sub)) // the cart
        )
        compose.waitFor(hasText("Total  " + money(64.0)))
        compose.tap(button(str(R.string.checkout_download_receipt)))
        compose.waitFor(textStartsWith("Receipt saved:"))
        compose.tapBack() // back to checkout
        compose.tapBack() // back to the shop

        // Step 7: Open the barcode scanner (camera) and close it
        compose.tap(button(str(R.string.visual_search_barcode)))
        compose.tap(button(str(R.string.open_barcode_scanner)))
        compose.tap(button("Cancel"))
        compose.waitFor(hasText(str(R.string.no_barcode_yet)))
        compose.tapBack()

        // Step 8: Change the profile photo again, the same way as in step 2
        compose.tap(button(str(R.string.capture_image)))
        compose.addProfilePhoto(photo)
        compose.tap(button(str(R.string.next)))

        // Step 9: The KYC screen still shows the uploaded document
        compose.tap(button(str(R.string.upload_aadhaar_file)))
        compose.waitFor(hasText(BaseTest.SAMPLE_PDF))
        compose.tap(button(str(R.string.next)))

        // Step 10: Back to the "Choose a domain" screen
        compose.tap(button(str(R.string.change_domain)))
        compose.waitFor(hasText(str(R.string.choose_domain)))
    }
}
