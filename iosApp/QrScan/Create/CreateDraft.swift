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

enum CodeFormat: String, CaseIterable, Identifiable, Equatable {
    case qrCode = "QR_CODE"
    case code128 = "CODE_128"
    case aztec = "AZTEC"
    case pdf417 = "PDF417"

    var id: Self { self }

    var displayName: String {
        Payload.formatDisplayName(rawValue)
    }
}

/// Nội dung mã đã dựng, kèm tiêu đề gợi ý khi lưu vào "Của tôi" và định dạng mã.
struct BuiltCode: Equatable {
    let title: String
    let raw: String
    let format: CodeFormat

    init(title: String, raw: String, format: CodeFormat = .qrCode) {
        self.title = title
        self.raw = raw
        self.format = format
    }
}

enum DraftError: Error, Equatable {
    case required
    case bankBin
    case amount
    case memoTooLong
    case memoNotAscii
    case account
    case barcodeNotAscii

    var messageKey: String {
        switch self {
        case .required: return "validation_required"
        case .bankBin: return "validation_bank_bin"
        case .amount: return "validation_amount"
        case .memoTooLong: return "validation_memo_length"
        case .memoNotAscii: return "validation_memo_ascii"
        case .account: return "validation_account"
        case .barcodeNotAscii: return "validation_barcode_ascii"
        }
    }
}

/// Dữ liệu các ô nhập của màn Tạo mã. `build()` kiểm tra rồi gọi hàm dựng nội dung của QrScanCore.
struct CreateDraft: Equatable {
    static let titleLimit = 40
    static let bankBinLength = 6
    /// Giống androidApp/.../create/CreateInput.kt: tài khoản 4-19 chữ số, số tiền tối đa 13 chữ số, nội dung tối đa 25 ký tự.
    /// core ném IllegalArgumentException khi TLV dài quá 99 ký tự nên phải chặn trước khi gọi Kotlin.
    static let accountLengths = 4...19
    static let maxAmountDigits = 13
    static let memoLimit = 25

    var kind: CreateKind = .text
    var format: CodeFormat = .qrCode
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
        if format == .code128, !value.unicodeScalars.allSatisfy({ (0x20...0x7E).contains($0.value) }) {
            return .failure(.barcodeNotAscii)
        }
        return .success(BuiltCode(title: Self.shortTitle(value), raw: ContentBuilder.text(value), format: format))
    }

    private func buildWifi() -> Result<BuiltCode, DraftError> {
        let name = ssid.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !name.isEmpty else { return .failure(.required) }
        let needsPassword = wifiSecurity != .open
        if needsPassword, wifiPassword.isEmpty { return .failure(.required) }
        let raw = ContentBuilder.wifi(
            ssid: name,
            password: needsPassword ? wifiPassword : nil,
            security: wifiSecurity,
            hidden: wifiHidden
        )
        return .success(BuiltCode(title: Self.shortTitle(name), raw: raw))
    }

    private func buildContact() -> Result<BuiltCode, DraftError> {
        let name = contactName.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !name.isEmpty else { return .failure(.required) }
        let raw = ContentBuilder.contact(name: name, phone: contactPhone, email: contactEmail)
        return .success(BuiltCode(title: Self.shortTitle(name), raw: raw))
    }

    private func buildVietQr() -> Result<BuiltCode, DraftError> {
        let bin = bankBin.trimmingCharacters(in: .whitespaces)
        guard bin.unicodeScalars.count == Self.bankBinLength, Self.isAsciiDigits(bin) else {
            return .failure(.bankBin)
        }
        let accountNumber = account.trimmingCharacters(in: .whitespaces)
        guard Self.isAsciiDigits(accountNumber), Self.accountLengths.contains(accountNumber.unicodeScalars.count) else {
            return .failure(.account)
        }
        let parsedAmount = Self.parseAmount(amount)
        if parsedAmount == .invalid { return .failure(.amount) }
        switch Self.asciiMemo(memo) {
        case .failure(let error):
            return .failure(error)
        case .success(let text):
            let raw = ContentBuilder.vietQr(
                bankBin: bin,
                account: accountNumber,
                amount: parsedAmount.value,
                memo: text.isEmpty ? nil : text
            )
            return .success(BuiltCode(title: accountNumber, raw: raw))
        }
    }

    /// Bỏ dấu (đ/Đ thành d/D) rồi yêu cầu chỉ còn ASCII in được (0x20-0x7E) và tối đa 25 đơn vị UTF-16 (không dùng
    /// Character.count: emoji ghép là 1 Character nhưng dài nhiều đơn vị). Emoji hay ký tự lạ còn lại thì báo lỗi.
    static func asciiMemo(_ input: String) -> Result<String, DraftError> {
        let folded = input
            .trimmingCharacters(in: .whitespacesAndNewlines)
            .replacingOccurrences(of: "đ", with: "d")
            .replacingOccurrences(of: "Đ", with: "D")
            .folding(options: .diacriticInsensitive, locale: nil)
        guard folded.unicodeScalars.allSatisfy({ (0x20...0x7E).contains($0.value) }) else {
            return .failure(.memoNotAscii)
        }
        guard folded.utf16.count <= memoLimit else { return .failure(.memoTooLong) }
        return .success(folded)
    }

    private static func isAsciiDigits(_ value: String) -> Bool {
        !value.isEmpty && value.unicodeScalars.allSatisfy { (0x30...0x39).contains($0.value) }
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

    /// Ô trống nghĩa là không có số tiền; có nội dung thì chỉ gồm chữ số (không chấp nhận dấu chấm, phẩy), > 0, tối đa 13 chữ số.
    static func parseAmount(_ input: String) -> AmountInput {
        let trimmed = input.trimmingCharacters(in: .whitespaces)
        if trimmed.isEmpty { return .empty }
        guard isAsciiDigits(trimmed), trimmed.unicodeScalars.count <= maxAmountDigits,
              let number = Int64(trimmed), number > 0 else { return .invalid }
        return .amount(number)
    }

    private static func shortTitle(_ value: String) -> String {
        String(value.prefix(titleLimit))
    }
}
