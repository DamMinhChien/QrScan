import Foundation

/// Đọc/ghi một giá trị Codable thành file JSON. Lỗi đọc coi như chưa có dữ liệu; lỗi ghi bị bỏ qua có chủ ý
/// (dữ liệu trong bộ nhớ vẫn đúng, lần ghi sau sẽ thử lại).
enum JSONFile {
    static func load<T: Decodable>(_ type: T.Type, from url: URL) -> T? {
        guard let data = try? Data(contentsOf: url) else { return nil }
        return try? JSONDecoder().decode(type, from: data)
    }

    static func save<T: Encodable>(_ value: T, to url: URL) {
        guard let data = try? JSONEncoder().encode(value) else { return }
        try? data.write(to: url, options: .atomic)
    }
}
