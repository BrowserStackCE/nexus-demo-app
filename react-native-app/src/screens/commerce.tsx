import React, { useState } from 'react';
import { Image, Linking, Pressable, StyleSheet, Text, View } from 'react-native';
import { BarcodeScanner } from '../camera';
import { AppButton, Body, Card, ErrorText, Field, Gap, Scaffold, ScreenHeader, usePalette } from '../components';
import { createReceipt } from '../services';
import { BARCODE_SAMPLE_PRODUCT, CATALOG } from '../state';
import { money, receiptSaved, S } from '../strings';
import { TestIDs } from '../testIDs';
import { BiometricButton, GpsStatusCard, SharedTools, useApp, useGps } from './shared';

export function CommerceHomeScreen() {
  const { nav, setCart, profile } = useApp();
  const c = usePalette();
  return (
    <Scaffold title={S.shopTitle} hideBack>
      <ScreenHeader title={S.shopFeatured} subtitle={S.shopFeaturedSub} />
      <Body color={c.muted}>Signed in as {profile.name || 'Shopper'}</Body>
      <Gap h={8} />
      <AppButton testID={TestIDs.BARCODE_OPEN} label={S.visualSearchBarcode} variant="secondary" onPress={() => nav.push({ name: 'barcode' })} />
      <AppButton testID={TestIDs.LOCATION_FETCH} label={S.calculateShipping} variant="secondary" onPress={() => nav.push({ name: 'shipping' })} />
      <Gap h={8} />
      <View style={shop.grid}>
        {CATALOG.map((p) => (
          <Pressable
            key={p.sku}
            testID={TestIDs.product(p.sku)}
            accessibilityRole="button"
            accessibilityLabel={p.name}
            onPress={() => {
              setCart(p);
              nav.push({ name: 'checkout' });
            }}
            style={({ pressed }) => [shop.card, { backgroundColor: c.surface, borderColor: c.border, opacity: pressed ? 0.85 : 1 }]}
          >
            <Image source={{ uri: `https://picsum.photos/seed/${p.sku}/400/400` }} style={shop.image} />
            <View style={{ padding: 10 }}>
              <Text style={{ color: c.secondary, fontSize: 11, fontWeight: '600' }}>{p.sku}</Text>
              <Text style={{ color: c.text, fontWeight: '600' }}>{p.name}</Text>
              <Text style={{ color: c.primary, fontWeight: '800' }}>{money(p.price)}</Text>
            </View>
          </Pressable>
        ))}
      </View>
      <SharedTools onBarcode={() => nav.push({ name: 'barcode' })} />
    </Scaffold>
  );
}

export function BarcodeScreen() {
  const { nav, barcode, setBarcode, setCart } = useApp();
  const c = usePalette();
  const [scanning, setScanning] = useState(false);
  const isUrl = barcode ? /^https?:\/\//i.test(barcode.raw) : false;
  return (
    <Scaffold title={S.barcodeScannerTitle}>
      <ScreenHeader title={S.scanABarcode} subtitle={S.scanBarcodeSub} />
      {barcode ? (
        <>
          <Card style={{ backgroundColor: c.primary, borderColor: c.primary }} testID={TestIDs.BARCODE_VALUE}>
            <Body color={c.onPrimary} size={13}>
              {S.barcodeScanned}
            </Body>
            <Body color={c.onPrimary} bold size={20}>
              {barcode.raw}
            </Body>
            <Body testID={TestIDs.BARCODE_FORMAT} color={c.onPrimary}>
              Format: {barcode.format}
            </Body>
          </Card>
          <Body bold color={c.secondary}>
            {S.whatsInBarcode}
          </Body>
          <Card testID={TestIDs.BARCODE_PAYLOAD}>
            <Body bold>{isUrl ? 'Web link' : 'Text / product code'}</Body>
            <Body>{barcode.raw}</Body>
            {isUrl ? <AppButton label={S.openLink} onPress={() => Linking.openURL(barcode.raw)} /> : null}
          </Card>
          <Body bold color={c.secondary}>
            {S.mappedMockProduct}
          </Body>
          <Card>
            <Body bold size={17}>
              {BARCODE_SAMPLE_PRODUCT.name}
            </Body>
            <Body>Catalog SKU {BARCODE_SAMPLE_PRODUCT.sku}</Body>
            <Body bold color={c.primary}>
              {money(BARCODE_SAMPLE_PRODUCT.price)}
            </Body>
            <Body size={12}>{S.demoMappingOnly}</Body>
          </Card>
          <AppButton
            label={S.addMockToCart}
            onPress={() => {
              setCart({ ...BARCODE_SAMPLE_PRODUCT, sku: barcode.raw || BARCODE_SAMPLE_PRODUCT.sku });
              nav.push({ name: 'checkout' });
            }}
          />
          <AppButton label={S.scanAnother} variant="secondary" onPress={() => setScanning(true)} />
        </>
      ) : (
        <>
          <View style={[shop.empty, { backgroundColor: c.border }]}>
            <Text style={{ fontSize: 36 }}>▦</Text>
            <Body>{S.noBarcodeYet}</Body>
          </View>
          <AppButton testID={TestIDs.BARCODE_OPEN_SCANNER} label={S.openBarcodeScanner} onPress={() => setScanning(true)} />
        </>
      )}
      <BarcodeScanner
        visible={scanning}
        onCancel={() => setScanning(false)}
        onScanned={(raw, format) => {
          setBarcode({ raw, format });
          setScanning(false);
        }}
      />
    </Scaffold>
  );
}

