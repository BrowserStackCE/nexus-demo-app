package com.demobank.app.ui.shared

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.demobank.app.R
import com.demobank.app.ui.components.DemoBankScaffold
import com.demobank.app.ui.components.ErrorText
import com.demobank.app.ui.components.PrimaryButton
import com.demobank.app.ui.components.ScreenHeader
import com.demobank.app.ui.i18n.registerSubtitle
import com.demobank.app.ui.testing.TestTags
import com.demobank.app.ui.testing.testHook
import com.demobank.app.ui.theme.AppDomain
import com.demobank.app.viewmodel.DemoBankViewModel

/**
 * Unified registration used by all four domains.
 * Profile photo, Aadhaar KYC, and phone OTP follow for every domain.
 */
@Composable
fun SharedRegistrationScreen(
    domain: AppDomain,
    viewModel: DemoBankViewModel,
    onRegistered: () -> Unit,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    DemoBankScaffold(title = stringResource(R.string.create_account), onBack = onBack) {
        ScreenHeader(
            title = stringResource(R.string.welcome),
            subtitle = domain.registerSubtitle()
        )
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text(stringResource(R.string.full_name)) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testHook(TestTags.REGISTER_NAME)
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text(stringResource(R.string.email)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier
                .fillMaxWidth()
                .testHook(TestTags.REGISTER_EMAIL)
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text(stringResource(R.string.password)) },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier
                .fillMaxWidth()
                .testHook(TestTags.REGISTER_PASSWORD)
        )
        ErrorText(uiState.errorMessage)
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.register_followup),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(24.dp))
        PrimaryButton(
            text = stringResource(R.string.continue_btn),
            loading = uiState.isLoading,
            enabled = name.isNotBlank() && email.contains("@") && password.length >= 4,
            modifier = Modifier.testHook(TestTags.REGISTER_SUBMIT),
            onClick = {
                viewModel.registerOrLogin(name.trim(), password) { onRegistered() }
            }
        )
    }
}
