import XCTest
@testable import QrScan

/// Bảng hành động phải khớp PayloadActionsTest.kt của Android.
final class PayloadActionsTests: XCTestCase {
    private let vietQr = VietQrDetails(
        bankBin: "970415", bankName: "VietinBank", account: "10987654321",
        amount: 100_000, memo: "Tra tien cafe", crcValid: true
    )

    func testSafeUrlHasOpen() {
        let payload = Payload.url(raw: "https://example.com", url: "https://example.com", isSafeToOpen: true)
        XCTAssertEqual(actionsFor(payload), [.open, .copy, .share])
    }

    func testUnsafeUrlHasNoOpen() {
        let payload = Payload.url(raw: "ftp://example.com", url: "ftp://example.com", isSafeToOpen: false)
        XCTAssertEqual(actionsFor(payload), [.copy, .share])
        XCTAssertFalse(actionsFor(payload).contains(.open))
    }

    func testWifiWithPasswordHasCopyPassword() {
        let payload = Payload.wifi(raw: "WIFI:", ssid: "Net", password: "secret123", security: .wpa, hidden: false)
        XCTAssertEqual(actionsFor(payload), [.connectWifi, .copyPassword, .copy, .share])
    }

    func testWifiWithoutPasswordHasNoCopyPassword() {
        let payload = Payload.wifi(raw: "WIFI:", ssid: "Free", password: nil, security: .open, hidden: false)
        XCTAssertEqual(actionsFor(payload), [.connectWifi, .copy, .share])
    }

    func testVietQrHasCopyAccount() {
        XCTAssertEqual(actionsFor(.vietQr(raw: "000201", info: vietQr)), [.copyAccount, .copy, .share])
    }

    func testPhoneEmailSmsGeoContactText() {
        XCTAssertEqual(actionsFor(.phone(raw: "tel:1", number: "1")), [.call, .copy, .share])
        XCTAssertEqual(actionsFor(.email(raw: "m", address: "a@b.c", subject: nil, body: nil)), [.email, .copy, .share])
        XCTAssertEqual(actionsFor(.sms(raw: "s", number: "1", message: nil)), [.sms, .copy, .share])
        XCTAssertEqual(actionsFor(.geo(raw: "g", lat: 1, lon: 2)), [.openMap, .copy, .share])
        XCTAssertEqual(
            actionsFor(.contact(raw: "c", name: "A", phones: [], emails: [])),
            [.addContact, .copy, .share]
        )
        XCTAssertEqual(actionsFor(.text(raw: "t")), [.copy, .share])
    }

    func testEveryActionHasTitleKey() {
        let all: [PayloadAction] = [
            .open, .copy, .copyPassword, .connectWifi, .call, .email, .sms, .addContact, .openMap, .copyAccount, .share,
        ]
        XCTAssertTrue(all.allSatisfy { $0.titleKey.hasPrefix("action_") })
    }

    func testFormatAmountUsesCommaGrouping() {
        XCTAssertEqual(Payload.formatAmount(100_000), "100,000 VNĐ")
        XCTAssertEqual(Payload.formatAmount(5), "5 VNĐ")
    }
}

final class PayloadLinksTests: XCTestCase {
    func testTelKeepsOnlyDialableCharacters() {
        XCTAssertEqual(PayloadLinks.tel("+84 90-123 4567")?.absoluteString, "tel:+84901234567")
        XCTAssertNil(PayloadLinks.tel("abc"))
    }

    func testMailBuildsSubjectAndBody() throws {
        let url = try XCTUnwrap(PayloadLinks.mail(address: "a@b.com", subject: "Hi there", body: nil))
        XCTAssertEqual(url.scheme, "mailto")
        XCTAssertTrue(url.absoluteString.hasPrefix("mailto:a@b.com?subject=Hi"))
    }

    func testSmsEncodesBody() {
        XCTAssertEqual(PayloadLinks.sms(number: "0901234567", message: "a b")?.absoluteString, "sms:0901234567&body=a%20b")
        XCTAssertEqual(PayloadLinks.sms(number: "0901234567", message: nil)?.absoluteString, "sms:0901234567")
    }

    func testSmsEncodesNonAsciiBody() {
        XCTAssertEqual(
            PayloadLinks.sms(number: "0901234567", message: "Chào")?.absoluteString,
            "sms:0901234567&body=Ch%C3%A0o"
        )
    }

    func testUrlFromTextEncodesNonAsciiAndKeepsPercent() {
        XCTAssertEqual(PayloadLinks.url(from: "https://example.com/chào%20x")?.absoluteString, "https://example.com/ch%C3%A0o%20x")
        XCTAssertEqual(PayloadLinks.url(from: "https://example.com/a b")?.absoluteString, "https://example.com/a%20b")
        XCTAssertEqual(PayloadLinks.url(from: "https://example.com/?q=1&r=2")?.absoluteString, "https://example.com/?q=1&r=2")
    }

    func testMapUsesFixedDecimalPoint() {
        XCTAssertEqual(PayloadLinks.map(lat: 21.03, lon: 105.85)?.absoluteString, "https://maps.apple.com/?ll=21.030000,105.850000")
    }
}
