import Foundation

enum UpdateState: Equatable {
    case idle
    case checking
    case upToDate
    case failed
    case available(AppRelease)
}

/// Hỏi GitHub Releases xem có bản mới không. Đây là chỗ duy nhất trong app dùng mạng.
@MainActor
final class UpdateMonitor: ObservableObject {
    /// Trạng thái hiện ở tab Cài đặt.
    @Published private(set) var state: UpdateState = .idle
    /// Bản mới cần báo bằng hộp thoại (chỉ do lần tự kiểm tra khi mở app).
    @Published private(set) var announced: AppRelease?

    /// Bật/tắt tự kiểm tra bản mới mỗi lần mở app (mặc định bật).
    @Published var autoCheckEnabled: Bool {
        didSet { defaults.set(autoCheckEnabled, forKey: autoCheckEnabledKey) }
    }

    private let defaults = UserDefaults.standard
    private let autoCheckEnabledKey = "update_auto_check_enabled"
    private let dismissedKey = "update_dismissed_tag"

    init() {
        if defaults.object(forKey: autoCheckEnabledKey) == nil {
            self.autoCheckEnabled = true
        } else {
            self.autoCheckEnabled = defaults.bool(forKey: autoCheckEnabledKey)
        }
    }

    /// Tự kiểm tra khi mở app nếu người dùng bật tùy chọn; lỗi thì im lặng và thử lại ở lần mở sau.
    func autoCheck() async {
        guard autoCheckEnabled, state == .idle else { return }
        let result = await check()
        // Người dùng đã tự bấm kiểm tra trong lúc chờ thì nhường cho lần đó.
        guard state == .idle, case .available(let release) = result else { return }
        state = result
        if UpdateBridge.shouldAnnounce(tag: release.tag, dismissedTag: defaults.string(forKey: dismissedKey)) {
            announced = release
        }
    }

    /// Người dùng tự bấm: luôn hỏi mạng, kết quả hiện ngay trong tab Cài đặt.
    func checkNow() async {
        guard state != .checking else { return }
        state = .checking
        state = await check()
    }

    func dismissAnnouncement() {
        if let release = announced {
            defaults.set(release.tag, forKey: dismissedKey)
        }
        announced = nil
    }

    private func check() async -> UpdateState {
        guard let body = await Self.download(), let release = UpdateBridge.parseLatest(json: body) else { return .failed }
        return UpdateBridge.isNewer(remote: release.tag, current: AppInfo.version) ? .available(release) : .upToDate
    }

    private static func download() async -> String? {
        guard let url = URL(string: AppInfo.latestReleaseApi) else { return nil }
        var request = URLRequest(url: url, cachePolicy: .reloadIgnoringLocalCacheData, timeoutInterval: 10)
        request.setValue("application/vnd.github+json", forHTTPHeaderField: "Accept")
        request.setValue(AppInfo.userAgent, forHTTPHeaderField: "User-Agent")
        do {
            let (data, response) = try await URLSession.shared.data(for: request)
            guard let http = response as? HTTPURLResponse, http.statusCode == 200 else { return nil }
            return String(data: data, encoding: .utf8)
        } catch {
            return nil
        }
    }
}

extension AppRelease {
    /// Trang phát hành để mở; chỉ nhận địa chỉ https của github.com, còn lại dùng trang phát hành mới nhất.
    var webUrl: URL? {
        if let url = URL(string: pageUrl), url.scheme == "https", url.host == "github.com" { return url }
        return URL(string: AppInfo.releasesUrl)
    }

    var displayNotes: String {
        notes.isEmpty ? L("update_default_notes") : notes
    }
}
