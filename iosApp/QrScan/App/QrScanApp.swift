import SwiftUI

@main
struct QrScanApp: App {
    @StateObject private var store = ScanStore()
    @StateObject private var updates = UpdateMonitor()

    var body: some Scene {
        WindowGroup {
            RootView()
                .environmentObject(store)
                .environmentObject(updates)
        }
    }
}

/// Bốn tab như Android: Quét, Lịch sử, Tạo mã, Cài đặt. Có bản mới thì báo bằng hộp thoại ở đây.
@MainActor
struct RootView: View {
    @EnvironmentObject private var updates: UpdateMonitor
    @Environment(\.openURL) private var openURL

    var body: some View {
        TabView {
            ScanView()
                .tabItem { Label(L("tab_scan"), systemImage: "qrcode.viewfinder") }
            HistoryView()
                .tabItem { Label(L("tab_history"), systemImage: "clock") }
            CreateView()
                .tabItem { Label(L("tab_create"), systemImage: "plus.square") }
            SettingsView()
                .tabItem { Label(L("tab_settings"), systemImage: "gearshape") }
        }
        .task { await updates.autoCheck() }
        .alert(
            String(format: L("update_title"), updates.announced?.tag ?? ""),
            isPresented: announcementShown,
            presenting: updates.announced
        ) { release in
            Button(L("update_view_release")) {
                if let url = release.webUrl { openURL(url) }
            }
            Button(L("update_later"), role: .cancel) {}
        } message: { release in
            Text(release.displayNotes)
        }
    }

    private var announcementShown: Binding<Bool> {
        Binding(
            get: { updates.announced != nil },
            set: { shown in
                if !shown { updates.dismissAnnouncement() }
            }
        )
    }
}
