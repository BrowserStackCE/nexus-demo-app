package com.demobank.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.demobank.app.ui.demo.DemoModeState
import com.demobank.app.ui.demo.LocalDemoMode
import com.demobank.app.ui.navigation.AppNavHost
import com.demobank.app.ui.navigation.DeepLinks
import com.demobank.app.ui.navigation.Screen
import com.demobank.app.ui.shared.NetworkAwareApp
import com.demobank.app.ui.theme.MasterTheme
import com.demobank.app.viewmodel.DemoBankViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** AppCompatActivity required for per-app locales + BiometricPrompt. */
class MainActivity : AppCompatActivity() {

    private val viewModel: DemoBankViewModel by viewModels()
    private val _deepLinkRoute = MutableStateFlow<String?>(null)
    val deepLinkRoute: StateFlow<String?> = _deepLinkRoute.asStateFlow()

    @OptIn(ExperimentalComposeUiApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val launchRoute = if (savedInstanceState == null) {
            DeepLinks.routeFrom(intent)?.takeIf { DeepLinks.isKnown(it) }
        } else {
            null
        }
        val startDestination = when {
            launchRoute == null -> Screen.Splash.route
            DeepLinks.isDirectStart(launchRoute) -> launchRoute
            else -> Screen.DomainSelector.route
        }
        if (launchRoute != null && startDestination != launchRoute) {
            _deepLinkRoute.value = launchRoute
        }
        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            CompositionLocalProvider(
                LocalDemoMode provides DemoModeState(
                    visualDiffEnabled = uiState.visualDiffEnabled,
                    selfHealEnabled = uiState.selfHealEnabled
                )
            ) {
                MasterTheme {
                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .semantics { testTagsAsResourceId = true }
                    ) {
                        NetworkAwareApp {
                            val navController = rememberNavController()
                            AppNavHost(
                                navController = navController,
                                viewModel = viewModel,
                                modifier = Modifier.fillMaxSize(),
                                startDestination = startDestination,
                                pendingDeepLink = deepLinkRoute,
                                onDeepLinkConsumed = { _deepLinkRoute.value = null }
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        _deepLinkRoute.value = DeepLinks.routeFrom(intent)
    }
}
