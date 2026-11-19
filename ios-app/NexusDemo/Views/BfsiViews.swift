import SwiftUI

struct BfsiDashboardView: View {
    @EnvironmentObject private var appState: AppState

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                HStack {
                    VStack(alignment: .leading) {
                        Text("Hello, \(appState.profile.username.isEmpty ? "User" : appState.profile.username)")
                            .font(.title2.bold())
                        Text(appState.branchLabel)
                            .foregroundStyle(Color.accentColor)
                    }
                    Spacer()
                    Image(systemName: "person.circle.fill")
                        .font(.system(size: 44))
                }

                balanceCard
                HStack(spacing: 12) {
                    PrimaryButton(title: "Deposit") { appState.route = .bfsiDeposit }
                    SecondaryButton(title: "Withdraw") { appState.route = .bfsiWithdraw }
                }
                HStack(spacing: 12) {
                    SecondaryButton(title: "ATM / Branch") { appState.route = .bfsiLocator }
                    PrimaryButton(title: "Transfer") { appState.route = .bfsiTransfer }
                }

                sharedTools(showBarcode: false)

                Text("Recent transactions").font(.headline)
                ForEach(appState.transactions) { tx in
                    HStack {
                        Text(tx.title)
                        Spacer()
                        Text(String(format: "%@$%.2f", tx.isCredit ? "+" : "-", tx.amount))
                            .foregroundStyle(tx.isCredit ? .green : .red)
                    }
                    .padding()
                    .background(.background)
                    .clipShape(RoundedRectangle(cornerRadius: 12))
                }
            }
            .padding(20)
        }
        .domainTheme(AppDomain.bfsi.theme)
        .onAppear { appState.loadTransactions() }
    }

    private var balanceCard: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text("Current balance").foregroundStyle(.white.opacity(0.85))
            Text(String(format: "$%.2f", appState.profile.balance))
                .font(.system(size: 36, weight: .bold))
                .foregroundStyle(.white)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(20)
        .background(AppDomain.bfsi.theme.primary)
        .clipShape(RoundedRectangle(cornerRadius: 16))
    }
}

struct AmountFlowView: View {
    @EnvironmentObject private var appState: AppState
    let title: String
    let actionLabel: String
    @State private var amount = ""

    var body: some View {
        DemoScaffold(title: title, onBack: { appState.route = .domainHome(.bfsi) }) {
            TextField("Amount", text: $amount)
                .textFieldStyle(.roundedBorder)
                .keyboardType(.decimalPad)
            PrimaryButton(title: actionLabel) {
                appState.route = .domainHome(.bfsi)
            }
        }
        .domainTheme(AppDomain.bfsi.theme)
    }
}

struct SharedToolsSection: View {
    @EnvironmentObject private var appState: AppState
    var showBarcode: Bool

    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text("Shared demo tools").font(.headline)
            if showBarcode {
                SecondaryButton(title: "Scan barcode") { appState.route = .commerceBarcode }
            }
            SecondaryButton(title: "Capture image") { appState.route = .bfsiProfile }
            SecondaryButton(title: "Upload Aadhaar / KYC") {
                appState.route = .onboardKyc(appState.selectedDomain)
            }
            SecondaryButton(title: "Change domain") { appState.goToSelector() }
        }
    }
}

@ViewBuilder
func sharedTools(showBarcode: Bool) -> some View {
    SharedToolsSection(showBarcode: showBarcode)
}
