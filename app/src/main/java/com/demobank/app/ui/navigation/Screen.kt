package com.demobank.app.ui.navigation

import com.demobank.app.ui.theme.AppDomain

/**
 * App-wide routes.
 *
 * Master: Splash → Domain Selector → Register → Profile photo → KYC → OTP → Domain home
 *
 * Every domain runs the same BFSI-class onboarding, then domain-specific tools.
 */
sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object DomainSelector : Screen("domain_selector")
    data object Register : Screen("register/{domain}") {
        fun create(domain: AppDomain) = "register/${domain.id}"
    }
    data object OnboardProfile : Screen("onboard/profile/{domain}") {
        fun create(domain: AppDomain) = "onboard/profile/${domain.id}"
    }
    data object OnboardKyc : Screen("onboard/kyc/{domain}") {
        fun create(domain: AppDomain) = "onboard/kyc/${domain.id}"
    }
    data object OnboardOtp : Screen("onboard/otp/{domain}") {
        fun create(domain: AppDomain) = "onboard/otp/${domain.id}"
    }
    data object SharedBarcode : Screen("shared/barcode")
    data object SharedProfilePhoto : Screen("shared/profile_photo")
    data object SharedKyc : Screen("shared/kyc")

    data object DebugHub : Screen("debug/hub")
    data object DebugImage : Screen("debug/image")
    data object DebugBiometric : Screen("debug/biometric")
    data object DebugVideo : Screen("debug/video")
    data object DebugFiles : Screen("debug/files")
    data object DebugAudio : Screen("debug/audio")
    data object DebugBarcode : Screen("debug/barcode")
    data object DebugGeoIp : Screen("debug/geo")
    data object DebugNetwork : Screen("debug/network")
    data object DebugGps : Screen("debug/gps")
    data object DebugOtp : Screen("debug/otp")
    data object DebugDeepLink : Screen("debug/deeplink")

    // ── E-commerce ─────────────────────────────────────────────────────────
    data object CommerceHome : Screen("ecommerce/home")
    data object CommerceVisualSearch : Screen("ecommerce/visual_search")
    data object CommerceShipping : Screen("ecommerce/shipping")
    data object CommerceCheckout : Screen("ecommerce/checkout")
    data object CommerceCart : Screen("ecommerce/cart")

    // ── Healthcare ─────────────────────────────────────────────────────────
    data object HealthHome : Screen("healthcare/home")
    data object HealthNearby : Screen("healthcare/nearby")
    data object HealthPrescription : Screen("healthcare/prescription")
    data object HealthRecords : Screen("healthcare/records")

    // ── BFSI (existing flow) ───────────────────────────────────────────────
    data object BfsiLogin : Screen("bfsi/login")
    data object BfsiProfileSetup : Screen("bfsi/profile_setup")
    data object KycVerification : Screen("bfsi/kyc")
    data object PhoneOtp : Screen("bfsi/otp")
    data object Dashboard : Screen("bfsi/dashboard")
    data object Deposit : Screen("bfsi/deposit")
    data object Withdraw : Screen("bfsi/withdraw")
    data object Profile : Screen("bfsi/profile")
    data object BfsiLocator : Screen("bfsi/locator")
    data object BfsiTransfer : Screen("bfsi/transfer")

    // Legacy aliases used by older call sites
    data object Login : Screen("bfsi/login")
    data object ProfileSetup : Screen("bfsi/profile_setup")

    // ── Travel ─────────────────────────────────────────────────────────────
    data object TravelHome : Screen("travel/home")
    data object TravelLocal : Screen("travel/local")
    data object TravelPassport : Screen("travel/passport")
    data object TravelKyc : Screen("travel/kyc")
    data object TravelBooking : Screen("travel/booking")
}
