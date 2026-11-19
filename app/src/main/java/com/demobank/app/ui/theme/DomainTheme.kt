package com.demobank.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.demobank.app.ui.demo.LocalDemoMode

val LocalAppDomain = staticCompositionLocalOf { AppDomain.BFSI }

// ── Master (landing / splash) ──────────────────────────────────────────────
private val MasterLight = lightColorScheme(
    primary = Color(0xFF1B1F3B),
    onPrimary = Color.White,
    secondary = Color(0xFF6C63FF),
    onSecondary = Color.White,
    background = Color(0xFFF4F5FB),
    surface = Color.White,
    onBackground = Color(0xFF12141A),
    onSurface = Color(0xFF12141A)
)

// ── E-commerce: vibrant orange / purple ────────────────────────────────────
private val CommerceLight = lightColorScheme(
    primary = Color(0xFFE85D04),
    onPrimary = Color.White,
    secondary = Color(0xFF7B2CBF),
    onSecondary = Color.White,
    tertiary = Color(0xFFFFB703),
    background = Color(0xFFFFF8F3),
    surface = Color.White,
    onBackground = Color(0xFF1C140E),
    onSurface = Color(0xFF1C140E)
)

private val CommerceDark = darkColorScheme(
    primary = Color(0xFFFF8A3D),
    onPrimary = Color(0xFF3A1600),
    secondary = Color(0xFFC77DFF),
    background = Color(0xFF1A1210),
    surface = Color(0xFF261A16)
)

// ── Healthcare: calm teal / light blue ─────────────────────────────────────
private val HealthLight = lightColorScheme(
    primary = Color(0xFF0D9488),
    onPrimary = Color.White,
    secondary = Color(0xFF38BDF8),
    onSecondary = Color(0xFF062033),
    background = Color(0xFFF0FDFA),
    surface = Color.White,
    onBackground = Color(0xFF134E4A),
    onSurface = Color(0xFF134E4A)
)

private val HealthDark = darkColorScheme(
    primary = Color(0xFF2DD4BF),
    onPrimary = Color(0xFF042F2E),
    secondary = Color(0xFF7DD3FC),
    background = Color(0xFF0B1C1A),
    surface = Color(0xFF12302C)
)

// ── BFSI: navy / gold, corporate ───────────────────────────────────────────
private val BfsiLight = lightColorScheme(
    primary = Color(0xFF0B3D91),
    onPrimary = Color.White,
    secondary = Color(0xFFC9A227),
    onSecondary = Color(0xFF1A1400),
    background = Color(0xFFF5F7FB),
    surface = Color.White,
    onBackground = Color(0xFF1A1C1E),
    onSurface = Color(0xFF1A1C1E)
)

private val BfsiDark = darkColorScheme(
    primary = Color(0xFF90CAF9),
    onPrimary = Color(0xFF003258),
    secondary = Color(0xFFE0C35A),
    background = Color(0xFF121417),
    surface = Color(0xFF1C1F24)
)

// ── Travel: coral / turquoise, visual ──────────────────────────────────────
private val TravelLight = lightColorScheme(
    primary = Color(0xFFE85A4F),
    onPrimary = Color.White,
    secondary = Color(0xFF14B8A6),
    onSecondary = Color.White,
    background = Color(0xFFFFF6F4),
    surface = Color.White,
    onBackground = Color(0xFF2B1210),
    onSurface = Color(0xFF2B1210)
)

private val TravelDark = darkColorScheme(
    primary = Color(0xFFFF8A80),
    onPrimary = Color(0xFF4A100C),
    secondary = Color(0xFF5EEAD4),
    background = Color(0xFF1A1010),
    surface = Color(0xFF2A1816)
)

fun domainColorScheme(domain: AppDomain, darkTheme: Boolean): ColorScheme = when (domain) {
    AppDomain.ECOMMERCE -> if (darkTheme) CommerceDark else CommerceLight
    AppDomain.HEALTHCARE -> if (darkTheme) HealthDark else HealthLight
    AppDomain.BFSI -> if (darkTheme) BfsiDark else BfsiLight
    AppDomain.TRAVEL -> if (darkTheme) TravelDark else TravelLight
}

private val VisualLight = lightColorScheme(
    primary = Color(0xFFD946EF),
    onPrimary = Color.White,
    secondary = Color(0xFF22C55E),
    onSecondary = Color(0xFF052E16),
    tertiary = Color(0xFFFACC15),
    background = Color(0xFF1A0533),
    surface = Color(0xFF3B0764),
    onBackground = Color(0xFFFDF4FF),
    onSurface = Color(0xFFFDF4FF),
    surfaceVariant = Color(0xFF6B21A8),
    onSurfaceVariant = Color(0xFFF5D0FE)
)

private val VisualDark = darkColorScheme(
    primary = Color(0xFFE879F9),
    onPrimary = Color(0xFF4A044E),
    secondary = Color(0xFF4ADE80),
    background = Color(0xFF0F0218),
    surface = Color(0xFF2E1064),
    onBackground = Color(0xFFFDF4FF),
    onSurface = Color(0xFFFDF4FF)
)

@Composable
private fun activeScheme(base: ColorScheme, darkTheme: Boolean): ColorScheme {
    return if (LocalDemoMode.current.visualDiffEnabled) {
        if (darkTheme) VisualDark else VisualLight
    } else base
}

@Composable
fun MasterTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val base = if (darkTheme) {
        darkColorScheme(
            primary = Color(0xFFB4B0FF),
            secondary = Color(0xFF6C63FF),
            background = Color(0xFF101218),
            surface = Color(0xFF181B24)
        )
    } else MasterLight
    MaterialTheme(
        colorScheme = activeScheme(base, darkTheme),
        content = content
    )
}

/**
 * Applies the selected domain palette to all child screens.
 */
@Composable
fun DomainTheme(
    domain: AppDomain,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalAppDomain provides domain) {
        MaterialTheme(
            colorScheme = activeScheme(domainColorScheme(domain, darkTheme), darkTheme),
            content = content
        )
    }
}

/** Back-compat wrapper used by existing BFSI screens. */
@Composable
fun DemoBankTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    DomainTheme(domain = AppDomain.BFSI, darkTheme = darkTheme, content = content)
}
