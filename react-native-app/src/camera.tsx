import { BarcodeScanningResult, CameraView, useCameraPermissions } from 'expo-camera';
import React, { useRef, useState } from 'react';
import { Modal, Pressable, StyleSheet, Text, View } from 'react-native';
import { useSafeAreaInsets } from 'react-native-safe-area-context';
import { AppButton, Body } from './components';
import { S } from './strings';
import { TestIDs } from './testIDs';

/**
 * Full-screen in-app camera (works with BrowserStack camera image injection).
 * Calls onCaptured with the photo URI, or onCancel.
 */
export function InAppCamera({
  visible,
  onCaptured,
  onCancel,
}: {
  visible: boolean;
  onCaptured: (uri: string) => void;
  onCancel: () => void;
}) {
  const camera = useRef<CameraView>(null);
  const [ready, setReady] = useState(false);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const capture = async () => {
    if (!camera.current) return;
    setBusy(true);
    try {
      const photo = await camera.current.takePictureAsync({ quality: 0.6 });
      if (photo?.uri) onCaptured(photo.uri);
    } catch (e) {
      setError(String(e));
    } finally {
      setBusy(false);
    }
  };

  return (
    <Modal visible={visible} animationType="slide" onRequestClose={onCancel} onShow={() => setReady(false)}>
      <PermissionGate onCancel={onCancel}>
        <View style={cam.root}>
          <CameraView
            ref={camera}
            testID={TestIDs.CAMERA_PREVIEW}
            style={StyleSheet.absoluteFill}
            facing="back"
            onCameraReady={() => setReady(true)}
            onMountError={(e) => setError(e.message)}
          />
          <CameraFooter error={error} onCancel={onCancel}>
            <AppButton
              testID={TestIDs.CAMERA_SHUTTER}
              label={!ready ? S.waitingForCamera : busy ? S.capturing : S.capture}
              disabled={!ready || busy}
              onPress={capture}
            />
          </CameraFooter>
        </View>
      </PermissionGate>
    </Modal>
  );
}

/** Full-screen barcode / QR scanner. */
export function BarcodeScanner({
  visible,
  onScanned,
  onCancel,
}: {
  visible: boolean;
  onScanned: (raw: string, format: string) => void;
  onCancel: () => void;
}) {
  const handled = useRef(false);
  const onBarcode = (r: BarcodeScanningResult) => {
    if (handled.current) return;
    handled.current = true;
    onScanned(r.data, String(r.type).toUpperCase());
  };
  return (
    <Modal visible={visible} animationType="slide" onRequestClose={onCancel} onShow={() => {
        handled.current = false;
      }}>
      <PermissionGate onCancel={onCancel}>
        <View style={cam.root}>
          <CameraView
            testID={TestIDs.CAMERA_PREVIEW}
            style={StyleSheet.absoluteFill}
            facing="back"
            barcodeScannerSettings={{
              barcodeTypes: ['qr', 'ean13', 'ean8', 'upc_a', 'upc_e', 'code128', 'code39', 'pdf417', 'datamatrix'],
            }}
            onBarcodeScanned={onBarcode}
          />
          <View style={cam.frame} pointerEvents="none" />
          <CameraFooter onCancel={onCancel}>
            <Text style={cam.hint}>Point the camera at a barcode or QR code</Text>
          </CameraFooter>
        </View>
      </PermissionGate>
    </Modal>
  );
}

function CameraFooter({
  children,
  error,
  onCancel,
}: {
  children: React.ReactNode;
  error?: string | null;
  onCancel: () => void;
}) {
  const insets = useSafeAreaInsets();
  return (
    <View style={[cam.footer, { paddingBottom: insets.bottom + 16 }]}>
      {error ? <Text style={cam.error}>{error}</Text> : null}
      {children}
      <Pressable testID={TestIDs.CAMERA_CANCEL} accessibilityRole="button" accessibilityLabel={S.cancel} onPress={onCancel} style={cam.cancel}>
        <Text style={cam.cancelText}>{S.cancel}</Text>
      </Pressable>
    </View>
  );
}

function PermissionGate({ children, onCancel }: { children: React.ReactNode; onCancel: () => void }) {
  const [permission, request] = useCameraPermissions();
  if (permission?.granted) return <>{children}</>;
  return (
    <View style={cam.permission}>
      <Body bold>{S.cameraPermissionNeeded}</Body>
      <AppButton label={S.grantPermission} onPress={request} />
      <AppButton label={S.cancel} variant="secondary" onPress={onCancel} />
    </View>
  );
}

const cam = StyleSheet.create({
  root: { flex: 1, backgroundColor: '#000' },
  footer: { position: 'absolute', left: 0, right: 0, bottom: 0, padding: 20, backgroundColor: 'rgba(0,0,0,0.55)' },
  cancel: { alignItems: 'center', paddingVertical: 14 },
  cancelText: { color: '#fff', fontSize: 16, fontWeight: '600' },
  hint: { color: '#fff', textAlign: 'center', fontSize: 15, marginBottom: 4 },
  error: { color: '#FFB4AB', marginBottom: 8 },
  frame: {
    position: 'absolute',
    top: '28%',
    left: '12%',
    right: '12%',
    height: '26%',
    borderColor: '#fff',
    borderWidth: 2,
    borderRadius: 18,
  },
  permission: { flex: 1, justifyContent: 'center', padding: 24, gap: 8 },
});
