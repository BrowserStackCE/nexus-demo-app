package com.demobank.app.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.demobank.app.R
import com.demobank.app.ui.components.DemoBankScaffold
import com.demobank.app.ui.components.ErrorText
import com.demobank.app.ui.components.PrimaryButton
import com.demobank.app.ui.components.ScreenHeader
import com.demobank.app.ui.demo.confirmDepositLocator
import com.demobank.app.util.PdfReceiptHelper
import com.demobank.app.viewmodel.DemoBankViewModel

@Composable
fun DepositScreen(
    viewModel: DemoBankViewModel,
    onBack: () -> Unit,
    onDone: () -> Unit
) {
    val context = LocalContext.current
    val profile by viewModel.userProfile.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var amountText by remember { mutableStateOf("") }
    var showSuccess by remember { mutableStateOf(false) }
    var receiptAmount by remember { mutableStateOf(0.0) }

    DemoBankScaffold(
        title = stringResource(R.string.deposit_title),
        onBack = onBack
    ) {
        ScreenHeader(
            title = stringResource(R.string.deposit_title),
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
            text = stringResource(R.string.confirm_deposit),
            enabled = amountText.toDoubleOrNull() != null,
            modifier = Modifier.confirmDepositLocator(),
            onClick = {
                val amount = amountText.toDoubleOrNull() ?: return@PrimaryButton
                viewModel.deposit(amount) { deposited ->
                    receiptAmount = deposited
                    showSuccess = true
                }
            }
        )
    }

    if (showSuccess) {
        AlertDialog(
            onDismissRequest = {
                showSuccess = false
                onDone()
            },
            title = { Text(stringResource(R.string.deposit_success)) },
            text = {
                Text("Amount: $" + "%.2f".format(receiptAmount))
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val uri = PdfReceiptHelper.createDepositReceipt(
                            context = context,
                            userName = profile.username.ifBlank { "User" },
                            amount = receiptAmount
                        )
                        val share = Intent(Intent.ACTION_SEND).apply {
                            type = "application/pdf"
                            putExtra(Intent.EXTRA_STREAM, uri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(
                            Intent.createChooser(
                                share,
                                context.getString(R.string.view_share_receipt)
                            )
                        )
                    }
                ) {
                    Text(stringResource(R.string.view_share_receipt))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showSuccess = false
                        onDone()
                    }
                ) {
                    Text("Done")
                }
            }
        )
    }
}
