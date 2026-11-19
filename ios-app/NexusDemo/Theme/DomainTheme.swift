import SwiftUI

struct DomainTheme {
    let primary: Color
    let secondary: Color
    let background: Color

    static let master = DomainTheme(
        primary: Color(red: 0.106, green: 0.122, blue: 0.231),
        secondary: Color(red: 0.424, green: 0.388, blue: 1.0),
        background: Color(red: 0.957, green: 0.961, blue: 0.984)
    )

    static func forDomain(_ domain: AppDomain) -> DomainTheme {
        switch domain {
        case .ecommerce:
            return DomainTheme(
                primary: Color(red: 0.910, green: 0.365, blue: 0.016),
                secondary: Color(red: 0.482, green: 0.173, blue: 0.749),
                background: Color(red: 1.0, green: 0.973, blue: 0.953)
            )
        case .healthcare:
            return DomainTheme(
                primary: Color(red: 0.051, green: 0.580, blue: 0.533),
                secondary: Color(red: 0.220, green: 0.741, blue: 0.973),
                background: Color(red: 0.941, green: 0.992, blue: 0.980)
            )
        case .bfsi:
            return DomainTheme(
                primary: Color(red: 0.043, green: 0.239, blue: 0.569),
                secondary: Color(red: 0.788, green: 0.635, blue: 0.153),
                background: Color(red: 0.961, green: 0.969, blue: 0.984)
            )
        case .travel:
            return DomainTheme(
                primary: Color(red: 0.910, green: 0.353, blue: 0.310),
                secondary: Color(red: 0.078, green: 0.722, blue: 0.651),
                background: Color(red: 1.0, green: 0.965, blue: 0.957)
            )
        }
    }
}

struct DomainThemeModifier: ViewModifier {
    let theme: DomainTheme

    func body(content: Content) -> some View {
        content
            .tint(theme.primary)
            .background(theme.background.ignoresSafeArea())
    }
}

extension View {
    func domainTheme(_ theme: DomainTheme) -> some View {
        modifier(DomainThemeModifier(theme: theme))
    }
}
