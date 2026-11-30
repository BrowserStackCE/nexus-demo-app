import 'package:flutter/material.dart';

import '../nav.dart';
import '../services.dart';
import '../state.dart';
import '../strings.dart';
import '../test_ids.dart';
import '../widgets.dart';
import 'shared.dart';

// ── Healthcare ──────────────────────────────────────────────────────────────

class HealthHomePage extends StatelessWidget {
  const HealthHomePage({super.key});

  @override
  Widget build(BuildContext context) {
    final state = AppScope.of(context);
    return AppScaffold(
      title: S.patientHome,
      hideBack: true,
      children: [
        ScreenHeader(hello(state.name.isEmpty ? 'Patient' : state.name), subtitle: S.healthHomeSub),
        const InfoCard(filled: true, children: [
          Text(S.nextAppointment),
          Bold('Dr. Meera Nair · Cardiology', size: 18),
          Text('Tomorrow · 10:30 AM'),
        ]),
        AppButton(S.findHospitals, id: TestIds.locationFetch, onPressed: () => push(context, const NearbyPage())),
        AppButton(
          S.uploadPrescription,
          secondary: true,
          onPressed: () => push(
            context,
            const CameraDocPage(title: S.prescriptionTitle, header: S.scanRx, sub: S.scanRxSub),
          ),
        ),
        AppButton(S.viewRecords, secondary: true, onPressed: () => push(context, const RecordsPage())),
        const SharedTools(),
      ],
    );
  }
}

class NearbyPage extends StatefulWidget {
  const NearbyPage({super.key});

  @override
  State<NearbyPage> createState() => _NearbyPageState();
}

class _NearbyPageState extends State<NearbyPage> with GpsReader {
  @override
  Widget build(BuildContext context) {
    final region = gps?.region ?? '';
    return AppScaffold(
      title: S.nearMe,
      children: [
        ScreenHeader(region.isEmpty ? S.nearMe : 'Care near $region', subtitle: 'Hospitals mapped from device GPS.'),
        GpsStatusCard(gps),
        if (gps?.on == true)
          for (final h in const [
            'City General Hospital · 1.2 km',
            'Sunrise Multispeciality · 2.8 km',
            'Green Valley Clinic · 3.5 km',
          ])
            InfoCard(children: [Bold(h)]),
        AppButton('Refresh location', id: TestIds.locationFetch, onPressed: refreshGps),
      ],
    );
  }
}

class RecordsPage extends StatefulWidget {
  const RecordsPage({super.key});

  @override
  State<RecordsPage> createState() => _RecordsPageState();
}

class _RecordsPageState extends State<RecordsPage> {
  bool _unlocked = false;

  @override
  Widget build(BuildContext context) {
    return AppScaffold(
      title: S.recordsTitle,
      children: [
        const ScreenHeader(S.sensitiveRecords, subtitle: S.sensitiveRecordsSub),
        if (_unlocked)
          for (final r in const ['Blood panel · 12 Oct', 'ECG report · 03 Sep', 'Vaccination record · 21 Jun'])
            InfoCard(children: [Bold(r)])
        else
          BiometricButton(
            label: S.unlockBiometrics,
            reason: 'Unlock medical records',
            onSuccess: () => setState(() => _unlocked = true),
          ),
      ],
    );
  }
}

// ── Travel ──────────────────────────────────────────────────────────────────

class TravelHomePage extends StatelessWidget {
  const TravelHomePage({super.key});

  @override
  Widget build(BuildContext context) {
    return AppScaffold(
      title: S.travelTitle,
      hideBack: true,
      children: [
        const ScreenHeader(S.whereNext, subtitle: S.travelHomeSub),
        const AppField(label: S.destination, initialValue: 'Goa, India'),
        AppButton(S.localAttractions, id: TestIds.locationFetch, onPressed: () => push(context, const TravelLocalPage())),
        AppButton(
          S.scanPassport,
          secondary: true,
          onPressed: () => push(
            context,
            const CameraDocPage(title: S.scanPassportTitle, header: S.scanPassportTitle, sub: S.scanPassportSub),
          ),
        ),
        AppButton(S.checkoutBooking, secondary: true, onPressed: () => push(context, const BookingPage())),
        const SharedTools(),
      ],
    );
  }
}

class TravelLocalPage extends StatefulWidget {
  const TravelLocalPage({super.key});

  @override
  State<TravelLocalPage> createState() => _TravelLocalPageState();
}

class _TravelLocalPageState extends State<TravelLocalPage> with GpsReader {
  @override
  Widget build(BuildContext context) {
    return AppScaffold(
      title: S.aroundYou,
      children: [
        ScreenHeader('Weather in ${gps?.region.isNotEmpty == true ? gps!.region : '…'}',
            subtitle: 'Mocked from GPS location.'),
        GpsStatusCard(gps),
        if (gps?.on == true)
          const InfoCard(children: [
            Bold('28°C · Partly cloudy', size: 22),
            Text('Old Town walking tour · Harbour market · Sunset point'),
          ]),
        AppButton(S.refreshGps, id: TestIds.locationFetch, onPressed: refreshGps),
      ],
    );
  }
}

class BookingPage extends StatefulWidget {
  const BookingPage({super.key});

  @override
  State<BookingPage> createState() => _BookingPageState();
}

class _BookingPageState extends State<BookingPage> {
  static const _price = 412.0;
  bool _paid = false;
  String? _saved;
  String? _error;

  @override
  Widget build(BuildContext context) {
    final cs = Theme.of(context).colorScheme;
    return AppScaffold(
      title: S.bookingCheckout,
      children: [
        const ScreenHeader(S.confirmBooking, subtitle: S.confirmBookingSub),
        InfoCard(children: [const Bold('Sea View Resort · 3 nights'), Text(money(_price))]),
        if (!_paid)
          BiometricButton(
            label: S.payBiometrics,
            reason: 'Pay ${money(_price)}',
            onSuccess: () => setState(() => _paid = true),
          )
        else ...[
          Bold('Payment confirmed ✔', color: cs.primary),
          const SizedBox(height: 6),
          if (_saved != null) Bold(receiptSaved(_saved!), id: TestIds.receiptStatus, color: cs.secondary),
          ErrorText(_error),
          AppButton(
            S.downloadBookingReceipt,
            id: TestIds.fileDownload,
            onPressed: () async {
              try {
                final name = await createReceipt('Horizon Travel booking', [
                  ('Stay', 'Sea View Resort · 3 nights'),
                  ('Amount', money(_price)),
                ]);
                setState(() => _saved = name);
              } catch (e) {
                setState(() => _error = '$e');
              }
            },
          ),
        ],
      ],
    );
  }
}
