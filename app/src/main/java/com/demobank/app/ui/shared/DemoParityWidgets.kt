package com.demobank.app.ui.shared

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import com.demobank.app.ui.components.PrimaryButton
import com.demobank.app.ui.components.SecondaryButton
import com.demobank.app.ui.demo.captureLocator
import com.demobank.app.ui.testing.TestTags
import com.demobank.app.ui.testing.testHook
import com.demobank.app.viewmodel.DemoBankViewModel

/**
 * IP + language + GPS card used on every domain home.
 * Refresh re-runs geo-IP (FR→French, ES→Spanish, else English) so a
 * BrowserStack IP change mid-session is visible without restarting the app.
 */
@Composable
fun DemoContextCard(viewModel: DemoBankViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val requestLocation = rememberLocationPermission { viewModel.resolveGpsBranch() }

    LaunchedEffect(Unit) {
        viewModel.refreshGeoIpLanguage()
        requestLocation()
    }

    val languageName = when (uiState.geoLanguageTag.lowercase()) {
        "fr" -> stringResource(R.string.lang_french)
        "es" -> stringResource(R.string.lang_spanish)
        "en" -> stringResource(R.string.lang_english)
        else -> stringResource(R.string.lang_detecting)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testHook(TestTags.GEO_IP_STATUS),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Language,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.geo_language_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                if (uiState.isResolvingBranch) {
                    Spacer(Modifier.width(10.dp))
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.geo_language_value, languageName, uiState.geoLanguageTag.ifBlank { "—" }),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            if (uiState.geoIpCountry.isNotBlank()) {
                Text(
                    text = stringResource(
                        R.string.geo_ip_info,
                        uiState.geoIpAddress.ifBlank { "—" },
                        uiState.geoIpCountryName.ifBlank { uiState.geoIpCountry }
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(
                    text = stringResource(R.string.geo_ip_waiting),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.gps_status_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Text(
                text = uiState.gpsStatusLabel.ifBlank { stringResource(R.string.gps_checking) },
                style = MaterialTheme.typography.bodyMedium
            )
            if (uiState.branchStateName.isNotBlank()) {
                Text(
                    text = stringResource(R.string.branch_state, uiState.branchStateName),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(12.dp))
            PrimaryButton(
                text = stringResource(R.string.refresh_ip_language),
                onClick = {
                    viewModel.refreshGeoIpLanguage()
                    requestLocation()
                },
                modifier = Modifier.testHook(TestTags.LOCATION_FETCH)
            )
        }
    }
}

/** JSONPlaceholder GET feed so Network Logs work on every domain home. */
@Composable
fun NetworkActivitySection(viewModel: DemoBankViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.loadTransactions() }

    Column(Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.network_activity),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = "GET jsonplaceholder.typicode.com/posts?_limit=5",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        if (uiState.isLoadingTransactions) {
            CenteredLoading(stringResource(R.string.loading_transactions))
        } else {
            uiState.transactions.take(5).forEach { tx ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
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
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = tx.title,
                            modifier = Modifier.weight(1f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
            if (uiState.transactions.isEmpty() && uiState.errorMessage != null) {
                Text(uiState.errorMessage.orEmpty(), color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

/** Shared demo-tool shortcuts (barcode is ecommerce-only). */
@Composable
fun SharedDemoTools(
    onProfilePhoto: () -> Unit,
    onKyc: () -> Unit,
    onChangeDomain: () -> Unit,
    onBarcode: (() -> Unit)? = null
) {
    Column(Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.shared_demo_tools),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(8.dp))
        if (onBarcode != null) {
            SecondaryButton(
                text = stringResource(R.string.scan_barcode),
                onClick = onBarcode
            )
            Spacer(Modifier.height(8.dp))
        }
        SecondaryButton(
            text = stringResource(R.string.capture_image),
            onClick = onProfilePhoto,
            modifier = Modifier.captureLocator()
        )
        Spacer(Modifier.height(8.dp))
        SecondaryButton(
            text = stringResource(R.string.upload_aadhaar_file),
            onClick = onKyc,
            modifier = Modifier.testHook(TestTags.FILE_UPLOAD)
        )
        Spacer(Modifier.height(8.dp))
        SecondaryButton(
            text = stringResource(R.string.change_domain),
            onClick = onChangeDomain
        )
    }
}
