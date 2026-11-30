import 'package:flutter/material.dart';

import '../camera.dart';
import '../nav.dart';
import '../services.dart';
import '../state.dart';
import '../strings.dart';
import '../test_ids.dart';
import '../widgets.dart';
import 'shared.dart';

class CommerceHomePage extends StatelessWidget {
  const CommerceHomePage({super.key});

  @override
  Widget build(BuildContext context) {
    final state = AppScope.of(context);
    return AppScaffold(
      title: S.shopTitle,
      hideBack: true,
      children: [
        const ScreenHeader(S.shopFeatured, subtitle: S.shopFeaturedSub),
        Text('Signed in as ${state.name.isEmpty ? 'Shopper' : state.name}'),
        const SizedBox(height: 8),
        AppButton(S.visualSearchBarcode,
            id: TestIds.barcodeOpen, secondary: true, onPressed: () => push(context, const BarcodePage())),
        AppButton(S.calculateShipping,
            id: TestIds.locationFetch, secondary: true, onPressed: () => push(context, const ShippingPage())),
        const SizedBox(height: 8),
        GridView.count(
          crossAxisCount: 2,
          shrinkWrap: true,
          physics: const NeverScrollableScrollPhysics(),
          mainAxisSpacing: 12,
          crossAxisSpacing: 12,
          childAspectRatio: 0.78,
          children: [for (final p in catalog) _ProductCard(p)],
        ),
        const SharedTools(withBarcode: true),
      ],
    );
  }
}

class _ProductCard extends StatelessWidget {
  const _ProductCard(this.product);
  final CartItem product;

