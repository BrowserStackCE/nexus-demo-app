package com.demobank.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.demobank.app.R
import com.demobank.app.ui.components.DemoBankScaffold
import com.demobank.app.ui.components.DocumentPreview
import com.demobank.app.ui.components.PrimaryButton
import com.demobank.app.ui.components.ScreenHeader
import com.demobank.app.viewmodel.DemoBankViewModel
import androidx.compose.runtime.getValue

private val AADHAAR_DOC_MIME_TYPES = arrayOf(
    "application/pdf",
    "application/msword",
    "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
)

/** KYC: Aadhaar / ID via PDF or DOC file upload only. */
@Composable
fun KycVerificationScreen(
    viewModel: DemoBankViewModel,
    onNext: () -> Unit,
    onBack: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val profile by viewModel.userProfile.collectAsStateWithLifecycle()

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
            viewModel.saveAadhaarImage(it.toString())
        }
    }

    DemoBankScaffold(title = stringResource(R.string.kyc_title), onBack = onBack) {
        ScreenHeader(
            title = stringResource(R.string.kyc_title),
            subtitle = stringResource(R.string.kyc_subtitle)
        )

        Text(
            text = stringResource(R.string.aadhaar_upload),
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(Modifier.height(8.dp))
        DocumentPreview(uri = profile.aadhaarImageUri.takeIf { it.isNotBlank() })
        Spacer(Modifier.height(12.dp))
        PrimaryButton(
            text = stringResource(R.string.upload_aadhaar_file),
            onClick = { documentLauncher.launch(AADHAAR_DOC_MIME_TYPES) }
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.aadhaar_file_hint),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(32.dp))
        PrimaryButton(
            text = stringResource(R.string.next),
            enabled = profile.aadhaarImageUri.isNotBlank(),
            onClick = onNext
        )
    }
}
