package com.demobank.app.ui.demo

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import com.demobank.app.ui.testing.TestTags
import com.demobank.app.ui.testing.testHook

data class DemoModeState(
    val visualDiffEnabled: Boolean = false,
    val selfHealEnabled: Boolean = false
)

val LocalDemoMode = staticCompositionLocalOf { DemoModeState() }

@Composable
fun Modifier.depositLocator(): Modifier {
    val healed = LocalDemoMode.current.selfHealEnabled
    return testHook(if (healed) TestTags.DEPOSIT_HEALED else TestTags.DEPOSIT)
}

@Composable
fun Modifier.captureLocator(): Modifier {
    val healed = LocalDemoMode.current.selfHealEnabled
    return testHook(if (healed) TestTags.CAMERA_CAPTURE_HEALED else TestTags.CAMERA_CAPTURE)
}

@Composable
fun Modifier.confirmDepositLocator(): Modifier {
    val healed = LocalDemoMode.current.selfHealEnabled
    return testHook(if (healed) TestTags.CONFIRM_DEPOSIT_HEALED else TestTags.CONFIRM_DEPOSIT)
}
