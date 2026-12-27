import SwiftUI

/// Tab Cài đặt: phiên bản, kiểm tra cập nhật và các đường dẫn của dự án.
@MainActor
struct SettingsView: View {
    @EnvironmentObject private var updates: UpdateMonitor
    @Environment(\.openURL) private var openURL

    var body: some View {
        NavigationStack {
            List {
                Section {
                    Text(String(format: L("settings_version"), AppInfo.version))
                        .font(.headline)
                    Toggle(L("settings_auto_check"), isOn: $updates.autoCheckEnabled)
                    status
                    Button {
                        Task { await updates.checkNow() }
                    } label: {
                        Label(L("settings_check_update"), systemImage: "arrow.clockwise")
                    }
                    .disabled(updates.state == .checking)
                }
                Section {
                    linkRow("settings_website", icon: "globe", address: AppInfo.websiteUrl)
                    linkRow("settings_source", icon: "chevron.left.forwardslash.chevron.right", address: AppInfo.sourceUrl)
                    linkRow("settings_privacy", icon: "hand.raised", address: AppInfo.privacyUrl)
                }
            }
            .navigationTitle(L("tab_settings"))
        }
    }

    @ViewBuilder
    private var status: some View {
        switch updates.state {
        case .idle:
            Text(L("settings_update_hint")).foregroundColor(.secondary)
        case .checking:
            HStack(spacing: 12) {
                ProgressView()
                Text(L("settings_checking")).foregroundColor(.secondary)
            }
        case .upToDate:
            Text(L("settings_up_to_date")).foregroundColor(.secondary)
        case .failed:
            Text(L("settings_check_failed")).foregroundColor(.red)
        case .available(let release):
            VStack(alignment: .leading, spacing: 8) {
                Text(String(format: L("update_title"), release.tag)).font(.headline)
                Text(release.displayNotes).font(.subheadline)
            }
            Button {
                if let url = release.webUrl { openURL(url) }
            } label: {
                Label(L("update_view_release"), systemImage: "arrow.up.right.square")
            }
        }
    }

    private func linkRow(_ key: String, icon: String, address: String) -> some View {
        Button {
            if let url = URL(string: address) { openURL(url) }
        } label: {
            Label(L(key), systemImage: icon)
        }
    }
}
