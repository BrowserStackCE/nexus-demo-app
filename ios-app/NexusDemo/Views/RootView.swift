import SwiftUI

struct RootView: View {
    @EnvironmentObject private var appState: AppState

    var body: some View {
        NavigationStack {
            screen(for: appState.route)
        }
    }

    @ViewBuilder
    private func screen(for route: AppRoute) -> some View {
        switch route {
        case .splash:
            SplashView()
        case .domainSelector:
            DomainSelectorView()
        case .register(let domain):
            RegisterView(domain: domain)
        case .onboardProfile(let domain):
            ProfileSetupView(domain: domain, isOnboarding: true)
        case .onboardKyc(let domain):
            KycUploadView(domain: domain, isOnboarding: true)
        case .onboardOtp(let domain):
            OtpVerifyView(domain: domain, isOnboarding: true)
        case .domainHome(let domain):
            domainHome(for: domain)
        case .debugHub:
            DebugHubView()
        case .debugImage:
            DebugImageView()
        case .debugVideo:
            DebugVideoView()
        case .debugBiometric:
            DebugBiometricView()
        case .bfsiDeposit:
            AmountFlowView(title: "Deposit", actionLabel: "Deposit")
        case .bfsiWithdraw:
            AmountFlowView(title: "Withdraw", actionLabel: "Withdraw")
        case .bfsiProfile:
            ProfileSetupView(domain: .bfsi, isOnboarding: false)
        case .bfsiLocator:
            SimpleInfoView(title: "ATM / Branch Locator", message: "GPS branch: \(appState.branchLabel)")
        case .bfsiTransfer:
            SimpleInfoView(title: "Transfer", message: "Biometric transfer demo — authorize with Face ID / Touch ID.")
        case .commerceBarcode:
            BarcodeHubView()
        case .commerceCheckout:
            CheckoutView()
        case .commerceShipping:
            SimpleInfoView(title: "Shipping", message: "Location-based shipping estimate for your region.")
        case .commerceCart:
            CartView()
        case .healthNearby:
            SimpleInfoView(title: "Nearby Hospitals", message: "Hospitals near \(appState.branchLabel)")
        case .healthPrescription:
            CameraCaptureView(title: "Prescription", onCaptured: { _ in appState.route = .domainHome(.healthcare) })
        case .healthRecords:
            SimpleInfoView(title: "Medical Records", message: "Biometric-gated records view.")
        case .travelLocal:
            SimpleInfoView(title: "Local Attractions", message: "Weather and POIs for your destination.")
        case .travelPassport:
            CameraCaptureView(title: "Passport Scan", onCaptured: { _ in appState.route = .domainHome(.travel) })
        case .travelBooking:
            CheckoutView()
        }
    }

    @ViewBuilder
    private func domainHome(for domain: AppDomain) -> some View {
        switch domain {
        case .bfsi:
            BfsiDashboardView()
        case .ecommerce:
            CommerceHomeView()
        case .healthcare:
            HealthcareHomeView()
        case .travel:
            TravelHomeView()
        }
    }
}

struct DemoScaffold<Content: View>: View {
    let title: String
    var onBack: (() -> Void)?
    @ViewBuilder let content: Content

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                if let onBack {
                    Button(action: onBack) {
                        Label("Back", systemImage: "chevron.left")
                    }
                }
                Text(title)
                    .font(.largeTitle.bold())
                content
            }
            .padding(20)
        }
    }
}

struct PrimaryButton: View {
    let title: String
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            Text(title)
                .fontWeight(.semibold)
                .frame(maxWidth: .infinity)
                .padding()
                .background(Color.accentColor)
                .foregroundStyle(.white)
                .clipShape(RoundedRectangle(cornerRadius: 12))
        }
    }
}

struct SecondaryButton: View {
    let title: String
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            Text(title)
                .fontWeight(.semibold)
                .frame(maxWidth: .infinity)
                .padding()
                .overlay(RoundedRectangle(cornerRadius: 12).stroke(Color.accentColor))
        }
    }
}

struct SimpleInfoView: View {
    @EnvironmentObject private var appState: AppState
    let title: String
    let message: String

    var body: some View {
        DemoScaffold(title: title, onBack: { appState.route = .domainHome(appState.selectedDomain) }) {
            Text(message)
                .foregroundStyle(.secondary)
        }
        .domainTheme(appState.selectedDomain.theme)
    }
}
