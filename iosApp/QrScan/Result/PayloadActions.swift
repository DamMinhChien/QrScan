import Foundation

/// Bảng hành động theo loại nội dung, cùng thứ tự và quy tắc với `actionsFor` ở androidApp/.../result/PayloadActions.kt.
enum PayloadAction: Equatable {
    case open
    case copy
    case copyPassword
    case connectWifi
    case call
    case email
    case sms
    case addContact
    case openMap
    case copyAccount
    case share

    /// Khóa chuỗi của nhãn nút (action_*).
    var titleKey: String {
        switch self {
        case .open: return "action_open"
        case .copy: return "action_copy"
        case .copyPassword: return "action_copy_password"
        case .connectWifi: return "action_connect_wifi"
        case .call: return "action_call"
        case .email: return "action_email"
        case .sms: return "action_sms"
        case .addContact: return "action_add_contact"
        case .openMap: return "action_open_map"
        case .copyAccount: return "action_copy_account"
        case .share: return "action_share"
        }
    }

    var symbolName: String {
        switch self {
        case .open: return "arrow.up.right.square"
        case .copy: return "doc.on.doc"
        case .copyPassword: return "lock"
        case .connectWifi: return "wifi"
        case .call: return "phone"
        case .email: return "envelope"
        case .sms: return "message"
        case .addContact: return "person.badge.plus"
        case .openMap: return "map"
        case .copyAccount: return "building.columns"
        case .share: return "square.and.arrow.up"
        }
    }
}

/// Link không an toàn (`isSafeToOpen == false`) KHÔNG có nút Mở. Hành động đầu tiên là hành động chính.
func actionsFor(_ payload: Payload) -> [PayloadAction] {
    switch payload {
    case .url(_, _, let isSafeToOpen):
        return isSafeToOpen ? [.open, .copy, .share] : [.copy, .share]
    case .phone:
        return [.call, .copy, .share]
    case .email:
        return [.email, .copy, .share]
    case .sms:
        return [.sms, .copy, .share]
    case .geo:
        return [.openMap, .copy, .share]
    case .contact:
        return [.addContact, .copy, .share]
    case .wifi(_, _, let password, _, _):
        return password != nil
            ? [.connectWifi, .copyPassword, .copy, .share]
            : [.connectWifi, .copy, .share]
    case .vietQr:
        return [.copyAccount, .copy, .share]
    case .text:
        return [.copy, .share]
    }
}

/// URL để mở các hành động gọi, mail, SMS, bản đồ. Hàm thuần để test được; trả `nil` nếu không dựng được URL.
enum PayloadLinks {
    private static let phoneCharacters = Set("+0123456789*#,;")

    static func tel(_ number: String) -> URL? {
        let digits = String(number.filter { phoneCharacters.contains($0) })
        return digits.isEmpty ? nil : URL(string: "tel:" + digits)
    }

    static func mail(address: String, subject: String?, body: String?) -> URL? {
        var components = URLComponents()
        components.scheme = "mailto"
        components.path = address
        var items: [URLQueryItem] = []
        if let subject { items.append(URLQueryItem(name: "subject", value: subject)) }
        if let body { items.append(URLQueryItem(name: "body", value: body)) }
        if !items.isEmpty { components.queryItems = items }
        return components.url
    }

    static func sms(number: String, message: String?) -> URL? {
        let digits = String(number.filter { phoneCharacters.contains($0) })
        guard !digits.isEmpty else { return nil }
        var text = "sms:" + digits
        if let message, let encoded = message.addingPercentEncoding(withAllowedCharacters: .alphanumerics) {
            text += "&body=" + encoded
        }
        return URL(string: text)
    }

    static func map(lat: Double, lon: Double) -> URL? {
        URL(string: "https://maps.apple.com/?ll=" + String(format: "%.6f,%.6f", lat, lon))
    }
}
