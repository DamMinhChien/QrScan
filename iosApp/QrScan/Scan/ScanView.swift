import AVFoundation
import PhotosUI
import SwiftUI
import UIKit

/// Tab Quét: camera, đèn pin, chọn ảnh, xử lý quyền camera. Mỗi mã mới (qua chống trùng 3 giây) mở màn Kết quả.
@MainActor
struct ScanView: View {
    @EnvironmentObject private var store: ScanStore
    @StateObject private var camera = CameraController()
    @Environment(\.scenePhase) private var scenePhase

    @State private var path: [ScanTarget] = []
    @State private var visible = false
    @State private var pickerItem: PhotosPickerItem?
    @State private var alertKey: String?
    @State private var showDocumentScanner = false

    var body: some View {
        NavigationStack(path: $path) {
            ZStack {
                Color.black.ignoresSafeArea()
                cameraContent
            }
            .overlay(alignment: .bottom) { controls }
            .toolbar(.hidden, for: .navigationBar)
            .navigationDestination(for: ScanTarget.self) { ResultView(raw: $0.raw, format: $0.format) }
            .onAppear {
                visible = true
                camera.refreshAccess()
                camera.start()
            }
            .onDisappear {
                visible = false
                camera.stop()
            }
        }
        .onReceive(camera.codes) { handle($0) }
        .onChange(of: scenePhase) { phase in
            // Quay lại từ Cài đặt: quyền có thể đã đổi.
            if phase == .active {
                camera.refreshAccess()
                if visible, path.isEmpty { camera.start() }
            }
        }
        .onChange(of: pickerItem) { item in
            guard let item else { return }
            Task { await scanPhoto(item) }
        }
        .alert(
            L(alertKey ?? ""),
            isPresented: Binding(get: { alertKey != nil }, set: { if !$0 { alertKey = nil } })
        ) {
            Button(L("action_ok"), role: .cancel) {}
        }
        .sheet(isPresented: $showDocumentScanner) {
            if visible, path.isEmpty { camera.start() }
        } content: {
            DocumentScannerSheet()
        }
    }

    @ViewBuilder
    private var cameraContent: some View {
        switch camera.access {
        case .authorized:
            if camera.hasCamera {
                ZStack {
                    CameraPreview(session: camera.session).ignoresSafeArea()
                    viewfinder
                }
            } else {
                messageView(symbol: "camera.fill", title: L("no_camera"), description: nil, button: nil)
            }
        case .notDetermined:
            messageView(
                symbol: "camera.fill",
                title: L("camera_permission_title"),
                description: L("camera_permission_desc"),
                button: (title: L("grant_permission"), action: { camera.requestAccess() })
            )
        case .denied:
            messageView(
                symbol: "camera.fill",
                title: L("camera_permission_title"),
                description: L("camera_permission_desc"),
                button: (title: L("open_settings"), action: { openSettings() })
            )
        }
    }

    private var viewfinder: some View {
        RoundedRectangle(cornerRadius: 24)
            .strokeBorder(Color.white.opacity(0.8), lineWidth: 3)
            .frame(width: 250, height: 250)
            .allowsHitTesting(false)
    }

    private var controls: some View {
        HStack(spacing: 32) {
            if camera.access == .authorized, camera.hasCamera, camera.hasTorch {
                circleButton(symbol: camera.torchOn ? "bolt.fill" : "bolt.slash", label: L("flash_toggle")) {
                    camera.toggleTorch()
                }
            }
            PhotosPicker(selection: $pickerItem, matching: .images) {
                circleIcon(symbol: "photo")
            }
            .accessibilityLabel(L("select_photo"))
            circleButton(symbol: "doc.viewfinder", label: L("doc_scan_button")) {
                camera.stop()
                showDocumentScanner = true
            }
        }
        .padding(.bottom, 32)
    }

    private func circleButton(symbol: String, label: String, action: @escaping () -> Void) -> some View {
        Button(action: action) { circleIcon(symbol: symbol) }
            .accessibilityLabel(label)
    }

    private func circleIcon(symbol: String) -> some View {
        Image(systemName: symbol)
            .font(.title2)
            .foregroundColor(.white)
            .frame(width: 56, height: 56)
            .background(.black.opacity(0.5), in: Circle())
    }

    private func messageView(
        symbol: String,
        title: String,
        description: String?,
        button: (title: String, action: () -> Void)?
    ) -> some View {
        VStack(spacing: 16) {
            Image(systemName: symbol).font(.system(size: 48))
            Text(title).font(.headline)
            if let description {
                Text(description).font(.subheadline).multilineTextAlignment(.center)
            }
            if let button {
                Button(button.title, action: button.action).buttonStyle(.borderedProminent)
            }
        }
        .foregroundColor(.white)
        .padding(32)
    }

    private func openSettings() {
        if let url = URL(string: UIApplication.openSettingsURLString) {
            UIApplication.shared.open(url)
        }
    }

    /// Lưu vào lịch sử nếu không trùng trong 3 giây; chỉ khi đó rung nhẹ và mở màn Kết quả.
    private func handle(_ code: ScannedCode) {
        guard path.isEmpty else { return }
        if store.addScan(raw: code.raw, format: code.format, nowMs: ScanStore.nowMs()) {
            UIImpactFeedbackGenerator(style: .light).impactOccurred()
            path.append(ScanTarget(raw: code.raw, format: code.format))
        }
    }

    private func scanPhoto(_ item: PhotosPickerItem) async {
        let data = try? await item.loadTransferable(type: Data.self)
        pickerItem = nil
        guard let data else {
            alertKey = "photo_load_failed"
            return
        }
        if let code = await ImageBarcodeReader.read(imageData: data) {
            handle(code)
        } else {
            alertKey = "photo_no_code"
        }
    }
}
