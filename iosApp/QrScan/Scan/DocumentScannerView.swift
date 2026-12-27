import PDFKit
import PhotosUI
import SwiftUI
import UIKit
import VisionKit

/// Quét tài liệu bằng VisionKit (hoặc chọn ảnh trên thiết bị không hỗ trợ) rồi xuất ra PDF để chia sẻ.
@MainActor
struct DocumentScannerSheet: View {
    @Environment(\.dismiss) private var dismiss

    @State private var pages: [UIImage] = []
    @State private var pdfURL: URL?
    @State private var pickerItems: [PhotosPickerItem] = []
    @State private var showCamera = VNDocumentCameraViewController.isSupported
    @State private var isProcessing = false
    @State private var errorMessage: String?

    var body: some View {
        Group {
            if showCamera {
                VNDocumentCameraRepresentable(
                    onComplete: handleScannedImages,
                    onCancel: { dismiss() },
                    onError: { error in
                        errorMessage = error.localizedDescription
                        showCamera = false
                    }
                )
                .ignoresSafeArea()
            } else {
                NavigationStack {
                    content
                        .navigationTitle(L("doc_scan_title"))
                        .navigationBarTitleDisplayMode(.inline)
                        .toolbar {
                            ToolbarItem(placement: .cancellationAction) {
                                Button(L("action_cancel")) { dismiss() }
                            }
                        }
                }
            }
        }
        .onChange(of: pickerItems) { items in
            guard !items.isEmpty else { return }
            Task { await loadPickedPhotos(items) }
        }
        .alert(
            L("doc_scan_error_title"),
            isPresented: Binding(get: { errorMessage != nil }, set: { if !$0 { errorMessage = nil } })
        ) {
            Button(L("action_ok"), role: .cancel) {}
        } message: {
            if let errorMessage {
                Text(errorMessage)
            }
        }
    }

    @ViewBuilder
    private var content: some View {
        if isProcessing {
            ProgressView(L("doc_scan_generating_pdf"))
                .frame(maxWidth: .infinity, maxHeight: .infinity)
        } else if let pdfURL, !pages.isEmpty {
            VStack(spacing: 20) {
                Text(String(format: L("doc_scan_pages_count"), pages.count))
                    .font(.subheadline)
                    .foregroundStyle(.secondary)
                    .padding(.top, 16)

                ScrollView(.horizontal, showsIndicators: false) {
                    HStack(spacing: 12) {
                        ForEach(Array(pages.enumerated()), id: \.offset) { _, image in
                            Image(uiImage: image)
                                .resizable()
                                .scaledToFit()
                                .frame(height: 280)
                                .clipShape(RoundedRectangle(cornerRadius: 12))
                                .shadow(radius: 4)
                        }
                    }
                    .padding(.horizontal, 20)
                }

                Spacer()

                VStack(spacing: 12) {
                    ShareLink(item: pdfURL) {
                        Label(L("doc_scan_share_pdf"), systemImage: "square.and.arrow.up")
                            .frame(maxWidth: .infinity)
                    }
                    .buttonStyle(.borderedProminent)
                    .controlSize(.large)

                    if VNDocumentCameraViewController.isSupported {
                        Button(L("doc_scan_rescan")) {
                            pages = []
                            self.pdfURL = nil
                            showCamera = true
                        }
                        .buttonStyle(.bordered)
                    } else {
                        PhotosPicker(selection: $pickerItems, maxSelectionCount: 20, matching: .images) {
                            Text(L("doc_scan_pick_photos"))
                        }
                        .buttonStyle(.bordered)
                    }
                }
                .padding(.horizontal, 20)
                .padding(.bottom, 24)
            }
        } else {
            VStack(spacing: 16) {
                Image(systemName: "doc.viewfinder")
                    .font(.system(size: 52))
                    .foregroundStyle(.tint)
                Text(L("doc_scan_fallback_title"))
                    .font(.headline)
                Text(L("doc_scan_fallback_desc"))
                    .font(.subheadline)
                    .foregroundStyle(.secondary)
                    .multilineTextAlignment(.center)
                PhotosPicker(selection: $pickerItems, maxSelectionCount: 20, matching: .images) {
                    Label(L("doc_scan_pick_photos"), systemImage: "photo.on.rectangle")
                        .frame(maxWidth: .infinity)
                }
                .buttonStyle(.borderedProminent)
                .controlSize(.large)
                .padding(.top, 8)
            }
            .padding(32)
        }
    }

    private func handleScannedImages(_ images: [UIImage]) {
        guard !images.isEmpty else {
            dismiss()
            return
        }
        showCamera = false
        exportPDF(from: images)
    }

    private func loadPickedPhotos(_ items: [PhotosPickerItem]) async {
        isProcessing = true
        defer {
            pickerItems = []
            isProcessing = false
        }
        var loaded: [UIImage] = []
        for item in items {
            if let data = try? await item.loadTransferable(type: Data.self),
               let image = UIImage(data: data) {
                loaded.append(image)
            }
        }
        guard !loaded.isEmpty else {
            errorMessage = L("photo_load_failed")
            return
        }
        exportPDF(from: loaded)
    }

    private func exportPDF(from images: [UIImage]) {
        if let url = DocumentPDFExporter.export(images: images) {
            pages = images
            pdfURL = url
        } else {
            errorMessage = L("doc_scan_pdf_failed")
        }
    }
}

private enum DocumentPDFExporter {
    static func export(images: [UIImage]) -> URL? {
        let document = PDFDocument()
        for (index, image) in images.enumerated() {
            if let page = PDFPage(image: image) {
                document.insert(page, at: index)
            }
        }
        guard document.pageCount > 0 else { return nil }
        let fileName = "QrScan-\(Int(Date().timeIntervalSince1970)).pdf"
        let url = FileManager.default.temporaryDirectory.appendingPathComponent(fileName)
        return document.write(to: url) ? url : nil
    }
}

private struct VNDocumentCameraRepresentable: UIViewControllerRepresentable {
    let onComplete: ([UIImage]) -> Void
    let onCancel: () -> Void
    let onError: (Error) -> Void

    func makeCoordinator() -> Coordinator {
        Coordinator(onComplete: onComplete, onCancel: onCancel, onError: onError)
    }

    func makeUIViewController(context: Context) -> VNDocumentCameraViewController {
        let controller = VNDocumentCameraViewController()
        controller.delegate = context.coordinator
        return controller
    }

    func updateUIViewController(_ uiViewController: VNDocumentCameraViewController, context: Context) {}

    final class Coordinator: NSObject, VNDocumentCameraViewControllerDelegate {
        private let onComplete: ([UIImage]) -> Void
        private let onCancel: () -> Void
        private let onError: (Error) -> Void

        init(
            onComplete: @escaping ([UIImage]) -> Void,
            onCancel: @escaping () -> Void,
            onError: @escaping (Error) -> Void
        ) {
            self.onComplete = onComplete
            self.onCancel = onCancel
            self.onError = onError
        }

        func documentCameraViewController(
            _ controller: VNDocumentCameraViewController,
            didFinishWith scan: VNDocumentCameraScan
        ) {
            let images = (0..<scan.pageCount).map { scan.imageOfPage(at: $0) }
            onComplete(images)
        }

        func documentCameraViewControllerDidCancel(_ controller: VNDocumentCameraViewController) {
            onCancel()
        }

        func documentCameraViewController(
            _ controller: VNDocumentCameraViewController,
            didFailWithError error: Error
        ) {
            onError(error)
        }
    }
}
