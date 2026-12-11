# Báo cáo phần iOS (Task 12)

**Trạng thái: chưa được biên dịch, chưa chạy thử.** Viết trên Windows, chỉ tự rà soát bằng mắt. Không có lệnh nào của Xcode, Swift, XcodeGen hay Gradle cho iOS đã được chạy. `scripts\verify.ps1` cũng chưa chạy sau khi sửa `core/build.gradle.kts` (xem mục 3).

## 1. File đã tạo/sửa

Sửa:
- `core/build.gradle.kts`: thêm `iosArm64` + `iosSimulatorArm64` với framework tĩnh `QrScanCore`, chỉ khi `HostManager.hostIsMac`.
- `.github/workflows/ci.yml`: thêm job `ios` (macos-15); job `build` giữ nguyên.
- `.gitignore`: thêm `iosApp/QrScan/Info.plist` (file do XcodeGen sinh). Các mục khác đã có sẵn: `*.xcodeproj` (qua `iosApp/*.xcodeproj/`), `xcuserdata/`, `DerivedData/`, `build/` + `**/build/` (phủ `iosApp/build`).

Tạo mới trong `iosApp/`:
- `project.yml`, `QrScan.entitlements`, `README.md`
- `QrScan/App/`: `QrScanApp.swift` (app + `RootView` 3 tab), `L10n.swift` (hàm `L`), `Toast.swift`
- `QrScan/Scan/`: `ScanView.swift`, `CameraPreview.swift`, `BarcodeScanner.swift` (`CameraController`), `ImageBarcodeReader.swift` (Vision)
- `QrScan/Result/`: `Payload.swift` (kiểu Swift thuần), `PayloadBridge.swift` (đổi từ kiểu Kotlin), `PayloadActions.swift` (bảng hành động + `PayloadLinks`), `ActionRunner.swift`, `ResultView.swift`, `PayloadDetailView.swift`, `ContactSheet.swift`
- `QrScan/History/`: `ScanStore.swift`, `Models.swift`, `JSONFile.swift`, `HistoryView.swift`
- `QrScan/Create/`: `CreateView.swift` (Tạo mã + "Của tôi" + `CreateEditor`), `CreateForm.swift`, `CreateDraft.swift`, `ContentBuilder.swift`, `QrImage.swift`, `SavedCodesView.swift`
- `QrScan/Resources/`: `vi.lproj` và `en.lproj` (`Localizable.strings`, `InfoPlist.strings`), `Assets.xcassets` (AppIcon, AccentColor rỗng hợp lệ)
- `QrScanTests/`: `ScanStoreTests.swift`, `PayloadActionsTests.swift` (cả `PayloadLinksTests`), `CreateAndBridgeTests.swift`

Không file Swift nào quá 165 dòng. Không đụng `androidApp/`, `scripts/`, `README.md` gốc.

## 2. Điểm không chắc chắn (xem đầu tiên nếu build lỗi)

### Kotlin/Native -> Swift (chưa có framework thật để đối chiếu)
1. **Tên lớp con của sealed interface**: giả định `ScanPayloadUrl`, `ScanPayloadPhone`, `ScanPayloadEmail`, `ScanPayloadSms`, `ScanPayloadGeo`, `ScanPayloadContact`, `ScanPayloadWifi`, `ScanPayloadVietQr` (Kotlin xuất lớp lồng trong interface thành tên ghép). Nếu header sinh ra là `ScanPayload.Url`... thì sửa trong `PayloadBridge.swift`. Phần còn lại của app không phụ thuộc.
2. **Tên lớp cho hàm cấp file**: `PayloadClassifierKt.classify(raw:)`, `WifiKt.buildWifiPayload(...)`, `PayloadBuildersKt.buildVCard/buildUrlOrText`, `VietQrKt.buildVietQr/parseVietQr`. Nhãn đối số lấy theo tên tham số Kotlin.
3. **Enum Kotlin `WifiSecurity`**: lấy giá trị bằng `WifiSecurity.values()` + `KotlinArray.get(index:)` + so khớp `name` (cách của dự án Keyboard). Nếu `values()` không xuất thì đổi sang `entries`. Hướng ngược lại (đọc) dùng `item.security.name` so với `"Open"/"Wpa"/"Wep"`.
4. **Kiểu số/danh sách**: `Long?` -> `KotlinLong?` (đọc `.int64Value`, tạo `KotlinLong(value:)`), `Boolean` -> `Bool`, `List<String>` -> `[String]` (hàm `strings(_:)` nhận `Any` để chịu được cả `NSArray`), `String?` -> `String?`.
5. **Thuộc tính Kotlin trùng tên gợi ý của ObjC**: `ScanPayloadSms.message`, `ScanPayloadContact.name`, `VietQrInfo.memo`. Chưa thấy trường hợp trùng với tên cấm (`description`, `hash`), nhưng chưa kiểm header.
6. **Danh sách ngân hàng** lấy từ hàm public `VietQrBankKt.vietQrBankList()` (VietQrBank.kt, trả `[VietQrBank]` có `.bin`, `.name`); tên facade `VietQrBankKt` là giả định theo quy tắc đặt tên file.
   Core ném `IllegalArgumentException` khi TLV dài quá 99 ký tự (Kotlin exception không bắt được từ Swift, app sẽ chết), nên `CreateDraft` chặn trước giống Android: tài khoản `^\d{4,19}$`, số tiền chỉ chữ số (>0, tối đa 13), nội dung tối đa 25 đơn vị UTF-16 và chỉ ASCII 0x20-0x7E sau khi bỏ dấu (đ/Đ đổi thành d/D, dùng `folding(.diacriticInsensitive)`). Emoji bị báo lỗi, không tự bỏ.
   Ca cần kiểm tay: `folding` trên chuỗi tiếng Việt dựng sẵn/tổ hợp có cho đúng ASCII không.
