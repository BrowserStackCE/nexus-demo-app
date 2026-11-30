import 'package:flutter/material.dart';

import '../camera.dart';
import '../nav.dart';
import '../services.dart';
import '../strings.dart';
import '../test_ids.dart';
import '../widgets.dart';
import 'commerce.dart';
import 'onboarding.dart';

/// "Shared demo tools" block shown at the bottom of every domain home.
class SharedTools extends StatelessWidget {
  const SharedTools({super.key, this.withBarcode = false});
  final bool withBarcode;

  @override
  Widget build(BuildContext context) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        const SizedBox(height: 8),
        const Bold(S.sharedDemoTools, size: 17),
        if (withBarcode)
          AppButton(S.scanBarcode, secondary: true, onPressed: () => push(context, const BarcodePage())),
        AppButton(
          S.captureImage,
          id: TestIds.cameraCapture,
          secondary: true,
          onPressed: () => push(context, const ProfilePhotoPage(onboarding: false)),
        ),
        AppButton(
          S.uploadAadhaarFile,
          id: TestIds.fileUpload,
          secondary: true,
          onPressed: () => push(context, const KycPage(onboarding: false)),
        ),
        AppButton(S.changeDomain, id: TestIds.changeDomain, secondary: true, onPressed: () => goToSelector(context)),
      ],
    );
  }
}

/// Base state for screens that read GPS when they open.
mixin GpsReader<T extends StatefulWidget> on State<T> {
  GpsResult? gps;

  @override
  void initState() {
    super.initState();
    refreshGps();
  }

  Future<void> refreshGps() async {
    if (gps != null) setState(() => gps = null);
    final r = await readGps();
    if (mounted) setState(() => gps = r);
  }
}

class GpsStatusCard extends StatelessWidget {
  const GpsStatusCard(this.gps, {super.key});
  final GpsResult? gps;

  @override
  Widget build(BuildContext context) {
    final cs = Theme.of(context).colorScheme;
    return InfoCard(children: [
      Bold(gps?.label ?? S.detectingGps, id: TestIds.gpsStatus, color: gps?.on == true ? cs.primary : null),
    ]);
  }
}

/// A button that asks for biometrics and calls [onSuccess] when the user passes.
class BiometricButton extends StatefulWidget {
  const BiometricButton({super.key, required this.label, required this.reason, required this.onSuccess});
  final String label;
  final String reason;
  final VoidCallback onSuccess;

  @override
  State<BiometricButton> createState() => _BiometricButtonState();
}

class _BiometricButtonState extends State<BiometricButton> {
  String? _error;
  bool _busy = false;

  @override
  Widget build(BuildContext context) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        ErrorText(_error),
        AppButton(
          widget.label,
          id: TestIds.biometricAuthorize,
          loading: _busy,
          onPressed: () async {
            setState(() {
              _error = null;
              _busy = true;
            });
            final r = await confirmBiometric(widget.reason);
            if (!mounted) return;
            setState(() => _busy = false);
            if (r.ok) {
              widget.onSuccess();
            } else {
              setState(() => _error = r.error);
            }
          },
        ),
      ],
    );
  }
}

/// Generic "open camera → show captured image" screen (prescription, passport, standalone).
class CameraDocPage extends StatefulWidget {
  const CameraDocPage({super.key, required this.title, required this.header, required this.sub});
  final String title, header, sub;

  @override
  State<CameraDocPage> createState() => _CameraDocPageState();
}

class _CameraDocPageState extends State<CameraDocPage> {
  String? _path;

  @override
  Widget build(BuildContext context) {
    return AppScaffold(
      title: widget.title,
      children: [
        ScreenHeader(widget.header, subtitle: widget.sub),
        if (_path != null)
          InfoCard(children: [const Bold(S.documentReceived), Text(_path!.split('/').last)]),
        AppButton(
          S.openCamera,
          id: TestIds.cameraCapture,
          onPressed: () async {
            final p = await InAppCameraPage.open(context);
            if (p != null) setState(() => _path = p);
          },
        ),
      ],
    );
  }
}

class StandaloneHubPage extends StatelessWidget {
  const StandaloneHubPage({super.key});

  @override
  Widget build(BuildContext context) {
    return AppScaffold(
      title: S.standaloneTitle,
      master: true,
      rootId: TestIds.standaloneHubRoot,
      children: [
        const ScreenHeader(S.standaloneTitle, subtitle: S.standaloneBody),
        AppButton('Biometrics',
            id: TestIds.standaloneItemBiometric, secondary: true, onPressed: () => push(context, const BiometricDemoPage())),
        AppButton('GPS location',
            id: TestIds.standaloneItemGps, secondary: true, onPressed: () => push(context, const GpsDemoPage())),
        AppButton('Barcode scanner',
            id: TestIds.standaloneItemBarcode, secondary: true, onPressed: () => push(context, const BarcodePage())),
        AppButton(
          'Camera image',
          id: TestIds.standaloneItemImage,
          secondary: true,
          onPressed: () => push(
            context,
            const CameraDocPage(title: 'Camera image', header: 'Camera image', sub: S.scanRxSub),
          ),
        ),
      ],
    );
  }
}

class GpsDemoPage extends StatefulWidget {
  const GpsDemoPage({super.key});

  @override
  State<GpsDemoPage> createState() => _GpsDemoPageState();
}

class _GpsDemoPageState extends State<GpsDemoPage> with GpsReader {
  @override
  Widget build(BuildContext context) {
    return AppScaffold(
      title: 'GPS location',
      master: true,
      children: [
        const ScreenHeader('Device GPS', subtitle: 'Reads the current position and reverse-geocodes it.'),
        GpsStatusCard(gps),
        AppButton(S.refreshGps, id: TestIds.locationFetch, onPressed: refreshGps),
      ],
    );
  }
}

class BiometricDemoPage extends StatefulWidget {
  const BiometricDemoPage({super.key});

  @override
  State<BiometricDemoPage> createState() => _BiometricDemoPageState();
}

class _BiometricDemoPageState extends State<BiometricDemoPage> {
  String? _result;

  @override
  Widget build(BuildContext context) {
    return AppScaffold(
      title: 'Biometrics',
      master: true,
      children: [
        const ScreenHeader('Biometric prompt', subtitle: 'Face ID / fingerprint. BrowserStack can pass or fail it.'),
        if (_result != null) InfoCard(children: [Bold(_result!)]),
        BiometricButton(
          label: S.authorizeBiometrics,
          reason: "Confirm it's you",
          onSuccess: () => setState(() => _result = 'Authenticated ✔'),
        ),
      ],
    );
  }
}
