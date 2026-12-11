import XCTest
@testable import QrScan

@MainActor
final class ScanStoreTests: XCTestCase {
    /// Mỗi test một thư mục tạm riêng, xóa khi xong.
    private func makeDirectory() -> URL {
        let directory = FileManager.default.temporaryDirectory.appendingPathComponent(UUID().uuidString, isDirectory: true)
        addTeardownBlock { try? FileManager.default.removeItem(at: directory) }
        return directory
    }

    func testAddScanStoresNewestFirst() {
        let store = ScanStore(directory: makeDirectory())
        XCTAssertTrue(store.addScan(raw: "a", format: "QR_CODE", nowMs: 1_000))
        XCTAssertTrue(store.addScan(raw: "b", format: "QR_CODE", nowMs: 2_000))
        XCTAssertEqual(store.scans.map(\.raw), ["b", "a"])
    }

    func testSameRawWithinWindowIsRejected() {
        let store = ScanStore(directory: makeDirectory())
        XCTAssertTrue(store.addScan(raw: "a", format: "QR_CODE", nowMs: 10_000))
        XCTAssertFalse(store.addScan(raw: "a", format: "QR_CODE", nowMs: 12_999))
        XCTAssertEqual(store.scans.count, 1)
    }

    func testSameRawAtWindowBoundaryIsAccepted() {
        let store = ScanStore(directory: makeDirectory())
        XCTAssertTrue(store.addScan(raw: "a", format: "QR_CODE", nowMs: 10_000))
        XCTAssertTrue(store.addScan(raw: "a", format: "QR_CODE", nowMs: 10_000 + ScanStore.duplicateWindowMs))
        XCTAssertEqual(store.scans.count, 2)
    }

    func testDifferentRawWithinWindowIsAccepted() {
        let store = ScanStore(directory: makeDirectory())
        XCTAssertTrue(store.addScan(raw: "a", format: "QR_CODE", nowMs: 10_000))
        XCTAssertTrue(store.addScan(raw: "b", format: "QR_CODE", nowMs: 10_100))
        XCTAssertEqual(store.scans.count, 2)
    }

    func testDeleteScanRemovesOnlyThatRecord() throws {
        let store = ScanStore(directory: makeDirectory())
        store.addScan(raw: "a", format: "QR_CODE", nowMs: 1_000)
        store.addScan(raw: "b", format: "QR_CODE", nowMs: 5_000)
        let target = try XCTUnwrap(store.scans.first { $0.raw == "a" })
        store.deleteScan(id: target.id)
        XCTAssertEqual(store.scans.map(\.raw), ["b"])
    }

    func testClearHistoryRemovesAllScansButKeepsSaved() {
        let store = ScanStore(directory: makeDirectory())
        store.addScan(raw: "a", format: "QR_CODE", nowMs: 1_000)
        store.save(title: "t", raw: "r", nowMs: 2_000)
        store.clearHistory()
        XCTAssertTrue(store.scans.isEmpty)
        XCTAssertEqual(store.saved.count, 1)
    }

    func testSavedCodesAddAndDelete() throws {
        let store = ScanStore(directory: makeDirectory())
        store.save(title: "one", raw: "1", nowMs: 1_000)
        store.save(title: "two", raw: "2", nowMs: 2_000)
        XCTAssertEqual(store.saved.map(\.title), ["two", "one"])
        store.deleteSaved(id: try XCTUnwrap(store.saved.first).id)
        XCTAssertEqual(store.saved.map(\.title), ["one"])
    }

    func testDataSurvivesReload() {
        let directory = makeDirectory()
        let first = ScanStore(directory: directory)
        first.addScan(raw: "a", format: "QR_CODE", nowMs: 1_000)
        first.save(title: "t", raw: "r", nowMs: 2_000)
        let second = ScanStore(directory: directory)
        XCTAssertEqual(second.scans.map(\.raw), ["a"])
        XCTAssertEqual(second.saved.map(\.raw), ["r"])
    }
}
