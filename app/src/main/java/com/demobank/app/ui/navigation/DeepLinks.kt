package com.demobank.app.ui.navigation

import android.content.Intent
import android.net.Uri

/**
 * Deep links for standalone / App Automate tests.
 *
 * Any in-app page:
 *   nexusdemo://ecommerce/home
 *   nexusdemo://debug/biometric
 *   nexusdemo://open?page=bfsi/deposit
 *
 * HTTPS form (same path):
 *   https://nexusdemo.app/ecommerce/home
 */
object DeepLinks {
    const val SCHEME = "nexusdemo"
    const val HTTPS_HOST = "nexusdemo.app"
    const val QUERY_PAGE = "page"

    data class Destination(
        val label: String,
        val route: String,
        val group: String
    ) {
        val uri: String get() = uriFor(route)
    }

    val destinations: List<Destination> = listOf(
        Destination("Standalone hub", Screen.DebugHub.route, "Standalone"),
        Destination("Image injection", Screen.DebugImage.route, "Standalone"),
        Destination("Biometric test", Screen.DebugBiometric.route, "Standalone"),
        Destination("Video injection", Screen.DebugVideo.route, "Standalone"),
        Destination("File upload & download", Screen.DebugFiles.route, "Standalone"),
        Destination("Audio injection", Screen.DebugAudio.route, "Standalone"),
        Destination("Barcode scanner", Screen.DebugBarcode.route, "Standalone"),
        Destination("IP geo location", Screen.DebugGeoIp.route, "Standalone"),
        Destination("Network test", Screen.DebugNetwork.route, "Standalone"),
        Destination("GPS test", Screen.DebugGps.route, "Standalone"),
        Destination("OTP test", Screen.DebugOtp.route, "Standalone"),
        Destination("Deep link test", Screen.DebugDeepLink.route, "Standalone"),

        Destination("Splash", Screen.Splash.route, "App"),
        Destination("Choose domain", Screen.DomainSelector.route, "App"),
        Destination("Register (ecommerce)", "register/ecommerce", "Onboarding"),
        Destination("Profile photo (ecommerce)", "onboard/profile/ecommerce", "Onboarding"),
        Destination("KYC (ecommerce)", "onboard/kyc/ecommerce", "Onboarding"),
        Destination("OTP (ecommerce)", "onboard/otp/ecommerce", "Onboarding"),

        Destination("Shop home", Screen.CommerceHome.route, "E-commerce"),
        Destination("Shop visual search", Screen.CommerceVisualSearch.route, "E-commerce"),
        Destination("Shop barcode", Screen.SharedBarcode.route, "E-commerce"),
        Destination("Shop shipping", Screen.CommerceShipping.route, "E-commerce"),
        Destination("Shop checkout", Screen.CommerceCheckout.route, "E-commerce"),
        Destination("Shop cart", Screen.CommerceCart.route, "E-commerce"),

        Destination("Health home", Screen.HealthHome.route, "Healthcare"),
        Destination("Nearby hospitals", Screen.HealthNearby.route, "Healthcare"),
        Destination("Prescription camera", Screen.HealthPrescription.route, "Healthcare"),
        Destination("Medical records", Screen.HealthRecords.route, "Healthcare"),

        Destination("Bank dashboard", Screen.Dashboard.route, "BFSI"),
        Destination("Deposit", Screen.Deposit.route, "BFSI"),
        Destination("Withdraw", Screen.Withdraw.route, "BFSI"),
        Destination("Profile", Screen.Profile.route, "BFSI"),
        Destination("ATM / branch", Screen.BfsiLocator.route, "BFSI"),
        Destination("Transfer", Screen.BfsiTransfer.route, "BFSI"),
        Destination("Bank profile photo", Screen.BfsiProfileSetup.route, "BFSI"),
        Destination("Bank KYC", Screen.KycVerification.route, "BFSI"),
        Destination("Bank OTP", Screen.PhoneOtp.route, "BFSI"),

        Destination("Travel home", Screen.TravelHome.route, "Travel"),
        Destination("Local attractions", Screen.TravelLocal.route, "Travel"),
        Destination("Scan passport", Screen.TravelPassport.route, "Travel"),
        Destination("Travel KYC", Screen.TravelKyc.route, "Travel"),
        Destination("Travel booking", Screen.TravelBooking.route, "Travel"),

        Destination("Shared profile photo", Screen.SharedProfilePhoto.route, "Shared"),
        Destination("Shared KYC upload", Screen.SharedKyc.route, "Shared")
    )

    val knownRoutes: Set<String> = destinations.map { it.route }.toSet()

    fun uriFor(route: String): String = "$SCHEME://${route.trim().trim('/')}"

    fun parse(uri: Uri?): String? {
        if (uri == null) return null
        val scheme = uri.scheme?.lowercase() ?: return null
        val https = scheme == "https" && uri.host.equals(HTTPS_HOST, true)
        if (scheme != SCHEME && !https) return null
        uri.getQueryParameter(QUERY_PAGE)?.trim('/')?.takeIf { it.isNotBlank() }?.let { return it }
        if (https) {
            return uri.path?.trim('/')?.takeIf { it.isNotBlank() }
        }
        val host = uri.host?.trim('/') ?: return null
        val path = uri.path?.trim('/') ?: ""
        val route = when {
            host.equals("open", true) -> path
            path.isBlank() -> host
            else -> "$host/$path"
        }.trim('/')
        return route.takeIf { it.isNotBlank() && it != "open" }
    }

    fun routeFrom(intent: Intent?): String? {
        if (intent == null) return null
        if (intent.action != Intent.ACTION_VIEW) return null
        return parse(intent.data)
    }

    private val onboardRoute = Regex(
        "^(register|onboard/profile|onboard/kyc|onboard/otp)/(ecommerce|healthcare|bfsi|travel)$"
    )

    fun isKnown(route: String): Boolean = route in knownRoutes || onboardRoute.matches(route)

    /** True when [route] can be used as NavHost startDestination (no filled path args). */
    fun isDirectStart(route: String): Boolean =
        route in knownRoutes && !onboardRoute.matches(route)

    fun viewIntent(routeOrUri: String, packageName: String): Intent {
        val uri = if ("://" in routeOrUri) Uri.parse(routeOrUri) else Uri.parse(uriFor(routeOrUri))
        return Intent(Intent.ACTION_VIEW, uri).apply { `package` = packageName }
    }
}
