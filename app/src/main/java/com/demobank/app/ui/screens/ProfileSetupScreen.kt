package com.demobank.app.ui.screens

import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.demobank.app.R
import com.demobank.app.ui.components.CircularProfileImage
import com.demobank.app.ui.components.DemoBankScaffold
import com.demobank.app.ui.components.ErrorText
import com.demobank.app.ui.components.PrimaryButton
import com.demobank.app.ui.components.ScreenHeader
import com.demobank.app.ui.components.SecondaryButton
import com.demobank.app.ui.components.imagePermissions
import com.demobank.app.ui.demo.captureLocator
import com.demobank.app.viewmodel.DemoBankViewModel

@Composable
fun ProfileSetupScreen(
    viewModel: DemoBankViewModel,
    onNext: () -> Unit,
    onBack: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val profile by viewModel.userProfile.collectAsStateWithLifecycle()
    var showCamera by rememberSaveable { mutableStateOf(false) }
    var cameraSession by rememberSaveable { mutableStateOf(0) }
    var cameraError by remember { mutableStateOf<String?>(null) }
    var pendingAction by remember { mutableStateOf<String?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { viewModel.saveProfileImage(it.toString()) }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val granted = results.values.all { it }
        when (pendingAction) {
            "camera" -> if (granted) {
                cameraError = null
                cameraSession++
                showCamera = true
            }
            "gallery" -> if (granted) galleryLauncher.launch("image/*")
        }
        pendingAction = null
    }

    fun ensurePermissions(action: String) {
        val required = if (action == "camera") {
            arrayOf(android.Manifest.permission.CAMERA)
        } else {
            imagePermissions
        }
        val needed = required.filter {
            ContextCompat.checkSelfPermission(context, it) != PackageManager.PERMISSION_GRANTED
        }
        if (needed.isEmpty()) {
            when (action) {
                "camera" -> {
                    cameraError = null
                    cameraSession++
                    showCamera = true
                }
                "gallery" -> galleryLauncher.launch("image/*")
            }
        } else {
            pendingAction = action
            permissionLauncher.launch(needed.toTypedArray())
        }
    }

    if (showCamera) {
        CameraXCaptureScreen(
            sessionKey = cameraSession,
            onCaptured = { uri ->
                viewModel.saveProfileImage(uri.toString())
                cameraError = null
                showCamera = false
            },
            onCancel = { showCamera = false },
            onFailed = { message ->
                cameraError = message
                showCamera = false
            }
        )
        return
    }

    DemoBankScaffold(title = stringResource(R.string.profile_setup_title), onBack = onBack) {
        ScreenHeader(
            title = stringResource(R.string.profile_setup_title),
            subtitle = stringResource(R.string.profile_setup_subtitle)
        )
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProfileImage(uri = profile.profileImageUri)
            Spacer(Modifier.height(12.dp))
            ErrorText(cameraError)
            Spacer(Modifier.height(12.dp))
            PrimaryButton(
                text = stringResource(R.string.capture_image),
                onClick = { ensurePermissions("camera") },
                modifier = Modifier.captureLocator()
            )
            Spacer(Modifier.height(12.dp))
            SecondaryButton(
                text = stringResource(R.string.upload_gallery),
                onClick = { ensurePermissions("gallery") }
            )
            Spacer(Modifier.height(24.dp))
            PrimaryButton(
                text = stringResource(R.string.next),
                enabled = profile.profileImageUri.isNotBlank(),
                onClick = onNext
            )
        }
    }
}