export function ShippingScreen() {
  const [gps, refresh] = useGps();
  return (
    <Scaffold title={S.shippingTitle}>
      <ScreenHeader title={S.deliveryRegion} subtitle={S.deliveryRegionSub} />
      <Field label={S.shipToGps} testID={TestIDs.GEO_IP_STATUS} value={gps?.region || (gps ? 'Default region' : S.detectingGps)} editable={false} />
      <GpsStatusCard gps={gps} />
      <Card>
        <Body bold>Express 1–2 days · $8.50</Body>
        <Body>Standard 4–6 days · $3.20</Body>
      </Card>
      <AppButton testID={TestIDs.LOCATION_FETCH} label={S.refreshGpsRegion} onPress={refresh} />
    </Scaffold>
  );
}

export function CheckoutScreen() {
  const { nav, cart } = useApp();
  const item = cart ?? CATALOG[0];
  return (
    <Scaffold title={S.checkoutTitle}>
      <ScreenHeader title={S.confirmBiometrics} subtitle={S.confirmBiometricsSub} />
      <Card>
        <Body bold>🛍️ {item.name}</Body>
        <Body>{`${money(item.price)} · ${item.sku}`}</Body>
      </Card>
      <Gap />
      <BiometricButton
        label={S.authorizeBiometrics}
        prompt={`Confirm ${item.name}`}
        onSuccess={() => nav.push({ name: 'cart' })}
      />
    </Scaffold>
  );
}

export function CartScreen() {
  const { cart, barcode } = useApp();
  const c = usePalette();
  const item = cart ?? CATALOG[0];
  const [saved, setSaved] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);
  return (
    <Scaffold title={S.cartTitle}>
      <ScreenHeader title={S.productInCart} subtitle={S.cartSub} />
      <Card>
        <Body bold size={17}>
          {item.name}
        </Body>
        <Body>SKU {item.sku}</Body>
        {barcode ? <Body>{`Scanned barcode: ${barcode.raw} (${barcode.format})`}</Body> : null}
        <Body>Qty 1</Body>
        <Gap h={6} />
        <Body testID={TestIDs.CART_TOTAL} bold>{`Total  ${money(item.price)}`}</Body>
      </Card>
      {saved ? (
        <Body testID={TestIDs.RECEIPT_STATUS} bold color={c.secondary}>
          {receiptSaved(saved)}
        </Body>
      ) : null}
      <ErrorText message={error} />
      <AppButton
        testID={TestIDs.FILE_DOWNLOAD}
        label={S.checkoutDownloadReceipt}
        loading={busy}
        onPress={async () => {
          setBusy(true);
          setError(null);
          try {
            const r = await createReceipt({
              title: 'Nexus Shop receipt',
              lines: [
                ['Product', item.name],
                ['SKU', item.sku],
                ['Amount', money(item.price)],
              ],
            });
            setSaved(r.name);
          } catch (e) {
            setError(String(e));
          } finally {
            setBusy(false);
          }
        }}
      />
    </Scaffold>
  );
}

const shop = StyleSheet.create({
  grid: { flexDirection: 'row', flexWrap: 'wrap', justifyContent: 'space-between' },
  card: { width: '48%', borderRadius: 14, borderWidth: 1, overflow: 'hidden', marginBottom: 12 },
  image: { width: '100%', height: 110, backgroundColor: '#eee' },
  empty: { height: 170, borderRadius: 16, alignItems: 'center', justifyContent: 'center', marginBottom: 12 },
});
