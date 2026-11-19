package com.demobank.app.ui.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.demobank.app.R
import com.demobank.app.ui.demo.LocalDemoMode
import com.demobank.app.ui.testing.TestTags
import com.demobank.app.ui.testing.testHook
import com.demobank.app.util.NetworkKind
import com.demobank.app.util.NetworkStatusMonitor

/**
 * App-wide overlay: blocking offline dialog + low-speed popup when measured
 * download is ≤ 250 kbps (Wi‑Fi, SIM, or cellular).
 */
@Composable
fun NetworkAwareApp(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val monitor = remember { NetworkStatusMonitor(context) }
    DisposableEffect(monitor) {
        monitor.start()
        onDispose { monitor.stop() }
    }
    val status by monitor.state.collectAsStateWithLifecycle()

    var showOfflineDialog by remember { mutableStateOf(false) }
    var recoveredAwaitingOk by remember { mutableStateOf(false) }
    var showLowDialog by remember { mutableStateOf(false) }
    var dismissedLow by remember { mutableStateOf(false) }

    LaunchedEffect(status.kind) {
        when (status.kind) {
            NetworkKind.OFFLINE -> {
                showOfflineDialog = true
                recoveredAwaitingOk = false
                showLowDialog = false
            }
            NetworkKind.LOW -> {
                if (showOfflineDialog) {
                    recoveredAwaitingOk = true
                } else if (!dismissedLow) {
                    showLowDialog = true
                }
            }
            NetworkKind.OK -> {
                if (showOfflineDialog) {
                    recoveredAwaitingOk = true
                }
                showLowDialog = false
                dismissedLow = false
            }
        }
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            if (LocalDemoMode.current.visualDiffEnabled) {
                Text(
                    text = stringResource(R.string.visual_mode_banner),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.secondary)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    color = MaterialTheme.colorScheme.onSecondary,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelLarge
                )
            }
            Box(Modifier.weight(1f)) {
                content()
            }
        }

        if (showLowDialog && !showOfflineDialog) {
            AlertDialog(
                onDismissRequest = {
                    showLowDialog = false
                    dismissedLow = true
                },
                properties = DialogProperties(
                    dismissOnBackPress = true,
                    dismissOnClickOutside = true
                ),
                modifier = Modifier.testHook(TestTags.NETWORK_LOW_BANNER),
                title = {
                    Text(
                        text = stringResource(R.string.network_low_title),
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        text = if (status.downstreamKbps > 0) {
                            stringResource(R.string.network_low_body_kbps, status.downstreamKbps)
                        } else {
                            stringResource(R.string.network_low_body)
                        }
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showLowDialog = false
                            dismissedLow = true
                        },
                        modifier = Modifier.testHook(TestTags.NETWORK_LOW_OK)
                    ) {
                        Text(stringResource(R.string.network_ok))
                    }
                }
            )
        }

        if (showOfflineDialog) {
            AlertDialog(
                onDismissRequest = { },
                properties = DialogProperties(
                    dismissOnBackPress = false,
                    dismissOnClickOutside = false
                ),
                modifier = Modifier.testHook(TestTags.NETWORK_OFFLINE_DIALOG),
                title = {
                    Text(
                        text = if (recoveredAwaitingOk) {
                            stringResource(R.string.network_restored_title)
                        } else {
                            stringResource(R.string.network_offline_title)
                        },
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        text = if (recoveredAwaitingOk) {
                            stringResource(R.string.network_restored_body)
                        } else {
                            stringResource(R.string.network_offline_body)
                        }
                    )
                },
                confirmButton = {
                    if (recoveredAwaitingOk) {
                        TextButton(
                            onClick = {
                                showOfflineDialog = false
                                recoveredAwaitingOk = false
                            },
                            modifier = Modifier.testHook(TestTags.NETWORK_OFFLINE_OK)
                        ) {
                            Text(stringResource(R.string.network_ok))
                        }
                    } else {
                        Text(
                            text = stringResource(R.string.network_waiting),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }
                }
            )
        }
    }
}
