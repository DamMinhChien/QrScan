import AVFoundation
import Combine
import UIKit

/// Một mã đọc được: nội dung thô và tên định dạng cùng bộ tên với Android (`QR_CODE`, `EAN_13`...).
struct ScannedCode: Equatable {
    let raw: String
    let format: String
}

/// Quản lý camera: quyền, `AVCaptureSession`, đèn pin và đọc mã qua `AVCaptureMetadataOutput`.
/// Mọi việc đụng session chạy trên `queue` (startRunning chặn luồng); thuộc tính @Published chỉ đổi trên main.
final class CameraController: NSObject, ObservableObject {
    enum Access { case notDetermined, authorized, denied }

    let session = AVCaptureSession()
    /// Phát mỗi lần camera thấy mã (chưa lọc trùng: việc đó của ScanStore).
    let codes = PassthroughSubject<ScannedCode, Never>()

    @Published private(set) var access: Access = .notDetermined
    @Published private(set) var hasCamera = true
    @Published private(set) var hasTorch = false
    @Published private(set) var torchOn = false

    private let queue = DispatchQueue(label: "com.damminhchien.qrscan.camera")
    private var device: AVCaptureDevice?
    private var configured = false

    private static let supportedTypes: [AVMetadataObject.ObjectType] = [
        .qr, .ean13, .ean8, .upce, .code39, .code39Mod43, .code93, .code128,
        .itf14, .interleaved2of5, .pdf417, .aztec, .dataMatrix, .codabar,
    ]

    // MARK: Quyền

    func refreshAccess() {
        switch AVCaptureDevice.authorizationStatus(for: .video) {
        case .authorized: access = .authorized
        case .notDetermined: access = .notDetermined
        default: access = .denied
        }
    }

    func requestAccess() {
        AVCaptureDevice.requestAccess(for: .video) { [weak self] _ in
            DispatchQueue.main.async {
                self?.refreshAccess()
                self?.start()
            }
        }
    }

    // MARK: Chạy/dừng

    func start() {
        guard access == .authorized else { return }
        queue.async { [weak self] in
            guard let self else { return }
            self.configureIfNeeded()
            if self.configured, !self.session.isRunning { self.session.startRunning() }
        }
    }

    func stop() {
        queue.async { [weak self] in
            guard let self, self.session.isRunning else { return }
            self.session.stopRunning()
        }
        setTorch(false)
    }

    func toggleTorch() {
        setTorch(!torchOn)
    }

    private func setTorch(_ on: Bool) {
        queue.async { [weak self] in
            guard let device = self?.device, device.hasTorch else { return }
            do {
                try device.lockForConfiguration()
                device.torchMode = on ? .on : .off
                device.unlockForConfiguration()
            } catch {
                return
            }
            let isOn = device.torchMode == .on
            DispatchQueue.main.async { [weak self] in self?.torchOn = isOn }
        }
    }

    /// Chỉ gọi trên `queue`.
    private func configureIfNeeded() {
        guard !configured else { return }
        guard let camera = AVCaptureDevice.default(.builtInWideAngleCamera, for: .video, position: .back)
                ?? AVCaptureDevice.default(for: .video),
              let input = try? AVCaptureDeviceInput(device: camera)
        else {
            DispatchQueue.main.async { self.hasCamera = false }
            return
        }
        session.beginConfiguration()
        defer { session.commitConfiguration() }
        let output = AVCaptureMetadataOutput()
        guard session.canAddInput(input), session.canAddOutput(output) else {
            DispatchQueue.main.async { self.hasCamera = false }
            return
        }
        session.addInput(input)
        session.addOutput(output)
        output.setMetadataObjectsDelegate(self, queue: .main)
        // Phải đặt sau addOutput: trước đó availableMetadataObjectTypes còn rỗng.
        output.metadataObjectTypes = Self.supportedTypes.filter { output.availableMetadataObjectTypes.contains($0) }
        device = camera
        configured = true
        let torchAvailable = camera.hasTorch
        DispatchQueue.main.async { self.hasTorch = torchAvailable }
    }
}

extension CameraController: AVCaptureMetadataOutputObjectsDelegate {
    func metadataOutput(
        _ output: AVCaptureMetadataOutput,
        didOutput metadataObjects: [AVMetadataObject],
        from connection: AVCaptureConnection
    ) {
        for object in metadataObjects {
            guard let code = object as? AVMetadataMachineReadableCodeObject,
                  let raw = code.stringValue, !raw.isEmpty else { continue }
            codes.send(ScannedCode(raw: raw, format: Self.formatName(code.type)))
            return
        }
    }

    private static func formatName(_ type: AVMetadataObject.ObjectType) -> String {
        switch type {
        case .qr: return "QR_CODE"
        case .ean13: return "EAN_13"
        case .ean8: return "EAN_8"
        case .upce: return "UPC_E"
        case .code39, .code39Mod43: return "CODE_39"
        case .code93: return "CODE_93"
        case .code128: return "CODE_128"
        case .codabar: return "CODABAR"
        case .dataMatrix: return "DATA_MATRIX"
        case .aztec: return "AZTEC"
        case .pdf417: return "PDF417"
        case .itf14, .interleaved2of5: return "ITF"
        default: return "UNKNOWN"
        }
    }
}
