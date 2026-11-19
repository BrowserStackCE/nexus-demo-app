package com.demobank.app.ui.ecommerce

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.demobank.app.R
import com.demobank.app.ui.components.DemoBankScaffold
import com.demobank.app.ui.components.PrimaryButton
import com.demobank.app.ui.components.ScreenHeader
import com.demobank.app.ui.components.SecondaryButton
import com.demobank.app.ui.shared.DemoContextCard
import com.demobank.app.ui.shared.NetworkActivitySection
import com.demobank.app.ui.shared.SharedDemoTools
import com.demobank.app.ui.shared.launchBiometric
import com.demobank.app.ui.shared.rememberLocationPermission
import com.demobank.app.ui.testing.TestTags
import com.demobank.app.ui.testing.testHook
import com.demobank.app.util.BarcodeContentParser
import com.demobank.app.util.PdfReceiptHelper
import com.demobank.app.viewmodel.CartItem
import com.demobank.app.viewmodel.DemoBankViewModel

private val catalog = listOf(
    CartItem("Aether Wireless Buds", "NX-BUD-01", 129.0),
    CartItem("Nimbus Running Shoes", "NX-SHOE-02", 98.0),
    CartItem("Lumen Desk Lamp", "NX-LAMP-03", 64.0),
    CartItem("Cascade Water Bottle", "NX-BTL-04", 28.0)
)

