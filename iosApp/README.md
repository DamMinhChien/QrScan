# QrScan cho iOS (iosApp)

Bản iOS của QrScan: quét và tạo mã QR/mã vạch, xử lý hoàn toàn trên máy (chỉ dùng mạng để hỏi GitHub có bản mới, tối đa một lần mỗi ngày hoặc khi bấm kiểm tra). Viết bằng SwiftUI, tối thiểu iOS 16, dùng lại logic của module Kotlin `core/` qua framework tĩnh `QrScanCore`.

> **Chưa được biên dịch hay kiểm chạy trên máy thật.** Toàn bộ code Swift và `project.yml` được viết trên Windows (không có Xcode, Swift hay Kotlin/Native cho iOS). Lần build đầu tiên trên Mac là lần kiểm tra đầu tiên: có thể còn lỗi cú pháp, sai tên API hoặc sai tên kiểu Kotlin xuất sang Swift. Danh sách chỗ không chắc chắn: `docs/superpowers/reports/ios-report.md`.

## Cấu trúc

```
project.yml            XcodeGen: app QrScan, test QrScanTests (Info.plist sinh từ khối `info:`)
QrScan.entitlements    HotspotConfiguration (kết nối Wi-Fi)
QrScan/App/            QrScanApp (4 tab), L10n (hàm L), Toast
QrScan/Scan/           ScanView, CameraPreview, BarcodeScanner (AVCaptureSession), ImageBarcodeReader (Vision)
QrScan/Result/         Payload (kiểu Swift), PayloadBridge (đổi từ kiểu Kotlin), PayloadActions (bảng hành động),
                       ActionRunner (thực thi), ResultView, PayloadDetailView, ContactSheet
QrScan/History/        ScanStore (JSON, chống trùng 3 giây), HistoryView, Models, JSONFile
QrScan/Create/         CreateView (Tạo mã / Của tôi), CreateForm, CreateDraft, ContentBuilder, QrImage, SavedCodesView
QrScan/Settings/       SettingsView, UpdateMonitor (hỏi GitHub Releases), UpdateBridge (cầu nối Kotlin), AppInfo
QrScan/Resources/      Localizable.strings và InfoPlist.strings (vi mặc định, en), Assets.xcassets
QrScanTests/           XCTest: ScanStore, bảng hành động, URL hành động, form tạo mã, cầu nối Kotlin
```

Chỗ duy nhất `import QrScanCore` là `Result/PayloadBridge.swift`, `Settings/UpdateBridge.swift` và `Create/ContentBuilder.swift`; phần còn lại của app dùng kiểu Swift thuần.

## Build trên máy Mac

1. Cài Xcode 15 trở lên, JDK (Gradle toolchain tự tìm bản JDK theo `gradle/libs.versions.toml`) và XcodeGen: `brew install xcodegen`.
2. Dựng thử framework Kotlin ở gốc repo (máy Apple Silicon): `./gradlew :core:linkDebugFrameworkIosSimulatorArm64`. Lỗi ở bước này là lỗi của `core/`.
3. Trong `iosApp/`: `xcodegen generate` (sinh `QrScan.xcodeproj` và `QrScan/Info.plist`, cả hai đã gitignore).
4. Mở `QrScan.xcodeproj`. Ở target `QrScan`, tab Signing & Capabilities: chọn **Team**; đổi bundle id nếu `com.damminhchien.qrscan` đã có người dùng.
5. Muốn nút "Kết nối Wi-Fi" chạy thật: cần tài khoản Apple Developer trả phí để bật capability **Hotspot Configuration** (entitlement đã khai ở `QrScan.entitlements`). Tài khoản miễn phí không ký được entitlement này: xóa file entitlements khỏi `CODE_SIGN_ENTITLEMENTS` khi chạy thử và chấp nhận nút Wi-Fi báo lỗi. Chức năng này không chạy trên simulator.
6. Chạy trên máy thật (camera chỉ có trên máy thật; simulator chỉ thử được chọn ảnh).
7. Chạy test: `⌘U` hoặc
   ```
   xcodebuild test -project QrScan.xcodeproj -scheme QrScan \
     -destination 'platform=iOS Simulator,name=iPhone 15' CODE_SIGNING_ALLOWED=NO
   ```
   (đổi tên simulator cho khớp máy). Mỗi lần build, Xcode chạy `./gradlew :core:embedAndSignAppleFrameworkForXcode` (build phase đầu tiên, cần tắt User Script Sandboxing: đã đặt trong `project.yml`).

CI (`.github/workflows/ios-ci.yml`, `macos-latest`) chạy các bước trên rồi đóng gói artifact `qrscan-ios-ipa`. Tệp `.ipa` này là bản build cho **simulator**, chưa ký, không cài được lên iPhone thật.

## Chức năng

Tương đương Android: quét camera (đèn pin, chọn ảnh từ thư viện, xử lý quyền camera), phân loại và hành động theo loại (link không an toàn không có nút Mở), lịch sử với chống trùng 3 giây, tạo mã Văn bản/Link, Wi-Fi, Danh bạ, VietQR cá nhân, lưu vào "Của tôi", lưu ảnh vào thư viện Ảnh, chia sẻ.

## Khác Android (xem chi tiết trong báo cáo)

- Khóa dọc màn hình (chỉ `UIInterfaceOrientationPortrait`).
- VietQR cá nhân chọn ngân hàng bằng Picker từ `VietQrBankKt.vietQrBankList()` của core; kiểm đầu vào như Android (tài khoản 4-19 chữ số, số tiền chỉ chữ số tối đa 13, nội dung tối đa 25 ký tự ASCII sau khi bỏ dấu).
- Lịch sử và "Của tôi" lưu JSON, id là UUID (Android dùng Room, id số).
- Kết nối Wi-Fi bằng `NEHotspotConfiguration` (kết nối thật) thay vì "gợi ý mạng" như Android.
