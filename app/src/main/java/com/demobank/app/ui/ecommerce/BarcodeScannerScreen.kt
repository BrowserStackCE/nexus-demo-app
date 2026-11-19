package com.demobank.app.ui.ecommerce

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.UseCase
import androidx.camera.mlkit.vision.MlKitAnalyzer
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.demobank.app.ui.camera.CameraInjectionPreview
import com.demobank.app.ui.camera.injectionResolutionSelector
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

data class ScannedBarcode(
    val rawValue: String,
    val format: String,
    val displayValue: String
)

@Composable
fun BarcodeScannerGate(
    onScanned: (ScannedBarcode) -> Unit,
    content: @Composable (openScanner: () -> Unit) -> Unit
) {
    val context = LocalContext.current
    var showScanner by remember { mutableStateOf(false) }
    var scannerSession by remember { mutableStateOf(0) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            scannerSession++
            showScanner = true
        }
    }

    fun open() {
        val ok = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        if (ok) {
            scannerSession++
            showScanner = true
        } else {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    if (showScanner) {
        key(scannerSession) {
            CameraXBarcodeScannerScreen(
                sessionKey = scannerSession,
                onScanned = {
                    onScanned(it)
                    showScanner = false
                },
                onCancel = { showScanner = false }
            )
        }
    } else {
        content(::open)
    }
}

@Composable
fun CameraXBarcodeScannerScreen(
    sessionKey: Any = Unit,
    onScanned: (ScannedBarcode) -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current
    val analysisExecutor = remember(sessionKey) { Executors.newSingleThreadExecutor() }
    var hint by remember(sessionKey) { mutableStateOf("Point camera at a barcode or QR code") }
    var previewReady by remember(sessionKey) { mutableStateOf(false) }
    var bindError by remember(sessionKey) { mutableStateOf<String?>(null) }
    val handled = remember(sessionKey) { AtomicBoolean(false) }

    val scanner = remember(sessionKey) {
        BarcodeScanning.getClient(
            BarcodeScannerOptions.Builder()
                .setBarcodeFormats(Barcode.FORMAT_ALL_FORMATS)
                .build()
        )
    }
    val analysis = remember(sessionKey) {
        ImageAnalysis.Builder()
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .setResolutionSelector(injectionResolutionSelector())
            .build()
    }
    val useCases = remember(sessionKey, analysis) { arrayOf<UseCase>(analysis) }

    BackHandler { onCancel() }

    DisposableEffect(sessionKey, analysis, scanner) {
        runCatching {
            val analyzer = MlKitAnalyzer(
                listOf(scanner),
                ImageAnalysis.COORDINATE_SYSTEM_ORIGINAL,
                analysisExecutor
            ) { result ->
                if (handled.get()) return@MlKitAnalyzer
                val barcodes = result.getValue(scanner).orEmpty()
                val hit = barcodes.firstOrNull { !it.rawValue.isNullOrBlank() } ?: return@MlKitAnalyzer
                if (!handled.compareAndSet(false, true)) return@MlKitAnalyzer
                val scanned = ScannedBarcode(
                    rawValue = hit.rawValue.orEmpty(),
                    displayValue = hit.displayValue ?: hit.rawValue.orEmpty(),
                    format = barcodeFormatName(hit.format)
                )
                ContextCompat.getMainExecutor(context).execute { onScanned(scanned) }
            }
            analysis.setAnalyzer(analysisExecutor, analyzer)
        }.onFailure {
            bindError = it.message ?: "Barcode scanner failed to start"
            hint = bindError.orEmpty()
        }
        onDispose {
            runCatching { analysis.clearAnalyzer() }
            runCatching { scanner.close() }
            analysisExecutor.shutdown()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            CameraInjectionPreview(
                modifier = Modifier.fillMaxSize(),
                sessionKey = sessionKey,
                useCases = useCases,
                onPreviewReadyChanged = { previewReady = it },
                onBindError = { message ->
                    bindError = message
                    if (message != null) hint = message
                }
            )
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(width = 260.dp, height = 140.dp)
                    .border(2.dp, Color.White, RoundedCornerShape(12.dp))
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Text(
                text = if (!previewReady) "Waiting for camera…" else hint,
                color = Color.White,
                modifier = Modifier
                    .background(Color.Black.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                    .padding(10.dp)
            )
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = onCancel,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cancel")
            }
            TextButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) {
                Text("Close")
            }
        }
    }
}

fun barcodeFormatName(format: Int): String = when (format) {
    Barcode.FORMAT_QR_CODE -> "QR Code"
    Barcode.FORMAT_AZTEC -> "Aztec"
    Barcode.FORMAT_CODABAR -> "Codabar"
    Barcode.FORMAT_CODE_39 -> "Code 39"
    Barcode.FORMAT_CODE_93 -> "Code 93"
    Barcode.FORMAT_CODE_128 -> "Code 128"
    Barcode.FORMAT_DATA_MATRIX -> "Data Matrix"
    Barcode.FORMAT_EAN_8 -> "EAN-8"
    Barcode.FORMAT_EAN_13 -> "EAN-13"
    Barcode.FORMAT_ITF -> "ITF"
    Barcode.FORMAT_PDF417 -> "PDF417"
    Barcode.FORMAT_UPC_A -> "UPC-A"
    Barcode.FORMAT_UPC_E -> "UPC-E"
    else -> "Unknown ($format)"
}
