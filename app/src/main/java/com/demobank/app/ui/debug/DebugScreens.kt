package com.demobank.app.ui.debug

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.demobank.app.R
import com.demobank.app.ui.components.CircularProfileImage
import com.demobank.app.ui.components.DemoBankScaffold
import com.demobank.app.ui.components.DocumentPreview
import com.demobank.app.ui.components.ErrorText
import com.demobank.app.ui.components.InjectedVideoPlayer
import com.demobank.app.ui.components.MediaThumbnail
import com.demobank.app.ui.components.PrimaryButton
import com.demobank.app.ui.components.ScreenHeader
import com.demobank.app.ui.components.SecondaryButton
import com.demobank.app.ui.components.cameraOnlyPermission
import com.demobank.app.ui.components.videoCapturePermissions
import com.demobank.app.ui.demo.captureLocator
import com.demobank.app.ui.ecommerce.CommerceVisualSearchScreen
import com.demobank.app.ui.navigation.DeepLinks
import com.demobank.app.ui.navigation.Screen
import com.demobank.app.ui.screens.CameraXCaptureScreen
import com.demobank.app.ui.screens.CameraXVideoCaptureScreen
import com.demobank.app.ui.screens.PhoneOtpScreen
import com.demobank.app.ui.shared.DemoContextCard
import com.demobank.app.ui.shared.rememberLocationPermission
import com.demobank.app.ui.testing.TestTags
import com.demobank.app.ui.testing.testHook
import com.demobank.app.util.BiometricHelper
import com.demobank.app.util.GpsBranchHelper
import com.demobank.app.util.NetworkKind
import com.demobank.app.util.NetworkStatusMonitor
import com.demobank.app.util.PdfReceiptHelper
import com.demobank.app.viewmodel.DemoBankViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

data class DebugFeature(
    val route: String,
    val number: Int,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val testTag: String
)

fun debugFeatures(): List<DebugFeature> = listOf(
    DebugFeature(Screen.DebugImage.route, 1, "Image injection", "CameraX still + BS inject", Icons.Default.PhotoCamera, TestTags.STANDALONE_ITEM_IMAGE),
    DebugFeature(Screen.DebugBiometric.route, 2, "Biometric test", "Fingerprint / face prompt", Icons.Default.Fingerprint, TestTags.STANDALONE_ITEM_BIOMETRIC),
    DebugFeature(Screen.DebugVideo.route, 3, "Video injection", "Record + play injected video", Icons.Default.Videocam, TestTags.STANDALONE_ITEM_VIDEO),
    DebugFeature(Screen.DebugFiles.route, 4, "File upload & download", "PDF/DOC upload + Downloads", Icons.Default.Folder, TestTags.STANDALONE_ITEM_FILES),
    DebugFeature(Screen.DebugAudio.route, 5, "Audio injection test", "Microphone record & play", Icons.Default.Mic, TestTags.STANDALONE_ITEM_AUDIO),
    DebugFeature(Screen.DebugBarcode.route, 6, "Barcode scanner", "QR / barcode — ecommerce-class scan", Icons.Default.QrCodeScanner, TestTags.STANDALONE_ITEM_BARCODE),
    DebugFeature(Screen.DebugGeoIp.route, 7, "IP geo location test", "Public IP → language", Icons.Default.Language, TestTags.STANDALONE_ITEM_GEO),
    DebugFeature(Screen.DebugNetwork.route, 8, "Network test", "Logs, offline popup, 2G/Edge", Icons.Default.SignalCellularAlt, TestTags.STANDALONE_ITEM_NETWORK),
    DebugFeature(Screen.DebugGps.route, 9, "GPS test", "Device GPS + reverse geocode", Icons.Default.LocationOn, TestTags.STANDALONE_ITEM_GPS),
    DebugFeature(Screen.DebugOtp.route, 10, "OTP test", "Send SMS, verify code 1234", Icons.Default.Sms, TestTags.STANDALONE_ITEM_OTP),
    DebugFeature(Screen.DebugDeepLink.route, 11, "Deep link test", "Open any in-app page via URI", Icons.Default.Link, TestTags.STANDALONE_ITEM_DEEPLINK)
)

