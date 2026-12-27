import SwiftUI

/// Tab Tạo mã: chuyển giữa "Tạo mã" và "Của tôi".
@MainActor
struct CreateView: View {
    private enum Mode { case create, mine }

    @State private var mode: Mode = .create

    var body: some View {
        NavigationStack {
            VStack(spacing: 0) {
                Picker("", selection: $mode) {
                    Text(L("tab_create")).tag(Mode.create)
                    Text(L("tab_mine")).tag(Mode.mine)
                }
                .pickerStyle(.segmented)
                .padding(.horizontal, 16)
                .padding(.vertical, 8)

                switch mode {
                case .create: CreateEditor()
                case .mine: SavedCodesView()
                }
            }
            .navigationTitle(L("tab_create"))
            .navigationBarTitleDisplayMode(.inline)
        }
    }
}

/// Form tạo mã: nhập, bấm Tạo mã, xem mã rồi Lưu vào "Của tôi", Lưu ảnh hoặc Chia sẻ.
@MainActor
struct CreateEditor: View {
    @EnvironmentObject private var store: ScanStore
    @StateObject private var photoSaver = PhotoSaver()

    @State private var draft = CreateDraft()
    @State private var built: BuiltCode?
    @State private var image: UIImage?
    @State private var errorKey: String?
    @State private var toast: String?

    var body: some View {
        Form {
            Section {
                Picker(L("tab_create"), selection: $draft.kind) {
                    ForEach(CreateKind.allCases) { Text(L($0.titleKey)).tag($0) }
                }
                .pickerStyle(.menu)
            }
            CreateFormFields(draft: $draft)
            Section {
                if let errorKey {
                    Text(L(errorKey)).foregroundColor(.red)
                }
                Button(L("action_generate"), action: generate)
            }
            if let built, let image {
                resultSection(built: built, image: image)
            }
        }
        // Sửa form thì mã cũ không còn đúng nữa.
        .onChange(of: draft) { _ in
            built = nil
            image = nil
            errorKey = nil
        }
        .toast($toast)
    }

    @ViewBuilder
    private func resultSection(built: BuiltCode, image: UIImage) -> some View {
        Section {
            QrImageView(image: image)
            Button(L("action_save_mine")) {
                store.save(title: built.title, raw: built.raw, nowMs: ScanStore.nowMs())
                toast = L("saved_mine_toast")
            }
            Button(L("action_save_photo")) {
                photoSaver.save(image) { ok in
                    toast = L(ok ? "saved_photo_toast" : "saved_photo_failed_toast")
                }
            }
            ShareLink(
                item: Image(uiImage: image),
                preview: SharePreview(built.title, image: Image(uiImage: image))
            ) {
                Text(L("action_share"))
            }
        }
    }

    private func generate() {
        switch draft.build() {
        case .success(let code):
            errorKey = nil
            built = code
            image = QrImageRenderer.makeImage(content: code.raw, format: code.format)
        case .failure(let error):
            built = nil
            image = nil
            errorKey = error.messageKey
        }
    }
}
