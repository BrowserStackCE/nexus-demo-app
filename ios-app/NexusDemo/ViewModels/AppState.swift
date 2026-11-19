import Foundation
import SwiftUI

@MainActor
final class AppState: ObservableObject {
    @Published var route: AppRoute = .splash
    @Published var profile = UserProfile()
    @Published var selectedDomain: AppDomain = .bfsi
    @Published var lastBarcodeRaw: String = ""
    @Published var lastBarcodeFormat: String = ""
    @Published var cartItem: CartItem?
    @Published var branchLabel: String = "DemoBank (Loading…)"
    @Published var transactions: [Transaction] = []
    @Published var statusMessage: String?

    let sampleTransactions: [Transaction] = [
        Transaction(id: 1, title: "Salary deposit", amount: 3200, isCredit: true),
        Transaction(id: 2, title: "Grocery Mart", amount: 84.5, isCredit: false),
        Transaction(id: 3, title: "Transfer received", amount: 250, isCredit: true),
        Transaction(id: 4, title: "Utility bill", amount: 62.25, isCredit: false)
    ]

    let catalog: [CartItem] = [
        CartItem(name: "Aether Wireless Buds", sku: "NX-BUD-01", price: 129),
        CartItem(name: "Nimbus Running Shoes", sku: "NX-SHOE-02", price: 98),
        CartItem(name: "Lumen Desk Lamp", sku: "NX-LAMP-03", price: 64),
        CartItem(name: "Cascade Water Bottle", sku: "NX-BTL-04", price: 28)
    ]

    func finishSplash() {
        if profile.isOnboardingComplete {
            selectedDomain = AppDomain(rawValue: profile.selectedDomainId) ?? .bfsi
            route = .domainHome(selectedDomain)
        } else {
            route = .domainSelector
        }
    }

    func selectDomain(_ domain: AppDomain) {
        selectedDomain = domain
        profile.selectedDomainId = domain.rawValue
        if profile.isOnboardingComplete {
            route = .domainHome(domain)
        } else {
            route = .register(domain)
        }
    }

    func completeRegistration(name: String, email: String) {
        profile.username = name
        profile.email = email
        route = .onboardProfile(selectedDomain)
    }

    func saveProfileImage(_ path: String?) {
        profile.profileImagePath = path
        route = .onboardKyc(selectedDomain)
    }

    func completeKyc() {
        route = .onboardOtp(selectedDomain)
    }

    func verifyOtp(_ code: String) -> Bool {
        guard code == "1234" else { return false }
        profile.isOnboardingComplete = true
        route = .domainHome(selectedDomain)
        return true
    }

    func loadTransactions() {
        transactions = sampleTransactions
        branchLabel = "DemoBank (California)"
    }

    func setScannedBarcode(raw: String, format: String) {
        lastBarcodeRaw = raw
        lastBarcodeFormat = format
    }

    func setCartItem(_ item: CartItem) {
        cartItem = item
    }

    func goToSelector() {
        route = .domainSelector
    }

    func openStandalone() {
        route = .debugHub
    }
}

enum AppRoute: Hashable {
    case splash
    case domainSelector
    case register(AppDomain)
    case onboardProfile(AppDomain)
    case onboardKyc(AppDomain)
    case onboardOtp(AppDomain)
    case domainHome(AppDomain)
    case debugHub
    case debugImage
    case debugVideo
    case debugBiometric
    case bfsiDeposit
    case bfsiWithdraw
    case bfsiProfile
    case bfsiLocator
    case bfsiTransfer
    case commerceBarcode
    case commerceCheckout
    case commerceShipping
    case commerceCart
    case healthNearby
    case healthPrescription
    case healthRecords
    case travelLocal
    case travelPassport
    case travelBooking
}
