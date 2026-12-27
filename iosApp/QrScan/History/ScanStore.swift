import Combine
import Foundation

/// Lịch sử quét và mục "Của tôi", lưu JSON trong Application Support (giữ được iOS 16, không cần SwiftData).
@MainActor
final class ScanStore: ObservableObject {
    /// Cùng nội dung quét lại trong khoảng này so với lần quét gần nhất thì bỏ qua (giống Android: 3000 ms).
    static let duplicateWindowMs: Int64 = 3000

    /// Mới nhất đứng đầu.
    @Published private(set) var scans: [ScanRecord]
    @Published private(set) var saved: [SavedCode]

    private let scansFile: URL
    private let savedFile: URL

    init(directory: URL = ScanStore.defaultDirectory()) {
        try? FileManager.default.createDirectory(at: directory, withIntermediateDirectories: true)
        scansFile = directory.appendingPathComponent("scans.json")
        savedFile = directory.appendingPathComponent("saved.json")
        scans = JSONFile.load([ScanRecord].self, from: scansFile) ?? []
        saved = JSONFile.load([SavedCode].self, from: savedFile) ?? []
    }

    nonisolated static func defaultDirectory() -> URL {
        let base = FileManager.default.urls(for: .applicationSupportDirectory, in: .userDomainMask).first
            ?? FileManager.default.temporaryDirectory
        return base.appendingPathComponent("QrScan", isDirectory: true)
    }

    nonisolated static func nowMs() -> Int64 {
        Int64(Date().timeIntervalSince1970 * 1000)
    }

    /// Trả `false` và không ghi nếu cùng `raw` với lần quét gần nhất trong vòng [duplicateWindowMs].
    @discardableResult
    func addScan(raw: String, format: String, nowMs: Int64) -> Bool {
        if let last = scans.first, last.raw == raw, nowMs - last.scannedAtMs < Self.duplicateWindowMs {
            return false
        }
        scans.insert(ScanRecord(id: UUID(), raw: raw, format: format, scannedAtMs: nowMs), at: 0)
        JSONFile.save(scans, to: scansFile)
        return true
    }

    func deleteScan(id: UUID) {
        scans.removeAll { $0.id == id }
        JSONFile.save(scans, to: scansFile)
    }

    func clearHistory() {
        scans = []
        JSONFile.save(scans, to: scansFile)
    }

    func save(title: String, raw: String, nowMs: Int64) {
        saved.insert(SavedCode(id: UUID(), title: title, raw: raw, createdAtMs: nowMs), at: 0)
        JSONFile.save(saved, to: savedFile)
    }

    func deleteSaved(id: UUID) {
        saved.removeAll { $0.id == id }
        JSONFile.save(saved, to: savedFile)
    }
}
