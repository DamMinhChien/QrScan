import SwiftUI

/// Mục "Của tôi": danh sách mã đã lưu, chạm để xem lại mã, vuốt để xóa.
@MainActor
struct SavedCodesView: View {
    @EnvironmentObject private var store: ScanStore

    var body: some View {
        if store.saved.isEmpty {
            VStack(spacing: 12) {
                Spacer()
                Image(systemName: "qrcode").font(.system(size: 48))
                Text(L("saved_empty"))
                Spacer()
            }
            .foregroundColor(.secondary)
            .frame(maxWidth: .infinity)
        } else {
            List {
                ForEach(store.saved) { code in
                    NavigationLink {
                        SavedCodeDetail(code: code)
                    } label: {
                        VStack(alignment: .leading, spacing: 2) {
                            Text(code.title).lineLimit(1)
                            Text(code.raw).font(.caption).foregroundColor(.secondary).lineLimit(1)
                        }
                    }
                }
                .onDelete { offsets in
                    let ids = offsets.map { store.saved[$0].id }
                    ids.forEach { store.deleteSaved(id: $0) }
                }
            }
        }
    }
}

/// Mở lại mã đã lưu: hiện mã, lưu vào Ảnh, chia sẻ.
@MainActor
private struct SavedCodeDetail: View {
    let code: SavedCode

    @StateObject private var photoSaver = PhotoSaver()
    @State private var toast: String?

    var body: some View {
        let image = QrImageRenderer.makeImage(content: code.raw)
        ScrollView {
            VStack(spacing: 16) {
                if let image {
                    QrImageView(image: image)
                    Button(L("action_save_photo")) {
                        photoSaver.save(image) { ok in
                            toast = L(ok ? "saved_photo_toast" : "saved_photo_failed_toast")
                        }
                    }
                    .buttonStyle(.bordered)
                    ShareLink(item: Image(uiImage: image), preview: SharePreview(code.title, image: Image(uiImage: image))) {
                        Text(L("action_share"))
                    }
                    .buttonStyle(.borderedProminent)
                }
                Text(code.raw).font(.footnote).foregroundColor(.secondary).textSelection(.enabled)
            }
            .padding(16)
        }
        .navigationTitle(code.title)
        .navigationBarTitleDisplayMode(.inline)
        .toast($toast)
    }
}
