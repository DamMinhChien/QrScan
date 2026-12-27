import Foundation
import QrScanCore

// Cầu nối duy nhất từ kiểu Kotlin (framework QrScanCore) sang kiểu Swift của app.
// Mọi giả định về cách Kotlin/Native đặt tên nằm ở đây và ở Create/ContentBuilder.swift; xem docs/superpowers/reports/ios-report.md.

extension Payload {
    /// Phân loại chuỗi quét được bằng `classify` dùng chung với Android (PayloadClassifier.kt -> PayloadClassifierKt).
    static func classify(raw: String, format: String? = nil) -> Payload {
        Payload(kotlin: PayloadClassifierKt.classify(raw: raw, format: format))
    }

    /// `ScanPayload` là sealed interface: Swift thấy protocol `ScanPayload` và các lớp con `ScanPayloadUrl`, `ScanPayloadPhone`...
    init(kotlin payload: ScanPayload) {
        switch payload {
        case let item as ScanPayloadUrl:
            self = .url(raw: item.raw, url: item.url, isSafeToOpen: item.isSafeToOpen)
        case let item as ScanPayloadPhone:
            self = .phone(raw: item.raw, number: item.number)
        case let item as ScanPayloadEmail:
            self = .email(raw: item.raw, address: item.address, subject: item.subject, body: item.body)
        case let item as ScanPayloadSms:
            self = .sms(raw: item.raw, number: item.number, message: item.message)
        case let item as ScanPayloadGeo:
            self = .geo(raw: item.raw, lat: item.lat, lon: item.lon)
        case let item as ScanPayloadContact:
            self = .contact(raw: item.raw, name: item.name, phones: Self.strings(item.phones), emails: Self.strings(item.emails))
        case let item as ScanPayloadWifi:
            self = .wifi(
                raw: item.raw,
                ssid: item.ssid,
                password: item.password,
                security: WifiAuth(rawValue: item.security.name) ?? .open,
                hidden: item.hidden
            )
        case let item as ScanPayloadVietQr:
            let info = item.info
            self = .vietQr(raw: item.raw, info: VietQrDetails(
                bankBin: info.bankBin,
                bankName: info.bankName,
                account: info.account,
                amount: info.amount?.int64Value,
                memo: info.memo,
                crcValid: info.crcValid
            ))
        case let item as ScanPayloadBarcode:
            self = .barcode(raw: item.raw, format: item.format)
        default:
            self = .text(raw: payload.raw)
        }
    }

    /// `List<String>` của Kotlin về Swift là `[String]` (NSArray có generic); nhận `Any` để chịu được cả hai dạng.
    private static func strings(_ list: Any) -> [String] {
        if let array = list as? [String] { return array }
        return (list as? NSArray)?.compactMap { $0 as? String } ?? []
    }
}
