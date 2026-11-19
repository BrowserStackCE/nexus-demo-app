import LocalAuthentication
import SwiftUI

enum BiometricHelper {
    static func authenticate(reason: String, completion: @escaping (Bool) -> Void) {
        let context = LAContext()
        var error: NSError?
        if context.canEvaluatePolicy(.deviceOwnerAuthenticationWithBiometrics, error: &error) {
            context.evaluatePolicy(.deviceOwnerAuthenticationWithBiometrics, localizedReason: reason) { ok, _ in
                DispatchQueue.main.async { completion(ok) }
            }
        } else if context.canEvaluatePolicy(.deviceOwnerAuthentication, error: &error) {
            context.evaluatePolicy(.deviceOwnerAuthentication, localizedReason: reason) { ok, _ in
                DispatchQueue.main.async { completion(ok) }
            }
        } else {
            DispatchQueue.main.async { completion(true) }
        }
    }
}

struct DebugHubView: View {
    @EnvironmentObject private var appState: AppState

    private let items: [(String, String, AppRoute)] = [
        ("Image injection", "Camera still + BS inject", .debugImage),
        ("Biometric test", "Face ID / Touch ID", .debugBiometric),
        ("Video injection", "Record clip (demo)", .debugVideo)
    ]

    var body: some View {
        DemoScaffold(title: "Standalone Demo Hub", onBack: { appState.route = .domainSelector }) {
            Text("Inject media in BrowserStack before opening camera flows.")
                .foregroundStyle(.secondary)
            ForEach(items, id: \.0) { item in
                Button { appState.route = item.2 } label: {
                    HStack {
                        VStack(alignment: .leading) {
                            Text(item.0).font(.headline)
                            Text(item.1).font(.caption).foregroundStyle(.secondary)
                        }
                        Spacer()
                        Image(systemName: "chevron.right")
                    }
                    .padding()
                    .background(.background)
                    .clipShape(RoundedRectangle(cornerRadius: 12))
                }
                .buttonStyle(.plain)
            }
        }
        .domainTheme(DomainTheme.master)
    }
}

struct DebugImageView: View {
    @EnvironmentObject private var appState: AppState
    @State private var showCamera = false
    @State private var capturedPath: String?

    var body: some View {
        DemoScaffold(title: "Image injection", onBack: { appState.route = .debugHub }) {
            if let capturedPath, let image = UIImage(contentsOfFile: capturedPath) {
                Image(uiImage: image).resizable().scaledToFit().frame(maxHeight: 200)
            }
            PrimaryButton(title: "Open camera") { showCamera = true }
        }
        .domainTheme(DomainTheme.master)
        .fullScreenCover(isPresented: $showCamera) {
            CameraCaptureView(title: "Image injection") { path in
                capturedPath = path
                showCamera = false
            }
        }
    }
}

struct DebugVideoView: View {
    @EnvironmentObject private var appState: AppState

    var body: some View {
        DemoScaffold(title: "Video injection", onBack: { appState.route = .debugHub }) {
            Text("Video record UI is available on Android. On iOS use image injection and camera preview for BrowserStack demos.")
                .foregroundStyle(.secondary)
        }
        .domainTheme(DomainTheme.master)
    }
}

struct DebugBiometricView: View {
    @EnvironmentObject private var appState: AppState
    @State private var status = "Tap to run biometric prompt."

    var body: some View {
        DemoScaffold(title: "Biometric test", onBack: { appState.route = .debugHub }) {
            Text(status).fontWeight(.semibold)
            PrimaryButton(title: "Run biometric prompt") {
                BiometricHelper.authenticate(reason: "Confirm with Face ID or Touch ID") { ok in
                    status = ok ? "Biometric success" : "Biometric cancelled"
                }
            }
        }
        .domainTheme(DomainTheme.master)
    }
}
