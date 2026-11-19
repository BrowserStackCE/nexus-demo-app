package com.demobank.app.ui.screens

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.demobank.app.R
import com.demobank.app.ui.components.DemoBankScaffold
import com.demobank.app.ui.components.ErrorText
import com.demobank.app.ui.components.PrimaryButton
import com.demobank.app.ui.components.ScreenHeader
import com.demobank.app.viewmodel.DemoBankViewModel

@Composable
fun WithdrawScreen(
    viewModel: DemoBankViewModel,
    onBack: () -> Unit,
    onDone: () -> Unit
) {
    val profile by viewModel.userProfile.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var amountText by remember { mutableStateOf("") }

    DemoBankScaffold(
        title = stringResource(R.string.withdraw_title),
        onBack = onBack
    ) {
        ScreenHeader(
            title = stringResource(R.string.withdraw_title),
            subtitle = stringResource(R.string.current_balance) +
                ": $" + "%.2f".format(profile.balance)
        )
        OutlinedTextField(
            value = amountText,
            onValueChange = {
                if (it.isEmpty() || it.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
                    amountText = it
                    viewModel.clearError()
                }
            },
            label = { Text(stringResource(R.string.amount)) },
            singleLine = true,
            prefix = { Text("$ ") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )
        ErrorText(uiState.errorMessage)
        Spacer(Modifier.height(24.dp))
        PrimaryButton(
            text = stringResource(R.string.confirm_withdraw),
            enabled = amountText.toDoubleOrNull() != null,
            onClick = {
                val amount = amountText.toDoubleOrNull() ?: return@PrimaryButton
                viewModel.withdraw(amount, onDone)
            }
        )
    }
}
