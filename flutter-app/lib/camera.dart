import 'package:camera/camera.dart';
import 'package:flutter/material.dart';
import 'package:mobile_scanner/mobile_scanner.dart';

import 'state.dart';
import 'strings.dart';
import 'test_ids.dart';
import 'widgets.dart';

/// Full-screen in-app camera (works with BrowserStack camera image injection).
/// Pops with the photo path, or null when cancelled.
class InAppCameraPage extends StatefulWidget {
  const InAppCameraPage({super.key});

  static Future<String?> open(BuildContext context) =>
      Navigator.of(context).push<String>(MaterialPageRoute(builder: (_) => const InAppCameraPage()));

  @override
  State<InAppCameraPage> createState() => _InAppCameraPageState();
}

class _InAppCameraPageState extends State<InAppCameraPage> {
  CameraController? _controller;
  bool _ready = false;
  bool _busy = false;
  String? _error;

  @override
  void initState() {
    super.initState();
    _start();
  }

  Future<void> _start() async {
    try {
      final cameras = await availableCameras();
      if (cameras.isEmpty) throw CameraException('no_camera', 'No camera found on this device.');
      final back = cameras.firstWhere(
        (c) => c.lensDirection == CameraLensDirection.back,
        orElse: () => cameras.first,
      );
      final controller = CameraController(back, ResolutionPreset.medium, enableAudio: false);
      await controller.initialize();
      if (!mounted) {
        await controller.dispose();
        return;
      }
      setState(() {
        _controller = controller;
        _ready = true;
      });
    } catch (e) {
      if (mounted) setState(() => _error = '$e');
    }
  }

  Future<void> _capture() async {
    final c = _controller;
    if (c == null) return;
    setState(() => _busy = true);
    try {
      final photo = await c.takePicture();
      if (mounted) Navigator.of(context).pop(photo.path);
    } catch (e) {
      if (mounted) setState(() => _error = '$e');
    } finally {
      if (mounted) setState(() => _busy = false);
    }
  }

  @override
  void dispose() {
    _controller?.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final c = _controller;
    return Scaffold(
      backgroundColor: Colors.black,
      body: Stack(
        fit: StackFit.expand,
        children: [
          if (c != null && _ready) Hook(TestIds.cameraPreview, child: Center(child: CameraPreview(c))),
          _Footer(
            error: _error,
            child: AppButton(
              !_ready
                  ? S.waitingForCamera
                  : _busy
                      ? S.capturing
                      : S.capture,
              id: TestIds.cameraShutter,
              onPressed: _ready && !_busy ? _capture : null,
            ),
          ),
        ],
      ),
    );
  }
}

/// Full-screen barcode / QR scanner. Pops with the [ScannedBarcode], or null when cancelled.
class BarcodeScannerPage extends StatefulWidget {
  const BarcodeScannerPage({super.key});

  static Future<ScannedBarcode?> open(BuildContext context) => Navigator.of(context)
      .push<ScannedBarcode>(MaterialPageRoute(builder: (_) => const BarcodeScannerPage()));

  @override
  State<BarcodeScannerPage> createState() => _BarcodeScannerPageState();
}

class _BarcodeScannerPageState extends State<BarcodeScannerPage> {
  bool _handled = false;

  void _onDetect(BarcodeCapture capture) {
    if (_handled || capture.barcodes.isEmpty) return;
    final code = capture.barcodes.first;
    final raw = code.rawValue;
    if (raw == null) return;
    _handled = true;
    Navigator.of(context).pop(ScannedBarcode(raw, code.format.name.toUpperCase()));
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: Colors.black,
      body: Stack(
        fit: StackFit.expand,
        children: [
          Hook(TestIds.cameraPreview, child: MobileScanner(onDetect: _onDetect)),
          IgnorePointer(
            child: Center(
              child: Container(
                width: 280,
                height: 200,
                decoration: BoxDecoration(
                  border: Border.all(color: Colors.white, width: 2),
                  borderRadius: BorderRadius.circular(18),
                ),
              ),
            ),
          ),
          const _Footer(
            child: Text(
              'Point the camera at a barcode or QR code',
              textAlign: TextAlign.center,
              style: TextStyle(color: Colors.white, fontSize: 15),
            ),
          ),
        ],
      ),
    );
  }
}

class _Footer extends StatelessWidget {
  const _Footer({required this.child, this.error});
  final Widget child;
  final String? error;

  @override
  Widget build(BuildContext context) {
    return Align(
      alignment: Alignment.bottomCenter,
      child: Container(
        color: Colors.black54,
        padding: EdgeInsets.fromLTRB(20, 16, 20, 16 + MediaQuery.of(context).padding.bottom),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            if (error != null)
              Padding(
                padding: const EdgeInsets.only(bottom: 8),
                child: Text(error!, style: const TextStyle(color: Color(0xFFFFB4AB))),
              ),
            child,
            Hook(
              TestIds.cameraCancel,
              child: TextButton(
                onPressed: () => Navigator.of(context).pop(),
                child: const Text(S.cancel, style: TextStyle(color: Colors.white, fontSize: 16)),
              ),
            ),
          ],
        ),
      ),
    );
  }
}
