package com.demobank.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import com.demobank.app.R
import com.demobank.app.util.BiometricHelper
import com.demobank.app.viewmodel.DemoBankViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull

@Composable
fun SplashScreen(
    viewModel: DemoBankViewModel,
    onNavigateToLogin: () -> Unit,
    onNavigateToDashboard: () -> Unit
) {
    val context = LocalContext.current
    var showSkip by remember { mutableStateOf(false) }
    var biometricTriggered by remember { mutableStateOf(false) }
    var pendingRoute by remember { mutableStateOf(false) }

    fun routeAfterAuth() {
        pendingRoute = true
    }

    fun launchBiometric() {
        val activity = context as? FragmentActivity
        if (activity == null || !BiometricHelper.canAuthenticate(context)) {
            showSkip = true
            return
        }
        BiometricHelper.authenticate(
            activity = activity,
            title = context.getString(R.string.biometric_title),
            subtitle = context.getString(R.string.biometric_subtitle),
            onSuccess = { routeAfterAuth() },
            onErrorOrCancel = { showSkip = true }
        )
    }

    LaunchedEffect(Unit) {
        delay(700)
        if (!biometricTriggered) {
            biometricTriggered = true
            launchBiometric()
        }
    }

    // Wait briefly for DataStore to emit before deciding destination
    LaunchedEffect(pendingRoute) {
        if (!pendingRoute) return@LaunchedEffect
        withTimeoutOrNull(1_500) {
            viewModel.userProfile.first {
                // Prefer a settled read; empty default is ok if nothing stored
                true
            }
        }
        delay(150)
        if (viewModel.userProfile.value.isOnboardingComplete &&
            viewModel.userProfile.value.isRegistered
        ) {
            onNavigateToDashboard()
        } else {
            onNavigateToLogin()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            Icon(
                imageVector = Icons.Default.AccountBalance,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(72.dp)
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.splash_tagline),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
            )
            if (showSkip) {
                Spacer(Modifier.height(32.dp))
                TextButton(onClick = { routeAfterAuth() }) {
                    Text(
                        text = stringResource(R.string.skip_biometric),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }
}
