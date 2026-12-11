import Foundation

enum CreateKind: CaseIterable, Identifiable {
    case text, wifi, contact, vietQr

    var id: Self { self }

    var titleKey: String {
        switch self {
        case .text: return "create_kind_text"
        case .wifi: return "create_kind_wifi"
        case .contact: return "create_kind_contact"
        case .vietQr: return "create_kind_vietqr"
        }
    }
}

/// Nội dung mã đã dựng, kèm tiêu đề gợi ý khi lưu vào "Của tôi".
struct BuiltCode: Equatable {
    let title: String
    let raw: String
}

enum DraftError: Error, Equatable {
    case required
    case bankBin
    case amount
    case memoTooLong

    var messageKey: String {
        switch self {
        case .required: return "validation_required"
        case .bankBin: return "validation_bank_bin"
        case .amount: return "validation_amount"
        case .memoTooLong: return "validation_memo_length"
        }
    }
}

/// Dữ liệu các ô nhập của màn Tạo mã. `build()` kiểm tra rồi gọi hàm dựng nội dung của QrScanCore.
struct CreateDraft: Equatable {
    static let titleLimit = 40
    static let bankBinLength = 6
    /// TLV lồng nhau của VietQR có độ dài 2 chữ số: tag 62 chứa tag 08 (4 ký tự đầu) nên nội dung tối đa 95; chừa dư.
    static let memoLimit = 90

    var kind: CreateKind = .text
    var text = ""
    var ssid = ""
    var wifiPassword = ""
    var wifiSecurity: WifiAuth = .wpa
    var wifiHidden = false
    var contactName = ""
    var contactPhone = ""
    var contactEmail = ""
    var bankBin = ""
    var account = ""
    var amount = ""
    var memo = ""

    func build() -> Result<BuiltCode, DraftError> {
        switch kind {
        case .text: return buildText()
        case .wifi: return buildWifi()
        case .contact: return buildContact()
        case .vietQr: return buildVietQr()
        }
    }

    private func buildText() -> Result<BuiltCode, DraftError> {
        let value = text.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !value.isEmpty else { return .failure(.required) }
        return .success(BuiltCode(title: Self.shortTitle(value), raw: ContentBuilder.text(value)))
    }

    private func buildWifi() -> Result<BuiltCode, DraftError> {
        guard !ssid.trimmingCharacters(in: .whitespaces).isEmpty else { return .failure(.required) }
        let password = wifiPassword.isEmpty ? nil : wifiPassword
        let raw = ContentBuilder.wifi(ssid: ssid, password: password, security: wifiSecurity, hidden: wifiHidden)
        return .success(BuiltCode(title: Self.shortTitle(ssid), raw: raw))
    }

    private func buildContact() -> Result<BuiltCode, DraftError> {
        let name = contactName.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !name.isEmpty else { return .failure(.required) }
        let raw = ContentBuilder.contact(name: name, phone: contactPhone, email: contactEmail)
        return .success(BuiltCode(title: Self.shortTitle(name), raw: raw))
    }

    private func buildVietQr() -> Result<BuiltCode, DraftError> {
        let bin = bankBin.trimmingCharacters(in: .whitespaces)
        guard bin.count == Self.bankBinLength, bin.allSatisfy({ $0.isASCII && $0.isNumber }) else {
            return .failure(.bankBin)
        }
        let accountNumber = account.trimmingCharacters(in: .whitespaces)
        guard !accountNumber.isEmpty else { return .failure(.required) }
        let parsedAmount = Self.parseAmount(amount)
        if parsedAmount == .invalid { return .failure(.amount) }
        let note = memo.trimmingCharacters(in: .whitespacesAndNewlines)
        guard note.count <= Self.memoLimit else { return .failure(.memoTooLong) }
        let raw = ContentBuilder.vietQr(
            bankBin: bin,
            account: accountNumber,
            amount: parsedAmount.value,
            memo: note.isEmpty ? nil : note
        )
        return .success(BuiltCode(title: accountNumber, raw: raw))
    }

    /// Kết quả đọc ô số tiền.
    enum AmountInput: Equatable {
        case empty
        case amount(Int64)
        case invalid

        var value: Int64? {
            if case .amount(let number) = self { return number }
            return nil
        }
    }

    /// Ô trống nghĩa là không có số tiền; có nội dung thì phải là số nguyên dương (bỏ dấu `.`, `,` và khoảng trắng).
    static func parseAmount(_ input: String) -> AmountInput {
        let trimmed = input.trimmingCharacters(in: .whitespaces)
        if trimmed.isEmpty { return .empty }
        let digits = trimmed.filter { !" .,".contains($0) }
        guard !digits.isEmpty, digits.allSatisfy({ $0.isASCII && $0.isNumber }),
              let number = Int64(digits), number > 0 else { return .invalid }
        return .amount(number)
    }

    private static func shortTitle(_ value: String) -> String {
        String(value.prefix(titleLimit))
    }
}