7. **Code `commonMain` của core chưa từng biên dịch cho Native**. Không có `expect/actual` nào, và grep không thấy API riêng JVM (`java.*`, `String.format`), nhưng chưa biên dịch thật. Lưu ý `String.regionMatches(..., ignoreCase)` trong `VietQr.kt` và `Int.toString(radix)` trong `Crc16.kt` (đều có trong stdlib chung, chưa kiểm).
8. **Không thêm `iosMain`**: core chỉ có `commonMain` thuần Kotlin nên không cần. Test của core ở `androidHostTest` nên không chạy trên iOS.

### Gradle/Xcode
9. Đường dẫn framework `core/build/xcode-frameworks/$(CONFIGURATION)/$(SDK_NAME)` do task `embedAndSignAppleFrameworkForXcode` ghi ra (theo mẫu KMP Wizard, không tìm thấy dòng tài liệu chính xác khi tra). `OTHER_LDFLAGS -framework QrScanCore` đặt thêm cho chắc (framework tĩnh có thể tự liên kết qua modulemap).
10. Task `embedAndSignAppleFrameworkForXcode` chỉ đăng ký khi `binaries.framework` được khai; trên macOS đã khai. Chưa kiểm khi dùng cùng plugin `com.android.kotlin.multiplatform.library` của AGP 9.5.3 (tài liệu nói hai thứ khai chung được).
11. `info:` trong `project.yml` sinh `QrScan/Info.plist`; `excludes: [Info.plist]` để khỏi đưa vào Resources. Khóa `UILaunchScreen: {}` viết theo cú pháp YAML flow.
12. Target test dùng `@testable import QrScan` (host app) và cũng nhận `FRAMEWORK_SEARCH_PATHS`, vì module Swift của app tham chiếu module Clang `QrScanCore`. Một số test (`testWifiRoundTrip`, `testVietQrRoundTrip`, `testContactRoundTrip`, `testClassify*`) gọi Kotlin thật: đây cũng là phép kiểm cầu nối đầu tiên.
13. Job CI chọn simulator bằng `xcrun simctl list -j devices available` + `python3` (lấy UDID iPhone đầu tiên của runtime iOS mới nhất) thay vì cố định tên máy; script build phase chỉ đặt `JAVA_HOME` qua `/usr/libexec/java_home -v 21` (chạy dưới `/bin/sh`, không nạp `.zprofile`); runner `macos-15` là Apple Silicon (khớp `iosSimulatorArm64`). Mac Intel cần thêm target `iosX64` (chưa khai, ngoài phạm vi).

### API Apple
14. **Tên case**: `VNBarcodeSymbology` (`.qr`, `.ean13`, `.code39FullASCII`, `.i2of5`, `.itf14`...), `AVMetadataObject.ObjectType` (`.itf14`, `.interleaved2of5`, `.codabar` từ iOS 15.4). Sai tên thì Xcode báo ngay.
15. **`@MainActor` và View**: `ScanStore`, `ActionRunner` là `@MainActor`; các View gọi chúng đều gắn `@MainActor` tường minh. `@StateObject private var store = ScanStore()` ở `QrScanApp` giả định khởi tạo được trong ngữ cảnh main actor (mẫu quen thuộc, chưa kiểm với Xcode đang dùng).
16. **`onChange(of:) { value in }`** (một tham số) bị đánh dấu deprecated từ iOS 17 nhưng đúng cho iOS 16; sẽ có cảnh báo, không lỗi. Không có API chỉ iOS 17 nên chưa cần `#available`.
17. **SMS**: dùng URL `sms:số&body=...` (thay vì `MFMessageComposeViewController`); cách đặt `body` trên các bản iOS khác nhau chưa kiểm. Mail dùng `mailto:` (cần có app Mail/ứng dụng thư mặc định); không dùng `MFMailComposeViewController`.
18. **Wi-Fi**: `NEHotspotConfiguration` cần entitlement (tài khoản Apple Developer trả phí), **không chạy trên simulator**, WPA yêu cầu mật khẩu 8-63 ký tự (ngoài khoảng đó hệ thống trả lỗi, app báo "Không kết nối được Wi-Fi"). Mật khẩu WEP có điều kiện độ dài riêng.
19. **Vision trên simulator** đôi khi chạy chậm hoặc không có kết quả; cần thử trên máy thật.
20. `CIFilter.qrCodeGenerator()` mã hóa byte theo UTF-8; một số đầu đọc cũ có thể đọc chữ có dấu thành Latin-1. Bản Android (ZXing) tự chọn bộ mã hóa nên có thể khác nhau với tiếng Việt có dấu. Chưa kiểm.
21. `UIImageWriteToSavedPhotosAlbum` dùng selector `image(_:didFinishSavingWithError:contextInfo:)` (đúng chữ ký Apple đòi).
22. Camera: không có cơ chế xoay (app khóa dọc), nên không đặt `videoOrientation`.

