import UIKit
import XCTest
@testable import QrScan

/// Form tạo mã, ảnh QR và cầu nối Kotlin (đi vòng: dựng bằng QrScanCore rồi `classify` lại).
final class CreateAndBridgeTests: XCTestCase {
    func testParseAmount() {
        XCTAssertEqual(CreateDraft.parseAmount(""), .empty)
        XCTAssertEqual(CreateDraft.parseAmount(" 100.000 "), .amount(100_000))
        XCTAssertEqual(CreateDraft.parseAmount("1,500"), .amount(1_500))
        XCTAssertEqual(CreateDraft.parseAmount("0"), .invalid)
        XCTAssertEqual(CreateDraft.parseAmount("12a"), .invalid)
    }

    func testEmptyDraftFailsValidation() {
        var draft = CreateDraft()
        XCTAssertEqual(draft.build(), .failure(.required))
        draft.kind = .wifi
        XCTAssertEqual(draft.build(), .failure(.required))
        draft.kind = .vietQr
        XCTAssertEqual(draft.build(), .failure(.bankBin))
        draft.bankBin = "970415"
        XCTAssertEqual(draft.build(), .failure(.required))
        draft.account = "123"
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
        XCTAssertEqual(ContentBuilder.bankName(forBin: "970415"), "VietinBank")
    }

    func testContactRoundTrip() {
        let raw = ContentBuilder.contact(name: "A;B, C", phone: "0901234567", email: nil)
        XCTAssertEqual(
            Payload.classify(raw: raw),
            .contact(raw: raw, name: "A;B, C", phones: ["0901234567"], emails: [])
        )
    }
}
