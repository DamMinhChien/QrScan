import CoreImage.CIFilterBuiltins
import SwiftUI
import UIKit

/// Vẽ mã QR bằng CIFilter: mức sửa lỗi M, lề 2 module như bản Android (ZXing), phóng to không làm mờ.
enum QrImageRenderer {
    static let quietZoneModules = 2

    static func makeImage(content: String, modulePixels: Int = 10) -> UIImage? {
        guard !content.isEmpty, let data = content.data(using: .utf8) else { return nil }
        let filter = CIFilter.qrCodeGenerator()
        filter.message = data
        filter.correctionLevel = "M"
        guard let output = filter.outputImage else { return nil }
        let modules = Int(output.extent.width)
        let factor = CGFloat(modulePixels)
        let scaled = output.samplingNearest().transformed(by: CGAffineTransform(scaleX: factor, y: factor))
        guard let cgImage = CIContext().createCGImage(scaled, from: scaled.extent) else { return nil }

        let side = CGFloat((modules + 2 * quietZoneModules) * modulePixels)
        let format = UIGraphicsImageRendererFormat.default()
        format.scale = 1
        format.opaque = true
        let renderer = UIGraphicsImageRenderer(size: CGSize(width: side, height: side), format: format)
        return renderer.image { context in
            UIColor.white.setFill()
            context.fill(CGRect(x: 0, y: 0, width: side, height: side))
            context.cgContext.interpolationQuality = .none
            let offset = CGFloat(quietZoneModules * modulePixels)
            UIImage(cgImage: cgImage).draw(in: CGRect(x: offset, y: offset, width: scaled.extent.width, height: scaled.extent.height))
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
