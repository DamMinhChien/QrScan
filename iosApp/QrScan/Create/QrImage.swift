import CoreImage.CIFilterBuiltins
import SwiftUI
import UIKit

/// Vẽ mã QR / mã vạch bằng CIFilter, phóng to không làm mờ.
enum QrImageRenderer {
    static let quietZoneModules = 2
    private static let barcodeHeight: CGFloat = 160
    private static let barcodePadding: CGFloat = 16

    static func makeImage(content: String, format: CodeFormat = .qrCode, modulePixels: Int = 10) -> UIImage? {
        guard !content.isEmpty else { return nil }
        switch format {
        case .qrCode:
            return render2D(content: content, modulePixels: modulePixels) { data in
                let filter = CIFilter.qrCodeGenerator()
                filter.message = data
                filter.correctionLevel = "M"
                return filter.outputImage
            }
        case .aztec:
            return render2D(content: content, modulePixels: modulePixels) { data in
                let filter = CIFilter.aztecCodeGenerator()
                filter.message = data
                filter.correctionLevel = 23
                return filter.outputImage
            }
        case .pdf417:
            return renderBarcode(content: content) { data in
                let filter = CIFilter.pdf417BarcodeGenerator()
                filter.message = data
                return filter.outputImage
            }
        case .code128:
            guard let ascii = content.data(using: .ascii) else { return nil }
            return renderCode128(data: ascii, modulePixels: modulePixels)
        }
    }

    private static func render2D(content: String, modulePixels: Int, makeOutput: (Data) -> CIImage?) -> UIImage? {
        guard let data = content.data(using: .utf8), let output = makeOutput(data) else { return nil }
        let modules = Int(output.extent.width)
        let factor = CGFloat(modulePixels)
        let scaled = output.samplingNearest().transformed(by: CGAffineTransform(scaleX: factor, y: factor))
        guard let cgImage = CIContext().createCGImage(scaled, from: scaled.extent) else { return nil }

        let side = CGFloat((modules + 2 * quietZoneModules) * modulePixels)
        return drawOnWhiteCanvas(size: CGSize(width: side, height: side)) { _ in
            let offset = CGFloat(quietZoneModules * modulePixels)
            UIImage(cgImage: cgImage).draw(in: CGRect(x: offset, y: offset, width: scaled.extent.width, height: scaled.extent.height))
        }
    }

    private static func renderBarcode(content: String, makeOutput: (Data) -> CIImage?) -> UIImage? {
        guard let data = content.data(using: .utf8), let output = makeOutput(data) else { return nil }
        let scale: CGFloat = 4
        let scaled = output.samplingNearest().transformed(by: CGAffineTransform(scaleX: scale, y: scale))
        guard let cgImage = CIContext().createCGImage(scaled, from: scaled.extent) else { return nil }
        let size = CGSize(width: scaled.extent.width + 2 * barcodePadding, height: scaled.extent.height + 2 * barcodePadding)
        return drawOnWhiteCanvas(size: size) { _ in
            UIImage(cgImage: cgImage).draw(in: CGRect(x: barcodePadding, y: barcodePadding, width: scaled.extent.width, height: scaled.extent.height))
        }
    }

    private static func renderCode128(data: Data, modulePixels: Int) -> UIImage? {
        let filter = CIFilter.code128BarcodeGenerator()
        filter.message = data
        filter.quietSpace = 10
        guard let output = filter.outputImage, output.extent.width > 0, output.extent.height > 0 else { return nil }
        let scaleX = CGFloat(max(3, modulePixels / 2))
        let scaleY = barcodeHeight / output.extent.height
        let scaled = output.samplingNearest().transformed(by: CGAffineTransform(scaleX: scaleX, y: scaleY))
        guard let cgImage = CIContext().createCGImage(scaled, from: scaled.extent) else { return nil }
        let size = CGSize(width: scaled.extent.width + 2 * barcodePadding, height: scaled.extent.height + 2 * barcodePadding)
        return drawOnWhiteCanvas(size: size) { _ in
            UIImage(cgImage: cgImage).draw(in: CGRect(x: barcodePadding, y: barcodePadding, width: scaled.extent.width, height: scaled.extent.height))
        }
    }

    private static func drawOnWhiteCanvas(size: CGSize, draw: (CGContext) -> Void) -> UIImage {
        let format = UIGraphicsImageRendererFormat.default()
        format.scale = 1
        format.opaque = true
        let renderer = UIGraphicsImageRenderer(size: size, format: format)
        return renderer.image { context in
            UIColor.white.setFill()
            context.fill(CGRect(origin: .zero, size: size))
            context.cgContext.interpolationQuality = .none
            draw(context.cgContext)
        }
    }
}

/// Hiển thị ảnh QR vuông, phóng to bằng nearest-neighbor.
struct QrImageView: View {
    let image: UIImage

    var body: some View {
        Image(uiImage: image)
            .interpolation(.none)
            .resizable()
            .scaledToFit()
            .frame(maxWidth: 280)
            .frame(maxWidth: .infinity)
    }
}

/// Lưu ảnh vào thư viện Ảnh và báo kết quả (cần NSPhotoLibraryAddUsageDescription).
final class PhotoSaver: NSObject, ObservableObject {
    private var completion: ((Bool) -> Void)?

    func save(_ image: UIImage, completion: @escaping (Bool) -> Void) {
        self.completion = completion
        UIImageWriteToSavedPhotosAlbum(image, self, #selector(PhotoSaver.image(_:didFinishSavingWithError:contextInfo:)), nil)
    }

    @objc private func image(_ image: UIImage, didFinishSavingWithError error: Error?, contextInfo: UnsafeRawPointer) {
        completion?(error == nil)
        completion = nil
    }
}
