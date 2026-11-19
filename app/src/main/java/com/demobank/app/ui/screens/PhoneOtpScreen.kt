package com.demobank.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.demobank.app.R
import com.demobank.app.ui.components.DemoBankScaffold
import com.demobank.app.ui.components.ErrorText
import com.demobank.app.ui.components.PrimaryButton
import com.demobank.app.ui.components.SecondaryButton
import com.demobank.app.ui.components.ScreenHeader
import com.demobank.app.util.OtpSmsHelper
import com.demobank.app.util.PhoneNumberHelper
import com.demobank.app.ui.i18n.displayLabel
import com.demobank.app.viewmodel.DemoBankViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PhoneOtpScreen(
    viewModel: DemoBankViewModel,
    onVerified: () -> Unit,
    domainId: String? = null,
    onBack: (() -> Unit)? = null,
    completeOnboarding: Boolean = true
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var region by remember { mutableStateOf(PhoneNumberHelper.detectSimRegion(context)) }
    var phone by remember { mutableStateOf("") }
    var otp by remember { mutableStateOf("") }
    var showOtpStep by remember { mutableStateOf(false) }
    val parsed = PhoneNumberHelper.parse(phone, region)

    LaunchedEffect(parsed?.region) {
        parsed?.region?.let { matched ->
            if (matched != region) region = matched
        }
    }

    val smsPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            parsed?.let { viewModel.sendOtp(it.e164) { showOtpStep = true } }
        } else {
            viewModel.sendOtp(parsed?.e164 ?: phone) { }
        }
    }

    fun requestSendOtp() {
        val number = parsed?.e164 ?: return
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.SEND_SMS
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            viewModel.sendOtp(number) { showOtpStep = true }
        } else {
            smsPermissionLauncher.launch(Manifest.permission.SEND_SMS)
        }
    }

    DemoBankScaffold(
        title = if (showOtpStep) {
            stringResource(R.string.otp_title)
        } else {
            stringResource(R.string.phone_title)
        },
        onBack = onBack
    ) {
        if (!showOtpStep) {
            ScreenHeader(
                title = stringResource(R.string.phone_title),
                subtitle = stringResource(R.string.phone_region_subtitle)
            )
            Text(
                text = stringResource(R.string.sim_region),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PhoneNumberHelper.SimRegion.entries.forEach { option ->
                    FilterChip(
                        selected = region == option,
                        onClick = { region = option },
                        label = { Text(option.displayLabel(), maxLines = 1) }
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = phone,
                onValueChange = { input ->
                    if (input.length <= 20 && input.all { it.isDigit() || it == '+' || it == ' ' || it == '-' }) {
                        phone = input
                    }
                },
                label = { Text(stringResource(R.string.phone_number)) },
                placeholder = { Text(region.hint) },
                supportingText = {
                    Text(
                        if (parsed != null) {
                            stringResource(R.string.phone_will_send, parsed.e164, parsed.region.displayLabel())
                        } else {
                            region.hint
                        }
                    )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth()
            )
            ErrorText(uiState.errorMessage)
            Spacer(Modifier.height(24.dp))
            PrimaryButton(
                text = stringResource(R.string.send_otp),
                loading = uiState.isLoading,
                enabled = parsed != null,
                onClick = { requestSendOtp() }
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "SMS: \"${OtpSmsHelper.OTP_MESSAGE}\"",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            ScreenHeader(
                title = stringResource(R.string.otp_title),
                subtitle = stringResource(R.string.otp_hint)
            )
            if (uiState.otpSentTo.isNotBlank()) {
                Text(
                    text = stringResource(R.string.otp_sent_success, uiState.otpSentTo),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
                Spacer(Modifier.height(12.dp))
            }
            OutlinedTextField(
                value = otp,
                onValueChange = { input ->
                    if (input.length <= 4 && input.all { it.isDigit() }) {
                        otp = input
                        viewModel.clearError()
                    }
                },
                label = { Text("OTP") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                modifier = Modifier.fillMaxWidth()
            )
            ErrorText(uiState.errorMessage)
            Spacer(Modifier.height(24.dp))
            PrimaryButton(
                text = stringResource(R.string.verify_otp),
                enabled = otp.length == 4,
                onClick = {
                    viewModel.verifyOtp(
                        otp = otp,
                        domainId = domainId,
                        completeOnboarding = completeOnboarding,
                        onSuccess = onVerified
                    )
                }
            )
            Spacer(Modifier.height(10.dp))
            SecondaryButton(
                text = stringResource(R.string.resend_otp),
                enabled = parsed != null && !uiState.isLoading,
                onClick = {
                    otp = ""
                    requestSendOtp()
                }
            )
            Spacer(Modifier.height(10.dp))
            SecondaryButton(
                text = stringResource(R.string.change_phone_number),
                onClick = {
                    otp = ""
                    showOtpStep = false
                    viewModel.clearError()
                }
            )
        }
    }
}
