package com.demobank.app.ui.travel

import android.net.Uri
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.demobank.app.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.demobank.app.ui.components.DemoBankScaffold
import com.demobank.app.ui.components.PrimaryButton
import com.demobank.app.ui.components.ScreenHeader
import com.demobank.app.ui.components.SecondaryButton
import com.demobank.app.ui.shared.CameraCaptureGate
import com.demobank.app.ui.shared.DemoContextCard
import com.demobank.app.ui.shared.NetworkActivitySection
import com.demobank.app.ui.shared.SharedDemoTools
import com.demobank.app.ui.shared.launchBiometric
import com.demobank.app.ui.shared.rememberLocationPermission
import com.demobank.app.ui.testing.TestTags
import com.demobank.app.ui.testing.testHook
import com.demobank.app.util.PdfReceiptHelper
import com.demobank.app.viewmodel.DemoBankViewModel

@Composable
fun TravelHomeScreen(
    viewModel: DemoBankViewModel,
    onLocal: () -> Unit,
    onPassport: () -> Unit,
    onKyc: () -> Unit,
    onBooking: () -> Unit,
    onProfilePhoto: () -> Unit,
    onBack: () -> Unit
) {
    var destination by remember { mutableStateOf("Kyoto") }
    DemoBankScaffold(title = stringResource(R.string.travel_title), onBack = onBack) {
        ScreenHeader(stringResource(R.string.where_next), stringResource(R.string.travel_home_sub))
        DemoContextCard(viewModel)
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = destination,
            onValueChange = { destination = it },
            label = { Text(stringResource(R.string.destination)) },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        Card(modifier = Modifier.fillMaxWidth()) {
            androidx.compose.foundation.layout.Column(Modifier.padding(14.dp)) {
                Text("Flight · NXS 482", fontWeight = FontWeight.Bold)
                Text("DEL → KIX  ·  22 Sep  ·  from $618")
            }
        }
        Spacer(Modifier.height(8.dp))
        Card(modifier = Modifier.fillMaxWidth()) {
            androidx.compose.foundation.layout.Column(Modifier.padding(14.dp)) {
                Text("Hotel · Gion House", fontWeight = FontWeight.Bold)
                Text("Boutique stay  ·  4.8 ★  ·  $214 / night")
            }
        }
        Spacer(Modifier.height(18.dp))
        PrimaryButton(text = stringResource(R.string.upload_aadhaar_kyc), onClick = onKyc, modifier = Modifier.testHook(TestTags.FILE_UPLOAD))
        Spacer(Modifier.height(10.dp))
        SecondaryButton(text = stringResource(R.string.local_attractions), onClick = onLocal, modifier = Modifier.testHook(TestTags.LOCATION_FETCH))
        Spacer(Modifier.height(10.dp))
        SecondaryButton(text = stringResource(R.string.scan_passport), onClick = onPassport)
        Spacer(Modifier.height(10.dp))
        PrimaryButton(text = stringResource(R.string.checkout_booking), onClick = onBooking, modifier = Modifier.testHook(TestTags.BIOMETRIC_AUTHORIZE))
        Spacer(Modifier.height(16.dp))
        NetworkActivitySection(viewModel)
        Spacer(Modifier.height(16.dp))
        SharedDemoTools(
            onProfilePhoto = onProfilePhoto,
            onKyc = onKyc,
            onChangeDomain = onBack
        )
    }
}

