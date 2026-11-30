import React, { useCallback, useEffect, useState } from 'react';
import { InAppCamera } from '../camera';
import { AppButton, Body, Card, ErrorText, Gap, Scaffold, ScreenHeader, usePalette } from '../components';
import { useNav } from '../nav';
import { confirmBiometric, GpsResult, readGps } from '../services';
import { useAppState } from '../state';
import { S } from '../strings';
import { TestIDs } from '../testIDs';

/** "Shared demo tools" block shown at the bottom of every domain home. */
export function SharedTools({ onBarcode }: { onBarcode?: () => void }) {
  const nav = useNav();
  return (
    <>
      <Gap h={8} />
      <Body bold size={17}>
        {S.sharedDemoTools}
      </Body>
      {onBarcode ? <AppButton label={S.scanBarcode} variant="secondary" onPress={onBarcode} /> : null}
      <AppButton
        testID={TestIDs.CAMERA_CAPTURE}
        label={S.captureImage}
        variant="secondary"
        onPress={() => nav.push({ name: 'profilePhoto', onboarding: false })}
      />
      <AppButton
        testID={TestIDs.FILE_UPLOAD}
        label={S.uploadAadhaarFile}
        variant="secondary"
        onPress={() => nav.push({ name: 'kyc', onboarding: false })}
      />
      <AppButton
        testID={TestIDs.CHANGE_DOMAIN}
        label={S.changeDomain}
        variant="secondary"
        onPress={() => nav.popTo('domainSelector')}
      />
    </>
  );
}

/** Reads GPS when the screen opens; returns the result and a refresh function. */
export function useGps(): [GpsResult | null, () => void] {
  const [gps, setGps] = useState<GpsResult | null>(null);
  const refresh = useCallback(() => {
    setGps(null);
    readGps().then(setGps);
  }, []);
  useEffect(refresh, [refresh]);
  return [gps, refresh];
}

export function GpsStatusCard({ gps }: { gps: GpsResult | null }) {
  const c = usePalette();
  return (
    <Card>
      <Body testID={TestIDs.GPS_STATUS} bold color={gps?.on ? c.primary : c.text}>
        {gps ? gps.label : S.detectingGps}
      </Body>
    </Card>
  );
}

/** A button that asks for biometrics and calls onSuccess when the user passes. */
export function BiometricButton({
  label,
  prompt,
  onSuccess,
}: {
  label: string;
  prompt: string;
  onSuccess: () => void;
}) {
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);
  return (
    <>
      <ErrorText message={error} />
      <AppButton
        testID={TestIDs.BIOMETRIC_AUTHORIZE}
        label={label}
        loading={busy}
        onPress={async () => {
          setError(null);
          setBusy(true);
          const r = await confirmBiometric(prompt);
          setBusy(false);
          if (r.ok) onSuccess();
          else setError(r.error ?? 'Cancelled');
        }}
      />
    </>
  );
}

/** Generic "open camera → show captured image" screen (prescription, passport, standalone). */
export function CameraDocScreen({ title, header, sub }: { title: string; header: string; sub: string }) {
  const [open, setOpen] = useState(false);
  const [uri, setUri] = useState<string | null>(null);
  return (
    <Scaffold title={title}>
      <ScreenHeader title={header} subtitle={sub} />
      {uri ? (
        <Card>
          <Body bold>{S.documentReceived}</Body>
          <Body size={12}>{uri.split('/').pop()}</Body>
        </Card>
      ) : null}
      <AppButton testID={TestIDs.CAMERA_CAPTURE} label={S.openCamera} onPress={() => setOpen(true)} />
      <InAppCamera
        visible={open}
        onCancel={() => setOpen(false)}
        onCaptured={(u) => {
          setUri(u);
          setOpen(false);
        }}
      />
    </Scaffold>
  );
}

export function StandaloneHubScreen() {
  const nav = useNav();
  return (
    <Scaffold title={S.standaloneTitle} testID={TestIDs.STANDALONE_HUB_ROOT}>
      <ScreenHeader title={S.standaloneTitle} subtitle={S.standaloneBody} />
      <AppButton testID={TestIDs.STANDALONE_ITEM_BIOMETRIC} label="Biometrics" variant="secondary" onPress={() => nav.push({ name: 'biometricDemo' })} />
      <AppButton testID={TestIDs.STANDALONE_ITEM_GPS} label="GPS location" variant="secondary" onPress={() => nav.push({ name: 'gpsDemo' })} />
      <AppButton testID={TestIDs.STANDALONE_ITEM_BARCODE} label="Barcode scanner" variant="secondary" onPress={() => nav.push({ name: 'barcode' })} />
      <AppButton testID={TestIDs.STANDALONE_ITEM_IMAGE} label="Camera image" variant="secondary" onPress={() => nav.push({ name: 'prescription' })} />
    </Scaffold>
  );
}

export function GpsDemoScreen() {
  const [gps, refresh] = useGps();
  return (
    <Scaffold title="GPS location">
      <ScreenHeader title="Device GPS" subtitle="Reads the current position and reverse-geocodes it." />
      <GpsStatusCard gps={gps} />
      <AppButton testID={TestIDs.LOCATION_FETCH} label={S.refreshGps} onPress={refresh} />
    </Scaffold>
  );
}

export function BiometricDemoScreen() {
  const [result, setResult] = useState<string | null>(null);
  return (
    <Scaffold title="Biometrics">
      <ScreenHeader title="Biometric prompt" subtitle="Face ID / fingerprint. BrowserStack can pass or fail it." />
      {result ? (
        <Card>
          <Body bold>{result}</Body>
        </Card>
      ) : null}
      <BiometricButton label={S.authorizeBiometrics} prompt="Confirm it's you" onSuccess={() => setResult('Authenticated ✔')} />
    </Scaffold>
  );
}

/** Small helper for screens that need the app state + nav together. */
export function useApp() {
  return { ...useAppState(), nav: useNav() };
}
