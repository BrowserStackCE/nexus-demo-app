package com.demobank.app.ui.bfsi

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.demobank.app.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.demobank.app.ui.components.DemoBankScaffold
import com.demobank.app.ui.components.ErrorText
import com.demobank.app.ui.components.PrimaryButton
import com.demobank.app.ui.components.ScreenHeader
import com.demobank.app.ui.shared.launchBiometric
import com.demobank.app.ui.shared.rememberLocationPermission
import com.demobank.app.ui.testing.TestTags
import com.demobank.app.ui.testing.testHook
import com.demobank.app.viewmodel.DemoBankViewModel

@Composable
fun BfsiLocatorScreen(viewModel: DemoBankViewModel, onBack: () -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val requestLocation = rememberLocationPermission { viewModel.resolveGpsBranch() }
    LaunchedEffect(Unit) {
        viewModel.refreshGeoIpLanguage()
        requestLocation()
    }
    val state = uiState.branchStateName.ifBlank { "your city" }
    DemoBankScaffold(title = stringResource(R.string.atm_branch), onBack = onBack) {
        ScreenHeader(stringResource(R.string.locator), stringResource(R.string.locator_sub))
        Card(modifier = Modifier.fillMaxWidth().testHook(TestTags.GEO_IP_STATUS)) {
            androidx.compose.foundation.layout.Column(Modifier.padding(14.dp)) {
                Text(uiState.gpsStatusLabel.ifBlank { "Locating…" })
                Text("DemoBank ($state)", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                if (uiState.geoIpCountry.isNotBlank()) {
                    Text("IP ${uiState.geoIpAddress} · ${uiState.geoIpCountryName}")
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        listOf(
            "DemoBank Flagship · $state" to "0.8 km · Open until 6 PM",
            "Airport ATM · T2 Arrivals" to "4.1 km · 24 hours",
            "Harbor Branch" to "5.6 km · Lobby + ATM"
        ).forEach { (name, meta) ->
            Card(modifier = Modifier.fillMaxWidth()) {
                androidx.compose.foundation.layout.Column(Modifier.padding(14.dp)) {
                    Text(name, fontWeight = FontWeight.Bold)
                    Text(meta, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        PrimaryButton(text = stringResource(R.string.refresh_gps), onClick = requestLocation, modifier = Modifier.testHook(TestTags.LOCATION_FETCH))
    }
}

@Composable
fun BfsiTransferScreen(viewModel: DemoBankViewModel, onBack: () -> Unit, onDone: () -> Unit) {
    val context = LocalContext.current
    val profile by viewModel.userProfile.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var amount by remember { mutableStateOf("50.00") }
    var payee by remember { mutableStateOf("Aisha Rahman") }
    var status by remember { mutableStateOf<String?>(null) }

    DemoBankScaffold(title = stringResource(R.string.transfer), onBack = onBack) {
        ScreenHeader(stringResource(R.string.send_money), stringResource(R.string.send_money_sub))
        Text("Available  $" + "%.2f".format(profile.balance), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(value = payee, onValueChange = { payee = it }, label = { Text("Payee") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = amount,
            onValueChange = { amount = it },
            label = { Text(stringResource(R.string.amount)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )
        ErrorText(uiState.errorMessage)
        if (status != null) {
            Spacer(Modifier.height(8.dp))
            Text(status.orEmpty(), color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(20.dp))
        PrimaryButton(
            text = "Authorize transfer",
            modifier = Modifier.testHook(TestTags.BIOMETRIC_AUTHORIZE),
            onClick = {
                val value = amount.toDoubleOrNull() ?: return@PrimaryButton
                launchBiometric(
                    context,
                    "Authorize transfer",
                    "Send $$value to $payee",
                    onSuccess = {
                        viewModel.withdraw(value) {
                            status = "Sent $$value to $payee"
                            onDone()
                        }
                    },
                    onError = { status = it }
                )
            }
        )
    }
}
