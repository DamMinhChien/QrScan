import XCTest
@testable import QrScan

final class UpdateBridgeTests: XCTestCase {
    func testParsesLatestRelease() {
        let json = #"{"tag_name":"v1.2.0","html_url":"https://github.com/DamMinhChien/QrScan/releases/tag/v1.2.0","body":"<!-- x -->Hello","assets":[]}"#
        let release = UpdateBridge.parseLatest(json: json)
        XCTAssertEqual(release?.tag, "v1.2.0")
        XCTAssertEqual(release?.notes, "Hello")
        XCTAssertEqual(release?.webUrl?.absoluteString, "https://github.com/DamMinhChien/QrScan/releases/tag/v1.2.0")
        XCTAssertNil(UpdateBridge.parseLatest(json: "oops"))
    }

    func testComparesVersions() {
        XCTAssertTrue(UpdateBridge.isNewer(remote: "v1.2.0", current: "1.1.9"))
        XCTAssertFalse(UpdateBridge.isNewer(remote: "v1.2.0", current: "1.2.0"))
    }

    func testReleasePageMustBeOnGitHub() {
        let release = AppRelease(tag: "v1", pageUrl: "https://example.com/x", notes: "")
        XCTAssertEqual(release.webUrl?.absoluteString, AppInfo.releasesUrl)
    }
}
