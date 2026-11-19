package com.demobank.app.ui.screens

import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.demobank.app.ui.components.PrimaryButton
import com.demobank.app.ui.components.ScreenHeader
import com.demobank.app.ui.components.SecondaryButton
import com.demobank.app.ui.components.cameraOnlyPermission
import com.demobank.app.ui.components.imagePermissions
import com.demobank.app.ui.demo.captureLocator
import com.demobank.app.viewmodel.DemoBankViewModel

@Composable
fun ProfileScreen(
    viewModel: DemoBankViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val profile by viewModel.userProfile.collectAsStateWithLifecycle()
    var showCamera by remember { mutableStateOf(false) }
    var cameraSession by remember { mutableStateOf(0) }
    var pendingGallery by remember { mutableStateOf(false) }

    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { viewModel.saveProfileImage(it.toString()) }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        if (results.values.all { it }) {
            if (pendingGallery) {
                galleryLauncher.launch("image/*")
            } else {
                cameraSession++
                showCamera = true
            }
        }
        pendingGallery = false
    }

    fun requestMedia(gallery: Boolean) {
        val required = if (gallery) imagePermissions else cameraOnlyPermission
        val needed = required.filter {
            ContextCompat.checkSelfPermission(context, it) != PackageManager.PERMISSION_GRANTED
        }
        if (needed.isEmpty()) {
            if (gallery) galleryLauncher.launch("image/*") else {
                cameraSession++
                showCamera = true
            }
        } else {
            pendingGallery = gallery
            permissionLauncher.launch(needed.toTypedArray())
        }
    }

    if (showCamera) {
        CameraXCaptureScreen(
            sessionKey = cameraSession,
            onCaptured = { uri ->
                viewModel.saveProfileImage(uri.toString())
                showCamera = false
            },
            onCancel = { showCamera = false },
            onFailed = { showCamera = false }
        )
        return
    }

    DemoBankScaffold(
        title = stringResource(R.string.profile_title),
        onBack = onBack
    ) {
        ScreenHeader(
            title = stringResource(R.string.profile_title),
            subtitle = stringResource(R.string.change_photo)
        )
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProfileImage(uri = profile.profileImageUri, size = 140.dp)
            Spacer(Modifier.height(20.dp))
            Text(
                text = profile.username.ifBlank { "—" },
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = profile.phone.ifBlank { "No phone on file" },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.current_balance) +
                    ": $" + "%.2f".format(profile.balance),
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(Modifier.height(24.dp))
            PrimaryButton(
                text = stringResource(R.string.capture_image),
                onClick = { requestMedia(gallery = false) },
                modifier = Modifier.captureLocator()
            )
            Spacer(Modifier.height(12.dp))
            SecondaryButton(
                text = stringResource(R.string.upload_gallery),
                onClick = { requestMedia(gallery = true) }
            )
        }
    }
}
