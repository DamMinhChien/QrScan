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
            amount: amount.map { KotlinLong(longLong: $0) },
            memo: memo
        )
    }

    /// Danh sách ngân hàng để chọn (VietQrBank.kt, public), đã sắp theo tên.
    static let banks: [BankOption] = {
        let list: Any = VietQrBankKt.vietQrBankList()
        let items = (list as? [VietQrBank]) ?? (list as? NSArray)?.compactMap { $0 as? VietQrBank } ?? []
        return items.map { BankOption(bin: $0.bin, name: $0.name) }
    }()

    /// Chọn thẳng phần tử enum Kotlin theo tên case để trình biên dịch báo nếu tên sai.
    private static func kotlinSecurity(_ auth: WifiAuth) -> WifiSecurity {
        switch auth {
        case .open: return WifiSecurity.open
        case .wpa: return WifiSecurity.wpa
        case .wep: return WifiSecurity.wep
        }
    }
}

struct BankOption: Identifiable, Equatable {
    let bin: String
    let name: String
    var id: String { bin }
}
