import Foundation
import QrScanCore

/// Bản phát hành trên GitHub ở dạng Swift thuần. Không mang liên kết APK: iOS không cài được từ GitHub.
struct AppRelease: Equatable {
    let tag: String
    let pageUrl: String
    let notes: String
}

/// Cầu nối tới logic cập nhật dùng chung với Android (UpdateCheck.kt, AutoCheckPolicy.kt).
enum UpdateBridge {
    static func parseLatest(json: String) -> AppRelease? {
        guard let info = UpdateCheckKt.parseLatestRelease(json: json) else { return nil }
        return AppRelease(tag: info.tag, pageUrl: info.pageUrl, notes: info.notes)
    }

    static func isNewer(remote: String, current: String) -> Bool {
        UpdateCheckKt.isNewerVersion(remote: remote, current: current)
    }

    static func shouldAutoCheck(lastCheckMillis: Int64, nowMillis: Int64) -> Bool {
        AutoCheckPolicyKt.shouldAutoCheck(lastCheckMillis: lastCheckMillis, nowMillis: nowMillis)
    }

    static func shouldAnnounce(tag: String, dismissedTag: String?) -> Bool {
        AutoCheckPolicyKt.shouldAnnounceUpdate(tag: tag, dismissedTag: dismissedTag)
    }
}
