import React, { useState } from 'react';
import { AppButton, Body, Card, ErrorText, Field, Gap, Scaffold, ScreenHeader, usePalette } from '../components';
import { createReceipt } from '../services';
import { hello, money, receiptSaved, S } from '../strings';
import { TestIDs } from '../testIDs';
import { BiometricButton, CameraDocScreen, GpsStatusCard, SharedTools, useApp, useGps } from './shared';

// ── Healthcare ──────────────────────────────────────────────────────────────

export function HealthHomeScreen() {
  const { nav, profile } = useApp();
  const c = usePalette();
  return (
    <Scaffold title={S.patientHome} hideBack>
      <ScreenHeader title={hello(profile.name || 'Patient')} subtitle={S.healthHomeSub} />
      <Card style={{ backgroundColor: c.primary, borderColor: c.primary }}>
        <Body color={c.onPrimary}>{S.nextAppointment}</Body>
        <Body color={c.onPrimary} bold size={18}>
          Dr. Meera Nair · Cardiology
        </Body>
        <Body color={c.onPrimary}>Tomorrow · 10:30 AM</Body>
      </Card>
      <AppButton testID={TestIDs.LOCATION_FETCH} label={S.findHospitals} onPress={() => nav.push({ name: 'nearby' })} />
      <AppButton label={S.uploadPrescription} variant="secondary" onPress={() => nav.push({ name: 'prescription' })} />
      <AppButton label={S.viewRecords} variant="secondary" onPress={() => nav.push({ name: 'records' })} />
      <SharedTools />
    </Scaffold>
  );
}

export function NearbyScreen() {
  const [gps, refresh] = useGps();
  return (
    <Scaffold title={S.nearMe}>
      <ScreenHeader title={gps?.region ? `Care near ${gps.region}` : S.nearMe} subtitle="Hospitals mapped from device GPS." />
      <GpsStatusCard gps={gps} />
      {gps?.on
        ? ['City General Hospital · 1.2 km', 'Sunrise Multispeciality · 2.8 km', 'Green Valley Clinic · 3.5 km'].map((h) => (
            <Card key={h}>
              <Body bold>{h}</Body>
            </Card>
          ))
        : null}
      <AppButton testID={TestIDs.LOCATION_FETCH} label="Refresh location" onPress={refresh} />
    </Scaffold>
  );
}

export const PrescriptionScreen = () => (
  <CameraDocScreen title={S.prescriptionTitle} header={S.scanRx} sub={S.scanRxSub} />
);

export function RecordsScreen() {
  const [unlocked, setUnlocked] = useState(false);
  return (
    <Scaffold title={S.recordsTitle}>
      <ScreenHeader title={S.sensitiveRecords} subtitle={S.sensitiveRecordsSub} />
      {unlocked ? (
        ['Blood panel · 12 Oct', 'ECG report · 03 Sep', 'Vaccination record · 21 Jun'].map((r) => (
          <Card key={r}>
            <Body bold>{r}</Body>
          </Card>
        ))
      ) : (
        <BiometricButton label={S.unlockBiometrics} prompt="Unlock medical records" onSuccess={() => setUnlocked(true)} />
      )}
    </Scaffold>
  );
}

// ── Travel ──────────────────────────────────────────────────────────────────

export function TravelHomeScreen() {
  const { nav } = useApp();
  const [destination, setDestination] = useState('Goa, India');
  return (
    <Scaffold title={S.travelTitle} hideBack>
      <ScreenHeader title={S.whereNext} subtitle={S.travelHomeSub} />
      <Field label={S.destination} value={destination} onChangeText={setDestination} />
      <AppButton testID={TestIDs.LOCATION_FETCH} label={S.localAttractions} onPress={() => nav.push({ name: 'travelLocal' })} />
      <AppButton label={S.scanPassport} variant="secondary" onPress={() => nav.push({ name: 'passport' })} />
      <AppButton label={S.checkoutBooking} variant="secondary" onPress={() => nav.push({ name: 'booking' })} />
      <SharedTools />
    </Scaffold>
  );
}

export function TravelLocalScreen() {
  const [gps, refresh] = useGps();
  return (
    <Scaffold title={S.aroundYou}>
      <ScreenHeader title={`Weather in ${gps?.region || '…'}`} subtitle="Mocked from GPS location." />
      <GpsStatusCard gps={gps} />
      {gps?.on ? (
        <Card>
          <Body bold size={22}>
            28°C · Partly cloudy
          </Body>
          <Body>Old Town walking tour · Harbour market · Sunset point</Body>
        </Card>
      ) : null}
      <AppButton testID={TestIDs.LOCATION_FETCH} label={S.refreshGps} onPress={refresh} />
    </Scaffold>
  );
}

export const PassportScreen = () => (
  <CameraDocScreen title={S.scanPassportTitle} header={S.scanPassportTitle} sub={S.scanPassportSub} />
);

export function BookingScreen() {
  const c = usePalette();
  const [paid, setPaid] = useState(false);
  const [saved, setSaved] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);
  const price = 412;
  return (
    <Scaffold title={S.bookingCheckout}>
      <ScreenHeader title={S.confirmBooking} subtitle={S.confirmBookingSub} />
      <Card>
        <Body bold>Sea View Resort · 3 nights</Body>
        <Body>{money(price)}</Body>
      </Card>
      {!paid ? (
        <BiometricButton label={S.payBiometrics} prompt={`Pay ${money(price)}`} onSuccess={() => setPaid(true)} />
      ) : (
        <>
          <Body bold color={c.primary}>
            Payment confirmed ✔
          </Body>
          <Gap h={6} />
          {saved ? (
            <Body testID={TestIDs.RECEIPT_STATUS} bold color={c.secondary}>
              {receiptSaved(saved)}
            </Body>
          ) : null}
          <ErrorText message={error} />
          <AppButton
            testID={TestIDs.FILE_DOWNLOAD}
            label={S.downloadBookingReceipt}
            onPress={() =>
              createReceipt({
                title: 'Horizon Travel booking',
                lines: [
                  ['Stay', 'Sea View Resort · 3 nights'],
                  ['Amount', money(price)],
                ],
              })
                .then((r) => setSaved(r.name))
                .catch((e) => setError(String(e)))
            }
          />
        </>
      )}
    </Scaffold>
  );
}
