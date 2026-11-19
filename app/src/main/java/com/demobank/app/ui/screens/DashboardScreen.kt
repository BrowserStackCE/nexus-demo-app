package com.demobank.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.demobank.app.R
import com.demobank.app.ui.components.CenteredLoading
import com.demobank.app.ui.components.CircularProfileImage
import com.demobank.app.ui.components.PrimaryButton
import com.demobank.app.ui.components.SecondaryButton
import com.demobank.app.ui.shared.DemoContextCard
import com.demobank.app.ui.shared.SharedDemoTools
import com.demobank.app.ui.demo.depositLocator
import com.demobank.app.ui.testing.TestTags
import com.demobank.app.ui.testing.testHook
import com.demobank.app.viewmodel.DemoBankViewModel

@Composable
fun DashboardScreen(
    viewModel: DemoBankViewModel,
    onDeposit: () -> Unit,
    onWithdraw: () -> Unit,
    onProfile: () -> Unit,
    onLocator: () -> Unit = {},
    onTransfer: () -> Unit = {},
    onKyc: () -> Unit = {},
    onChangeDomain: () -> Unit = {}
) {
    val profile by viewModel.userProfile.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.loadTransactions()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(
                            R.string.dashboard_greeting,
                            profile.username.ifBlank { "User" }
                        ),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    // Branch name from GPS state — e.g. DemoBank (California)
                    Text(
                        text = uiState.branchLabel,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                CircularProfileImage(
                    uri = profile.profileImageUri,
                    size = 56.dp,
                    modifier = Modifier.clickable(onClick = onProfile)
                )
            }
        }

        item {
            DemoContextCard(viewModel)
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = stringResource(R.string.current_balance),
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "$" + "%.2f".format(profile.balance),
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PrimaryButton(
                    text = stringResource(R.string.deposit),
                    onClick = onDeposit,
                    modifier = Modifier
                        .weight(1f)
                        .depositLocator()
                )
                SecondaryButton(
                    text = stringResource(R.string.withdraw),
                    onClick = onWithdraw,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SecondaryButton(
                    text = stringResource(R.string.atm_branch_btn),
                    onClick = onLocator,
                    modifier = Modifier
                        .weight(1f)
                        .testHook(TestTags.LOCATION_FETCH)
                )
                PrimaryButton(
                    text = stringResource(R.string.transfer),
                    onClick = onTransfer,
                    modifier = Modifier
                        .weight(1f)
                        .testHook(TestTags.BIOMETRIC_AUTHORIZE)
                )
            }
        }

        item {
            SharedDemoTools(
                onProfilePhoto = onProfile,
                onKyc = onKyc,
                onChangeDomain = onChangeDomain
            )
        }

        item {
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.recent_transactions),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "GET jsonplaceholder.typicode.com/posts",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (uiState.isLoadingTransactions) {
            item {
                CenteredLoading(stringResource(R.string.loading_transactions))
            }
        } else {
            items(uiState.transactions, key = { it.id }) { tx ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (tx.isCredit) {
                                Icons.AutoMirrored.Filled.TrendingUp
                            } else {
                                Icons.AutoMirrored.Filled.TrendingDown
                            },
                            contentDescription = null,
                            tint = if (tx.isCredit) {
                                MaterialTheme.colorScheme.secondary
                            } else {
                                MaterialTheme.colorScheme.error
                            },
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = tx.title,
                            modifier = Modifier.weight(1f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = (if (tx.isCredit) "+" else "-") + "$" + "%.2f".format(tx.amount),
                            fontWeight = FontWeight.SemiBold,
                            color = if (tx.isCredit) {
                                MaterialTheme.colorScheme.secondary
                            } else {
                                MaterialTheme.colorScheme.error
                            }
                        )
                    }
                }
            }
            if (uiState.transactions.isEmpty() && uiState.errorMessage != null) {
                item {
                    Text(
                        text = uiState.errorMessage.orEmpty(),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        item {
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            Spacer(Modifier.height(24.dp))
        }
    }
}
