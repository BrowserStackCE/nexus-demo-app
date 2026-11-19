import SwiftUI

enum AppDomain: String, CaseIterable, Identifiable, Codable {
    case ecommerce
    case healthcare
    case bfsi
    case travel

    var id: String { rawValue }

    var title: String {
        switch self {
        case .ecommerce: return "E-commerce"
        case .healthcare: return "Healthcare"
        case .bfsi: return "BFSI Banking"
        case .travel: return "Travel"
        }
    }

    var subtitle: String {
        switch self {
        case .ecommerce: return "Shop, barcode scan, checkout"
        case .healthcare: return "Records, prescriptions, hospitals"
        case .bfsi: return "Banking, transfers, branch locator"
        case .travel: return "Bookings, passport, attractions"
        }
    }

    var icon: String {
        switch self {
        case .ecommerce: return "bag.fill"
        case .healthcare: return "cross.case.fill"
        case .bfsi: return "building.columns.fill"
        case .travel: return "airplane"
        }
    }

    var theme: DomainTheme { DomainTheme.forDomain(self) }
}

struct UserProfile: Codable {
    var username: String = ""
    var email: String = ""
    var balance: Double = 1250.0
    var profileImagePath: String?
    var selectedDomainId: String = AppDomain.bfsi.rawValue
    var isOnboardingComplete: Bool = false
}

struct Transaction: Identifiable {
    let id: Int
    let title: String
    let amount: Double
    let isCredit: Bool
}

struct CartItem: Identifiable {
    let id = UUID()
    let name: String
    let sku: String
    let price: Double
}
