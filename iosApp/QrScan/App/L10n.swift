import Foundation

/// Tra chuỗi giao diện trong Localizable.strings (vi mặc định, en). Khóa dùng chung tên với strings.xml của Android.
func L(_ key: String) -> String {
    NSLocalizedString(key, comment: "")
}
