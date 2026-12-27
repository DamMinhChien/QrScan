import SwiftUI

/// Đích điều hướng tới màn Kết quả từ tab Quét và Lịch sử.
struct ScanTarget: Hashable {
    let raw: String
    let format: String?

    init(raw: String, format: String? = nil) {
        self.raw = raw
        self.format = format
    }
}

@MainActor
struct ResultView: View {
    private let payload: Payload
    private let format: String?

    @StateObject private var runner = ActionRunner()

    init(raw: String, format: String? = nil) {
        self.format = format
        payload = Payload.classify(raw: raw, format: format)
    }

    var body: some View {
        ScrollView {
            VStack(spacing: 12) {
                header
                actionButtons
            }
            .padding(16)
        }
        .navigationTitle(L("result_title"))
        .navigationBarTitleDisplayMode(.inline)
        .toolbar(.visible, for: .navigationBar)
        .toast($runner.toast)
        .sheet(item: $runner.contactDraft) { draft in
            ContactSheet(contact: draft.contact) { runner.contactDraft = nil }
        }
    }

    private var formatBadgeText: String? {
        if case .barcode(_, let barcodeFormat) = payload {
            return Payload.formatDisplayName(barcodeFormat)
        }
        guard let format, !format.isEmpty, format != "UNKNOWN" else { return nil }
        return Payload.formatDisplayName(format)
    }

    private var header: some View {
        VStack(alignment: .leading, spacing: 12) {
            HStack(spacing: 8) {
                Label {
                    Text(L(payload.titleKey)).font(.headline)
                } icon: {
                    Image(systemName: payload.symbolName).foregroundColor(.accentColor)
                }
                Spacer()
                if let badge = formatBadgeText {
                    Text(badge)
                        .font(.caption.weight(.medium))
                        .foregroundColor(.secondary)
                        .padding(.horizontal, 8)
                        .padding(.vertical, 3)
                        .background(Color(.tertiarySystemGroupedBackground), in: Capsule())
                }
            }
            Divider()
            PayloadDetailView(payload: payload)
        }
        .padding(16)
        .background(Color(.secondarySystemGroupedBackground), in: RoundedRectangle(cornerRadius: 12))
    }

    private var actionButtons: some View {
        let actions = actionsFor(payload)
        return VStack(spacing: 8) {
            ForEach(Array(actions.enumerated()), id: \.offset) { index, action in
                actionButton(action, isPrimary: index == 0)
            }
        }
    }

    @ViewBuilder
    private func actionButton(_ action: PayloadAction, isPrimary: Bool) -> some View {
        let label = Label(L(action.titleKey), systemImage: action.symbolName)
            .frame(maxWidth: .infinity)
        if action == .share {
            styled(ShareLink(item: payload.raw) { label }, isPrimary: isPrimary)
        } else {
            styled(Button { runner.perform(action, payload: payload) } label: { label }, isPrimary: isPrimary)
        }
    }

    @ViewBuilder
    private func styled<V: View>(_ view: V, isPrimary: Bool) -> some View {
        if isPrimary {
            view.buttonStyle(.borderedProminent).controlSize(.large)
        } else {
            view.buttonStyle(.bordered).controlSize(.large)
        }
    }
}
