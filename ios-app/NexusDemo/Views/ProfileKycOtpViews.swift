import SwiftUI
import PhotosUI

struct ProfileSetupView: View {
    @EnvironmentObject private var appState: AppState
    let domain: AppDomain
    let isOnboarding: Bool
    @State private var showCamera = false
    @State private var capturedPath: String?
    @State private var pickerItem: PhotosPickerItem?

    var body: some View {
        DemoScaffold(
            title: "Profile photo",
            onBack: isOnboarding ? nil : { appState.route = .domainHome(domain) }
        ) {
            Text("Capture a profile photo or upload from gallery.")
                .foregroundStyle(.secondary)

            if let capturedPath, let uiImage = UIImage(contentsOfFile: capturedPath) {
                Image(uiImage: uiImage)
                    .resizable()
                    .scaledToFill()
                    .frame(width: 120, height: 120)
                    .clipShape(Circle())
            } else {
                Image(systemName: "person.circle.fill")
                    .font(.system(size: 80))
                    .foregroundStyle(.secondary)
            }

            PrimaryButton(title: "Open camera") { showCamera = true }
            PhotosPicker(selection: $pickerItem, matching: .images) {
                Text("Upload gallery")
                    .frame(maxWidth: .infinity)
                    .padding()
                    .overlay(RoundedRectangle(cornerRadius: 12).stroke(Color.accentColor))
            }
            .onChange(of: pickerItem) { newItem in
                Task {
                    if let data = try? await newItem?.loadTransferable(type: Data.self),
                       let path = saveImageData(data) {
                        capturedPath = path
                    }
                }
            }

            if isOnboarding {
                PrimaryButton(title: "Continue") {
                    appState.saveProfileImage(capturedPath)
                }
            }
        }
        .domainTheme(domain.theme)
        .fullScreenCover(isPresented: $showCamera) {
            CameraCaptureView(title: "Profile photo") { path in
                capturedPath = path
                showCamera = false
            }
        }
    }

    private func saveImageData(_ data: Data) -> String? {
        let url = FileManager.default.temporaryDirectory.appendingPathComponent("profile_\(UUID().uuidString).jpg")
        try? data.write(to: url)
        return url.path
    }
}

struct KycUploadView: View {
    @EnvironmentObject private var appState: AppState
    let domain: AppDomain
    let isOnboarding: Bool
    @State private var uploadedName = ""

    var body: some View {
        DemoScaffold(title: "KYC upload", onBack: isOnboarding ? nil : { appState.route = .domainHome(domain) }) {
            Text("Upload Aadhaar / ID document (PDF or image).")
                .foregroundStyle(.secondary)
            PrimaryButton(title: "Simulate document upload") {
                uploadedName = "aadhaar_sample.pdf"
            }
            if !uploadedName.isEmpty {
                Text("Uploaded: \(uploadedName)")
                    .foregroundStyle(.green)
            }
            if isOnboarding {
                PrimaryButton(title: "Continue") { appState.completeKyc() }
            }
        }
        .domainTheme(domain.theme)
    }
}

struct OtpVerifyView: View {
    @EnvironmentObject private var appState: AppState
    let domain: AppDomain
    let isOnboarding: Bool
    @State private var phone = "+1 555 0100"
    @State private var otp = ""
    @State private var error: String?

    var body: some View {
        DemoScaffold(title: "Phone OTP", onBack: isOnboarding ? nil : { appState.route = .domainHome(domain) }) {
            Text("Demo OTP is always 1234")
                .foregroundStyle(.secondary)
            TextField("Phone number", text: $phone)
                .textFieldStyle(.roundedBorder)
            TextField("4-digit OTP", text: $otp)
                .textFieldStyle(.roundedBorder)
                .keyboardType(.numberPad)
            if let error {
                Text(error).foregroundStyle(.red)
            }
            PrimaryButton(title: "Verify OTP") {
                if appState.verifyOtp(otp) {
                    error = nil
                } else {
                    error = "Invalid OTP — use 1234"
                }
            }
        }
        .domainTheme(domain.theme)
    }
}
