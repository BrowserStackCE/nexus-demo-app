package com.demobank.app.ui.shared

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.demobank.app.ui.components.cameraOnlyPermission
import com.demobank.app.ui.screens.CameraXCaptureScreen
import com.demobank.app.util.BiometricHelper

@Composable
fun CameraCaptureGate(
    onCaptured: (Uri) -> Unit,
    content: @Composable (openCamera: () -> Unit) -> Unit
) {
    val context = LocalContext.current
    var showCamera by remember { mutableStateOf(false) }
    var cameraSession by remember { mutableStateOf(0) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { granted ->
        if (granted.values.all { it }) {
            cameraSession++
            showCamera = true
        }
    }

    fun open() {
        val needed = cameraOnlyPermission.filter {
            ContextCompat.checkSelfPermission(context, it) != PackageManager.PERMISSION_GRANTED
        }
        if (needed.isEmpty()) {
            cameraSession++
            showCamera = true
        }
        else permissionLauncher.launch(needed.toTypedArray())
    }

    if (showCamera) {
        key(cameraSession) {
            CameraXCaptureScreen(
                sessionKey = cameraSession,
                onCaptured = {
                    onCaptured(it)
                    showCamera = false
                },
                onCancel = { showCamera = false },
                onFailed = { showCamera = false }
            )
        }
    } else {
        content(::open)
    }
}

fun launchBiometric(
    context: Context,
    title: String,
    subtitle: String,
    onSuccess: () -> Unit,
    onError: (String) -> Unit = {}
) {
    val activity = context as? FragmentActivity
    if (activity == null || !BiometricHelper.canAuthenticate(context)) {
        onSuccess()
        return
    }
    BiometricHelper.authenticate(
        activity = activity,
        title = title,
        subtitle = subtitle,
        onSuccess = onSuccess,
        onErrorOrCancel = onError
    )
}

@Composable
fun rememberLocationPermission(onGranted: () -> Unit): () -> Unit {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        if (result.values.any { it }) onGranted()
    }
    return {
        val fine = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (fine || coarse) onGranted()
        else launcher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }
}
