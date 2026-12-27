import Foundation

/// Phiên bản app và các đường dẫn công khai của dự án.
enum AppInfo {
    static let websiteUrl = "https://damminhchien.github.io/QrScan/"
    static let privacyUrl = "https://damminhchien.github.io/QrScan/privacy.html"
    static let sourceUrl = "https://github.com/DamMinhChien/QrScan"
    static let releasesUrl = "https://github.com/DamMinhChien/QrScan/releases/latest"
    static let latestReleaseApi = "https://api.github.com/repos/DamMinhChien/QrScan/releases/latest"
    static let userAgent = "QrScan-iOS"

    static var version: String {
        Bundle.main.object(forInfoDictionaryKey: "CFBundleShortVersionString") as? String ?? ""
    }
}
