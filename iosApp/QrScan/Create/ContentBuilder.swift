import Foundation
import QrScanCore

/// Cầu nối tới các hàm dựng nội dung dùng chung của QrScanCore (Wifi.kt, PayloadBuilders.kt, VietQr.kt).
enum ContentBuilder {
    static func text(_ input: String) -> String {
        PayloadBuildersKt.buildUrlOrText(input: input)
    }

    static func wifi(ssid: String, password: String?, security: WifiAuth, hidden: Bool) -> String {
        WifiKt.buildWifiPayload(ssid: ssid, password: password, security: kotlinSecurity(security), hidden: hidden)
    }

    static func contact(name: String, phone: String?, email: String?) -> String {
        PayloadBuildersKt.buildVCard(name: name, phone: phone, email: email)
    }

    static func vietQr(bankBin: String, account: String, amount: Int64?, memo: String?) -> String {
        VietQrKt.buildVietQr(
            bankBin: bankBin,
            account: account,
            amount: amount.map { KotlinLong(value: $0) },
            memo: memo
        )
    }

    /// Tên ngân hàng theo BIN: bảng BIN của core là `internal` nên không gọi trực tiếp được;
    /// dựng thử một VietQR rồi đọc lại bằng `parseVietQr`. `nil` nếu BIN không có trong bảng.
    static func bankName(forBin bin: String) -> String? {
        let sample = vietQr(bankBin: bin, account: "0", amount: nil, memo: nil)
        return VietQrKt.parseVietQr(raw: sample)?.bankName
    }

    /// Enum Kotlin lấy theo `name` (không phụ thuộc cách Kotlin/Native đặt tên case); không thấy thì lấy phần tử đầu.
    private static func kotlinSecurity(_ auth: WifiAuth) -> WifiSecurity {
        let values = WifiSecurity.values()
        for index in 0..<Int(values.size) {
            if let value = values.get(index: Int32(index)), value.name == auth.rawValue { return value }
        }
        return values.get(index: 0)!
    }
}
