import SwiftUI

@main
struct QrScanApp: App {
    @StateObject private var store = ScanStore()

    var body: some Scene {
        WindowGroup {
            RootView()
                .environmentObject(store)
        }
    }
}

/// Ba tab như Android: Quét, Lịch sử, Tạo mã.
struct RootView: View {
    var body: some View {
        TabView {
            ScanView()
                .tabItem { Label(L("tab_scan"), systemImage: "qrcode.viewfinder") }
            HistoryView()
                .tabItem { Label(L("tab_history"), systemImage: "clock") }
            CreateView()
                .tabItem { Label(L("tab_create"), systemImage: "plus.square") }
        }
    }
}