  @override
  Widget build(BuildContext context) {
    final cs = Theme.of(context).colorScheme;
    return Hook(
      TestIds.product(product.sku),
      child: Card(
        clipBehavior: Clip.antiAlias,
        elevation: 0,
        color: Colors.white,
        shape: RoundedRectangleBorder(
          borderRadius: BorderRadius.circular(14),
          side: const BorderSide(color: Color(0xFFE2E4EA)),
        ),
        child: InkWell(
          onTap: () {
            AppScope.read(context).update((s) => s.cart = product);
            push(context, const CheckoutPage());
          },
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Expanded(
                child: Image.network(
                  'https://picsum.photos/seed/${product.sku}/400/400',
                  width: double.infinity,
                  fit: BoxFit.cover,
                  errorBuilder: (_, _, _) => Container(color: const Color(0xFFEEEEEE)),
                ),
              ),
              Padding(
                padding: const EdgeInsets.all(10),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(product.sku,
                        style: TextStyle(fontSize: 11, color: cs.secondary, fontWeight: FontWeight.w600)),
                    Text(product.name, style: const TextStyle(fontWeight: FontWeight.w600)),
                    Bold(money(product.price), color: cs.primary),
                  ],
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}

class BarcodePage extends StatelessWidget {
  const BarcodePage({super.key});

  @override
  Widget build(BuildContext context) {
    final state = AppScope.of(context);
    final cs = Theme.of(context).colorScheme;
    final code = state.barcode;
    Future<void> scan() async {
      final r = await BarcodeScannerPage.open(context);
      if (r != null) state.update((s) => s.barcode = r);
    }

    return AppScaffold(
      title: S.barcodeScannerTitle,
      children: [
        const ScreenHeader(S.scanABarcode, subtitle: S.scanBarcodeSub),
        if (code == null) ...[
          Container(
            height: 170,
            decoration: BoxDecoration(color: const Color(0xFFE2E4EA), borderRadius: BorderRadius.circular(16)),
            child: const Column(
              mainAxisAlignment: MainAxisAlignment.center,
              children: [Icon(Icons.qr_code_scanner, size: 40), SizedBox(height: 8), Text(S.noBarcodeYet)],
            ),
          ),
          gap,
          AppButton(S.openBarcodeScanner, id: TestIds.barcodeOpenScanner, onPressed: scan),
        ] else ...[
          InfoCard(filled: true, id: TestIds.barcodeValue, children: [
            const Text(S.barcodeScanned, style: TextStyle(fontSize: 13)),
            Bold(code.raw, size: 20),
            Hook(TestIds.barcodeFormat, child: Text('Format: ${code.format}')),
          ]),
          Bold(S.whatsInBarcode, color: cs.secondary),
          InfoCard(id: TestIds.barcodePayload, children: [
            Bold(code.raw.startsWith(RegExp(r'https?://')) ? 'Web link' : 'Text / product code'),
            Text(code.raw),
          ]),
          Bold(S.mappedMockProduct, color: cs.secondary),
          InfoCard(children: [
            Bold(barcodeSampleProduct.name, size: 17),
            Text('Catalog SKU ${barcodeSampleProduct.sku}'),
            Bold(money(barcodeSampleProduct.price), color: cs.primary),
            const Text(S.demoMappingOnly, style: TextStyle(fontSize: 12)),
          ]),
          AppButton(S.addMockToCart, onPressed: () {
            state.update((s) => s.cart = CartItem(barcodeSampleProduct.name, code.raw, barcodeSampleProduct.price));
            push(context, const CheckoutPage());
          }),
          AppButton(S.scanAnother, secondary: true, onPressed: scan),
        ],
      ],
    );
  }
}

class ShippingPage extends StatefulWidget {
  const ShippingPage({super.key});

  @override
  State<ShippingPage> createState() => _ShippingPageState();
}

class _ShippingPageState extends State<ShippingPage> with GpsReader {
  @override
  Widget build(BuildContext context) {
    final region = gps == null ? S.detectingGps : (gps!.region.isEmpty ? 'Default region' : gps!.region);
    return AppScaffold(
      title: S.shippingTitle,
      children: [
        const ScreenHeader(S.deliveryRegion, subtitle: S.deliveryRegionSub),
        AppField(
          key: ValueKey(region),
          label: S.shipToGps,
          id: TestIds.geoIpStatus,
          readOnly: true,
          initialValue: region,
        ),
        GpsStatusCard(gps),
        const InfoCard(children: [Bold('Express 1–2 days · \$8.50'), Text('Standard 4–6 days · \$3.20')]),
        AppButton(S.refreshGpsRegion, id: TestIds.locationFetch, onPressed: refreshGps),
      ],
    );
  }
}

class CheckoutPage extends StatelessWidget {
  const CheckoutPage({super.key});

  @override
  Widget build(BuildContext context) {
    final item = AppScope.of(context).cart ?? catalog.first;
    return AppScaffold(
      title: S.checkoutTitle,
      children: [
        const ScreenHeader(S.confirmBiometrics, subtitle: S.confirmBiometricsSub),
        InfoCard(children: [Bold('🛍️ ${item.name}'), Text('${money(item.price)} · ${item.sku}')]),
        gap,
        BiometricButton(
          label: S.authorizeBiometrics,
          reason: 'Confirm ${item.name}',
          onSuccess: () => push(context, const CartPage()),
        ),
      ],
    );
  }
}

class CartPage extends StatefulWidget {
  const CartPage({super.key});

  @override
  State<CartPage> createState() => _CartPageState();
}

class _CartPageState extends State<CartPage> {
  String? _saved;
  String? _error;
  bool _busy = false;

  @override
  Widget build(BuildContext context) {
    final state = AppScope.of(context);
    final item = state.cart ?? catalog.first;
    final code = state.barcode;
    return AppScaffold(
      title: S.cartTitle,
      children: [
        const ScreenHeader(S.productInCart, subtitle: S.cartSub),
        InfoCard(children: [
          Bold(item.name, size: 17),
          Text('SKU ${item.sku}'),
          if (code != null) Text('Scanned barcode: ${code.raw} (${code.format})'),
          const Text('Qty 1'),
          const SizedBox(height: 6),
          Bold('Total  ${money(item.price)}', id: TestIds.cartTotal),
        ]),
        if (_saved != null)
          Bold(receiptSaved(_saved!), id: TestIds.receiptStatus, color: Theme.of(context).colorScheme.secondary),
        ErrorText(_error),
        AppButton(
          S.checkoutDownloadReceipt,
          id: TestIds.fileDownload,
          loading: _busy,
          onPressed: () async {
            setState(() {
              _busy = true;
              _error = null;
            });
            try {
              final name = await createReceipt('Nexus Shop receipt', [
                ('Product', item.name),
                ('SKU', item.sku),
                ('Amount', money(item.price)),
              ]);
              setState(() => _saved = name);
            } catch (e) {
              setState(() => _error = '$e');
            } finally {
              setState(() => _busy = false);
            }
          },
        ),
      ],
    );
  }
}
