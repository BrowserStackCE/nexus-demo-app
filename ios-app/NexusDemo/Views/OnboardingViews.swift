import SwiftUI

struct SplashView: View {
    @EnvironmentObject private var appState: AppState

    var body: some View {
        ZStack {
            DomainTheme.master.background.ignoresSafeArea()
            VStack(spacing: 16) {
                Image(systemName: "sparkles")
                    .font(.system(size: 56))
                    .foregroundStyle(DomainTheme.master.secondary)
                Text("Nexus Demo")
                    .font(.largeTitle.bold())
                Text("Multi-domain testing showcase")
                    .foregroundStyle(.secondary)
            }
        }
        .onAppear {
            DispatchQueue.main.asyncAfter(deadline: .now() + 1.2) {
                appState.finishSplash()
            }
        }
    }
}

struct DomainSelectorView: View {
    @EnvironmentObject private var appState: AppState

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 20) {
                Text("Choose a domain")
                    .font(.largeTitle.bold())
                Text("Each domain runs the same onboarding, then domain-specific demo tools.")
                    .foregroundStyle(.secondary)

                ForEach(AppDomain.allCases) { domain in
                    Button { appState.selectDomain(domain) } label: {
                        HStack(spacing: 16) {
                            Image(systemName: domain.icon)
                                .font(.title2)
                                .frame(width: 44, height: 44)
                                .background(domain.theme.primary.opacity(0.15))
                                .clipShape(RoundedRectangle(cornerRadius: 12))
                            VStack(alignment: .leading, spacing: 4) {
                                Text(domain.title).font(.headline)
                                Text(domain.subtitle).font(.caption).foregroundStyle(.secondary)
                            }
                            Spacer()
                            Image(systemName: "chevron.right")
                                .foregroundStyle(.secondary)
                        }
                        .padding()
                        .background(.background)
                        .clipShape(RoundedRectangle(cornerRadius: 16))
                        .shadow(color: .black.opacity(0.06), radius: 8, y: 2)
                    }
                    .buttonStyle(.plain)
                }

                Button(action: { appState.openStandalone() }) {
                    HStack {
                        Image(systemName: "play.circle.fill")
                        Text("Standalone Demo Hub")
                            .fontWeight(.semibold)
                    }
                    .frame(maxWidth: .infinity)
                    .padding()
                    .background(DomainTheme.master.secondary.opacity(0.15))
                    .clipShape(RoundedRectangle(cornerRadius: 16))
                }
                .buttonStyle(.plain)
            }
            .padding(20)
        }
        .domainTheme(DomainTheme.master)
    }
}

struct RegisterView: View {
    @EnvironmentObject private var appState: AppState
    let domain: AppDomain
    @State private var name = ""
    @State private var email = ""
    @State private var password = ""

    var body: some View {
        DemoScaffold(title: "Create account", onBack: { appState.route = .domainSelector }) {
            Text("Register for \(domain.title)")
                .foregroundStyle(.secondary)
            TextField("Full name", text: $name)
                .textFieldStyle(.roundedBorder)
            TextField("Email", text: $email)
                .textFieldStyle(.roundedBorder)
                .textInputAutocapitalization(.never)
                .keyboardType(.emailAddress)
            SecureField("Password", text: $password)
                .textFieldStyle(.roundedBorder)
            PrimaryButton(title: "Continue") {
                appState.completeRegistration(name: name.isEmpty ? "Demo User" : name, email: email)
            }
        }
        .domainTheme(domain.theme)
    }
}
