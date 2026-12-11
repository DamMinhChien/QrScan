import Foundation

/// Một lần quét trong lịch sử. Thời gian tính bằng mili giây epoch như Android.
struct ScanRecord: Codable, Identifiable, Equatable {
    let id: UUID
    let raw: String
    let format: String
    let scannedAtMs: Int64
}

/// Mã người dùng đã tạo và lưu ở mục "Của tôi".
struct SavedCode: Codable, Identifiable, Equatable {
    let id: UUID
    let title: String
    let raw: String
    let createdAtMs: Int64
}
