import AVFoundation
import SwiftUI
import Vision

struct CameraCaptureView: View {
    let title: String
    let onCaptured: (String?) -> Void
    @Environment(\.dismiss) private var dismiss
    @StateObject private var camera = CameraSessionModel()
    @State private var ready = false

    var body: some View {
        VStack(spacing: 0) {
            ZStack {
                CameraPreview(session: camera.session)
                    .ignoresSafeArea(edges: .top)
                if !ready {
                    ProgressView("Waiting for camera…")
                        .padding()
                        .background(.ultraThinMaterial)
                        .clipShape(RoundedRectangle(cornerRadius: 8))
                }
            }
            VStack(spacing: 12) {
                Button(ready ? "Capture" : "Waiting for camera…") {
                    camera.capturePhoto { path in
                        onCaptured(path)
                        dismiss()
                    }
                }
                .buttonStyle(.borderedProminent)
                .disabled(!ready)
                .frame(maxWidth: .infinity)

                Button("Cancel") { dismiss() }
                    .frame(maxWidth: .infinity)
            }
            .padding(24)
            .background(.background)
        }
        .onAppear {
            camera.start {
                DispatchQueue.main.asyncAfter(deadline: .now() + 0.8) {
                    ready = true
                }
            }
        }
        .onDisappear { camera.stop() }
        .navigationTitle(title)
        .navigationBarTitleDisplayMode(.inline)
    }
}

struct BarcodeScannerView: View {
    let onScanned: (String, String) -> Void
    @Environment(\.dismiss) private var dismiss
    @StateObject private var camera = CameraSessionModel(enableBarcode: true)
    @State private var ready = false

    var body: some View {
        VStack(spacing: 0) {
            ZStack {
                CameraPreview(session: camera.session)
                    .ignoresSafeArea(edges: .top)
                RoundedRectangle(cornerRadius: 12)
                    .stroke(.white, lineWidth: 2)
                    .frame(width: 260, height: 140)
            }
            VStack(spacing: 12) {
                Text(ready ? "Point camera at a barcode or QR code" : "Waiting for camera…")
                    .multilineTextAlignment(.center)
                Button("Cancel") { dismiss() }
                    .frame(maxWidth: .infinity)
            }
            .padding(24)
            .background(.background)
        }
        .onAppear {
            camera.onBarcode = { raw, format in
                onScanned(raw, format)
                dismiss()
            }
            camera.start {
                DispatchQueue.main.asyncAfter(deadline: .now() + 0.8) {
                    ready = true
                }
            }
        }
        .onDisappear { camera.stop() }
    }
}

struct CameraPreview: UIViewRepresentable {
    let session: AVCaptureSession

    func makeUIView(context: Context) -> UIView {
        let view = UIView()
        let layer = AVCaptureVideoPreviewLayer(session: session)
        layer.videoGravity = .resizeAspect
        layer.frame = UIScreen.main.bounds
        view.layer.addSublayer(layer)
        context.coordinator.previewLayer = layer
        return view
    }

    func updateUIView(_ uiView: UIView, context: Context) {
        context.coordinator.previewLayer?.frame = uiView.bounds
    }

    func makeCoordinator() -> Coordinator { Coordinator() }

    final class Coordinator {
        var previewLayer: AVCaptureVideoPreviewLayer?
    }
}

final class CameraSessionModel: NSObject, ObservableObject, AVCapturePhotoCaptureDelegate, AVCaptureVideoDataOutputSampleBufferDelegate {
    let session = AVCaptureSession()
    private let output = AVCapturePhotoOutput()
    private let videoOutput = AVCaptureVideoDataOutput()
    private let queue = DispatchQueue(label: "camera.queue")
    private var captureCompletion: ((String?) -> Void)?
    private var enableBarcode = false
    var onBarcode: ((String, String) -> Void)?

    init(enableBarcode: Bool = false) {
        self.enableBarcode = enableBarcode
    }

    func start(onReady: @escaping () -> Void) {
        queue.async {
            self.session.beginConfiguration()
            self.session.sessionPreset = .photo
            guard
                let device = AVCaptureDevice.default(.builtInWideAngleCamera, for: .video, position: .back),
                let input = try? AVCaptureDeviceInput(device: device),
                self.session.canAddInput(input)
            else {
                self.session.commitConfiguration()
                DispatchQueue.main.async { onReady() }
                return
            }
            self.session.addInput(input)
            if self.session.canAddOutput(self.output) {
                self.session.addOutput(self.output)
            }
            if self.enableBarcode, self.session.canAddOutput(self.videoOutput) {
                self.videoOutput.setSampleBufferDelegate(self, queue: self.queue)
                self.session.addOutput(self.videoOutput)
            }
            self.session.commitConfiguration()
            self.session.startRunning()
            DispatchQueue.main.async { onReady() }
        }
    }

    func stop() {
        queue.async {
            if self.session.isRunning { self.session.stopRunning() }
        }
    }

    func capturePhoto(completion: @escaping (String?) -> Void) {
        captureCompletion = completion
        let settings = AVCapturePhotoSettings()
        output.capturePhoto(with: settings, delegate: self)
    }

    func photoOutput(_ output: AVCapturePhotoOutput, didFinishProcessingPhoto photo: AVCapturePhoto, error: Error?) {
        guard error == nil, let data = photo.fileDataRepresentation() else {
            DispatchQueue.main.async { self.captureCompletion?(nil) }
            return
        }
        let url = FileManager.default.temporaryDirectory.appendingPathComponent("capture_\(UUID().uuidString).jpg")
        try? data.write(to: url)
        DispatchQueue.main.async { self.captureCompletion?(url.path) }
    }

    func captureOutput(_ output: AVCaptureOutput, didOutput sampleBuffer: CMSampleBuffer, from connection: AVCaptureConnection) {
        guard enableBarcode, onBarcode != nil else { return }
        let request = VNDetectBarcodesRequest { req, _ in
            guard let code = (req.results as? [VNBarcodeObservation])?.first(where: { !$0.payloadStringValue.isNilOrEmpty }) else { return }
            let raw = code.payloadStringValue ?? ""
            let format = code.symbology.rawValue
            DispatchQueue.main.async {
                self.onBarcode?(raw, format)
                self.onBarcode = nil
            }
        }
        let handler = VNImageRequestHandler(cmSampleBuffer: sampleBuffer, options: [:])
        try? handler.perform([request])
    }
}

private extension Optional where Wrapped == String {
    var isNilOrEmpty: Bool {
        switch self {
        case .none: return true
        case .some(let value): return value.isEmpty
        }
    }
}
