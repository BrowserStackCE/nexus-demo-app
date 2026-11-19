package com.demobank.app.ui.healthcare

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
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
import com.demobank.app.ui.components.DocumentPreview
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
fun HealthHomeScreen(
    viewModel: DemoBankViewModel,
    patientName: String,
    onNearby: () -> Unit,
    onPrescription: () -> Unit,
    onRecords: () -> Unit,
    onProfilePhoto: () -> Unit,
    onKyc: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var downloadMsg by remember { mutableStateOf<String?>(null) }

    val uploadLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    it,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            val name = context.contentResolver.query(it, null, null, null, null)?.use { cursor ->
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (cursor.moveToFirst() && idx >= 0) cursor.getString(idx) else it.lastPathSegment
            } ?: "Uploaded report"
            viewModel.setUploadedReportName(it.toString() + "|" + name)
        }
    }

    DemoBankScaffold(title = stringResource(R.string.patient_home), onBack = onBack) {
        ScreenHeader(stringResource(R.string.hello_name, patientName.ifBlank { "Alex" }), stringResource(R.string.health_home_sub))
        DemoContextCard(viewModel)
        Spacer(Modifier.height(16.dp))
        Card(modifier = Modifier.fillMaxWidth()) {
            androidx.compose.foundation.layout.Column(Modifier.padding(16.dp)) {
                Text(stringResource(R.string.next_appointment), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Text("Dr. Maya Chen · Cardiology", fontWeight = FontWeight.Bold)
                Text("Tomorrow, 10:30 AM · Suite 4B")
            }
        }
        Spacer(Modifier.height(20.dp))
        PrimaryButton(text = stringResource(R.string.find_hospitals), onClick = onNearby, modifier = Modifier.testHook(TestTags.LOCATION_FETCH))
        Spacer(Modifier.height(10.dp))
        SecondaryButton(text = stringResource(R.string.upload_prescription), onClick = onPrescription)
        Spacer(Modifier.height(10.dp))
        SecondaryButton(text = stringResource(R.string.view_medical_records), onClick = onRecords, modifier = Modifier.testHook(TestTags.BIOMETRIC_AUTHORIZE))
        Spacer(Modifier.height(24.dp))
        Text(stringResource(R.string.lab_reports), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        PrimaryButton(
            text = stringResource(R.string.download_sample_report),
            modifier = Modifier.testHook(TestTags.FILE_DOWNLOAD),
            onClick = {
                val pdf = PdfReceiptHelper.createSampleLabReport(
                    context,
                    patientName.ifBlank { "Alex Rivera" }
                )
                downloadMsg = context.getString(R.string.saved_to_downloads, pdf.displayName)
            }
        )
        Spacer(Modifier.height(10.dp))
        SecondaryButton(
            text = stringResource(R.string.upload_report),
            modifier = Modifier.testHook(TestTags.FILE_UPLOAD),
            onClick = {
                uploadLauncher.launch(
                    arrayOf(
                        "application/pdf",
                        "application/msword",
                        "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                    )
                )
            }
        )
        if (uiState.uploadedReportName.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            val uri = uiState.uploadedReportName.substringBefore("|")
            val name = uiState.uploadedReportName.substringAfter("|", "Report")
            DocumentPreview(uri = uri)
            Text(stringResource(R.string.uploaded_label, name), color = MaterialTheme.colorScheme.secondary)
        }
        if (downloadMsg != null) {
            Spacer(Modifier.height(8.dp))
            Text(downloadMsg.orEmpty(), color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.SemiBold)
        }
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
fun HealthNearbyScreen(viewModel: DemoBankViewModel, onBack: () -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val requestLocation = rememberLocationPermission { viewModel.resolveGpsBranch() }
    LaunchedEffect(Unit) {
        viewModel.refreshGeoIpLanguage()
        requestLocation()
    }
    val region = uiState.branchStateName.ifBlank { uiState.gpsCityName.ifBlank { "your area" } }
    val countryCode = uiState.gpsCountryCode.ifBlank { uiState.geoIpCountry }
    val places = NearbyHospitals.forLocation(
        countryCode = countryCode,
        countryName = uiState.gpsCountryName.ifBlank { uiState.geoIpCountryName },
        state = uiState.branchStateName,
        city = uiState.gpsCityName.ifBlank { uiState.geoIpCountryName }
    )
    DemoBankScaffold(title = stringResource(R.string.near_me), onBack = onBack) {
        ScreenHeader(
            stringResource(R.string.care_near, region),
            listOfNotNull(
                uiState.gpsCityName.takeIf { it.isNotBlank() },
                uiState.branchStateName.takeIf { it.isNotBlank() },
                uiState.gpsCountryName.ifBlank { uiState.geoIpCountryName }.takeIf { it.isNotBlank() }
            ).joinToString(" · ").ifBlank { "GPS + IP geolocation for BrowserStack demos." }
        )
        Card(modifier = Modifier.fillMaxWidth().testHook(TestTags.GEO_IP_STATUS)) {
            androidx.compose.foundation.layout.Column(Modifier.padding(14.dp)) {
                Text(uiState.gpsStatusLabel.ifBlank { "Locating…" })
                if (uiState.geoIpCountry.isNotBlank()) {
                    Text("IP: ${uiState.geoIpAddress} · ${uiState.geoIpCountryName}")
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        places.forEach { place ->
            Card(modifier = Modifier.fillMaxWidth()) {
                androidx.compose.foundation.layout.Column(Modifier.padding(14.dp)) {
                    Text(place.name, fontWeight = FontWeight.Bold)
                    Text(place.meta, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        PrimaryButton(text = stringResource(R.string.refresh_location), onClick = requestLocation, modifier = Modifier.testHook(TestTags.LOCATION_FETCH))
    }
}

@Composable
fun HealthPrescriptionScreen(onBack: () -> Unit) {
    var captured by remember { mutableStateOf<Uri?>(null) }
    CameraCaptureGate(onCaptured = { captured = it }) { openCamera ->
        DemoBankScaffold(title = stringResource(R.string.prescription_title), onBack = onBack) {
            ScreenHeader(stringResource(R.string.scan_rx), stringResource(R.string.scan_rx_sub))
            if (captured != null) {
                AsyncImage(
                    model = captured,
                    contentDescription = "Uploaded prescription",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(240.dp).clip(RoundedCornerShape(16.dp))
                )
                Spacer(Modifier.height(12.dp))
                Text(stringResource(R.string.document_received), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text("Pharmacy will review within 15 minutes.")
            }
            Spacer(Modifier.height(16.dp))
            PrimaryButton(text = stringResource(R.string.open_camera), onClick = openCamera)
        }
    }
}

@Composable
fun HealthRecordsScreen(viewModel: DemoBankViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val profile by viewModel.userProfile.collectAsStateWithLifecycle()
    var unlocked by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var downloadMsg by remember { mutableStateOf<String?>(null) }
    DemoBankScaffold(title = stringResource(R.string.records_title), onBack = onBack) {
        ScreenHeader(stringResource(R.string.sensitive_records), stringResource(R.string.sensitive_records_sub))
        if (!unlocked) {
            if (error != null) Text(error.orEmpty(), color = MaterialTheme.colorScheme.error)
            PrimaryButton(
                text = stringResource(R.string.unlock_biometrics),
                modifier = Modifier.testHook(TestTags.BIOMETRIC_AUTHORIZE),
                onClick = {
                    launchBiometric(
                        context,
                        "View medical records",
                        "Authenticate to open labs and notes",
                        onSuccess = { unlocked = true },
                        onError = { error = it }
                    )
                }
            )
        } else {
            Card(modifier = Modifier.fillMaxWidth()) {
                androidx.compose.foundation.layout.Column(Modifier.padding(16.dp)) {
                    Text("Labs · 12 Mar", style = MaterialTheme.typography.labelMedium)
                    Text("HbA1c 5.4%  ·  LDL 98  ·  TSH 1.8", fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(10.dp))
                    Text("Allergies", style = MaterialTheme.typography.labelMedium)
                    Text("Penicillin · Bee venom")
                }
            }
            Spacer(Modifier.height(16.dp))
            PrimaryButton(
                text = stringResource(R.string.download_sample_report),
                modifier = Modifier.testHook(TestTags.FILE_DOWNLOAD),
                onClick = {
                    val pdf = PdfReceiptHelper.createSampleLabReport(
                        context,
                        profile.username.ifBlank { "Alex Rivera" }
                    )
                    downloadMsg = context.getString(R.string.saved_to_downloads, pdf.displayName)
                }
            )
            if (downloadMsg != null) {
                Spacer(Modifier.height(8.dp))
                Text(downloadMsg.orEmpty(), color = MaterialTheme.colorScheme.secondary)
            }
        }
    }
}
