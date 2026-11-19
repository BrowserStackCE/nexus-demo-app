import SwiftUI

struct CommerceHomeView: View {
    @EnvironmentObject private var appState: AppState

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                Text("Featured products")
                    .font(.largeTitle.bold())
                Text("Shop demo with barcode scan and checkout.")
                    .foregroundStyle(.secondary)

                SecondaryButton(title: "Visual search / barcode") {
                    appState.route = .commerceBarcode
                }
                SecondaryButton(title: "Calculate shipping") {
                    appState.route = .commerceShipping
                }

                ForEach(appState.catalog) { product in
                    HStack {
                        VStack(alignment: .leading) {
                            Text(product.sku).font(.caption).foregroundStyle(.secondary)
                            Text(product.name).fontWeight(.semibold)
                            Text(String(format: "$%.0f", product.price))
                        }
                        Spacer()
                        Button("Buy") {
                            appState.setCartItem(product)
                            appState.route = .commerceCheckout
                        }
                        .buttonStyle(.borderedProminent)
                    }
                    .padding()
                    .background(.background)
                    .clipShape(RoundedRectangle(cornerRadius: 12))
                }

                sharedTools(showBarcode: true)
            }
            .padding(20)
        }
        .domainTheme(AppDomain.ecommerce.theme)
    }
}

struct BarcodeHubView: View {
    @EnvironmentObject private var appState: AppState
    @State private var showScanner = false

    var body: some View {
        DemoScaffold(title: "Barcode scanner", onBack: { appState.route = .domainHome(.ecommerce) }) {
            Text("E-commerce only — inject a barcode image in BrowserStack before opening the scanner.")
                .foregroundStyle(.secondary)

            if !appState.lastBarcodeRaw.isEmpty {
                Text("Barcode scanned").font(.headline)
                Text(appState.lastBarcodeRaw).font(.title3.bold())
                Text("Format: \(appState.lastBarcodeFormat)")
                    .foregroundStyle(.secondary)
                PrimaryButton(title: "Add sample product to cart") {
                    let item = CartItem(name: "Nexus Sample Barcode Pack", sku: appState.lastBarcodeRaw, price: 19.99)
                    appState.setCartItem(item)
                    appState.route = .commerceCheckout
                }
            } else {
                Text("No barcode read yet").foregroundStyle(.secondary)
            }

            PrimaryButton(title: "Open barcode scanner") { showScanner = true }
        }
        .domainTheme(AppDomain.ecommerce.theme)
        .fullScreenCover(isPresented: $showScanner) {
            BarcodeScannerView { raw, format in
                appState.setScannedBarcode(raw: raw, format: format)
                showScanner = false
            }
        }
    }
}

struct CheckoutView: View {
    @EnvironmentObject private var appState: AppState

    var body: some View {
        DemoScaffold(title: "Checkout", onBack: { appState.route = .domainHome(appState.selectedDomain) }) {
            if let item = appState.cartItem {
                Text(item.name).font(.headline)
                Text("SKU: \(item.sku)")
                Text(String(format: "$%.2f", item.price)).font(.title2.bold())
            }
            PrimaryButton(title: "Authorize with biometrics") {
                BiometricHelper.authenticate(reason: "Confirm checkout") { ok in
                    if ok { appState.route = .commerceCart }
                }
            }
        }
        .domainTheme(AppDomain.ecommerce.theme)
    }
}

struct CartView: View {
    @EnvironmentObject private var appState: AppState

    var body: some View {
        DemoScaffold(title: "Order complete", onBack: { appState.route = .domainHome(.ecommerce) }) {
            Text("Payment authorized. Receipt saved to Downloads (demo).")
                .foregroundStyle(.secondary)
            if let item = appState.cartItem {
                Text("\(item.name) — \(item.sku)")
            }
        }
        .domainTheme(AppDomain.ecommerce.theme)
    }
}

struct HealthcareHomeView: View {
    @EnvironmentObject private var appState: AppState

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 12) {
                Text("Patient home").font(.largeTitle.bold())
                PrimaryButton(title: "Find hospitals") { appState.route = .healthNearby }
                SecondaryButton(title: "Upload prescription") { appState.route = .healthPrescription }
                SecondaryButton(title: "Medical records") { appState.route = .healthRecords }
                sharedTools(showBarcode: false)
            }
            .padding(20)
        }
        .domainTheme(AppDomain.healthcare.theme)
    }
}

struct TravelHomeView: View {
    @EnvironmentObject private var appState: AppState
    @State private var destination = "Kyoto"

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 12) {
                Text("Where next?").font(.largeTitle.bold())
                TextField("Destination", text: $destination)
                    .textFieldStyle(.roundedBorder)
                SecondaryButton(title: "Local attractions") { appState.route = .travelLocal }
                SecondaryButton(title: "Scan passport") { appState.route = .travelPassport }
                PrimaryButton(title: "Checkout booking") { appState.route = .travelBooking }
                sharedTools(showBarcode: false)
            }
            .padding(20)
        }
        .domainTheme(AppDomain.travel.theme)
    }
}
