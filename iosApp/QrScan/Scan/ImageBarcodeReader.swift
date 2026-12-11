import Foundation
import Vision

/// Đọc mã trong ảnh chọn từ thư viện bằng Vision (tương đương đọc ảnh bằng ML Kit bên Android).
enum ImageBarcodeReader {
    static func read(imageData: Data) async -> ScannedCode? {
        await Task.detached(priority: .userInitiated) {
            ImageBarcodeReader.readSync(imageData)
        }.value
    }

    private static func readSync(_ data: Data) -> ScannedCode? {
        let request = VNDetectBarcodesRequest()
        let handler = VNImageRequestHandler(data: data, options: [:])
        do {
            try handler.perform([request])
        } catch {
            return nil
        }
        for observation in request.results ?? [] {
            if let raw = observation.payloadStringValue, !raw.isEmpty {
                return ScannedCode(raw: raw, format: formatName(observation.symbology))
            }
        }
        return nil
    }

    private static func formatName(_ symbology: VNBarcodeSymbology) -> String {
        switch symbology {
        case .qr: return "QR_CODE"
        case .ean13: return "EAN_13"
        case .ean8: return "EAN_8"
        case .upce: return "UPC_E"
        case .code39, .code39Checksum, .code39FullASCII, .code39FullASCIIChecksum: return "CODE_39"
        case .code93, .code93i: return "CODE_93"
        case .code128: return "CODE_128"
        case .codabar: return "CODABAR"
        case .dataMatrix: return "DATA_MATRIX"
        case .aztec: return "AZTEC"
        case .pdf417: return "PDF417"
        case .itf14, .i2of5, .i2of5Checksum: return "ITF"
        default: return "UNKNOWN"
        }
    }
}