@Composable
fun TravelLocalScreen(viewModel: DemoBankViewModel, onBack: () -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val requestLocation = rememberLocationPermission { viewModel.resolveGpsBranch() }
    LaunchedEffect(Unit) {
        viewModel.refreshGeoIpLanguage()
        requestLocation()
    }
    val city = uiState.branchStateName.ifBlank { "your city" }
    DemoBankScaffold(title = stringResource(R.string.around_you), onBack = onBack) {
        ScreenHeader(stringResource(R.string.weather_in, city), stringResource(R.string.weather_sub))
        Card(modifier = Modifier.fillMaxWidth().testHook(TestTags.GEO_IP_STATUS)) {
            androidx.compose.foundation.layout.Column(Modifier.padding(16.dp)) {
                Text("22°C · Partly sunny", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(uiState.gpsStatusLabel.ifBlank { "Locating…" })
                if (uiState.geoIpCountry.isNotBlank()) {
                    Text("IP ${uiState.geoIpAddress} · ${uiState.geoIpCountryName}")
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        listOf(
            "Old Town Walking Circuit" to "1.1 km · Open until 9 PM",
            "Riverside Night Market" to "2.4 km · Food · 5–11 PM",
            "Hilltop Lookout" to "6.0 km · Sunset 6:42 PM"
        ).forEach { (title, meta) ->
            Card(modifier = Modifier.fillMaxWidth()) {
                androidx.compose.foundation.layout.Column(Modifier.padding(14.dp)) {
                    Text(title, fontWeight = FontWeight.Bold)
                    Text(meta, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        PrimaryButton(text = stringResource(R.string.refresh_location), onClick = requestLocation, modifier = Modifier.testHook(TestTags.LOCATION_FETCH))
    }
}

@Composable
fun TravelPassportScreen(onBack: () -> Unit) {
    var captured by remember { mutableStateOf<Uri?>(null) }
    CameraCaptureGate(onCaptured = { captured = it }) { openCamera ->
        DemoBankScaffold(title = stringResource(R.string.fast_checkin), onBack = onBack) {
            ScreenHeader(stringResource(R.string.scan_passport_title), stringResource(R.string.scan_passport_sub))
            if (captured != null) {
                AsyncImage(
                    model = captured,
                    contentDescription = "Passport scan",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(16.dp))
                )
                Spacer(Modifier.height(12.dp))
                Text("Traveler verified", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text("MRZ parsed · Seat 14A ready for boarding pass.")
            }
            Spacer(Modifier.height(16.dp))
            PrimaryButton(text = stringResource(R.string.open_camera), onClick = openCamera)
        }
    }
}

@Composable
fun TravelBookingScreen(viewModel: DemoBankViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val profile by viewModel.userProfile.collectAsStateWithLifecycle()
    var unlocked by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var receiptName by remember { mutableStateOf<String?>(null) }
    DemoBankScaffold(title = stringResource(R.string.booking_checkout), onBack = onBack) {
        ScreenHeader(stringResource(R.string.confirm_booking), stringResource(R.string.confirm_booking_sub))
        Card(modifier = Modifier.fillMaxWidth()) {
            androidx.compose.foundation.layout.Column(Modifier.padding(16.dp)) {
                Text("NXS 482 + Gion House", fontWeight = FontWeight.Bold)
                Text("22–24 Sep · $832.00 total")
            }
        }
        Spacer(Modifier.height(16.dp))
        if (!unlocked) {
            if (error != null) Text(error.orEmpty(), color = MaterialTheme.colorScheme.error)
            PrimaryButton(
                text = stringResource(R.string.pay_biometrics),
                modifier = Modifier.testHook(TestTags.BIOMETRIC_AUTHORIZE),
                onClick = {
                    launchBiometric(
                        context,
                        "Confirm Horizon booking",
                        "Authorize $832.00",
                        onSuccess = { unlocked = true },
                        onError = { error = it }
                    )
                }
            )
        } else {
            Text("Payment confirmed · digital key Room 412", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(12.dp))
            if (receiptName != null) {
                Text("Receipt saved: $receiptName", fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
            }
            PrimaryButton(
                text = stringResource(R.string.download_booking_receipt),
                modifier = Modifier.testHook(TestTags.FILE_DOWNLOAD),
                onClick = {
                    val pdf = PdfReceiptHelper.createTravelReceipt(
                        context = context,
                        traveler = profile.username.ifBlank { "Traveler" },
                        booking = "NXS 482 + Gion House 412",
                        amount = 832.0
                    )
                    receiptName = pdf.displayName
                }
            )
        }
    }
}
