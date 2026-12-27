import UIKit
import XCTest
@testable import QrScan

/// Form tạo mã, ảnh QR và cầu nối Kotlin (đi vòng: dựng bằng QrScanCore rồi `classify` lại).
final class CreateAndBridgeTests: XCTestCase {
    func testParseAmount() {
        XCTAssertEqual(CreateDraft.parseAmount(""), .empty)
        XCTAssertEqual(CreateDraft.parseAmount(" 100000 "), .amount(100_000))
        XCTAssertEqual(CreateDraft.parseAmount("100.000"), .invalid)
        XCTAssertEqual(CreateDraft.parseAmount("1,500"), .invalid)
        XCTAssertEqual(CreateDraft.parseAmount("0"), .invalid)
        XCTAssertEqual(CreateDraft.parseAmount("12a"), .invalid)
        XCTAssertEqual(CreateDraft.parseAmount("1234567890123"), .amount(1_234_567_890_123))
        XCTAssertEqual(CreateDraft.parseAmount("12345678901234"), .invalid)
    }

    private func vietQrDraft(account: String = "12345678", amount: String = "", memo: String = "") -> CreateDraft {
        var draft = CreateDraft()
        draft.kind = .vietQr
        draft.bankBin = "970415"
        draft.account = account
        draft.amount = amount
        draft.memo = memo
        return draft
    }

    func testVietQrAccountValidation() {
        XCTAssertEqual(vietQrDraft(account: "123").build(), .failure(.account))
        XCTAssertEqual(vietQrDraft(account: String(repeating: "1", count: 20)).build(), .failure(.account))
        XCTAssertEqual(vietQrDraft(account: "12ab5678").build(), .failure(.account))
        XCTAssertNotNil(try? vietQrDraft(account: String(repeating: "1", count: 19)).build().get())
    }

    func testVietQrAmountWithDotIsRejected() {
        XCTAssertEqual(vietQrDraft(amount: "100.000").build(), .failure(.amount))
    }

    func testVietQrMemoRules() {
        XCTAssertEqual(vietQrDraft(memo: String(repeating: "a", count: 26)).build(), .failure(.memoTooLong))
        XCTAssertEqual(vietQrDraft(memo: "chuyển 🎉").build(), .failure(.memoNotAscii))
        XCTAssertEqual(vietQrDraft(memo: "👨‍👩‍👧‍👦").build(), .failure(.memoNotAscii))
        // 25 ký tự có dấu: sau khi bỏ dấu vẫn đúng 25 nên hợp lệ.
        XCTAssertNotNil(try? vietQrDraft(memo: String(repeating: "ế", count: 25)).build().get())
        XCTAssertEqual(vietQrDraft(memo: String(repeating: "ế", count: 26)).build(), .failure(.memoTooLong))
    }

    func testAsciiMemoFoldsVietnameseDiacritics() {
        XCTAssertEqual(try? CreateDraft.asciiMemo("Đặng Văn Hiếu trả tiền").get(), "Dang Van Hieu tra tien")
        XCTAssertEqual(try? CreateDraft.asciiMemo("đi chơi").get(), "di choi")
    }

    func testWifiValidation() {
        var draft = CreateDraft()
        draft.kind = .wifi
        draft.ssid = "  Home  "
        draft.wifiSecurity = .wpa
        draft.wifiPassword = ""
        XCTAssertEqual(draft.build(), .failure(.required))
        draft.ssid = "   "
        draft.wifiPassword = "secret123"
        XCTAssertEqual(draft.build(), .failure(.required))
        draft.ssid = "  Home  "
        let built = try? draft.build().get()
        XCTAssertEqual(built?.title, "Home")
        draft.wifiSecurity = .open
        draft.wifiPassword = ""
        XCTAssertNotNil(try? draft.build().get())
    }

    func testEmptyDraftFailsValidation() {
        var draft = CreateDraft()
        XCTAssertEqual(draft.build(), .failure(.required))
        draft.kind = .wifi
        XCTAssertEqual(draft.build(), .failure(.required))
        draft.kind = .vietQr
        XCTAssertEqual(draft.build(), .failure(.bankBin))
        draft.bankBin = "970415"
        XCTAssertEqual(draft.build(), .failure(.account))
        draft.account = "12345678"
        draft.amount = "abc"
        XCTAssertEqual(draft.build(), .failure(.amount))
    }

    func testQrImageIsSquareWithQuietZone() throws {
        let image = try XCTUnwrap(QrImageRenderer.makeImage(content: "hello"))
        XCTAssertEqual(image.size.width, image.size.height)
        // Tối thiểu 21 module + 2 * 2 module lề, mỗi module 10 điểm ảnh.
        XCTAssertGreaterThanOrEqual(image.size.width, 250)
        XCTAssertEqual(Int(image.size.width) % 10, 0)
        XCTAssertNil(QrImageRenderer.makeImage(content: ""))
    }

    func testClassifyUrl() {
        XCTAssertEqual(
            Payload.classify(raw: "https://example.com"),
            .url(raw: "https://example.com", url: "https://example.com", isSafeToOpen: true)
        )
        guard case .url(_, _, let isSafe) = Payload.classify(raw: "ftp://example.com/file") else {
            return XCTFail("ftp://... phải là Url")
        }
        XCTAssertFalse(isSafe)
    }

    func testClassifyTextAndPhone() {
        XCTAssertEqual(Payload.classify(raw: "hello world"), .text(raw: "hello world"))
        XCTAssertEqual(Payload.classify(raw: "tel:0901234567"), .phone(raw: "tel:0901234567", number: "0901234567"))
    }

    func testWifiRoundTrip() {
        let raw = ContentBuilder.wifi(ssid: "My;Net", password: "pass,1234", security: .wpa, hidden: true)
        XCTAssertEqual(
            Payload.classify(raw: raw),
            .wifi(raw: raw, ssid: "My;Net", password: "pass,1234", security: .wpa, hidden: true)
        )
    }

    func testVietQrRoundTrip() {
        let raw = ContentBuilder.vietQr(bankBin: "970415", account: "10987654321", amount: 100_000, memo: "Tra tien")
        let expected = VietQrDetails(
            bankBin: "970415", bankName: "VietinBank", account: "10987654321",
            amount: 100_000, memo: "Tra tien", crcValid: true
        )
        XCTAssertEqual(Payload.classify(raw: raw), .vietQr(raw: raw, info: expected))
        XCTAssertTrue(ContentBuilder.banks.contains(BankOption(bin: "970415", name: "VietinBank")))
    }

    func testContactRoundTrip() {
        let raw = ContentBuilder.contact(name: "A;B, C", phone: "0901234567", email: nil)
        XCTAssertEqual(
            Payload.classify(raw: raw),
            .contact(raw: raw, name: "A;B, C", phones: ["0901234567"], emails: [])
        )
    }
}
