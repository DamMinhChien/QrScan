import SwiftUI

/// Tab Lịch sử: danh sách quét (mới nhất trước), chạm để mở kết quả, vuốt để xóa, "Xóa tất cả" có xác nhận.
@MainActor
struct HistoryView: View {
    @EnvironmentObject private var store: ScanStore
    @State private var confirmClear = false

    var body: some View {
        NavigationStack {
            Group {
                if store.scans.isEmpty {
                    emptyState
                } else {
                    list
                }
            }
            .navigationTitle(L("tab_history"))
            .toolbar {
                if !store.scans.isEmpty {
                    ToolbarItem(placement: .navigationBarTrailing) {
                        Button(L("history_clear_all"), role: .destructive) { confirmClear = true }
                    }
                }
            }
            .navigationDestination(for: ScanTarget.self) { ResultView(raw: $0.raw, format: $0.format) }
            .confirmationDialog(L("history_clear_confirm_title"), isPresented: $confirmClear, titleVisibility: .visible) {
                Button(L("action_delete"), role: .destructive) { store.clearHistory() }
                Button(L("action_cancel"), role: .cancel) {}
            } message: {
                Text(L("history_clear_confirm_message"))
            }
        }
    }

    private var emptyState: some View {
        VStack(spacing: 12) {
            Image(systemName: "clock").font(.system(size: 48))
            Text(L("history_empty"))
        }
        .foregroundColor(.secondary)
    }

    private var list: some View {
        List {
            ForEach(store.scans) { record in
                NavigationLink(value: ScanTarget(raw: record.raw, format: record.format)) {
                    HistoryRow(record: record)
                }
            }
            .onDelete { offsets in
                let ids = offsets.map { store.scans[$0].id }
                ids.forEach { store.deleteScan(id: $0) }
            }
        }
    }
}

private struct HistoryRow: View {
    let record: ScanRecord

    var body: some View {
        let payload = Payload.classify(raw: record.raw, format: record.format)
        HStack(spacing: 12) {
            Image(systemName: payload.symbolName)
                .foregroundColor(.accentColor)
                .frame(width: 28)
            VStack(alignment: .leading, spacing: 2) {
                Text(record.raw).lineLimit(2)
                HStack(spacing: 6) {
                    if !record.format.isEmpty, record.format != "UNKNOWN" {
                        Text(Payload.formatDisplayName(record.format))
                            .font(.caption2.weight(.medium))
                            .padding(.horizontal, 6)
                            .padding(.vertical, 1)
                            .background(Color(.tertiarySystemFill), in: Capsule())
                    }
                    Text(verbatim: L(payload.titleKey) + " · " + Self.dateText(record.scannedAtMs))
                        .font(.caption)
                }
                .foregroundColor(.secondary)
            }
        }
    }

    private static func dateText(_ ms: Int64) -> String {
        Date(timeIntervalSince1970: Double(ms) / 1000).formatted(date: .abbreviated, time: .shortened)
    }
}
