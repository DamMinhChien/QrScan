import Foundation

/// Kiểu Swift thuần của `ScanPayload` (Kotlin, module QrScanCore). Việc đổi từ kiểu Kotlin nằm riêng ở PayloadBridge.swift
/// nên phần còn lại của app (và unit test) không phụ thuộc framework Kotlin.
enum WifiAuth: String, Equatable, CaseIterable {
    // rawValue trùng `name` của enum Kotlin WifiSecurity (dùng để đổi qua lại), không dùng để hiển thị.
    case open = "Open"
    case wpa = "Wpa"
    case wep = "Wep"

    /// Nhãn hiển thị, cùng chuỗi với Android (wifi_security_*).
    var titleKey: String {
        switch self {
        case .open: return "wifi_security_open"
        case .wpa: return "wifi_security_wpa"
        case .wep: return "wifi_security_wep"
        }
    }
}

struct VietQrDetails: Equatable {
    let bankBin: String
    let bankName: String?
    let account: String
    let amount: Int64?
    let memo: String?
    let crcValid: Bool
}

enum Payload: Equatable {
    case url(raw: String, url: String, isSafeToOpen: Bool)
    case phone(raw: String, number: String)
    case email(raw: String, address: String, subject: String?, body: String?)
    case sms(raw: String, number: String, message: String?)
    case geo(raw: String, lat: Double, lon: Double)
    case contact(raw: String, name: String?, phones: [String], emails: [String])
    case wifi(raw: String, ssid: String, password: String?, security: WifiAuth, hidden: Bool)
    case vietQr(raw: String, info: VietQrDetails)
    case text(raw: String)

    var raw: String {
        switch self {
        case .url(let raw, _, _), .phone(let raw, _), .email(let raw, _, _, _), .sms(let raw, _, _),
             .geo(let raw, _, _), .contact(let raw, _, _, _), .wifi(let raw, _, _, _, _),
             .vietQr(let raw, _), .text(let raw):
            return raw
        }
    }

    /// Khóa chuỗi của tiêu đề loại (payload_type_*).
    var titleKey: String {
        switch self {
        case .url: return "payload_type_url"
        case .phone: return "payload_type_phone"
        case .email: return "payload_type_email"
        case .sms: return "payload_type_sms"
        case .geo: return "payload_type_geo"
        case .contact: return "payload_type_contact"
        case .wifi: return "payload_type_wifi"
        case .vietQr: return "payload_type_vietqr"
        case .text: return "payload_type_text"
        }
    }

    /// Tên SF Symbol tương ứng với icon bên Android.
    var symbolName: String {
        switch self {
        case .url: return "link"
        case .phone: return "phone"
        case .email: return "envelope"
        case .sms: return "message"
        case .geo: return "mappin.and.ellipse"
        case .contact: return "person.crop.circle"
        case .wifi: return "wifi"
        case .vietQr: return "building.columns"
        case .text: return "doc.text"
        }
    }

    /// Số tiền dạng `100,000 VNĐ` (dấu phẩy ngăn cách, giống `%,d` với Locale.US bên Android).
    static func formatAmount(_ amount: Int64) -> String {
        let formatter = NumberFormatter()
        formatter.locale = Locale(identifier: "en_US")
        formatter.numberStyle = .decimal
        formatter.usesGroupingSeparator = true
        return (formatter.string(from: NSNumber(value: amount)) ?? String(amount)) + " VNĐ"
    }
}