@Composable
fun CommerceHomeScreen(
    viewModel: DemoBankViewModel,
    onVisualSearch: () -> Unit,
    onShipping: () -> Unit,
    onCheckout: () -> Unit,
    onProfilePhoto: () -> Unit,
    onKyc: () -> Unit,
    onBack: () -> Unit
) {
    DemoBankScaffold(title = stringResource(R.string.shop_title), onBack = onBack) {
        ScreenHeader(stringResource(R.string.shop_featured), stringResource(R.string.shop_featured_sub))
        DemoContextCard(viewModel)
        Spacer(Modifier.height(16.dp))
        SecondaryButton(
            text = stringResource(R.string.visual_search_barcode),
            onClick = onVisualSearch,
            modifier = Modifier.testHook(TestTags.BARCODE_OPEN)
        )
        Spacer(Modifier.height(10.dp))
        SecondaryButton(
            text = stringResource(R.string.calculate_shipping),
            onClick = onShipping,
            modifier = Modifier.testHook(TestTags.LOCATION_FETCH)
        )
        Spacer(Modifier.height(16.dp))
        catalog.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                row.forEach { product ->
                    ProductCard(product, Modifier.weight(1f)) {
                        viewModel.setCartItem(product)
                        onCheckout()
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
            Spacer(Modifier.height(12.dp))
        }
        Spacer(Modifier.height(8.dp))
        NetworkActivitySection(viewModel)
        Spacer(Modifier.height(16.dp))
        SharedDemoTools(
            onBarcode = onVisualSearch,
            onProfilePhoto = onProfilePhoto,
            onKyc = onKyc,
            onChangeDomain = onBack
        )
    }
}

@Composable
private fun ProductCard(product: CartItem, modifier: Modifier, onBuy: () -> Unit) {
    Card(
        modifier = modifier.clickable(onClick = onBuy),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column {
            AsyncImage(
                model = "https://picsum.photos/seed/${product.sku}/400/400",
                contentDescription = product.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(110.dp)
            )
            Column(Modifier.padding(10.dp)) {
                Text(product.sku, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                Text(product.name, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                Text("$" + "%.2f".format(product.price), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun CommerceVisualSearchScreen(
    viewModel: DemoBankViewModel,
    onBack: () -> Unit,
    onAddToCart: (() -> Unit)? = null,
    enableCart: Boolean = true
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val dummy = DemoBankViewModel.BARCODE_SAMPLE_PRODUCT
    BarcodeScannerGate(
        onScanned = { scanned ->
            viewModel.setScannedBarcode(scanned.rawValue, scanned.format)
        }
    ) { openScanner ->
        DemoBankScaffold(title = stringResource(R.string.barcode_scanner_title), onBack = onBack) {
            ScreenHeader(
                stringResource(R.string.scan_a_barcode),
                stringResource(R.string.scan_barcode_sub)
            )
            if (uiState.lastBarcodeRaw.isNotBlank()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testHook(TestTags.BARCODE_VALUE),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            stringResource(R.string.barcode_scanned),
                            color = MaterialTheme.colorScheme.onPrimary,
                            style = MaterialTheme.typography.labelMedium
                        )
                        Text(
                            uiState.lastBarcodeRaw,
                            color = MaterialTheme.colorScheme.onPrimary,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            stringResource(R.string.barcode_format, uiState.lastBarcodeFormat),
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f),
                            modifier = Modifier.testHook(TestTags.BARCODE_FORMAT)
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                BarcodePayloadSection(
                    raw = uiState.lastBarcodeRaw,
                    format = uiState.lastBarcodeFormat
                )
                Spacer(Modifier.height(16.dp))
                Text(stringResource(R.string.mapped_mock_product), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                Spacer(Modifier.height(6.dp))
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text(dummy.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        Text("Catalog SKU  ${dummy.sku}")
                        Text("$" + "%.2f".format(dummy.price), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        Text(
                            stringResource(R.string.demo_mapping_only),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                if (enableCart && onAddToCart != null) {
                    PrimaryButton(
                        text = stringResource(R.string.add_mock_to_cart),
                        onClick = {
                            viewModel.setCartItem(dummy.copy(sku = uiState.lastBarcodeRaw.ifBlank { dummy.sku }))
                            onAddToCart()
                        }
                    )
                    Spacer(Modifier.height(8.dp))
                }
                SecondaryButton(text = stringResource(R.string.scan_another_barcode), onClick = openScanner)
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(40.dp))
                        Spacer(Modifier.height(8.dp))
                        Text(stringResource(R.string.no_barcode_yet))
                    }
                }
                Spacer(Modifier.height(16.dp))
                PrimaryButton(text = stringResource(R.string.open_barcode_scanner), onClick = openScanner)
            }
        }
    }
}

@Composable
fun CommerceShippingScreen(viewModel: DemoBankViewModel, onBack: () -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val requestLocation = rememberLocationPermission { viewModel.resolveGpsBranch() }
    LaunchedEffect(Unit) {
        viewModel.refreshGeoIpLanguage()
        requestLocation()
    }
    val region = uiState.branchStateName.ifBlank {
        uiState.geoIpCountryName.ifBlank { "" }
    }
    DemoBankScaffold(title = stringResource(R.string.shipping_title), onBack = onBack) {
        ScreenHeader(stringResource(R.string.delivery_region), stringResource(R.string.delivery_region_sub))
        OutlinedTextField(
            value = region.ifBlank { stringResource(R.string.detecting_gps) },
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(R.string.ship_to_gps)) },
            modifier = Modifier.fillMaxWidth().testHook(TestTags.GEO_IP_STATUS)
        )
        Spacer(Modifier.height(12.dp))
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text(uiState.gpsStatusLabel.ifBlank { "Locating…" }, fontWeight = FontWeight.SemiBold)
                if (uiState.geoIpCountry.isNotBlank()) {
                    Text("IP fallback: ${uiState.geoIpCountryName} (${uiState.geoIpAddress})")
                }
                Spacer(Modifier.height(12.dp))
                Text("Express 1–2 days  ·  $8.50", fontWeight = FontWeight.SemiBold)
                Text("Standard 4–6 days  ·  $3.20")
            }
        }
        Spacer(Modifier.height(16.dp))
        PrimaryButton(
            text = stringResource(R.string.refresh_gps_region),
            onClick = requestLocation,
            modifier = Modifier.testHook(TestTags.LOCATION_FETCH)
        )
    }
}

@Composable
fun CommerceCheckoutScreen(viewModel: DemoBankViewModel, onBack: () -> Unit, onAuthorized: () -> Unit) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val item = uiState.cartItem ?: catalog.first()
    var error by remember { mutableStateOf<String?>(null) }
    DemoBankScaffold(title = stringResource(R.string.checkout_title), onBack = onBack) {
        ScreenHeader(stringResource(R.string.confirm_biometrics), stringResource(R.string.confirm_biometrics_sub))
        Card(modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.ShoppingBag, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.size(12.dp))
                Column {
                    Text(item.name, fontWeight = FontWeight.Bold)
                    Text("$" + "%.2f".format(item.price) + " · ${item.sku}")
                }
            }
        }
        if (error != null) {
            Spacer(Modifier.height(8.dp))
            Text(error.orEmpty(), color = MaterialTheme.colorScheme.error)
        }
        Spacer(Modifier.height(20.dp))
        PrimaryButton(
            text = stringResource(R.string.authorize_biometrics),
            modifier = Modifier.testHook(TestTags.BIOMETRIC_AUTHORIZE),
            onClick = {
                launchBiometric(
                    context = context,
                    title = "Add to cart",
                    subtitle = "Confirm ${item.name}",
                    onSuccess = {
                        viewModel.setCartItem(item)
                        onAuthorized()
                    },
                    onError = { error = it }
                )
            }
        )
    }
}

@Composable
fun CommerceCartScreen(viewModel: DemoBankViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val item = uiState.cartItem ?: catalog.first()
    var savedName by remember { mutableStateOf<String?>(null) }
    val region = uiState.branchStateName.ifBlank { uiState.geoIpCountryName.ifBlank { "Default region" } }

    DemoBankScaffold(title = stringResource(R.string.cart_title), onBack = onBack) {
        ScreenHeader(stringResource(R.string.product_in_cart), stringResource(R.string.cart_sub))
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text(item.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Text("SKU ${item.sku}")
                if (uiState.lastBarcodeRaw.isNotBlank()) {
                    Text("Scanned barcode: ${uiState.lastBarcodeRaw} (${uiState.lastBarcodeFormat})")
                }
                Text("Qty 1")
                Text("Ship to $region", color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(8.dp))
                Text("Total  $" + "%.2f".format(item.price), fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(16.dp))
        if (savedName != null) {
            Text(stringResource(R.string.receipt_saved, savedName.orEmpty()), color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(12.dp))
        }
        PrimaryButton(
            text = stringResource(R.string.checkout_download_receipt),
            modifier = Modifier.testHook(TestTags.FILE_DOWNLOAD),
            onClick = {
                val pdf = PdfReceiptHelper.createShopReceipt(
                    context = context,
                    product = item.name,
                    sku = item.sku,
                    amount = item.price,
                    region = region
                )
                savedName = pdf.displayName
            }
        )
    }
}

@Composable
private fun BarcodePayloadSection(raw: String, format: String) {
    val context = LocalContext.current
    val payload = remember(raw, format) { BarcodeContentParser.parse(raw, format) }
    var openError by remember { mutableStateOf<String?>(null) }
    val openLabel = when (payload.kind) {
        BarcodeContentParser.Kind.URL -> stringResource(R.string.open_link_browser)
        BarcodeContentParser.Kind.APP_LINK -> stringResource(R.string.open_in_app)
        BarcodeContentParser.Kind.STORE -> stringResource(R.string.open_store_listing)
        else -> null
    }
    Text(
        stringResource(R.string.whats_in_barcode),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.secondary
    )
    Spacer(Modifier.height(6.dp))
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testHook(TestTags.BARCODE_PAYLOAD),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(payload.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Text(payload.detail, style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(8.dp))
            Text(payload.raw, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
            if (openLabel != null && payload.openUri != null) {
                Spacer(Modifier.height(12.dp))
                PrimaryButton(
                    text = openLabel,
                    modifier = Modifier.testHook(TestTags.BARCODE_OPEN),
                    onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, payload.openUri)
                        openError = try {
                            context.startActivity(intent)
                            null
                        } catch (e: Exception) {
                            e.message ?: "No app can open this link."
                        }
                    }
                )
            }
            if (openError != null) {
                Spacer(Modifier.height(8.dp))
                Text(openError.orEmpty(), color = MaterialTheme.colorScheme.error)
            }
        }
    }
}