@Composable
fun DebugHubScreen(
    onBack: () -> Unit,
    onOpen: (String) -> Unit
) {
    DemoBankScaffold(title = stringResource(R.string.standalone_title), onBack = onBack) {
        ScreenHeader(
            title = stringResource(R.string.standalone_title),
            subtitle = stringResource(R.string.standalone_subtitle)
        )
        Spacer(Modifier.height(0.dp).testHook(TestTags.STANDALONE_HUB_ROOT).fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        debugFeatures().forEach { feature ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testHook(feature.testTag)
                    .clickable { onOpen(feature.route) },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(feature.icon, contentDescription = null, tint = Color.White)
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = "${feature.number}) ${feature.title}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = feature.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
fun DebugImageScreen(onBack: () -> Unit) {
    var captured by remember { mutableStateOf<Uri?>(null) }
    var showCamera by remember { mutableStateOf(false) }
    var cameraSession by remember { mutableStateOf(0) }
    var error by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { granted ->
        if (granted.values.all { it }) {
            cameraSession++
            showCamera = true
        } else error = "Camera permission is required"
    }

    fun openCamera() {
        error = null
        val needed = cameraOnlyPermission.filter {
            ContextCompat.checkSelfPermission(context, it) != PackageManager.PERMISSION_GRANTED
        }
        if (needed.isEmpty()) {
            cameraSession++
            showCamera = true
        } else permissionLauncher.launch(needed.toTypedArray())
    }

    if (showCamera) {
        key(cameraSession) {
            CameraXCaptureScreen(
                sessionKey = cameraSession,
                onCaptured = {
                    captured = it
                    showCamera = false
                },
                onCancel = { showCamera = false },
                onFailed = { message ->
                    error = message
                    showCamera = false
                }
            )
        }
        return
    }

    DemoBankScaffold(title = "Image injection", onBack = onBack) {
        ScreenHeader(
            "Image injection",
            "In BrowserStack: enable image injection + camera preview, inject your image, then open the camera and tap Capture."
        )
        ErrorText(error)
        Spacer(Modifier.height(12.dp))
        if (captured != null) {
            MediaThumbnail(uri = captured.toString(), isVideo = false, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            Text("Captured photo", style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(12.dp))
        } else {
            CircularProfileImage(uri = null, size = 120.dp)
            Spacer(Modifier.height(16.dp))
        }
        PrimaryButton(text = "Open camera", onClick = { openCamera() }, modifier = Modifier.captureLocator())
    }
}

@Composable
fun DebugBarcodeScreen(viewModel: DemoBankViewModel, onBack: () -> Unit) {
    CommerceVisualSearchScreen(
        viewModel = viewModel,
        onBack = onBack,
        enableCart = false,
        onAddToCart = null
    )
}

@Composable
fun DebugBiometricScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var status by remember { mutableStateOf("Tap to run the biometric prompt.") }
    val available = remember { BiometricHelper.canAuthenticate(context) }

    DemoBankScaffold(title = "Biometric test", onBack = onBack) {
        ScreenHeader(
            "Biometric test",
            "Triggers fingerprint / face / device PIN. Use BrowserStack biometric injection."
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = if (available) "Biometrics available on this device." else "No biometric enrolled. Prompt may fall back to device PIN.",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(12.dp))
        Text(status, fontWeight = FontWeight.SemiBold, modifier = Modifier.testHook(TestTags.BIOMETRIC_PROMPT))
        Spacer(Modifier.height(20.dp))
        PrimaryButton(
            text = "Run biometric prompt",
            modifier = Modifier.testHook(TestTags.BIOMETRIC_AUTHORIZE),
            onClick = {
                val activity = context as? FragmentActivity
                if (activity == null) {
                    status = "Biometric prompt needs an AppCompat activity."
                    return@PrimaryButton
                }
                if (!BiometricHelper.canAuthenticate(context)) {
                    status = "Biometrics not available on this device."
                    return@PrimaryButton
                }
                status = "Waiting for biometric…"
                BiometricHelper.authenticate(
                    activity = activity,
                    title = "Biometric test",
                    subtitle = "Confirm with fingerprint, face, or device PIN",
                    onSuccess = { status = "Biometric success" },
                    onErrorOrCancel = { status = it }
                )
            }
        )
    }
}

@Composable
fun DebugVideoScreen(onBack: () -> Unit) {
    var recorded by remember { mutableStateOf<Uri?>(null) }
    var showCamera by remember { mutableStateOf(false) }
    var cameraSession by remember { mutableStateOf(0) }
    var error by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    // Microphone is optional: the clip just records without audio when it's denied.
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { granted ->
        if (granted[Manifest.permission.CAMERA] != false) {
            cameraSession++
            showCamera = true
        } else error = "Camera permission is required"
    }

    fun openCamera() {
        error = null
        val needed = videoCapturePermissions.filter {
            ContextCompat.checkSelfPermission(context, it) != PackageManager.PERMISSION_GRANTED
        }
        if (needed.isEmpty()) {
            cameraSession++
            showCamera = true
        } else permissionLauncher.launch(needed.toTypedArray())
    }

    val pickVideoLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) recorded = uri }

    if (showCamera) {
        key(cameraSession) {
            CameraXVideoCaptureScreen(
                sessionKey = cameraSession,
                onCaptured = {
                    recorded = it
                    showCamera = false
                },
                onCancel = { showCamera = false },
                onFailed = { message ->
                    error = message
                    showCamera = false
                }
            )
        }
        return
    }

    DemoBankScaffold(title = "Video injection", onBack = onBack) {
        ScreenHeader(
            "Video injection",
            "BrowserStack: 1) Files & Media → Gallery → upload your MP4 (it is injected automatically). 2) Open video camera — the injected video appears with a live frame counter. 3) Start Recording, then Stop & Save and play the clip below."
        )
        ErrorText(error)
        Spacer(Modifier.height(12.dp))
        if (recorded != null) {
            InjectedVideoPlayer(uri = recorded!!)
            Spacer(Modifier.height(8.dp))
            Text("Recorded clip ready to play", style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(12.dp))
        } else {
            MediaThumbnail(uri = null, isVideo = true)
            Spacer(Modifier.height(16.dp))
        }
        PrimaryButton(
            text = "Open video camera",
            onClick = { openCamera() },
            modifier = Modifier.testHook(TestTags.VIDEO_OPEN_CAMERA)
        )
        Spacer(Modifier.height(8.dp))
        SecondaryButton(
            text = "Pick video from gallery",
            onClick = {
                error = null
                pickVideoLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                )
            },
            modifier = Modifier.testHook(TestTags.VIDEO_PICK_GALLERY)
        )
    }
}

@Composable
fun DebugFilesScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var uploaded by remember { mutableStateOf<String?>(null) }
    var downloadMsg by remember { mutableStateOf<String?>(null) }
    val documentLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    it,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            uploaded = it.toString()
        }
    }

    DemoBankScaffold(title = "File upload & download", onBack = onBack) {
        ScreenHeader(
            "File upload & download",
            "Upload a PDF/DOC, then write a sample PDF into device Downloads."
        )
        Spacer(Modifier.height(8.dp))
        DocumentPreview(uri = uploaded)
        Spacer(Modifier.height(12.dp))
        PrimaryButton(
            text = "Upload PDF / DOC",
            modifier = Modifier.testHook(TestTags.FILE_UPLOAD),
            onClick = {
                documentLauncher.launch(
                    arrayOf(
                        "application/pdf",
                        "application/msword",
                        "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                    )
                )
            }
        )
        if (uploaded != null) {
            Spacer(Modifier.height(8.dp))
            Text("Uploaded: $uploaded", style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.height(24.dp))
        PrimaryButton(
            text = "Download sample PDF",
            modifier = Modifier.testHook(TestTags.FILE_DOWNLOAD),
            onClick = {
                val pdf = PdfReceiptHelper.createSampleLabReport(context, "Standalone tester")
                downloadMsg = context.getString(R.string.saved_to_downloads, pdf.displayName)
            }
        )
        if (downloadMsg != null) {
            Spacer(Modifier.height(8.dp))
            Text(downloadMsg.orEmpty(), color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun DebugAudioScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var recording by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Tap record, inject audio in BrowserStack, then play it back.") }
    var amplitude by remember { mutableFloatStateOf(0f) }
    var audioFile by remember { mutableStateOf<File?>(null) }
    var recorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) status = "Microphone ready. Tap Record."
        else status = "Microphone permission is required"
    }

    fun stopPlayback() {
        runCatching { player?.stop() }
        runCatching { player?.release() }
        player = null
    }

    fun stopRecording() {
        runCatching { recorder?.stop() }
        runCatching { recorder?.release() }
        recorder = null
        recording = false
        amplitude = 0f
        status = if (audioFile?.exists() == true) "Recorded. Injected audio should play back." else "Recording stopped."
    }

    fun startRecording() {
        stopPlayback()
        val dir = File(context.cacheDir, "audio").apply { mkdirs() }
        val file = File(dir, "debug_${System.currentTimeMillis()}.m4a")
        val next = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }
        next.setAudioSource(MediaRecorder.AudioSource.MIC)
        next.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
        next.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
        next.setOutputFile(file.absolutePath)
        next.prepare()
        next.start()
        recorder = next
        audioFile = file
        recording = true
        status = "Recording… inject audio now."
    }

    LaunchedEffect(recording) {
        while (recording) {
            val raw = recorder?.maxAmplitude ?: 0
            amplitude = (raw / 32767f).coerceIn(0f, 1f)
            delay(80)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            stopRecording()
            stopPlayback()
        }
    }

    DemoBankScaffold(title = "Audio injection", onBack = onBack) {
        ScreenHeader(
            "Audio injection test",
            "Record from the microphone. BrowserStack audio injection is captured, then play it back."
        )
        Spacer(Modifier.height(8.dp))
        Text(status, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(16.dp))
        if (recording) {
            Text("Mic level", style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(progress = { amplitude }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(16.dp))
        }
        if (recording) {
            PrimaryButton(text = "Stop recording", onClick = { stopRecording() })
        } else {
            PrimaryButton(
                text = "Record",
                onClick = {
                    val granted = ContextCompat.checkSelfPermission(
                        context, Manifest.permission.RECORD_AUDIO
                    ) == PackageManager.PERMISSION_GRANTED
                    if (granted) startRecording() else permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }
            )
        }
        Spacer(Modifier.height(12.dp))
        SecondaryButton(
            text = "Play recording",
            enabled = audioFile?.exists() == true && !recording,
            onClick = {
                stopPlayback()
                val file = audioFile ?: return@SecondaryButton
                val next = MediaPlayer().apply {
                    setDataSource(file.absolutePath)
                    setOnCompletionListener {
                        status = "Playback finished."
                        stopPlayback()
                    }
                    prepare()
                    start()
                }
                player = next
                status = "Playing recording…"
            }
        )
    }
}

@Composable
fun DebugGeoIpScreen(viewModel: DemoBankViewModel, onBack: () -> Unit) {
    DemoBankScaffold(title = "IP geo location", onBack = onBack) {
        ScreenHeader(
            "IP geo location test",
            "Change BrowserStack IP (FR → French, ES → Spanish, else English), then refresh."
        )
        Spacer(Modifier.height(12.dp))
        DemoContextCard(viewModel = viewModel)
    }
}

@Composable
fun DebugNetworkScreen(viewModel: DemoBankViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val monitor = remember { NetworkStatusMonitor(context, reportThroughput = true) }
    DisposableEffect(monitor) {
        monitor.start()
        onDispose { monitor.stop() }
    }
    val status by monitor.state.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val label = when (status.kind) {
        NetworkKind.OFFLINE -> "Offline — blocking popup should be visible"
        NetworkKind.LOW -> "Low network (${status.downstreamKbps} kbps) — 2G / Edge popup"
        NetworkKind.OK -> "Online (${status.downstreamKbps} kbps) — no low-network popup"
    }

    DemoBankScaffold(title = "Network test", onBack = onBack) {
        ScreenHeader(
            "Network logs + throttling",
            "HTTPS calls go through the system proxy so BrowserStack Network Logs can record them. Then change Device → Network for offline / 2G."
        )
        Spacer(Modifier.height(12.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("Measured status", style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.height(6.dp))
                Text(label, fontWeight = FontWeight.SemiBold)
            }
        }
        Spacer(Modifier.height(16.dp))
        PrimaryButton(
            text = if (uiState.isFiringNetwork) "Sending requests…" else "Fire network requests",
            enabled = !uiState.isFiringNetwork,
            onClick = { viewModel.fireShowcaseTraffic() }
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "POST reqres.in/api/login · GET users/2 · GET posts/users/comments/todos · POST posts",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        uiState.networkLogLines.forEach { line ->
            Spacer(Modifier.height(6.dp))
            Text(line, style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.height(16.dp))
        Text("1. Set Offline / airplane → blocking No network found popup.", style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(8.dp))
        Text("2. Restore 4G / Wi‑Fi → Network restored, tap OK.", style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(8.dp))
        Text("3. Set 2G or Edge (≤ 250 kbps) → Low network popup.", style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun DebugGpsScreen(viewModel: DemoBankViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var detail by remember { mutableStateOf("Allow location, then refresh GPS.") }
    var loading by remember { mutableStateOf(false) }

    fun refresh() {
        loading = true
        scope.launch {
            val info = GpsBranchHelper.resolveBranch(context)
            viewModel.resolveGpsBranch()
            detail = buildString {
                appendLine(info.statusLabel)
                info.latitude?.let { appendLine("Latitude: $it") }
                info.longitude?.let { appendLine("Longitude: $it") }
                info.cityName?.let { appendLine("City: $it") }
                info.stateName?.let { appendLine("State: $it") }
                info.countryName?.let { appendLine("Country: $it") }
            }.trim()
            loading = false
        }
    }

    val requestLocation = rememberLocationPermission { refresh() }
    LaunchedEffect(Unit) { requestLocation() }

    DemoBankScaffold(title = "GPS test", onBack = onBack) {
        ScreenHeader(
            "GPS test",
            "Enable GPS in BrowserStack, allow location, then confirm coordinates and address."
        )
        Spacer(Modifier.height(12.dp))
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testHook(TestTags.LOCATION_FETCH),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Text(
                text = detail,
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.bodyMedium
            )
        }
        Spacer(Modifier.height(16.dp))
        PrimaryButton(
            text = if (loading) "Reading GPS…" else "Refresh GPS",
            enabled = !loading,
            onClick = { requestLocation() }
        )
    }
}

@Composable
fun DebugOtpScreen(viewModel: DemoBankViewModel, onBack: () -> Unit) {
    var verified by remember { mutableStateOf(false) }

    if (verified) {
        DemoBankScaffold(title = "OTP test", onBack = onBack) {
            ScreenHeader(
                "OTP verified",
                "Code 1234 was accepted. This standalone test does not complete onboarding."
            )
            Spacer(Modifier.height(16.dp))
            PrimaryButton(
                text = "Run OTP test again",
                onClick = { verified = false }
            )
        }
        return
    }

    PhoneOtpScreen(
        viewModel = viewModel,
        domainId = null,
        completeOnboarding = false,
        onBack = onBack,
        onVerified = { verified = true }
    )
}

@Composable
fun DebugDeepLinkScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var customPath by remember { mutableStateOf("ecommerce/home") }
    var status by remember { mutableStateOf("Tap a page or open a custom path.") }

    fun openRoute(raw: String) {
        val route = if ("://" in raw) {
            DeepLinks.parse(Uri.parse(raw))
        } else {
            raw.trim().trim('/')
        }
        if (route.isNullOrBlank()) {
            status = "Enter a page path, e.g. ecommerce/home"
            return
        }
        if (!DeepLinks.isKnown(route)) {
            status = "Unknown page: $route"
            return
        }
        val uri = DeepLinks.uriFor(route)
        status = try {
            context.startActivity(DeepLinks.viewIntent(route, context.packageName))
            "Opened $uri"
        } catch (_: ActivityNotFoundException) {
            "No handler for $uri"
        } catch (error: Exception) {
            error.message ?: "Failed to open $uri"
        }
    }

    DemoBankScaffold(title = "Deep link test", onBack = onBack) {
        ScreenHeader(
            "Deep link test",
            "Open any in-app page with nexusdemo://path or https://nexusdemo.app/path. No onboarding required."
        )
        Text(
            text = status,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.testHook(TestTags.DEEPLINK_STATUS)
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = customPath,
            onValueChange = { customPath = it },
            label = { Text("Page path or URI") },
            placeholder = { Text("ecommerce/home") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testHook(TestTags.DEEPLINK_INPUT)
        )
        Spacer(Modifier.height(12.dp))
        PrimaryButton(
            text = "Open deep link",
            onClick = { openRoute(customPath) },
            modifier = Modifier.testHook(TestTags.DEEPLINK_OPEN)
        )
        Spacer(Modifier.height(20.dp))
        DeepLinks.destinations.groupBy { it.group }.forEach { (group, pages) ->
            Text(
                text = group,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(8.dp))
            pages.forEach { page ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { openRoute(page.route) },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text(page.label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = page.uri,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}
