package com.demobank.app.tests

import androidx.annotation.StringRes
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isEnabled
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry
import androidx.test.runner.lifecycle.Stage

/*
 * Small helpers used by the tests: wait for something, tap it, type into it.
 *
 * Words used below:
 *   "node"    = one thing on screen (a button, a text, a text field…)
 *   "matcher" = a description of the node we want, e.g. button("Next")
 */

/** How long to wait for anything (screens, camera, network calls, GPS). */
const val TIMEOUT_MS = 60_000L

/** The app's text for a string resource, e.g. str(R.string.next) → "Next". */
fun str(@StringRes id: Int, vararg args: Any): String {
    val instrumentation = InstrumentationRegistry.getInstrumentation()
    var text: String? = null
    // Read it from the screen that is showing, so it is in the language the app is using.
    instrumentation.runOnMainSync {
        text = ActivityLifecycleMonitorRegistry.getInstance()
            .getActivitiesInStage(Stage.RESUMED).firstOrNull()
            ?.getString(id, *args)
    }
    return text ?: instrumentation.targetContext.getString(id, *args)
}

/** True if something matching [matcher] is on screen right now. */
fun ComposeTestRule.exists(matcher: SemanticsMatcher): Boolean = runCatching {
    onAllNodes(matcher).fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty()
}.getOrDefault(false)

/** Waits until something matching [matcher] is on screen. */
fun ComposeTestRule.waitFor(matcher: SemanticsMatcher): SemanticsNodeInteraction {
    // waitUntil (not Thread.sleep) also lets the app's own timers, like the splash screen, run.
    waitUntil("${matcher.description} is shown", TIMEOUT_MS) { exists(matcher) }
    return onAllNodes(matcher).onFirst()
}

/** Waits until nothing matching [matcher] is on screen any more. */
fun ComposeTestRule.waitUntilGone(matcher: SemanticsMatcher) {
    waitUntil("${matcher.description} is gone", TIMEOUT_MS) { !exists(matcher) }
}

/** Waits for the node to be shown and enabled, scrolls to it, and taps it. */
fun ComposeTestRule.tap(matcher: SemanticsMatcher) {
    waitUntil("${matcher.description} is enabled", TIMEOUT_MS) { exists(matcher and isEnabled()) }
    onAllNodes(matcher and isEnabled()).onFirst().apply {
        runCatching { performScrollTo() } // only works inside scrollable screens; fine to skip
        performClick()
    }
}

/** Replaces the text in the text field matching [matcher]. */
fun ComposeTestRule.type(matcher: SemanticsMatcher, text: String) {
    waitFor(matcher).apply {
        performTextClearance()
        performTextInput(text)
    }
}

/** Taps the back arrow in the top bar. */
fun ComposeTestRule.tapBack() = tap(hasContentDescription("Back") and hasClickAction())

// ── Matchers ────────────────────────────────────────────────────────────────

/** A button (or anything clickable) with exactly this text. */
fun button(text: String): SemanticsMatcher = hasText(text) and hasClickAction()

/** A text that starts with [prefix], e.g. "Receipt saved:". */
fun textStartsWith(prefix: String): SemanticsMatcher =
    SemanticsMatcher("text starts with '$prefix'") { node ->
        node.config.getOrNull(SemanticsProperties.Text).orEmpty().any { it.text.startsWith(prefix) }
    }

/** A text that fully matches [regex]. */
fun textMatches(regex: Regex): SemanticsMatcher =
    SemanticsMatcher("text matches /${regex.pattern}/") { node ->
        node.config.getOrNull(SemanticsProperties.Text).orEmpty().any { regex.matches(it.text) }
    }

/** Money as the app shows it: 64.0 → "$64.00". */
fun money(amount: Double): String = "$" + "%.2f".format(amount)