## 3. Lệch so với Android

- **Khóa dọc** (`UISupportedInterfaceOrientations` chỉ Portrait); Android xoay được.
- **VietQR cá nhân**: chọn ngân hàng từ `vietQrBankList()` như Android; cùng luật kiểm đầu vào. Khác: iOS bỏ dấu nội dung chuyển khoản (đ thành d) rồi mới kiểm ASCII và báo lỗi riêng khi còn emoji; Android chỉ kiểm độ dài.
- **Wi-Fi**: SSID được trim; bảo mật khác Open mà mật khẩu rỗng thì không tạo mã (như Android).
- **Mở link/SMS**: chuỗi Unicode được mã hóa phần trăm thủ công (iOS 16 `URL(string:)` từ chối ký tự non-ASCII); không dựng được URL hoặc không có app mở thì toast `toast_no_app`.
- **Lưu trữ**: JSON `Codable` trong Application Support, id là `UUID` (Android: Room, id Long). Chống trùng giống `CodeRepository.addScan`: chỉ so với lần quét **gần nhất**, hai bản cùng khoảng 3000 ms (`<`).
- **Wi-Fi**: `NEHotspotConfiguration` kết nối thật; Android dùng gợi ý mạng. Vì vậy chuỗi `wifi_suggestion_added` không dùng, thay bằng `wifi_connected_toast` / `wifi_connect_failed_toast` (chuỗi mới, chỉ iOS).
- **Danh bạ**: dựng `CNMutableContact` từ tên, các số, các email của `ScanPayload.Contact` (tên đưa vào `givenName`), mở `CNContactViewController(forNewContact:)`. Không đọc lại vCard gốc, giống Android chỉ dùng các trường đã tách.
- **Mở bản đồ**: `https://maps.apple.com/?ll=lat,lon` (Android dùng `geo:`).
- **Gọi điện**: số được lọc chỉ còn `+0-9*#,;` trước khi tạo `tel:`.
- **Không có Toast hệ thống**: có `toast(_:)` tự vẽ (2 giây). Khi không mở được liên kết thì báo `toast_no_app`.
- **Tab Tạo mã** chứa thêm thanh chọn "Tạo mã | Của tôi" (Android Task 10 mô tả "Của tôi" nằm trong mục tạo mã; bản Android thật chưa có để đối chiếu).
- **Chuỗi chỉ iOS** (chưa có ở Android tại thời điểm viết): `no_camera`, `wifi_connected_toast`, `wifi_connect_failed_toast`, `action_ok/cancel/delete`, `history_*`, `tab_mine`, `create_kind_*`, `field_*`, `bank_unknown`, `action_generate`, `action_save_mine`, `action_save_photo`, `saved_*`, `validation_*`. Chuỗi Android hiện có (kể cả `toast_*`, `photo_*`, `wifi_security_*`, `wifi_toggle_password`) đều đã có bản vi/en tương ứng. `back` có khóa nhưng chưa dùng vì iOS dùng nút Back của hệ thống.
- Hành vi hiển thị loại bảo mật Wi-Fi theo Android hiện tại (`wifi_security_open/wpa/wep`).
- Chọn ảnh: `PhotosPicker` + Vision. Ảnh không đọc được báo `photo_load_failed`; không có mã báo `photo_no_code` (cùng chuỗi Android).

## 4. Việc nên làm tiếp trên Mac

1. `./gradlew :core:linkDebugFrameworkIosSimulatorArm64` rồi mở `QrScanCore.framework/Headers/QrScanCore.h` đối chiếu các tên ở mục 2.1-2.5.
2. `cd iosApp && xcodegen generate`, mở project, chọn Team, `⌘U`.
3. Thử trên máy thật: quyền camera (cả 3 trạng thái), đèn pin, quét ảnh, kết nối Wi-Fi, thêm danh bạ, lưu ảnh QR.
4. Chạy `scripts\verify.ps1` trên Windows để chắc `core/build.gradle.kts` không làm hỏng build Android (điều kiện `hostIsMac` nên không ảnh hưởng, nhưng chưa chạy lại).
